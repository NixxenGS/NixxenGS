plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Release signing: credentials come ONLY from environment/CI secrets.
// No keystore is checked into this repo and no passwords live in source.
// Required env: OSR_KEYSTORE_FILE, OSR_KEYSTORE_PASSWORD, OSR_KEY_ALIAS,
// OSR_KEY_PASSWORD. Without them, release signing fails by design.
val ksFile = System.getenv("OSR_KEYSTORE_FILE")?.let { file(it) }
val ksPassword = System.getenv("OSR_KEYSTORE_PASSWORD")
val ksAlias = System.getenv("OSR_KEY_ALIAS")
val ksKeyPassword = System.getenv("OSR_KEY_PASSWORD") ?: ksPassword

val buildNumber = (project.findProperty("buildNumber") as String?)?.toIntOrNull() ?: 1

android {
    namespace = "com.nixxengs.osrcompanion"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.nixxengs.osrcompanion"
        minSdk = 26
        targetSdk = 35
        versionCode = buildNumber
        versionName = "1.0.$buildNumber"
    }

    signingConfigs {
        create("release") {
            storeFile = ksFile
            storePassword = ksPassword
            keyAlias = ksAlias
            keyPassword = ksKeyPassword
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            applicationIdSuffix = ".debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    androidResources {
        // index.html is already self-contained; keep it byte-for-byte.
        noCompress += listOf("html", "js")
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.webkit:webkit:1.12.1")
    implementation("androidx.core:core-splashscreen:1.0.1")
}
