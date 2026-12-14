plugins {
    alias(libs.plugins.poetry.android.library)
    alias(libs.plugins.poetry.android.hilt)
}

android {
    namespace = "com.poetry.nia.core.datastore"
}

dependencies {
    api(projects.core.model)
    implementation(libs.androidx.dataStore.preferences)
    implementation(libs.kotlinx.coroutines.android)
}
