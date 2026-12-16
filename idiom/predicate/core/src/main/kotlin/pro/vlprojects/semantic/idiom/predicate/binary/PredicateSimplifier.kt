package pro.vlprojects.semantic.idiom.predicate.binary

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

    fun <T, U> simplify(predicate: Predicate<T, U>): Predicate<T, U> = when (predicate) {
        is Conjunction -> simplifyConjunction(predicate)
        is Disjunction -> simplifyDisjunction(predicate)
        is ExclusiveDisjunction -> simplifyExclusiveDisjunction(predicate)
        is Implication -> simplifyImplication(predicate)
        is Equivalence -> simplifyEquivalence(predicate)
        is Negation -> predicate.operand.let(::simplify).let(::negate)
        is NamedPredicate -> simplifyNamed(predicate)
        else -> predicate
    }

    // O(k) expected time for k operands, but absorption, O(k * m) for m operands of each disjunction.
    private fun <T, U> simplifyConjunction(predicate: Conjunction<T, U>): Predicate<T, U> {
        val distinct = mutableSetOf<Predicate<T, U>>()

        for (operand in predicate.operands.map(::simplify)) {
            when (operand) {
                Never -> return Never
                Always -> Unit
                is Conjunction -> distinct.addAll(operand.operands)
                else -> distinct.add(operand)
            }
        }

        return when {
            hasComplement(distinct) -> Never
            else -> absorbDisjunctions(distinct)
        }
    }

    // O(k) expected time for k operands, but absorption, O(k * m) for m operands of each conjunction.
    private fun <T, U> simplifyDisjunction(predicate: Disjunction<T, U>): Predicate<T, U> {
        val distinct = mutableSetOf<Predicate<T, U>>()

        for (operand in predicate.operands.map(::simplify)) {
            when (operand) {
                Always -> return Always
                Never -> Unit
                is Disjunction -> distinct.addAll(operand.operands)
                else -> distinct.add(operand)
            }
        }

        return when {
            hasComplement(distinct) -> Always
            else -> absorbConjunctions(distinct)
        }
    }

    private fun <T, U> simplifyNamed(predicate: NamedPredicate<T, U>) = predicate.predicate
        .let(::simplify)
        .let { simplified -> NamedPredicate(predicate.name, simplified) }

    // a and (a or b) is a: the disjunction already holds wherever one of its operands must.
    private fun <T, U> absorbDisjunctions(operands: Set<Predicate<T, U>>) = operands
        .filterNot { operand -> operand is Disjunction && operand.operands.any(operands::contains) }
        .let { remaining -> Predicate.allOf(remaining) }

    // a or (a and b) is a: the conjunction holds only where one of its operands already does.
    private fun <T, U> absorbConjunctions(operands: Set<Predicate<T, U>>) = operands
        .filterNot { operand -> operand is Conjunction && operand.operands.any(operands::contains) }
        .let { remaining -> Predicate.anyOf(remaining) }

    private fun <T, U> simplifyExclusiveDisjunction(predicate: ExclusiveDisjunction<T, U>): Predicate<T, U> {
        val left = simplify(predicate.left)
        val right = simplify(predicate.right)

        return when {
            left.isNever() -> right
            right.isNever() -> left
            left.isAlways() -> negate(right)
            right.isAlways() -> negate(left)
            left == right -> Never
            left == negate(right) -> Always
            else -> ExclusiveDisjunction(left, right)
        }
    }

    private fun <T, U> simplifyImplication(predicate: Implication<T, U>): Predicate<T, U> {
        val antecedent = simplify(predicate.antecedent)
        val consequent = simplify(predicate.consequent)

        return when {
            antecedent.isNever() -> Always
            consequent.isAlways() -> Always
            antecedent.isAlways() -> consequent
            consequent.isNever() -> negate(antecedent)
            antecedent == consequent -> Always
            else -> Implication(antecedent, consequent)
        }
    }

    private fun <T, U> simplifyEquivalence(predicate: Equivalence<T, U>): Predicate<T, U> {
        val left = simplify(predicate.left)
        val right = simplify(predicate.right)

        return when {
            left.isAlways() -> right
            right.isAlways() -> left
            left.isNever() -> negate(right)
            right.isNever() -> negate(left)
            left == right -> Always
            left == negate(right) -> Never
            else -> Equivalence(left, right)
        }
    }

    private fun <T, U> negate(predicate: Predicate<T, U>): Predicate<T, U> = when (predicate) {
        Always -> Never
        Never -> Always
        is Negation -> predicate.operand
        is ExclusiveDisjunction -> Equivalence(predicate.left, predicate.right)
        is Equivalence -> ExclusiveDisjunction(predicate.left, predicate.right)
        else -> Negation(predicate)
    }

    private fun <T, U> hasComplement(operands: Set<Predicate<T, U>>) = operands.any { operand ->
        negate(operand) in operands
    }
}
