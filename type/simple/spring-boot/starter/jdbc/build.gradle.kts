plugins {
    id("semantic.starter")
}

dependencies {
    api(project(":semantic-type-simple-spring-boot"))
    api(project(":semantic-type-simple-spring-data-jdbc"))
    api(libs.spring.boot.starter.data.jdbc)
}
