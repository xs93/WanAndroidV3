plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.github.xs93.mvi"
    compileSdk {
        version = release(libs.versions.targetSdk.get().toInt())
    }

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
    }
}

dependencies {
    // ViewModel / viewModelScope
    api(libs.androidx.lifecycle.viewmodel.ktx)

    implementation(libs.bundles.kotlinx.coroutines)
}
