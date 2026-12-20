plugins {
    id("semantic.kotlin-library")
}

dependencies {
    implementation(project(":semantic-collection"))
    implementation(project(":semantic-format"))

    testImplementation(project(":semantic-type-simple"))
}
