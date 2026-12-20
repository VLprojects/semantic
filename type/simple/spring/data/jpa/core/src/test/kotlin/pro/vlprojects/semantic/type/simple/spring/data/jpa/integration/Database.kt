package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import org.hibernate.boot.model.naming.PhysicalNamingStrategySnakeCaseImpl
import org.hibernate.cfg.MappingSettings
import org.postgresql.ds.PGSimpleDataSource
import org.testcontainers.postgresql.PostgreSQLContainer
import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceConfiguration

object Database {

    private val postgres = PostgreSQLContainer("postgres:16.3")
        .withReuse(true)
        .apply { start() }

    private val dataSource = PGSimpleDataSource()
        .apply {
            setURL(postgres.jdbcUrl)
            user = postgres.username
            password = postgres.password
        }

    private val entityManagerFactory = PersistenceConfiguration("semantic-type-simple")
        .managedClass(Cart::class.java)
        .managedClass(CartItem::class.java)
        .managedClass(Wishlist::class.java)
        .managedClass(Coupon::class.java)
        .managedClass(Invoice::class.java)
        .managedClass(Purchase::class.java)
        .managedClass(Refund::class.java)
        .managedClass(Subscriber::class.java)
        .managedClass(Newsletter::class.java)
        .managedClass(PhoneConverter::class.java)
        .managedClass(BonusConverter::class.java)
        .managedClass(TopicConverter::class.java)
        .managedClass(CampaignIdConverter::class.java)
        .property("jakarta.persistence.nonJtaDataSource", dataSource)
        .property(MappingSettings.PHYSICAL_NAMING_STRATEGY, PhysicalNamingStrategySnakeCaseImpl::class.java.name)
        .property(PersistenceConfiguration.SCHEMAGEN_DATABASE_ACTION, "drop-and-create")
        .createEntityManagerFactory()

    fun <T> runInTransaction(work: EntityManager.() -> T): T = entityManagerFactory.callInTransaction(work)
}
