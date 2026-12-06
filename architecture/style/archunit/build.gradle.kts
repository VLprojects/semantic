plugins {
    id("semantic.kotlin-library")
}

dependencies {
    api(project(":semantic-architecture-style"))
    api(libs.archunit)
}
