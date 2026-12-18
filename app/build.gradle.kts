plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.arogyalifequeueapplication"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.arogyalifequeueapplication"
        minSdk = 21
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {

    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("com.google.android.material:material:1.13.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")

    implementation ("androidx.recyclerview:recyclerview:1.3.2")
    implementation ("androidx.cardview:cardview:1.0.0")
    implementation ("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")

    // AsyncHttpClient
    implementation ("com.loopj.android:android-async-http:1.4.11")

    // Glide for image loading
    implementation ("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor ("com.github.bumptech.glide:compiler:4.16.0")

    // Google Maps & Location
    implementation ("com.google.android.gms:play-services-maps:18.2.0")
    implementation ("com.google.android.gms:play-services-location:21.1.0")

    // CircleImageView
    implementation ("de.hdodenhof:circleimageview:3.1.0")
    implementation ("com.pierfrancescosoffritti.androidyoutubeplayer:core:13.0.0")


    // Lottie for animations
    implementation ("com.airbnb.android:lottie:6.3.0")
}

