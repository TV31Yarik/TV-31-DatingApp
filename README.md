# Dating App — додаток для знайомств

Командний проєкт з дисципліни «Розробка програмного забезпечення мобільних пристроїв» (тема 30).

## Стек
- Kotlin, Jetpack Compose, Material 3
- Android ViewModel + StateFlow, Navigation Compose
- Firebase Authentication, Cloud Firestore

## Функції
- Реєстрація і вхід за email та паролем
- Профіль: імʼя, дата народження, стать, кого шукає, місто, опис, інтереси, 1–6 фото
- Стрічка анкет зі свайпами і фільтрами (вік, стать, місто)
- Матч при взаємному лайку
- Чат у реальному часі
- Скарги і блокування

## Запуск
1. Firebase Console: увімкнути Email/Password і Firestore, вставити правила з `firestore.rules`.
2. Додати Android-застосунок з package name `com.example.dating_app`,
   завантажити `google-services.json` у папку `app/`.
3. Відкрити проєкт в Android Studio і запустити, або зібрати: `./gradlew assembleDebug`.

APK також збирається автоматично в GitHub Actions (секрет `GOOGLE_SERVICES_JSON`).
