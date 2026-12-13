plugins { id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose") }
android {
    namespace = "com.circleworld.predixa"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.circleworld.predixa"; minSdk = 29; targetSdk = 34; versionCode = 1; versionName = "1.0.0"
        // Change to your server. Must end with a slash.
        val apiBase = System.getenv("API_BASE") ?: "https://api.yourdomain.com/api/v1/"
        buildConfigField("String", "API_BASE", "\"$apiBase\"")
    }
    signingConfigs { create("cm") {
        val ks = System.getenv("CM_KEYSTORE_PATH")
        if (ks != null) { storeFile = file(ks); storePassword = System.getenv("CM_KEYSTORE_PASSWORD"); keyAlias = System.getenv("CM_KEY_ALIAS"); keyPassword = System.getenv("CM_KEY_PASSWORD") } } }
    buildTypes { release { isMinifyEnabled = true; isShrinkResources = true; if (System.getenv("CM_KEYSTORE_PATH") != null) signingConfig = signingConfigs.getByName("cm"); proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro") } }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    val bom = platform("androidx.compose:compose-bom:2024.09.00"); implementation(bom)
    implementation("androidx.compose.material3:material3"); implementation("androidx.compose.ui:ui"); implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material:material-icons-extended"); implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.navigation:navigation-compose:2.8.0"); implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.5")
    implementation("androidx.core:core-splashscreen:1.0.1"); implementation("androidx.browser:browser:1.8.0")
    implementation("androidx.security:security-crypto:1.1.0-alpha06"); implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("com.squareup.retrofit2:retrofit:2.11.0"); implementation("com.squareup.retrofit2:converter-gson:2.11.0"); implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("io.coil-kt:coil-compose:2.7.0"); implementation("io.coil-kt:coil-svg:2.7.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}
