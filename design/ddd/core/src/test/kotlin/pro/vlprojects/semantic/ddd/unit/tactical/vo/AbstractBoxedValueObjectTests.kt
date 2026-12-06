package pro.vlprojects.semantic.ddd.unit.tactical.vo

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.ddd.tactical.vo.AbstractBoxedValueObject
import pro.vlprojects.semantic.ddd.tactical.vo.BoxedValueObject

class AbstractBoxedValueObjectTests {

    private class Email(
        value: String,
    ) : AbstractBoxedValueObject<String>(value)

    private class Login(
        value: String,
    ) : AbstractBoxedValueObject<String>(value)

    @Test
    fun `value objects of one class with one value are equal`() {
        assertEquals(Email("anna@example.com"), Email("anna@example.com"))
        assertEquals(Email("anna@example.com").hashCode(), Email("anna@example.com").hashCode())
    }

    @Test
    fun `value objects of one class with different values differ`() {
        assertNotEquals(Email("anna@example.com"), Email("boris@example.com"))
    }

    @Test
    fun `value objects of different classes differ even with one value`() {
        val email: BoxedValueObject<String> = Email("anna")
        val login: BoxedValueObject<String> = Login("anna")

        assertNotEquals(email, login)
    }

    @Test
    fun `a value object shows its value`() {
        assertEquals("anna@example.com", Email("anna@example.com").toString())
    }
}
