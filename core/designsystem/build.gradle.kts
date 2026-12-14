plugins {
    alias(libs.plugins.poetry.android.library)
    alias(libs.plugins.poetry.android.library.compose)
}

android {
    namespace = "com.poetry.nia.core.designsystem"
}

dependencies {
    api(projects.core.model)
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.foundation.layout)
    api(libs.androidx.compose.material.iconsExtended)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.runtime)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.graphics)
}
