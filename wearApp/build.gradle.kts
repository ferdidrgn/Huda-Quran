import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

val localProps = Properties().apply {
    val propsFile = rootProject.file("local.properties")
    if (propsFile.exists()) {
        propsFile.inputStream().use { load(it) }
    }
}

fun propOrEnv(propKey: String, envKey: String): String? =
    localProps.getProperty(propKey)?.trim()?.takeIf { it.isNotEmpty() }
        ?: System.getenv(envKey)?.trim()?.takeIf { it.isNotEmpty() }

val releaseKeystorePath: String? = propOrEnv("TV_STORE_FILE", "ANDROID_KEYSTORE_PATH")
val releaseKeystorePassword: String? = propOrEnv("TV_STORE_PASSWORD", "ANDROID_KEYSTORE_PASSWORD")
val releaseKeyAlias: String? = propOrEnv("TV_KEY_ALIAS", "ANDROID_KEY_ALIAS")
val releaseKeyPassword: String? = propOrEnv("TV_KEY_PASSWORD", "ANDROID_KEY_PASSWORD")

val releaseVersionName = providers.gradleProperty("hudaVersionName").get()
val releaseVersionCodeBase = providers.gradleProperty("hudaVersionCodeBase").get().toLong().also {
    require(it in 1L..2_099_999_997L) { "hudaVersionCodeBase must reserve four valid Android version codes." }
}
val ciRunNumber = providers.environmentVariable("GITHUB_RUN_NUMBER").orNull?.toLongOrNull()
val versionCodeBatch = ciRunNumber?.let { runNumber ->
    require(runNumber >= 105) { "The corrected Android version-code sequence starts at CI run 105." }
    val batch = releaseVersionCodeBase + (runNumber - 105L) * 4L
    require(batch + 3L <= 2_100_000_000L) { "GITHUB_RUN_NUMBER exceeds Android's supported versionCode range." }
    batch.toInt()
} ?: releaseVersionCodeBase.toInt()
val wearCiVersionCode = versionCodeBatch + 3
val hasReleaseSigning = !releaseKeystorePath.isNullOrBlank() &&
        !releaseKeystorePassword.isNullOrBlank() &&
        !releaseKeyAlias.isNullOrBlank() &&
        !releaseKeyPassword.isNullOrBlank()

android {
    namespace = "org.ferdidrgn.hudaquran.wear"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        minSdk = 30
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        applicationId = "org.ferdidrgn.hudaquran"
        versionCode = wearCiVersionCode
        versionName = releaseVersionName
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseKeystorePath!!)
                storePassword = releaseKeystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            signingConfig = if (hasReleaseSigning) signingConfigs.getByName("release") else null
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            // Include native dependency symbols in the AAB for Play Console crash diagnostics.
            ndk {
                debugSymbolLevel = "FULL"
            }
        }
    }
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation("androidx.wear.compose:compose-material3:1.5.0")
    implementation("androidx.wear.compose:compose-foundation:1.5.0")
    implementation("com.google.android.gms:play-services-wearable:20.0.1")
    implementation("androidx.wear.tiles:tiles:1.6.2")
    implementation("androidx.wear.protolayout:protolayout:1.4.2")
    implementation("androidx.wear.protolayout:protolayout-material3:1.4.2")
}