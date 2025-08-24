plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp") version "2.0.21-1.0.26"
}

android {
    namespace = "com.myproject.recipes"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.myproject.recipes"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "SPOON_API_KEY", "\"b14c1b612ace43aeb4a599b5d833f430\"")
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    // Compose
    implementation(platform(deps.androidx.compose.bom))
    implementation(deps.androidx.ui)
    implementation(deps.androidx.ui.graphics)
    implementation(deps.androidx.ui.tooling.preview)
    implementation(deps.androidx.material3)
    implementation(deps.androidx.activity.compose)
    implementation(deps.androidx.lifecycle.runtime)
    implementation(deps.androidx.navigation.compose)

    implementation("com.squareup.moshi:moshi-kotlin:1.15.1")

    // Images
    implementation(deps.coil.compose)

    // Networking
    implementation(deps.retrofit.core)
    implementation(deps.retrofit.moshi)
    implementation(deps.okhttp.logging)
    implementation(deps.moshi.core)
    implementation(deps.moshi.kotlin)

    // Room
    implementation(deps.room.runtime)
    implementation(deps.room.ktx)
    ksp(deps.room.compiler)

    // Tests
    testImplementation(deps.junit)
    androidTestImplementation(platform(deps.androidx.compose.bom))

    // Material Icons (filled)
    implementation("androidx.compose.material:material-icons-extended")
}
