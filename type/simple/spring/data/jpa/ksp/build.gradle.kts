plugins {
    id("semantic.kotlin-library")
}

dependencies {
    implementation(project(":semantic-type-simple-spring-data-jpa"))
    implementation(libs.ksp.symbol.processing.api)
    implementation(libs.kotlinpoet)
    implementation(libs.kotlinpoet.ksp)

    testImplementation(libs.kotlin.compile.testing)
    testImplementation(libs.kotlin.compile.testing.ksp)
}
