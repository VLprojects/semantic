package pro.vlprojects.semantic.idiom.predicate.binary

import pro.vlprojects.semantic.idiom.predicate.binary.composite.CompositePredicate
import pro.vlprojects.semantic.idiom.predicate.binary.composite.Conjunction
import pro.vlprojects.semantic.idiom.predicate.binary.composite.Disjunction
import pro.vlprojects.semantic.idiom.predicate.binary.composite.Equivalence
import pro.vlprojects.semantic.idiom.predicate.binary.composite.ExclusiveDisjunction
import pro.vlprojects.semantic.idiom.predicate.binary.composite.Implication
import pro.vlprojects.semantic.idiom.predicate.binary.composite.Negation
import pro.vlprojects.semantic.idiom.predicate.binary.decorated.NamedPredicate
import pro.vlprojects.semantic.idiom.predicate.binary.standard.Always
import pro.vlprojects.semantic.idiom.predicate.binary.standard.Never

// Rewrites a predicate bottom up by the laws of logic, as RexSimplify of Calcite rewrites a condition.
internal object PredicateSimplifier {

    // Time best O(1) for a leaf, average O(n) for n nodes, worst O(n^2) on hash collisions; memory O(depth) of stack.
    fun <T, U> simplify(predicate: Predicate<T, U>): Predicate<T, U> = when (predicate) {
        is Conjunction -> simplify(predicate)
        is Disjunction -> simplify(predicate)
        is ExclusiveDisjunction -> simplify(predicate)
        is Implication -> simplify(predicate)
        is Equivalence -> simplify(predicate)
        is Negation -> simplify(predicate)
        is NamedPredicate -> simplify(predicate)
        else -> predicate
    }

    // Time best O(1) on an absorbing constant, average O(k + k * m), worst O(k^2 + k * m) on hash collisions; memory O(k).
    private fun <T, U> simplify(predicate: Conjunction<T, U>): Predicate<T, U> {
        val distinct = mutableSetOf<Predicate<T, U>>()

        for (operand in predicate.operands.asSequence().map(::simplify)) {
            when (operand) {
                Never -> return Never
                Always -> Unit
                is Conjunction -> distinct.addAll(operand.operands)
                else -> distinct.add(operand)
            }
        }

        return when {
            hasComplement(distinct) -> Never

            else -> absorbDisjunctions(distinct).let { remaining ->
                rebuild(remaining, predicate) { joined -> Predicate.allOf(joined) }
            }
        }
    }

    // Time best O(1) on an absorbing constant, average O(k + k * m), worst O(k^2 + k * m) on hash collisions; memory O(k).
    private fun <T, U> simplify(predicate: Disjunction<T, U>): Predicate<T, U> {
        val distinct = mutableSetOf<Predicate<T, U>>()

        for (operand in predicate.operands.asSequence().map(::simplify)) {
            when (operand) {
                Always -> return Always
                Never -> Unit
                is Disjunction -> distinct.addAll(operand.operands)
                else -> distinct.add(operand)
            }
        }

        return when {
            hasComplement(distinct) -> Always

            else -> absorbConjunctions(distinct).let { remaining ->
                rebuild(remaining, predicate) { joined -> Predicate.anyOf(joined) }
            }
        }
    }

    // Time O(1) in any case beside its operand; memory O(1), one node at most.
    private fun <T, U> simplify(predicate: NamedPredicate<T, U>): Predicate<T, U> {
        val simplified = simplify(predicate.predicate)

        return when {
            simplified === predicate.predicate -> predicate
            else -> NamedPredicate(predicate.name, simplified)
        }
    }

    // Time O(1) in any case beside its operand; memory O(1), one node at most.
    private fun <T, U> simplify(predicate: Negation<T, U>): Predicate<T, U> {
        val operand = simplify(predicate.operand)

        return negate(operand) { plain ->
            when {
                plain === predicate.operand -> predicate
                else -> Negation(plain)
            }
        }
    }

    // Time best O(k) with no nested join, average O(k * m), worst O(k^2 * m) on hash collisions; memory O(k).
    private fun <T, U> absorbDisjunctions(operands: Set<Predicate<T, U>>) = operands.filterNot { operand ->
        operand is Disjunction && operand.operands.any(operands::contains)
    }

    // Time best O(k) with no nested join, average O(k * m), worst O(k^2 * m) on hash collisions; memory O(k).
    private fun <T, U> absorbConjunctions(operands: Set<Predicate<T, U>>) = operands.filterNot { operand ->
        operand is Conjunction && operand.operands.any(operands::contains)
    }

    // Time O(k) in any case; memory O(1) when nothing changed and the original is kept, as rewrite of Lucene does.
    private fun <T, U> rebuild(
        operands: List<Predicate<T, U>>,
        original: CompositePredicate<T, U>,
        build: (List<Predicate<T, U>>) -> Predicate<T, U>,
    ): Predicate<T, U> = when {
        isSame(operands, original.operands) -> original
        else -> build(operands)
    }

    // Time best O(1) on the first difference, worst O(k) for the same operands; memory O(1).
    private fun isSame(operands: List<Predicate<*, *>>, original: List<Predicate<*, *>>) = when {
        operands.size != original.size -> false
        else -> operands.indices.all { index -> operands[index] === original[index] }
    }

    // Time beside its operands best O(1), worst O(s) to compare equal ones of size s; memory O(1).
    private fun <T, U> simplify(predicate: ExclusiveDisjunction<T, U>): Predicate<T, U> {
        val left = simplify(predicate.left)
        val right = simplify(predicate.right)

        return when {
            left.isNever() -> right
            right.isNever() -> left
            left.isAlways() -> negate(right)
            right.isAlways() -> negate(left)
            left == right -> Never
            left == negate(right) -> Always
            left === predicate.left && right === predicate.right -> predicate
            else -> ExclusiveDisjunction(left, right)
        }
    }

    // Time beside its operands best O(1), worst O(s) to compare equal ones of size s; memory O(1).
    private fun <T, U> simplify(predicate: Implication<T, U>): Predicate<T, U> {
        val antecedent = simplify(predicate.antecedent)
        val consequent = simplify(predicate.consequent)

        return when {
            antecedent.isNever() -> Always
            consequent.isAlways() -> Always
            antecedent.isAlways() -> consequent
            consequent.isNever() -> negate(antecedent)
            antecedent == consequent -> Always
            antecedent === predicate.antecedent && consequent === predicate.consequent -> predicate
            else -> Implication(antecedent, consequent)
        }
    }

    // Time beside its operands best O(1), worst O(s) to compare equal ones of size s; memory O(1).
    private fun <T, U> simplify(predicate: Equivalence<T, U>): Predicate<T, U> {
        val left = simplify(predicate.left)
        val right = simplify(predicate.right)

        return when {
            left.isAlways() -> right
            right.isAlways() -> left
            left.isNever() -> negate(right)
            right.isNever() -> negate(left)
            left == right -> Always
            left == negate(right) -> Never
            left === predicate.left && right === predicate.right -> predicate
            else -> Equivalence(left, right)
        }
    }

    // Time O(1) and memory O(1) in any case; a predicate that knows its opposite gives it.
    private fun <T, U> negate(
        predicate: Predicate<T, U>,
        wrap: (Predicate<T, U>) -> Predicate<T, U> = { plain -> Negation(plain) },
    ): Predicate<T, U> = when (predicate) {
        Always -> Never
        Never -> Always
        is Negation -> predicate.operand
        is ExclusiveDisjunction -> Equivalence(predicate.left, predicate.right)
        is Equivalence -> ExclusiveDisjunction(predicate.left, predicate.right)
        else -> wrap(predicate)
    }

    // Time best O(1) on the first complement, average O(k), worst O(k^2) on hash collisions; memory O(k).
    private fun <T, U> hasComplement(operands: Set<Predicate<T, U>>) = operands.any { operand ->
        negate(operand) in operands
    }
}
