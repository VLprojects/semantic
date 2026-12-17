package pro.vlprojects.semantic.type.simple.spring.data.mongodb.unit

import org.springframework.data.mongodb.core.convert.MappingMongoConverter
import org.springframework.data.mongodb.core.convert.MongoCustomConversions
import org.springframework.data.mongodb.core.convert.NoOpDbRefResolver
import org.springframework.data.mongodb.core.mapping.MongoMappingContext
import pro.vlprojects.semantic.type.simple.spring.data.mongodb.TypedMongoReadingConverter
import pro.vlprojects.semantic.type.simple.spring.data.mongodb.TypedMongoWritingConverter

object Mapping {

    val conversions = MongoCustomConversions(
        listOf(
            TypedMongoReadingConverter { converter.conversionService },
            TypedMongoWritingConverter { converter },
        ),
    )

    private val mappingContext = MongoMappingContext()
        .apply {
            setSimpleTypeHolder(conversions.simpleTypeHolder)
            afterPropertiesSet()
        }

    // The converters above refer to it, so the compiler needs its type.
    val converter: MappingMongoConverter = MappingMongoConverter(NoOpDbRefResolver.INSTANCE, mappingContext)
        .apply {
            customConversions = conversions
            afterPropertiesSet()
        }
}
