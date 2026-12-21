plugins {
    id("com.android.application")
}

android {
    namespace = "com.mathime.keyboard"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.mathime.keyboard"
        minSdk = 26
        targetSdk = 36
        versionCode = 4
        versionName = "0.2.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Release signing is deliberately not configured yet. Every test
            // build in the first milestones is a debug-signed APK.
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
