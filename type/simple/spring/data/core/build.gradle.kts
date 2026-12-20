plugins {
    id("semantic.kotlin-library")
}

dependencies {
    api(project(":semantic-type-simple-spring"))
    api(libs.spring.data.commons)
}
