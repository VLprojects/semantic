plugins {
    id("semantic.kotlin-jpa-library")
}

dependencies {
    api(project(":semantic-type"))
    api(libs.jakarta.persistence.api)

    testImplementation(libs.hibernate.core)
    testImplementation(platform(libs.testcontainers.bom))
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.postgresql)
}
