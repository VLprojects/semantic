plugins {
    id("semantic.kotlin-library")
}

dependencies {
    api(project(":semantic-type-simple"))
    api(libs.spring.core)

    testImplementation(libs.spring.webmvc)
    testImplementation(libs.spring.test)
    testImplementation(libs.jakarta.servlet.api)
    testImplementation(libs.spring.boot)
    testImplementation(libs.spring.messaging)
    testImplementation(libs.spring.rabbit)
    testImplementation(platform(libs.testcontainers.bom))
    testImplementation(libs.testcontainers.rabbitmq)
}
