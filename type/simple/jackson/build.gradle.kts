plugins {
    id("semantic.kotlin-library")
}

dependencies {
    api(project(":semantic-type-simple"))
    api(libs.jackson.databind)

    testImplementation(libs.jackson.module.kotlin)
}
