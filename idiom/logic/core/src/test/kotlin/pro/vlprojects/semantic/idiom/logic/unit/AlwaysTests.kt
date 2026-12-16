package pro.vlprojects.semantic.idiom.logic.unit

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.idiom.logic.Always
import pro.vlprojects.semantic.idiom.logic.Predicate
import pro.vlprojects.semantic.idiom.logic.and

class AlwaysTests {

    @Test
    fun `always holds for any value`() {
        assertTrue(Always.evaluate(null))
        assertTrue(Always.evaluate("value"))
    }

    @Test
    fun `always joins a predicate of any type`() {
        val isPositive = Predicate<Int> { number -> number > 0 }

        assertTrue((isPositive and Always).evaluate(1))
        assertFalse((isPositive and Always).evaluate(-1))
    }
}
