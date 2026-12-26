plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.hilt.android)
    jacoco
}

jacoco {
    toolVersion = "0.8.12"
}

android {
    namespace = "com.projeto.mamaecontente"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.projeto.mamaecontente"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.1"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    
    flavorDimensions += "environment"
    productFlavors {
        create("mock") {
            dimension = "environment"
            buildConfigField("String", "BASE_URL", "\"http://localhost/\"")
            buildConfigField("String", "KEYCLOAK_URL", "\"http://localhost:8081\"")
            buildConfigField("boolean", "USE_MOCK", "true")
        }
        create("dev") {
            dimension = "environment"
            buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8080/\"")
            buildConfigField("String", "KEYCLOAK_URL", "\"http://10.0.2.2:8081\"")
            buildConfigField("boolean", "USE_MOCK", "false")
        }
        create("usb") {
            dimension = "environment"
            buildConfigField("String", "BASE_URL", "\"http://localhost:8080/\"")
            buildConfigField("String", "KEYCLOAK_URL", "\"http://localhost:8081\"")
            buildConfigField("boolean", "USE_MOCK", "false")
        }
        create("prod") {
            dimension = "environment"
            buildConfigField("String", "BASE_URL", "\"https://api.mamaecontente.org.br/\"")
            buildConfigField("String", "KEYCLOAK_URL", "\"https://auth.mamaecontente.org.br\"")
            buildConfigField("boolean", "USE_MOCK", "false")
        }
    }
}

kapt {
    correctErrorTypes = true
    arguments {
        arg("room.schemaLocation", "$projectDir/schemas")
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    // Navigation
    implementation("androidx.navigation:navigation-compose:2.8.0")

    // ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.0")

    // Coil
    implementation("io.coil-kt:coil-compose:2.7.0")

    // Icons
    implementation("androidx.compose.material:material-icons-extended:1.7.0")

    // Hilt
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    // Retrofit
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    // Auth
    implementation("androidx.security:security-crypto:1.1.0-alpha06")

    // Room (Offline-First PDV Cache + Outbox)
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    kapt("androidx.room:room-compiler:$roomVersion")

    // WorkManager + Hilt-Work (Auto Sync)
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("androidx.hilt:hilt-work:1.2.0")
    kapt("androidx.hilt:hilt-compiler:1.2.0")
}

tasks.register<JacocoReport>("jacocoTestDevDebugUnitTestReport") {
    dependsOn("testDevDebugUnitTest")

    reports {
        xml.required.set(true)
        html.required.set(true)
    }

    val fileFilter = listOf(
        "**/R.class",
        "**/R$*.class",
        "**/BuildConfig.*",
        "**/Manifest*.*",
        "**/*Test*.*",
        "android/**/*.*",
        "**/*_Factory.*",
        "**/*_MembersInjector.*",
        "**/*Hilt*.*",
        "**/*_Impl*.*",
        "**/Dagger*.*",
        "**/hilt_aggregated_deps/**",
        "**/*ComposableSingletons*.*",
        "**/ui/screens/**",
        "**/ui/components/**",
        "**/ui/navigation/**",
        "**/ui/theme/**"
    )

    val kotlinClasses = fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/devDebug")) {
        exclude(fileFilter)
    }
    val javaClasses = fileTree(layout.buildDirectory.dir("intermediates/javac/devDebug/classes")) {
        exclude(fileFilter)
    }

    classDirectories.setFrom(files(kotlinClasses, javaClasses))
    sourceDirectories.setFrom(files("$projectDir/src/main/java"))
    executionData.setFrom(fileTree(layout.buildDirectory) {
        include("outputs/unit_test_code_coverage/devDebugUnitTest/testDevDebugUnitTest.exec", "jacoco/testDevDebugUnitTest.exec")
    })
}