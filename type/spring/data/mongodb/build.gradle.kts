plugins {
    id("semantic.kotlin-library")
}

dependencies {
    api(project(":semantic-type-spring-data"))
    api(libs.spring.data.mongodb)

    // Spring Data builds a document declared in Kotlin through its constructor with kotlin-reflect.
    testRuntimeOnly(libs.kotlin.reflect)
}
