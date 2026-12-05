plugins {
    id("semantic.kotlin-library")
}

dependencies {
    implementation(project(":semantic-stereotype"))
    implementation(libs.ksp.symbol.processing.api)
    implementation(libs.jackson.databind)

    testImplementation(libs.kotlin.compile.testing)
    testImplementation(libs.kotlin.compile.testing.ksp)
}
