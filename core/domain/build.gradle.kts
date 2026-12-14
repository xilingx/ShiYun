plugins {
    alias(libs.plugins.poetry.android.library)
    alias(libs.plugins.poetry.android.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.poetry.nia.core.domain"
}

dependencies {
    api(projects.core.model)
    implementation(projects.core.data)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.junit4)
}
