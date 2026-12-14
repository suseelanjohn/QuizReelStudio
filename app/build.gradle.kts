plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android { namespace = "com.quizreel.studio"; compileSdk = 35
 defaultConfig { applicationId = "com.quizreel.studio"; minSdk = 29; targetSdk = 35; versionCode = 3; versionName = "3.0-preview" }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
}
