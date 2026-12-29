import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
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

val releaseKeystorePath = propOrEnv("TV_STORE_FILE", "ANDROID_KEYSTORE_PATH")
val releaseKeystorePassword = propOrEnv("TV_STORE_PASSWORD", "ANDROID_KEYSTORE_PASSWORD")
val releaseKeyAlias = propOrEnv("TV_KEY_ALIAS", "ANDROID_KEY_ALIAS")
val releaseKeyPassword = propOrEnv("TV_KEY_PASSWORD", "ANDROID_KEY_PASSWORD")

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
val automotiveCiVersionCode = versionCodeBatch + 2
val hasReleaseSigning = !releaseKeystorePath.isNullOrBlank() &&
        !releaseKeystorePassword.isNullOrBlank() &&
        !releaseKeyAlias.isNullOrBlank() &&
        !releaseKeyPassword.isNullOrBlank()

android {
    namespace = "org.ferdidrgn.hudaquran.automotive"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    androidResources {
        localeFilters += setOf("tr", "en", "ar", "de", "fr", "uz", "ky", "tk")
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    defaultConfig {
        applicationId = "org.ferdidrgn.hudaquran"
        minSdk = 29
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = automotiveCiVersionCode
        versionName = releaseVersionName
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
        debug {}
        release {
            signingConfig = if (hasReleaseSigning) signingConfigs.getByName("release") else null
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            ndk { debugSymbolLevel = "FULL" }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    // CarAppActivity extends FragmentActivity. Keep Fragment compatible with the
    // modern Activity dependency so release lint can resolve that inheritance.
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.media)
    // The AAOS media-only artifact doesn't need phone monetization, Wear Data Layer, or Firebase.
    // Cast UI/provider metadata is not registered; the shared AudioPlayer currently links the Cast
    // runtime, so retain that SDK until the shared player is split behind a platform interface.
    implementation(project(":shared")) {
        exclude(group = "com.google.android.gms", module = "play-services-ads")
        exclude(group = "com.google.android.gms", module = "play-services-wearable")
        exclude(group = "com.google.firebase")
        exclude(group = "com.revenuecat.purchases")
        exclude(group = "com.google.android.gms", module = "play-services-code-scanner")
    }
    // Cast's media transfer backend uses Firebase's small encoder/protobuf utilities. Keep only
    // those required codecs, without pulling AAOS Firebase analytics/messaging/crash reporting.
    implementation("com.google.firebase:firebase-encoders")
    implementation("com.google.firebase:firebase-encoders-json:18.0.1")
    implementation("com.google.firebase:firebase-encoders-proto:16.0.0")
}