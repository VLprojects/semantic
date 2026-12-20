package pro.vlprojects.semantic.type.simple.spring.boot.data.mongodb

import org.springframework.beans.factory.ObjectProvider
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.data.mongodb.autoconfigure.DataMongoAutoConfiguration
import org.springframework.boot.data.mongodb.autoconfigure.DataMongoProperties
import org.springframework.boot.data.mongodb.autoconfigure.DataMongoReactiveAutoConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.data.mongodb.core.convert.MappingMongoConverter
import org.springframework.data.mongodb.core.convert.MongoCustomConversions
import pro.vlprojects.semantic.type.simple.spring.data.mongodb.TypedMongoReadingConverter
import pro.vlprojects.semantic.type.simple.spring.data.mongodb.TypedMongoWritingConverter

// Spring Boot builds MongoCustomConversions with no converters of a service, so this one takes its place.
@AutoConfiguration(before = [DataMongoAutoConfiguration::class, DataMongoReactiveAutoConfiguration::class])
@ConditionalOnClass(TypedMongoReadingConverter::class, DataMongoAutoConfiguration::class)
@EnableConfigurationProperties(DataMongoProperties::class)
public class TypedDataMongoAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public fun mongoCustomConversions(
        properties: DataMongoProperties,
        mongoConverter: ObjectProvider<MappingMongoConverter>,
    ): MongoCustomConversions {
        // The Mongo converter is built from these conversions, so the converters take it on first use.
        val converters = listOf(
            TypedMongoReadingConverter { mongoConverter.getObject().conversionService },
            TypedMongoWritingConverter(mongoConverter::getObject),
        )

        return MongoCustomConversions.create { adapter ->
            properties.representation.bigDecimal?.let(adapter::bigDecimal)
            adapter.registerConverters(converters)
        }
    }
}
