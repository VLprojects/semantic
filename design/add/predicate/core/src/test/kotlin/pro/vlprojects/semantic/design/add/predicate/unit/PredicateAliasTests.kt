package pro.vlprojects.semantic.design.add.predicate.unit

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.predicate.BinaryPredicate
import pro.vlprojects.semantic.design.add.predicate.UnaryPredicate

class PredicateAliasTests {

    @Test
    fun `the aliases build the predicates of one and of two values in one file`() {
        val isPositive = UnaryPredicate<Int> { number -> number > 0 }
        val isGreater = BinaryPredicate<Int, Int> { first, second -> first > second }

        assertTrue(isPositive.evaluate(1))
        assertTrue(isGreater.evaluate(2, 1))
        assertTrue(BinaryPredicate.allOf(isGreater, BinaryPredicate.always()).evaluate(2, 1))
    }
}
