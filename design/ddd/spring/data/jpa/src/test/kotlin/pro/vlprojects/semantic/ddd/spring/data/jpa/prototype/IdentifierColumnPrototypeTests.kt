package pro.vlprojects.semantic.ddd.spring.data.jpa.prototype

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.postgresql.ds.PGSimpleDataSource
import org.testcontainers.postgresql.PostgreSQLContainer
import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceConfiguration

class IdentifierColumnPrototypeTests {

    @Test
    fun `a column declared in a mapped superclass of the key names the column of the embedded id`() {
        val stored = open(Parcel::class.java) {
            persist(Parcel().apply { identifier = ParcelId(7) })
            flush()
            clear()
            find(Parcel::class.java, ParcelId(7)).identifier.value to selectId("parcel")
        }

        assertEquals(7L to 7L, stored)
    }

    @Test
    fun `an override of an attribute the key does not have is skipped`() {
        val stored = open(Shelf::class.java) {
            persist(Shelf().apply { identifier = ShelfId(8) })
            flush()
            clear()
            find(Shelf::class.java, ShelfId(8)).identifier.code to selectId("shelf")
        }

        assertEquals(8L to 8L, stored)
    }

    @Test
    fun `a converter applied automatically maps a plain id`() {
        val stored = open(Label::class.java, LabelIdConverter::class.java) {
            persist(Label().apply { identifier = LabelId(9) })
            flush()
            clear()
            find(Label::class.java, LabelId(9)).identifier.value to selectId("label")
        }

        assertEquals(9L to 9L, stored)
    }

    @Test
    fun `a converter named on a plain id maps it`() {
        val stored = open(Tag::class.java) {
            persist(Tag().apply { identifier = TagId(10) })
            flush()
            clear()
            find(Tag::class.java, TagId(10)).identifier.value to selectId("tag")
        }

        assertEquals(10L to 10L, stored)
    }

    private fun EntityManager.selectId(table: String) = this
        .createNativeQuery("select id from $table", Long::class.java)
        .singleResult

    private fun <T> open(vararg types: Class<*>, work: EntityManager.() -> T): T = types
        .fold(PersistenceConfiguration("prototype")) { configuration, type -> configuration.managedClass(type) }
        .property("jakarta.persistence.nonJtaDataSource", dataSource)
        .property(PersistenceConfiguration.SCHEMAGEN_DATABASE_ACTION, "drop-and-create")
        .createEntityManagerFactory()
        .use { factory -> factory.callInTransaction(work) }

    private companion object {

        val postgres = PostgreSQLContainer("postgres:16.3")
            .withReuse(true)
            .apply { start() }

        val dataSource = PGSimpleDataSource()
            .apply {
                setURL(postgres.jdbcUrl)
                user = postgres.username
                password = postgres.password
            }
    }
}
