plugins {
    id("semantic.kotlin-library")
}

dependencies {
    api(project(":semantic-type"))
    api(libs.spring.core)

    testImplementation(libs.spring.webmvc)
    testImplementation(libs.spring.test)
    testImplementation(libs.jakarta.servlet.api)
    testImplementation(libs.spring.boot)
    testImplementation(libs.spring.messaging)
}
