import com.github.triplet.gradle.androidpublisher.ReleaseStatus
import com.github.triplet.gradle.androidpublisher.ResolutionStrategy

plugins {
    // AGP 9 compiles Kotlin itself, so there is no separate kotlin-android plugin here.
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.playPublisher)
}

// Release signing comes only from the environment (CI secrets or a local shell).
// Nothing secret is ever read from a file in the repository.
val uploadStoreFile: String? = System.getenv("ANDROID_UPLOAD_STORE_FILE")?.takeIf { it.isNotBlank() }

android {
    namespace = "com.estebanl.minimalpairs"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.estebanl.minimalpairs"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        // CI passes -PversionCode; the Play upload then raises it above whatever Play already
        // has (see play.resolutionStrategy), so manual and CI uploads never collide.
        versionCode = (findProperty("versionCode") as String?)?.toInt() ?: 1
        versionName = (findProperty("versionName") as String?) ?: "1.0.0"
    }

    buildFeatures {
        compose = true
    }

    signingConfigs {
        if (uploadStoreFile != null) {
            create("upload") {
                storeFile = file(uploadStoreFile)
                storePassword = System.getenv("ANDROID_UPLOAD_STORE_PASSWORD")
                keyAlias = System.getenv("ANDROID_UPLOAD_KEY_ALIAS")
                keyPassword = System.getenv("ANDROID_UPLOAD_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            // Off until the shared module (Koin, Room, serialization) has R8 keep rules.
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("upload")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(projects.composeApp)
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.runtime)
    implementation(libs.decompose)
}

play {
    // Credentials come from the ANDROID_PUBLISHER_CREDENTIALS environment variable (CI secret).
    // Without them the plugin stays off, so bundleRelease still works for local builds and for
    // CI runs with upload turned off. With AUTO resolution on, the plugin would otherwise ask
    // Play for version codes during every build and fail with "No credentials specified".
    enabled.set(!System.getenv("ANDROID_PUBLISHER_CREDENTIALS").isNullOrBlank())
    track.set("internal")
    releaseStatus.set(ReleaseStatus.COMPLETED)
    defaultToAppBundles.set(true)
    resolutionStrategy.set(ResolutionStrategy.AUTO)
}
