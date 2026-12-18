package com.example.datingapp.features.profile.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.datingapp.core.Limits
import com.example.datingapp.core.Messenger
import com.example.datingapp.core.Services
import com.example.datingapp.core.photos.PhotoCache
import com.example.datingapp.core.photos.PhotoCompressor
import com.example.datingapp.core.utils.Validators
import com.example.datingapp.core.utils.ageFromBirthDate
import com.example.datingapp.core.utils.formatDate
import com.example.datingapp.features.profile.domain.Gender
import com.example.datingapp.features.profile.domain.InterestedIn
import com.example.datingapp.features.profile.domain.UserProfile
import kotlinx.coroutines.launch
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

val allInterests = listOf(
    "Музика", "Спорт", "Подорожі", "Кіно", "Ігри", "Книги",
    "Кулінарія", "Мистецтво", "Технології", "Тварини", "Танці", "Фотографія",
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileForm(
    initial: UserProfile?,
    initialPhotos: List<PickedPhoto>,
    submitLabel: String,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(initial?.name ?: "") }
    var city by remember { mutableStateOf(initial?.city ?: "") }
    var bio by remember { mutableStateOf(initial?.bio ?: "") }
    val photos = remember { mutableStateListOf<PickedPhoto>().apply { addAll(initialPhotos) } }
    val interests = remember { mutableStateListOf<String>().apply { addAll(initial?.interests ?: emptyList()) } }
    var birthDate by remember { mutableStateOf(initial?.birthDate) }
    var gender by remember { mutableStateOf(initial?.gender ?: Gender.MALE) }
    var interestedIn by remember { mutableStateOf(initial?.interestedIn ?: InterestedIn.FEMALE) }
    var ageRange by remember {
        mutableStateOf((initial?.ageMin ?: Limits.MIN_AGE).toFloat()..(initial?.ageMax ?: 40).toFloat())
    }
    var nameError by remember { mutableStateOf<String?>(null) }
    var cityError by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var showSourceSheet by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }

    fun showError(text: String) {
        Messenger.show(text)
    }

    fun addFromUri(uri: Uri) {
        scope.launch {
            try {
                val bytes = PhotoCompressor.compress(context, uri)
                if (bytes.size > Limits.MAX_PHOTO_BYTES) {
                    showError("Фото завелике, оберіть інше")
                    return@launch
                }
                val bitmap = PhotoCache.decode(bytes) ?: return@launch
                photos.add(PickedPhoto(bytes, bitmap))
            } catch (e: Exception) {
                showError("Не вдалося додати фото: ${e.message}")
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) addFromUri(uri)
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = cameraUri
        if (ok && uri != null) addFromUri(uri)
    }

    fun openCamera() {
        val dir = File(context.cacheDir, "images").apply { mkdirs() }
        val file = File.createTempFile("camera_", ".jpg", dir)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        cameraUri = uri
        cameraLauncher.launch(uri)
    }

    fun submit() {
        nameError = Validators.required(name)
        cityError = Validators.required(city)
        if (nameError != null || cityError != null) return
        val date = birthDate
        if (date == null) {
            showError("Вкажіть дату народження")
            return
        }
        if (ageFromBirthDate(date) < Limits.MIN_AGE) {
            showError("Застосунок доступний з ${Limits.MIN_AGE} років")
            return
        }
        if (photos.isEmpty()) {
            showError("Додайте хоча б одне фото")
            return
        }
        val uid = Services.currentUid ?: return
        val base = initial ?: UserProfile(
            uid = uid,
            name = "",
            birthDate = date,
            gender = gender,
            interestedIn = interestedIn,
            city = "",
        )
        val profile = base.copy(
            name = name.trim(),
            birthDate = date,
            gender = gender,
            interestedIn = interestedIn,
            city = city.trim(),
            bio = bio.trim(),
            interests = interests.toList(),
            ageMin = ageRange.start.toInt(),
            ageMax = ageRange.endInclusive.toInt(),
        )
        saving = true
        scope.launch {
            try {
                Services.profileEditor.save(
                    profile = profile,
                    photoBytes = photos.map { it.bytes },
                    previousPhotoCount = initial?.photoCount ?: 0,
                )
                PhotoCache.invalidate(uid)
                onSaved()
            } catch (e: Exception) {
                showError("Не вдалося зберегти: ${e.message}")
            } finally {
                saving = false
            }
        }
    }

    @Composable
    fun Section(title: String) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 20.dp, bottom = 8.dp),
        )
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Section("Фото")
        PhotoGrid(
            photos = photos,
            onAdd = { showSourceSheet = true },
            onRemove = { photos.removeAt(it) },
            onMakeMain = { i -> photos.add(0, photos.removeAt(i)) },
        )
        Spacer(Modifier.height(4.dp))
        Text("Довге натискання на фото — зробити головним", style = MaterialTheme.typography.bodySmall)

        Section("Про мене")
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Імʼя") },
            isError = nameError != null,
            supportingText = if (nameError != null) { { Text(nameError ?: "") } } else null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Outlined.Cake, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            val date = birthDate
            Text(if (date == null) "Обрати дату" else "${date.formatDate()} (${ageFromBirthDate(date)} р.)")
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = city,
            onValueChange = { city = it },
            label = { Text("Місто") },
            isError = cityError != null,
            supportingText = if (cityError != null) { { Text(cityError ?: "") } } else null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = bio,
            onValueChange = { if (it.length <= Limits.BIO_MAX_LENGTH) bio = it },
            label = { Text("Опис") },
            minLines = 4,
            maxLines = 4,
            supportingText = {
                Text(
                    "${bio.length}/${Limits.BIO_MAX_LENGTH}",
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Section("Я")
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            Gender.entries.forEachIndexed { i, g ->
                SegmentedButton(
                    selected = gender == g,
                    onClick = { gender = g },
                    shape = SegmentedButtonDefaults.itemShape(i, Gender.entries.size),
                ) { Text(g.label) }
            }
        }

        Section("Шукаю")
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            InterestedIn.entries.forEachIndexed { i, g ->
                SegmentedButton(
                    selected = interestedIn == g,
                    onClick = { interestedIn = g },
                    shape = SegmentedButtonDefaults.itemShape(i, InterestedIn.entries.size),
                ) { Text(g.label) }
            }
        }

        Section("Вік: ${ageRange.start.toInt()}–${ageRange.endInclusive.toInt()}")
        RangeSlider(
            value = ageRange,
            onValueChange = { range ->
                ageRange = Math.round(range.start).toFloat()..Math.round(range.endInclusive).toFloat()
            },
            valueRange = Limits.MIN_AGE.toFloat()..Limits.MAX_AGE.toFloat(),
            steps = Limits.MAX_AGE - Limits.MIN_AGE - 1,
        )

        Section("Інтереси")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            allInterests.forEach { interest ->
                val selected = interest in interests
                FilterChip(
                    selected = selected,
                    onClick = { if (selected) interests.remove(interest) else interests.add(interest) },
                    label = { Text(interest) },
                    leadingIcon = if (selected) {
                        { Icon(Icons.Filled.Done, null, Modifier.size(FilterChipDefaults.IconSize)) }
                    } else {
                        null
                    },
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = ::submit,
            enabled = !saving,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            if (saving) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text(submitLabel)
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showSourceSheet) {
        ModalBottomSheet(onDismissRequest = { showSourceSheet = false }, dragHandle = null) {
            Column(Modifier.padding(vertical = 8.dp)) {
                ListItem(
                    headlineContent = { Text("Галерея") },
                    leadingContent = { Icon(Icons.Outlined.PhotoLibrary, null) },
                    modifier = Modifier.clickable {
                        showSourceSheet = false
                        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                )
                ListItem(
                    headlineContent = { Text("Камера") },
                    leadingContent = { Icon(Icons.Outlined.PhotoCamera, null) },
                    modifier = Modifier.clickable {
                        showSourceSheet = false
                        openCamera()
                    },
                )
            }
        }
    }

    if (showDatePicker) {
        val today = LocalDate.now()
        val latest = today.minusYears(Limits.MIN_AGE.toLong())
        val latestMillis = latest.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val initialDate = birthDate ?: LocalDate.of(today.year - 20, 1, 1)
        val state = rememberDatePickerState(
            initialSelectedDateMillis = initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            yearRange = (today.year - Limits.MAX_AGE)..latest.year,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= latestMillis
            },
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        birthDate = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Скасувати") }
            },
        ) {
            DatePicker(
                state = state,
                title = {
                    Text("Дата народження", modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp))
                },
            )
        }
    }
}
