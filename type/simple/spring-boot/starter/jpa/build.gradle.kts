plugins {
    id("semantic.starter")
}

dependencies {
    api(project(":semantic-type-simple-spring-boot"))
    api(project(":semantic-type-simple-spring-data-jpa"))
    api(libs.spring.boot.starter.data.jpa)
}
