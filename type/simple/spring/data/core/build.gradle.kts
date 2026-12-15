plugins {
    id("semantic.kotlin-library")
}

dependencies {
    api(project(":semantic-type-spring"))
    api(libs.spring.data.commons)
}
