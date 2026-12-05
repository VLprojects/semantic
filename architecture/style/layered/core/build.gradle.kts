plugins {
    id("semantic.stereotype")
}

dependencies {
    api(project(":semantic-architecture-style"))

    testImplementation(libs.jmolecules.stereotype)
    testRuntimeOnly(libs.json.path)
}
