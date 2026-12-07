plugins {
    id("semantic.kotlin-library")
}

dependencies {
    api(project(":semantic-type"))
    api(libs.spring.core)
}
