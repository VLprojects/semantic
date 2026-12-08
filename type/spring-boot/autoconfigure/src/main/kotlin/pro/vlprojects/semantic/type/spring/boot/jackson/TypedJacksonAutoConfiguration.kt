package pro.vlprojects.semantic.type.spring.boot.jackson

import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean
import pro.vlprojects.semantic.type.jackson.SemanticTypeModule
import tools.jackson.databind.json.JsonMapper

// A bean, not only the service loader: Spring Boot skips the loader with spring.jackson.find-and-add-modules=false.
@AutoConfiguration
@ConditionalOnClass(SemanticTypeModule::class, JsonMapper::class)
public class TypedJacksonAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public fun semanticTypeModule(): SemanticTypeModule = SemanticTypeModule()
}
