plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.mhike"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.mhike"
        minSdk = 31
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    // (XÓA BỎ CÁC DÒNG implementation(libs.appcompat), libs.material, v.v...)

    // THAY THẾ BẰNG CÁC DÒNG TƯỜNG MINH NÀY:
    implementation("androidx.core:core-ktx:1.13.1") // (Hoặc phiên bản của bạn)
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.activity:activity:1.9.0") // (Thay cho libs.activity)

    // (Các dòng 'test' và 'androidTest' giữ nguyên)
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    implementation("com.github.bumptech.glide:glide:4.16.0")
}