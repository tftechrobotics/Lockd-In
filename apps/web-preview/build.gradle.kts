plugins {
    kotlin("multiplatform") version "2.2.20"
    kotlin("plugin.compose") version "2.2.20"
    id("org.jetbrains.compose") version "1.9.3"
}
kotlin {
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs { outputModuleName.set("app"); browser { commonWebpackConfig { outputFileName = "app.js" } }; binaries.executable() }
    compilerOptions { freeCompilerArgs.addAll("-Xallow-kotlin-package", "-Xexpect-actual-classes"); suppressWarnings.set(true) }
    sourceSets {
        val wasmJsMain by getting {
            kotlin.srcDir("generated")
            dependencies {
                implementation(compose.runtime); implementation(compose.foundation); implementation(compose.ui)
                implementation("org.jetbrains.compose.material3:material3:1.8.2")
                implementation("org.jetbrains.androidx.lifecycle:lifecycle-runtime-compose:2.9.5")
                implementation("org.jetbrains.kotlinx:kotlinx-browser:0.5.0")
            }
        }
    }
}
