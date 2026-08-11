plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.github.xs93.compose"
    compileSdk {
        version = release(libs.versions.targetSdk.get().toInt())
    }

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro", "proguard-rules.pro")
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
    // buildFeatures.compose 由根 build.gradle.kts 统一开启, Compose 依赖统一注入
}

dependencies {
    // 复用 MVI 内核: BaseViewModel / CommonUiEvent / IUiState / IUiEvent
    api(project(":core:lib_ui"))
    // 图片: 复用现有 CoilManager 单例 ImageLoader
    api(libs.coil3.compose)
}
