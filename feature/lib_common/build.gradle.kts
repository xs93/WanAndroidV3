plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.google.ksp)
    alias(libs.plugins.google.hilt)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.github.xs93.wan.common"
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

    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    api(project(":core:lib_core"))
    api(project(":core:lib_kv"))
    api(project(":core:lib_mvi"))
    api(project(":core:lib_ui_view"))
    api(project(":core:lib_coil"))
    api(project(":core:lib_ui_compose"))
    api(project(":feature:lib_model"))
    api(project(":feature:lib_data"))
    api(project(":feature:lib_domain"))
    api(project(":feature:lib_router"))

    //通用资源
    implementation(project(":feature:lib_res"))

    implementation(project(":core:lib_network"))

    api(libs.brvah4)
    api(libs.smartRefreshLayout.core)
    api(libs.smartRefreshLayout.header.material)
    api(libs.smartRefreshLayout.footer.ball)

    api(libs.androidx.swiperefreshlayout)

    api(libs.multiStateLayout)
    api(libs.checkableView)
    api(libs.avLoadingIndicatorView)

    api(libs.androidx.webkit)

    api(libs.androidAutoSize)

    ksp(libs.moshi.kotlin.codegen)

    implementation(libs.androidx.hilt)
    ksp(libs.androidx.hilt.compiler)

    api(libs.mmkv)
}