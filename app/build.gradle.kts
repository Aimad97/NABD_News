plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.nabd_news"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.nabd_news"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    testOptions {
        // Local tests run real OkHttp code, which touches a few Android classes
        unitTests.isReturnDefaultValues = true
        animationsDisabled = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.glide)

    // Glide : chargement des images
    implementation("com.github.bumptech.glide:glide:4.16.0")
    // Retrofit 2
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    // Convertisseur Gson
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    // (Optionnel) Coroutines pour les appels asynchrones
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // Avec le Bill of Materials (BOM) pour gérer les versions
    implementation(platform("com.squareup.okhttp3:okhttp-bom:5.5.1"))

    // Bibliothèques OkHttp
    implementation("com.squareup.okhttp3:okhttp")
    implementation("com.squareup.okhttp3:logging-interceptor")

    // Room (SQLite) : favoris locaux — phase 5
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)

    // bcrypt : hachage des mots de passe
    implementation(libs.bcrypt)

    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}