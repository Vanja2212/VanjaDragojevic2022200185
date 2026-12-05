plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.gms.google.services)
}

// ./gradlew assembleDebug -PuseEmulator=true  -> debug aplikacija se vezuje na Firebase emulatore
// (Auth i Firestore iz docker-compose-a, adresa 10.0.2.2 je "localhost" racunara iz Android emulatora)
val useEmulator = providers.gradleProperty("useEmulator").orNull == "true"

android {
    namespace = "com.example.vanjadragojevic2022200185"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.vanjadragojevic2022200185"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            buildConfigField("boolean", "USE_FIREBASE_EMULATOR", useEmulator.toString())
        }
        release {
            // Release nikada ne koristi emulatore
            buildConfigField("boolean", "USE_FIREBASE_EMULATOR", "false")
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
    lint {
        // Izvestaj se uvek generise i cuva kao artefakt u CI-u; gradnja ne pada zbog upozorenja.
        abortOnError = false
        checkReleaseBuilds = false
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.auth)
    implementation(libs.glide)

    // Media3: jedna verzija za sve module (ranije su 1.8.0 i 1.4.1 bili navedeni dvaput)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.exoplayer.dash)
    implementation(libs.media3.ui)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
