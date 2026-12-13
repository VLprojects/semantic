plugins {
    id("semantic.kotlin-jpa-library")
}

dependencies {
    api(project(":semantic-ddd-spring-data"))
    api(libs.jakarta.persistence.api)
    // Its detector is how ProxyUtils tells a Hibernate proxy from the class of the entity.
    api(libs.spring.data.jpa)
    implementation(project(":semantic-format"))

    testImplementation(project(":semantic-type-simple-spring-data-jpa"))
    testImplementation(libs.hibernate.core)
    testImplementation(platform(libs.testcontainers.bom))
    testImplementation(libs.testcontainers.postgresql)
    // The tests hand Hibernate a counting proxy of PGSimpleDataSource.
    testImplementation(libs.postgresql)
    testImplementation(libs.db.util)
    // Spring Data reads a repository declared in Kotlin through kotlin-reflect.
    testRuntimeOnly(libs.kotlin.reflect)
}
