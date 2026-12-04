import java.util.Properties
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.multiplatform")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
    id("com.google.gms.google-services")
}

// Yayın imzası: şifreler keystore.properties dosyasında (GitHub'a gitmez)
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

kotlin {
    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    androidTarget {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }

    // iPhone: Xcode projesine bağlanan çerçeve (framework)
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "Zikirmatik"
            isStatic = true
            // Firebase iOS SDK'sı Xcode tarafında (SPM) bağlanır
            linkerOpts("-U", "_OBJC_CLASS_\$_FIRApp")
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation("org.jetbrains.compose.material:material-icons-extended:1.7.3")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
            implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.6.1")
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
            implementation("dev.gitlive:firebase-auth:2.1.0")
            implementation("dev.gitlive:firebase-firestore:2.1.0")
        }
        androidMain.dependencies {
            implementation(compose.preview)
            implementation("androidx.core:core-ktx:1.13.1")
            implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.5")
            implementation("androidx.activity:activity-compose:1.9.2")
            // Firebase eski fragment sürümünü getiriyor; güncel olanı zorla (Play önerisi)
            implementation("androidx.fragment:fragment-ktx:1.8.5")
            implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
            implementation("com.google.firebase:firebase-auth")
            implementation("com.google.firebase:firebase-firestore")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")
            implementation("androidx.work:work-runtime-ktx:2.9.1")
            implementation("com.android.installreferrer:installreferrer:2.2")
            // Google ile giriş (Credential Manager)
            implementation("androidx.credentials:credentials:1.3.0")
            implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
            implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
        }
    }
}

android {
    namespace = "com.example.counter"
    compileSdk = 36

    sourceSets["main"].manifest.srcFile("src/androidMain/AndroidManifest.xml")
    sourceSets["main"].res.srcDirs("src/androidMain/res")

    defaultConfig {
        applicationId = "co.appvia.zikirmatik"
        minSdk = 26
        targetSdk = 36
        versionCode = 7
        versionName = "1.2.0"

        // Telefondaki ad: dile göre (Zikirmatik, Tasbih Counter...)
        manifestPlaceholders["appLabel"] = "@string/launcher_name"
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
    buildFeatures {
        compose = true
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.example.counter.res"
    generateResClass = always
}

dependencies {
    debugImplementation(compose.uiTooling)
}
