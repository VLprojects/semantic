package pro.vlprojects.semantic.type.simple.spring.boot.integration

import org.springframework.boot.autoconfigure.AutoConfigurationPackage
import org.springframework.context.annotation.Configuration

// Spring Boot looks for repositories and entities of JDBC in the packages of the auto-configuration.
@Configuration(proxyBeanMethods = false)
@AutoConfigurationPackage
class ShopJdbcConfiguration
