package pro.vlprojects.semantic.type.simple.spring.data.mongodb.integration

import com.mongodb.ConnectionString
import com.mongodb.MongoClientSettings
import com.mongodb.client.MongoClients
import org.bson.UuidRepresentation
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory
import org.springframework.data.mongodb.core.convert.MappingMongoConverter
import org.springframework.data.mongodb.core.convert.MongoCustomConversions
import org.springframework.data.mongodb.core.convert.NoOpDbRefResolver
import org.springframework.data.mongodb.core.mapping.MongoMappingContext
import org.springframework.data.mongodb.repository.support.MongoRepositoryFactory
import org.testcontainers.mongodb.MongoDBContainer
import pro.vlprojects.semantic.type.simple.spring.data.mongodb.TypedMongoReadingConverter
import pro.vlprojects.semantic.type.simple.spring.data.mongodb.TypedMongoWritingConverter

object Database {

    private val mongo = MongoDBContainer("mongo:8.0.4")
        .withReuse(true)
        .apply { start() }

    private val client = MongoClientSettings
        .builder()
        .applyConnectionString(ConnectionString(mongo.connectionString))
        .uuidRepresentation(UuidRepresentation.STANDARD)
        .build()
        .let(MongoClients::create)

    private val conversions = MongoCustomConversions(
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
    private val converter: MappingMongoConverter = MappingMongoConverter(NoOpDbRefResolver.INSTANCE, mappingContext)
        .apply {
            customConversions = conversions
            afterPropertiesSet()
        }

    val template = MongoTemplate(SimpleMongoClientDatabaseFactory(client, "semantic"), converter)

    val carts: CartRepository = MongoRepositoryFactory(template).getRepository(CartRepository::class.java)
}
