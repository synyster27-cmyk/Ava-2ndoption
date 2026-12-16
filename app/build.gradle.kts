import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Release signing is supplied through CI/local environment variables. No key or
// password is stored in this repository.
// v4_5: the AVA_RELEASE_* names are preferred; Codemagic's own CM_KEYSTORE_* names (set automatically when a
// keystore is attached to the workflow under "Android code signing") are accepted too.
fun firstEnv(vararg names: String): String? =
    names.firstNotNullOfOrNull { name -> providers.environmentVariable(name).orNull?.takeIf { it.isNotBlank() } }

val releaseStoreFile = firstEnv("AVA_RELEASE_STORE_FILE", "CM_KEYSTORE_PATH")
val releaseStorePassword = firstEnv("AVA_RELEASE_STORE_PASSWORD", "CM_KEYSTORE_PASSWORD")
val releaseKeyAlias = firstEnv("AVA_RELEASE_KEY_ALIAS", "CM_KEY_ALIAS")
val releaseKeyPassword = firstEnv("AVA_RELEASE_KEY_PASSWORD", "CM_KEY_PASSWORD")
val hasReleaseSigning = listOf(
    releaseStoreFile, releaseStorePassword, releaseKeyAlias, releaseKeyPassword
).all { !it.isNullOrBlank() }

// Explicit opt-in for a quick personal test: sign the release build with the (throw-away) debug key so the APK
// installs. NOT the default. A debug key differs on every fresh CI machine, so such a build can never be
// updated in place; use a real keystore (the four variables above) for the build you keep.
val signReleaseWithDebugKey = firstEnv("AVA_RELEASE_SIGN_WITH_DEBUG_KEY") == "true"

// Optional build number from CI (never below the 2 that is already in use).
val ciBuildNumber = firstEnv("AVA_VERSION_CODE", "BUILD_NUMBER", "GITHUB_RUN_NUMBER")?.toIntOrNull()

android {
    namespace = "com.memelab.editor"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ava.editor"
        minSdk = 23
        targetSdk = 35
        // Stage 8: incremented from the previous project's 1 / 1.0 baseline.
        versionCode = (ciBuildNumber ?: 2).coerceAtLeast(2)
        versionName = "1.1.0"
        vectorDrawables.useSupportLibrary = true
        // v4_5: phones only run arm64-v8a / armeabi-v7a. Dropping the x86/x86_64 copies of the ONNX Runtime
        // native libraries roughly halves their size in the APK. (Emulators on a PC would need x86_64 back.)
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
    }

    signingConfigs {
        create("release") {
            if (hasReleaseSigning) {
                storeFile = file(releaseStoreFile!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Without all four secrets, Gradle produces an UNSIGNED release APK, which Android will not install.
            // A debug key is only used when AVA_RELEASE_SIGN_WITH_DEBUG_KEY=true is set explicitly.
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            } else if (signReleaseWithDebugKey) {
                signingConfig = signingConfigs.getByName("debug")
            }
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation("androidx.activity:activity-ktx:1.13.0")
    implementation("com.airbnb.android:lottie:6.6.2")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.10.0")
    implementation("com.microsoft.onnxruntime:onnxruntime-android:1.20.0")
    // Bundled (offline) ML Kit Text Recognition - Latin script; model ships inside the APK.
    implementation("com.google.mlkit:text-recognition:16.0.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")

    implementation(platform("androidx.compose:compose-bom:2026.04.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.ui:ui-text-google-fonts")
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    debugImplementation("androidx.compose.ui:ui-tooling")

    // Local JVM regression tests. Robolectric supplies Android framework behavior without
    // requiring a connected device or emulator for these deterministic tests.
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
}

// Hard gate: any direct debug APK assembly also executes the JVM regression suite first.
// A failing test prevents the APK task from running, even in manually configured CI workflows.
tasks.configureEach {
    if (name == "assembleDebug" || name == "assembleRelease") {
        dependsOn("testDebugUnitTest")
    }
}

// Surface Stage 7 profiling measurements in Codemagic logs as well as the JUnit report.
tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    testLogging {
        events("passed", "skipped", "failed")
        showStandardStreams = true
    }
}
