plugins {
    alias(libs.plugins.poetry.android.library)
    alias(libs.plugins.poetry.android.hilt)
    alias(libs.plugins.poetry.android.room)
}

android {
    namespace = "com.poetry.nia.core.database"
}

dependencies {
    api(projects.core.model)
    implementation(libs.kotlinx.coroutines.android)
}
