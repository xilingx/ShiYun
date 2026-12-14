plugins {
    alias(libs.plugins.poetry.android.library)
    alias(libs.plugins.poetry.android.hilt)
}

android {
    namespace = "com.poetry.nia.core.data"
}

dependencies {
    api(projects.core.model)
    implementation(projects.core.database)
    implementation(projects.core.datastore)
    implementation(libs.kotlinx.coroutines.android)
}
