plugins {
    id("semantic.kotlin-library")
}

dependencies {
    api(libs.spring.boot.autoconfigure)
    // An auto-configuration turns on only when the service has the module, so it never brings the module in.
    compileOnly(project(":semantic-type-spring"))
    compileOnly(project(":semantic-type-jackson"))
    compileOnly(project(":semantic-type-spring-data-jdbc"))
    compileOnly(libs.spring.boot.data.jdbc)
    compileOnly(project(":semantic-type-spring-data-mongodb"))
    compileOnly(libs.spring.boot.data.mongodb)

    testImplementation(project(":semantic-type-spring"))
    testImplementation(project(":semantic-type-jackson"))
    testImplementation(project(":semantic-type-spring-data-jdbc"))
    testImplementation(libs.spring.boot.data.jdbc)
    testImplementation(project(":semantic-type-spring-data-mongodb"))
    testImplementation(libs.spring.boot.starter.data.mongodb)
    testImplementation(libs.spring.boot.test)
    testImplementation(libs.spring.boot.webmvc)
    testImplementation(libs.spring.boot.http.converter)
    testImplementation(libs.spring.boot.jackson)
    testImplementation(libs.jakarta.servlet.api)
    testImplementation(libs.assertj.core)
}
