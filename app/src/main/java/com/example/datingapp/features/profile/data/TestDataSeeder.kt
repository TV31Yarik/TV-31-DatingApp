package com.example.datingapp.features.profile.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import com.example.datingapp.core.Collections
import com.example.datingapp.core.Limits
import com.example.datingapp.core.photos.PhotoRepository
import com.example.datingapp.features.profile.domain.Gender
import com.example.datingapp.features.profile.domain.InterestedIn
import com.example.datingapp.features.profile.domain.UserProfile
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.time.LocalDate

class TestDataSeeder {

    private data class Person(val name: String, val gender: Gender, val city: String, val bio: String)

    private val people = listOf(
        Person("Анна", Gender.FEMALE, "Київ", "Люблю каву і довгі прогулянки містом."),
        Person("Дмитро", Gender.MALE, "Київ", "Програміст, граю на гітарі."),
        Person("Олена", Gender.FEMALE, "Київ", "Подорожі — моє все. Була в 15 країнах."),
        Person("Андрій", Gender.MALE, "Львів", "Біжу марафони, шукаю компанію на ранкові пробіжки."),
        Person("Марія", Gender.FEMALE, "Київ", "Малюю, ходжу на виставки, обожнюю котів."),
        Person("Максим", Gender.MALE, "Київ", "Кіноман. Можу годинами говорити про Нолана."),
        Person("Софія", Gender.FEMALE, "Львів", "Танцюю сальсу, вчу іспанську."),
        Person("Олег", Gender.MALE, "Київ", "Готую найкращу піцу в місті (кажуть друзі)."),
    )

    private val colors = listOf(
        0xFFE94057, 0xFF8E24AA, 0xFF3949AB, 0xFF00897B,
        0xFFF4511E, 0xFF6D4C41, 0xFF039BE5, 0xFF43A047,
    ).map { it.toInt() }

    suspend fun seed(context: Context, likeUid: String): Int {
        val app = FirebaseApp.getApps(context).firstOrNull { it.name == APP_NAME }
            ?: FirebaseApp.initializeApp(context, FirebaseApp.getInstance().options, APP_NAME)
        val auth = FirebaseAuth.getInstance(app)
        val db = FirebaseFirestore.getInstance(app)
        val profiles = ProfileRepository(db)
        val photos = PhotoRepository(db)
        val now = LocalDate.now()

        people.forEachIndexed { i, person ->
            val uid = signInOrCreate(auth, "tester${i + 1}@example.com")
            photos.savePhoto(uid, 0, avatar(person.name.take(1), colors[i % colors.size]))
            profiles.saveProfile(
                UserProfile(
                    uid = uid,
                    name = person.name,
                    birthDate = LocalDate.of(now.year - 19 - i * 2, 1 + i, 10),
                    gender = person.gender,
                    interestedIn = InterestedIn.ANY,
                    city = person.city,
                    bio = person.bio,
                    interests = listOf("Музика", "Подорожі", "Кіно", "Спорт").take(2 + i % 3),
                    photoCount = 1,
                    ageMin = Limits.MIN_AGE,
                    ageMax = Limits.MAX_AGE,
                )
            )
            if (i % 2 == 0) {
                db.collection(Collections.USERS)
                    .document(uid)
                    .collection(Collections.SWIPES)
                    .document(likeUid)
                    .set(mapOf("liked" to true, "createdAt" to FieldValue.serverTimestamp()))
                    .await()
            }
            auth.signOut()
        }
        return people.size
    }

    private suspend fun signInOrCreate(auth: FirebaseAuth, email: String): String = try {
        auth.createUserWithEmailAndPassword(email, PASSWORD).await().user!!.uid
    } catch (e: FirebaseAuthUserCollisionException) {
        auth.signInWithEmailAndPassword(email, PASSWORD).await().user!!.uid
    }

    private suspend fun avatar(letter: String, color: Int): ByteArray = withContext(Dispatchers.Default) {
        val size = 600
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(color)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = android.graphics.Color.WHITE
            textSize = 300f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        val y = size / 2f - (paint.descent() + paint.ascent()) / 2f
        canvas.drawText(letter, size / 2f, y, paint)
        ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.toByteArray()
        }
    }

    companion object {
        const val PASSWORD = "test1234"
        private const val APP_NAME = "seeder"
    }
}
