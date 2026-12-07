plugins {
    id("semantic.kotlin-jpa-library")
}

dependencies {
    api(project(":semantic-type"))
    api(libs.jakarta.persistence.api)
    // The binder names the column only where Hibernate maps the entities; another provider skips the annotation.
    compileOnly(libs.hibernate.core)

    testImplementation(libs.hibernate.core)
    testImplementation(platform(libs.testcontainers.bom))
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.postgresql)
    testImplementation(libs.spring.data.jpa)
    // Spring Data reads a repository declared in Kotlin through kotlin-reflect.
    testRuntimeOnly(libs.kotlin.reflect)
}

tasks.test {
    testLogging {
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}
