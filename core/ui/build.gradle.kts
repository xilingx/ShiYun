plugins {
    alias(libs.plugins.poetry.android.library)
    alias(libs.plugins.poetry.android.library.compose)
}

android {
    namespace = "com.poetry.nia.core.ui"
}

dependencies {
    api(projects.core.designsystem)
    api(projects.core.model)
}
