import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.gms.google-services")
}

// Yayın imzası: şifreler keystore.properties dosyasında (GitHub'a gitmez)
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "com.example.counter"
    compileSdk = 36

    defaultConfig {
        applicationId = "co.appvia.zikirmatik"
        minSdk = 26
        targetSdk = 36
        versionCode = 7
        versionName = "1.2.0"

        // Telefondaki ad: dile göre (Zikirmatik, Tasbih Counter...)
        // Ana ekrandaki ad: Latin alfabeli dillerde "Zikirmatik", diğerlerinde o dilin kelimesi
        manifestPlaceholders["appLabel"] = "@string/launcher_name"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            if (keystoreProps.getProperty("storeFile") != null) {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            // Test sürümü Play'den gelen sürümün yanına ayrı uygulama olarak kurulur
            applicationIdSuffix = ".debug"
            manifestPlaceholders["appLabel"] = "Zikirmatik Test"
        }
        release {
            signingConfig = signingConfigs.getByName("release")
            // Kod küçültme ve karıştırma: daha küçük ve hızlı uygulama
            isMinifyEnabled = true
            isShrinkResources = true
            // Kütüphanelerdeki yerel kodun hata ayıklama sembolleri AAB'ye eklensin (Play çökme raporları için)
            ndk { debugSymbolLevel = "FULL" }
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
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.5")
    implementation("androidx.activity:activity-compose:1.9.2")
    // Firebase eski fragment sürümünü getiriyor; güncel olanı zorla (Play önerisi)
    implementation("androidx.fragment:fragment-ktx:1.8.5")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Gruplar: Firebase (isimle giriş + ortak veritabanı)
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.8.1")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("com.android.installreferrer:installreferrer:2.2")
    // Google ile giriş (Credential Manager)
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
