plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.google.ksp)
    alias(libs.plugins.google.hilt)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.github.xs93.wan.main"
    compileSdk {
        version = release(libs.versions.targetSdk.get().toInt())
    }

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(project(":feature:lib_common"))
    // Compose 主题与 MVI 桥接
    implementation(project(":core:lib_compose"))

    // 底部导航 Tab 对应的业务模块
    implementation(project(":feature:module_home"))
    implementation(project(":feature:module_navigator"))
    implementation(project(":feature:module_classify"))
    implementation(project(":feature:module_mine"))

    implementation(libs.therouter.router)
    ksp(libs.therouter.ksp)

    implementation(libs.androidx.hilt)
    ksp(libs.androidx.hilt.compiler)

    implementation(libs.androidx.core.splashscreen)
}