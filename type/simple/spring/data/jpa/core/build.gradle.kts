import org.jmailen.gradle.kotlinter.tasks.FormatTask
import org.jmailen.gradle.kotlinter.tasks.LintTask

plugins {
    id("semantic.kotlin-jpa-library")
}

// The build logic puts KSP on the classpath without a version, so the plugins block cannot resolve it by its id.
apply(plugin = "com.google.devtools.ksp")

dependencies {
    api(project(":semantic-type-simple"))
    api(libs.jakarta.persistence.api)
    // The binder names the column only where Hibernate maps the entities; another provider skips the annotation.
    compileOnly(libs.hibernate.core)

    "kspTest"(project(":semantic-type-simple-spring-data-jpa-ksp"))
    testImplementation(libs.hibernate.core)
    testImplementation(platform(libs.testcontainers.bom))
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.postgresql)
    testImplementation(libs.spring.data.jpa)
    // Spring Data reads a repository declared in Kotlin through kotlin-reflect.
    testRuntimeOnly(libs.kotlin.reflect)
}

// KSP adds the converters it generates to the test sources, and they follow the style of KotlinPoet.
tasks.withType<LintTask>().configureEach {
    exclude { element -> element.file.path.contains("/build/generated/") }
}

tasks.withType<FormatTask>().configureEach {
    exclude { element -> element.file.path.contains("/build/generated/") }
}
