import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.parcelize) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.google.ksp) apply false
    alias(libs.plugins.google.hilt) apply false
    alias(libs.plugins.therouter.plugin) apply false
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}

subprojects {
    pluginManager.withPlugin("com.android.application") {
        extensions.configure<ApplicationExtension> {
            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }
        }
    }
    pluginManager.withPlugin("com.android.library") {
        extensions.configure<LibraryExtension> {
            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }
        }
    }

    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            // 使用 addAll 可以避免覆盖之前可能存在的参数
            freeCompilerArgs.addAll("-opt-in=kotlin.RequiresOptIn")
        }
    }

    // 只要模块应用了 Compose 编译器插件, 就统一开启 buildFeatures.compose 并注入 Compose 依赖(DRY)
    pluginManager.withPlugin("org.jetbrains.kotlin.plugin.compose") {
        extensions.findByType(LibraryExtension::class.java)?.apply {
            buildFeatures.compose = true
        }
        extensions.findByType(ApplicationExtension::class.java)?.apply {
            buildFeatures.compose = true
        }
        dependencies {
            val composeBom = platform(libs.androidx.compose.bom)
            add("implementation", composeBom)
            add("androidTestImplementation", composeBom)

            add("implementation", libs.androidx.compose.foundation)
            add("implementation", libs.androidx.compose.ui.core)
            add("implementation", libs.androidx.compose.ui.graphics)
            add("implementation", libs.androidx.compose.ui.toolingPreview)
            add("implementation", libs.androidx.compose.material3)
            add("implementation", libs.androidx.compose.material.iconsCore)
            add("implementation", libs.androidx.compose.lifecycleViewModel)
            add("implementation", libs.androidx.lifecycle.runtimeCompose)
            add("implementation", libs.androidx.activity.compose)

            add("debugImplementation", libs.androidx.compose.ui.tooling)
            add("debugImplementation", libs.androidx.compose.ui.test.manifest)
            add("androidTestImplementation", libs.androidx.compose.ui.test.junit4)
        }
    }
}