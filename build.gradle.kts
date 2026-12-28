// Top-level build file

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false

    // LAB 5: ROOM DATABASE
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.googleServices) apply false
}
