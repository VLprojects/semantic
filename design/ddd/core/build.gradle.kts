plugins {
    id("semantic.kotlin-library")
}

dependencies {
    implementation(project(":semantic-helper"))
    implementation(project(":semantic-format"))

    testImplementation(project(":semantic-type-simple"))
}
