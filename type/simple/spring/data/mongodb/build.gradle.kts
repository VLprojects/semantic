plugins {
    id("semantic.kotlin-library")
}

dependencies {
    api(project(":semantic-type-simple-spring-data"))
    api(libs.spring.data.mongodb)

    testImplementation(libs.mongodb.driver.sync)
    testImplementation(platform(libs.testcontainers.bom))
    testImplementation(libs.testcontainers.mongodb)
    // Spring Data builds a document declared in Kotlin through its constructor with kotlin-reflect.
    testRuntimeOnly(libs.kotlin.reflect)
}
