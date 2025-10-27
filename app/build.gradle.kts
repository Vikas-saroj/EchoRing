plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("org.jetbrains.kotlin.plugin.serialization") version "2.0.21" // match your Kotlin version
}




android {
    namespace = "com.example.echoring"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.echoring"
        minSdk = 31
        targetSdk = 35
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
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
    implementation(libs.androidx.compose.navigation)
    implementation(libs.androidx.room.common.jvm)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)



    // Material components
    implementation(libs.material3)

    implementation(libs.material)

    // Navigation
    //implementation("androidx.navigation:navigation-fragment-ktx:2.7.0")
    //implementation("androidx.navigation:navigation-ui-ktx:2.7.0")

    // RecyclerView
    //implementation("androidx.recyclerview:recyclerview:1.3.0")

    // Preference
    //implementation("androidx.preference:preference-ktx:1.2.0")

    // Optional: image loading (Coil)
    //implementation("io.coil-kt:coil:2.4.0")

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.serialization.json.v163)
    implementation("io.coil-kt:coil-compose:2.6.0")






}