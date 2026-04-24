plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

// Load Mappls credentials from gradle.properties or set defaults
val mapplsRestApiKey: String = project.findProperty("MAPPLS_REST_API_KEY") as String? ?: "05fa1ca01139b5bad934fd1bf3f42850"
val mapplsClientId: String = project.findProperty("MAPPLS_CLIENT_ID") as String? ?: "96dHZVzsAuue3hU9LGwuTQZxrAydyfiJBWIR5UTFaY_0XIdG3CCRm0Jwwr1sHngQ_Bjmm7pyUm-WgqMH3QleIQ=="
val mapplsClientSecret: String = project.findProperty("MAPPLS_CLIENT_SECRET") as String? ?: "lrFxI-iSEg_nJYvSKtiY4jws0ePSHZhJdYtOkUzVgKucU0yw7JEQ1S_bfWSApv2lmMAI3KcBUHkNIp32EicrKgfYXkjHJPrf"

android {
    namespace = "com.example.bloodbank"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.bloodbank"
        minSdk = 23
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        // Mappls API credentials
        buildConfigField("String", "MAPPLS_REST_API_KEY", "\"${mapplsRestApiKey}\"")
        buildConfigField("String", "MAPPLS_CLIENT_ID", "\"${mapplsClientId}\"")
        buildConfigField("String", "MAPPLS_CLIENT_SECRET", "\"${mapplsClientSecret}\"")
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
    
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    // AndroidX Core
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.viewpager2:viewpager2:1.0.0")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    
    // Lifecycle and ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.6.2")
    implementation("androidx.lifecycle:lifecycle-livedata:2.6.2")
    implementation("androidx.lifecycle:lifecycle-runtime:2.6.2")
    
    // Navigation Component
    implementation("androidx.navigation:navigation-fragment:2.7.5")
    implementation("androidx.navigation:navigation-ui:2.7.5")
    
    // Firebase - Using BoM (Bill of Materials) for version management
    // When using the BoM, you don't specify versions for Firebase dependencies
    implementation(platform("com.google.firebase:firebase-bom:34.5.0"))
    
    // Firebase Authentication
    implementation("com.google.firebase:firebase-auth")
    
    // Cloud Firestore
    implementation("com.google.firebase:firebase-firestore")
    
    // Firebase Cloud Messaging
    implementation("com.google.firebase:firebase-messaging")
    
    // Firebase Storage
    implementation("com.google.firebase:firebase-storage")
    
    // Firebase Analytics (recommended)
    implementation("com.google.firebase:firebase-analytics")
    
    // Google Sign-In (requires explicit version as it's not part of Firebase BoM)
    implementation("com.google.android.gms:play-services-auth:20.7.0")
    
    // Google Maps
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    implementation("com.google.android.gms:play-services-location:21.0.1")
    
    // Mappls SDK - Core only (UI widgets not available in maven)
    implementation("com.mappls.sdk:mappls-android-sdk:8.3.0")
    
    // Material Design
    implementation("com.google.android.material:material:1.10.0")
    
    // Image Loading
    implementation("com.github.bumptech.glide:glide:4.16.0")
    
    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}