import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }
    
    val nativeRoot = File(project.rootDir, "native")

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = false // Dynamic framework to embed the C++ library
            freeCompilerArgs += listOf("-Xbinary=bundleId=com.nezih.kmpgameoflife.ComposeApp")
            
            val archDir = if (iosTarget.konanTarget.name == "ios_arm64") {
                "ios_arm64"
            } else if (iosTarget.konanTarget.name == "ios_simulator_arm64") {
                "ios_simulator_arm64"
            } else {
                "ios_x64"
            }
            
            linkerOpts("-L${nativeRoot.absolutePath}/ios_build/$archDir", "-lgameoflife", "-lc++")
        }
        
        iosTarget.compilations.getByName("main") {
            val gameoflife by cinterops.creating {
                defFile = project.file("src/nativeInterop/cinterop/gameoflife.def")
                packageName = "com.nezih.kmpgameoflife.cinterop"
                includeDirs(nativeRoot.resolve("src"))
            }
        }
    }
    
    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.activity.compose)
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

android {
    namespace = "com.nezih.kmpgameoflife"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.nezih.kmpgameoflife"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    externalNativeBuild {
        cmake {
            path = file("src/androidMain/cpp/CMakeLists.txt")
        }
    }
}

dependencies {
    debugImplementation(libs.compose.uiTooling)
}

