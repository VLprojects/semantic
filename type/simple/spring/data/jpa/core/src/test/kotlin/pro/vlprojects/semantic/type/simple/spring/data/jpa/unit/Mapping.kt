package pro.vlprojects.semantic.type.simple.spring.data.jpa.unit

import org.hibernate.boot.Metadata
import org.hibernate.boot.MetadataSources
import org.hibernate.boot.model.naming.PhysicalNamingStrategy
import org.hibernate.boot.model.naming.PhysicalNamingStrategySnakeCaseImpl
import org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl
import org.hibernate.boot.registry.StandardServiceRegistryBuilder
import org.hibernate.cfg.JdbcSettings
import org.hibernate.cfg.MappingSettings
import org.hibernate.dialect.PostgreSQLDialect
import kotlin.reflect.KClass

// Hibernate builds the mapping in memory: no database is needed to see the columns it names.
object Mapping {

    private val entities = arrayOf(
        Cart::class.java,
        CartItem::class.java,
        Wishlist::class.java,
        Coupon::class.java,
        Invoice::class.java,
        Purchase::class.java,
        Refund::class.java,
        Customer::class.java,
        Shipment::class.java,
        Payment::class.java,
        CardPayment::class.java,
    )

    private val snakeCaseMetadata = buildMetadata(PhysicalNamingStrategySnakeCaseImpl())

    private val standardMetadata = buildMetadata(PhysicalNamingStrategyStandardImpl.INSTANCE)

    fun listColumns(entity: KClass<*>) = snakeCaseMetadata.listColumns(entity)

    fun listColumnsWithoutSnakeCase(entity: KClass<*>) = standardMetadata.listColumns(entity)

    fun listCollectionColumns(entity: KClass<*>, field: String) = snakeCaseMetadata
        .getCollectionBinding("${entity.java.name}.$field")
        .collectionTable
        .columns
        .map { column -> column.name }
        .toSet()

    private fun Metadata.listColumns(entity: KClass<*>) = this
        .getEntityBinding(entity.java.name)
        .table
        .columns
        .map { column -> column.name }
        .toSet()

    private fun buildMetadata(namingStrategy: PhysicalNamingStrategy) = StandardServiceRegistryBuilder()
        .applySetting(JdbcSettings.DIALECT, PostgreSQLDialect::class.java.name)
        .applySetting(JdbcSettings.ALLOW_METADATA_ON_BOOT, false)
        .applySetting(MappingSettings.PHYSICAL_NAMING_STRATEGY, namingStrategy)
        .build()
        .let(::MetadataSources)
        .addAnnotatedClasses(*entities)
        .buildMetadata()
}
