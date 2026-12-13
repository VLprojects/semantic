package pro.vlprojects.semantic.type.simple.spring.boot.integration

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(ShopProperties::class)
class ShopConfiguration
