plugins {
    id("semantic.starter")
}

dependencies {
    api(project(":semantic-type-simple-spring-boot"))
    api(project(":semantic-type-simple-spring-data-mongodb"))
    api(libs.spring.boot.starter.data.mongodb)
}
