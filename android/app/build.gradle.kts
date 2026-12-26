plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "dev.roy.vtuber"
    compileSdk = 35
    ndkVersion = "28.2.13676358"
    defaultConfig {
        applicationId = "dev.roy.vtuber"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        ndk { abiFilters += listOf("arm64-v8a", "x86_64") }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        create("preview") {
            initWith(getByName("release"))
            matchingFallbacks += "release"
            // Public evaluation APK only. No production signing identity is stored here.
            signingConfig = signingConfigs.getByName("debug")
            versionNameSuffix = "-preview"
            isDebuggable = false
        }
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions { unitTests.isIncludeAndroidResources = true }
    packaging.resources.excludes += setOf("META-INF/AL2.0", "META-INF/LGPL2.1")
}
kotlin { jvmToolchain(17) }

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.05.01")
    implementation(composeBom)
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.0")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.1")
    implementation("io.coil-kt:coil-compose:2.7.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation(composeBom)
    testImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation(composeBom)
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.0")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

val nativeLibs = layout.buildDirectory.dir("generated/rust")
val rustCore by tasks.registering(Exec::class) {
    val core = rootProject.file("core")
    inputs.files(fileTree(core) { include("src/**", "data/**", "Cargo.toml", "Cargo.lock") })
    inputs.file(rootProject.file("tools/build-rust.sh"))
    outputs.dir(nativeLibs)
    commandLine("bash", rootProject.file("tools/build-rust.sh").absolutePath)
    environment("ANDROID_HOME", androidComponents.sdkComponents.sdkDirectory.get().asFile)
}
android.sourceSets["main"].jniLibs.srcDir(nativeLibs)
tasks.named("preBuild").configure { dependsOn(rustCore) }

// Use the exact same JNI exports for the JVM smoke test and on device.
val hostLibrary by tasks.registering(Exec::class) {
    val dir = rootProject.file("core")
    inputs.files(fileTree(dir) { include("src/**", "data/**", "Cargo.toml", "Cargo.lock") })
    outputs.file(dir.resolve("target/debug/" + System.mapLibraryName("vtuber")))
    workingDir(dir)
    environment("CARGO_TARGET_DIR", dir.resolve("target").absolutePath)
    commandLine("cargo", "build", "--locked", "--lib")
}
tasks.withType<Test>().configureEach {
    dependsOn(hostLibrary)
    systemProperty("java.library.path", rootProject.file("core/target/debug").absolutePath)
    systemProperty("robolectric.dependency.repo.url", "https://repo.maven.apache.org/maven2")
    maxHeapSize = "1536m"
}
