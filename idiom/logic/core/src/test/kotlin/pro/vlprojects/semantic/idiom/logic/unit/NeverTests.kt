package pro.vlprojects.semantic.idiom.logic.unit

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.idiom.logic.Never
import pro.vlprojects.semantic.idiom.logic.Predicate
import pro.vlprojects.semantic.idiom.logic.or

class NeverTests {

    @Test
    fun `never holds for no value`() {
        assertFalse(Never.evaluate(null))
        assertFalse(Never.evaluate("value"))
    }

    @Test
    fun `never joins a predicate of any type`() {
        val isPositive = Predicate<Int> { number -> number > 0 }

        assertTrue((isPositive or Never).evaluate(1))
        assertFalse((isPositive or Never).evaluate(-1))
    }
}
