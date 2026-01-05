plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.chery.allapps"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.chery.allapps"
        minSdk = 30
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    signingConfigs {
        // 创建或获取 release 配置
        create("release") {
            storeFile = file("../platform.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"

            /* storePassword = "SGMW.5050"
            keyAlias = "SGMWKeystore"
            keyPassword = "SGMW.5050"
            */
        }

        // 获取现有的 debug 配置并修改
        getByName("debug") {
            storeFile = file("../platform.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"

            /* storePassword = "SGMW.5050"
            keyAlias = "SGMWKeystore"
            keyPassword = "SGMW.5050"
            */
        }
    }

    buildTypes {
        getByName("debug") {
            // 注意：ext 在 Kotlin DSL 中通常通过 extra 访问
            extra.set("alwaysUpdateBuildId", false)
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }

        getByName("release") {
            extra.set("alwaysUpdateBuildId", false)
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
//    buildTypes {
//        release {
//            isMinifyEnabled = false
//            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
//        }
//    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    val room_version = "2.4.2"
    implementation("com.github.bumptech.glide:glide:4.12.0")
    implementation("androidx.room:room-runtime:$room_version")
    annotationProcessor("androidx.room:room-compiler:$room_version")
    implementation("com.google.code.gson:gson:2.8.6")
}
