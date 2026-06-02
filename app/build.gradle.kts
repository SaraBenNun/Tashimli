plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.tasim_li"
    compileSdk = 34 // מוגדר בצורה פשוטה ותקינה

    // 🟢 הבלוק המאובטח של ה-BuildConfig יושב כאן במקומו המדויק!
    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.example.tasim_li"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "SPOTIFY_CLIENT_ID", "\"YOUR_CLIENT_ID\"")
        buildConfigField("String", "SPOTIFY_CLIENT_SECRET", "\"YOUR_CLIENT_SECRET\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // גוגל מפות ומיקום
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    implementation("com.google.android.gms:play-services-location:21.2.0")

    // ספריות בסיס של אנדרואיד
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)

    // ספריית Volley בשביל ה-API של ספוטיפיי
    implementation("com.android.volley:volley:1.2.1")

    // טסטים
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}