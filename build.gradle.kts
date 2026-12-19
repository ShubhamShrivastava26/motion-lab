plugins {
    alias(libs.plugins.android.application) apply false
    // Declaring the JVM plugin here also puts Kotlin 2.5 on the build classpath,
    // which AGP's built-in Kotlin support then uses for the app module.
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
