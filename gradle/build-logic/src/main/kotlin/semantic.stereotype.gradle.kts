// A Kotlin module with roles: KSP writes the catalog of its stereotypes into the JAR.
plugins {
    id("semantic.kotlin-library")
    id("com.google.devtools.ksp")
}

dependencies {
    "implementation"(project(":semantic-stereotype"))
    "ksp"(project(":semantic-stereotype-ksp"))
}
