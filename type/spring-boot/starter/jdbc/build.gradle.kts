plugins {
    id("semantic.starter")
}

dependencies {
    api(project(":semantic-type-spring-boot"))
    api(project(":semantic-type-spring-data-jdbc"))
    api(libs.spring.boot.starter.data.jdbc)
}
