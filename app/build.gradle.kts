import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// =====================================================================
//  AdMob settings — the ONLY place you need to edit before publishing.
//  These are Google's official TEST IDs. Replace them with your own IDs
//  from https://admob.google.com before uploading to Google Play.
// =====================================================================
val admobAppId = "ca-app-pub-3940256099942544~3347511713"         // App ID
val admobBannerId = "ca-app-pub-3940256099942544/9214589741"      // Banner (adaptive)
val admobInterstitialId = "ca-app-pub-3940256099942544/1033173712" // Interstitial

// Link to your privacy policy page (required by Google Play for apps with ads).
val privacyPolicyUrl = "https://YOUR-GITHUB-USERNAME.github.io/HomeWorkoutMRMD/privacy-policy.html"
// =====================================================================

val keystoreFile = file("upload-keystore.jks")
val keystorePassword: String? = System.getenv("KEYSTORE_PASSWORD")

android {
    namespace = "com.mrmd.homeworkout"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.mrmd.homeworkout"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        manifestPlaceholders["admobAppId"] = admobAppId
        buildConfigField("String", "AD_BANNER_ID", "\"$admobBannerId\"")
        buildConfigField("String", "AD_INTERSTITIAL_ID", "\"$admobInterstitialId\"")
        buildConfigField("String", "PRIVACY_URL", "\"$privacyPolicyUrl\"")
    }

    signingConfigs {
        if (keystoreFile.exists() && keystorePassword != null) {
            create("release") {
                storeFile = keystoreFile
                storePassword = keystorePassword
                keyAlias = "upload"
                keyPassword = keystorePassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation("com.google.android.gms:play-services-ads:24.4.0")
    implementation("com.google.android.ump:user-messaging-platform:3.2.0")
}
