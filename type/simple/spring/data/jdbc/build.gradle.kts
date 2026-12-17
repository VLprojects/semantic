plugins {
    id("semantic.kotlin-library")
}

dependencies {
    api(project(":semantic-type-simple-spring-data"))
    api(libs.spring.data.jdbc)

    testImplementation(platform(libs.testcontainers.bom))
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.postgresql)
    // Spring Data builds an entity declared in Kotlin through its constructor with kotlin-reflect.
    testRuntimeOnly(libs.kotlin.reflect)
}
