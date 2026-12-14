plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android { namespace = "com.quizreel.studio"; compileSdk = 35
 defaultConfig { applicationId = "com.quizreel.studio"; minSdk = 29; targetSdk = 35; versionCode = 4; versionName = "3.1-ui" }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
}
