package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.type.simple.spring.data.jpa.integration.Database.runInTransaction
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

class TypedAttributeConverterTests {

    private val subscriberId = PurchaseId.of(sequence.incrementAndGet())

    private val phone = Phone.of("+7${subscriberId.value}")

    private val bonus = BonusFactory().of(100)

    private val topic = Topic.of("news")

    @Test
    fun `the schema keeps a typed field in a column of its value`() {
        assertEquals(
            mapOf("id" to "bigint", "phone" to "character varying", "bonus" to "bigint"),
            selectColumnTypes("subscriber"),
        )
        assertEquals(
            mapOf("subscriber_id" to "bigint", "topics" to "character varying"),
            selectColumnTypes("subscriber_topics"),
        )
        assertEquals(
            mapOf(
                "id" to "bigint",
                "campaign_id" to "uuid",
                "topic" to "character varying",
                "hour" to "integer",
                "sender" to "character varying",
            ),
            selectColumnTypes("newsletter"),
        )
    }

    @Test
    fun `an entity keeps its typed fields`() {
        runInTransaction { persist(Subscriber(subscriberId, phone, bonus, setOf(topic))) }

        val found = runInTransaction { find(Subscriber::class.java, subscriberId) }

        assertEquals(phone, found.phone)
        assertEquals(bonus, found.bonus)
        assertEquals(setOf(topic), found.topics)
    }

    @Test
    fun `an entity keeps the typed fields of its embeddable and mapped superclass`() {
        val campaignId = CampaignId.of(UUID.randomUUID())
        runInTransaction { persist(Newsletter(subscriberId, campaignId, Schedule(topic, 9), phone)) }

        val found = runInTransaction { find(Newsletter::class.java, subscriberId) }

        assertEquals(campaignId, found.campaignId)
        assertEquals(topic, found.schedule.topic)
        assertEquals(phone, found.sender)
    }

    @Test
    fun `a column keeps the value of a typed field`() {
        runInTransaction { persist(Subscriber(subscriberId, phone, bonus, emptySet())) }

        val stored = runInTransaction {
            createNativeQuery("select phone from subscriber where id = :id", String::class.java)
                .setParameter("id", subscriberId.value)
                .singleResult
        }

        assertEquals(phone.value, stored)
    }

    @Test
    fun `a typed field without a value stays null`() {
        runInTransaction { persist(Subscriber(subscriberId, phone, null, emptySet())) }

        val found = runInTransaction { find(Subscriber::class.java, subscriberId) }

        assertNull(found.bonus)
    }

    @Test
    fun `a query selects entities by a typed field`() {
        runInTransaction {
            persist(Subscriber(subscriberId, phone, bonus, emptySet()))
            persist(Subscriber(PurchaseId.of(sequence.incrementAndGet()), Phone.of("+71111111111"), bonus, emptySet()))
        }

        val found = runInTransaction {
            createQuery("select s from Subscriber s where s.phone = :phone", Subscriber::class.java)
                .setParameter("phone", phone)
                .resultList
                .map(Subscriber::id)
        }

        assertEquals(listOf(subscriberId), found)
    }

    private fun selectColumnTypes(table: String) = runInTransaction {
        createNativeQuery(
            "select column_name, data_type from information_schema.columns where table_name = :table",
        )
            .setParameter("table", table)
            .resultList
            .filterIsInstance<Array<*>>()
            .associate { row -> row[0] to row[1] }
    }

    companion object {

        private val sequence = AtomicLong()
    }
}
