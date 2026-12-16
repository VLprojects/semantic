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

    // O(n) time for n nodes of the tree and O(depth) stack; an unchanged node is kept, not built anew.
    fun <T, U> simplify(predicate: Predicate<T, U>): Predicate<T, U> = when (predicate) {
        is Conjunction -> simplifyConjunction(predicate)
        is Disjunction -> simplifyDisjunction(predicate)
        is ExclusiveDisjunction -> simplifyExclusiveDisjunction(predicate)
        is Implication -> simplifyImplication(predicate)
        is Equivalence -> simplifyEquivalence(predicate)
        is Negation -> simplifyNegation(predicate)
        is NamedPredicate -> simplifyNamed(predicate)
        else -> predicate
    }

    // O(k + k * m) expected time for k operands of m each, a set and lists of k.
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

            else -> absorbDisjunctions(distinct).let { remaining ->
                rebuild(remaining, predicate) { joined -> Predicate.allOf(joined) }
            }
        }
    }

    // O(k + k * m) expected time for k operands of m each, a set and lists of k.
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

            else -> absorbConjunctions(distinct).let { remaining ->
                rebuild(remaining, predicate) { joined -> Predicate.anyOf(joined) }
            }
        }
    }

    // O(1) beside its predicate; one node at most.
    private fun <T, U> simplifyNamed(predicate: NamedPredicate<T, U>): Predicate<T, U> {
        val simplified = simplify(predicate.predicate)

        return when {
            simplified === predicate.predicate -> predicate
            else -> NamedPredicate(predicate.name, simplified)
        }
    }

    // O(1) beside its operand; one node at most.
    private fun <T, U> simplifyNegation(predicate: Negation<T, U>): Predicate<T, U> {
        val operand = simplify(predicate.operand)

        return negate(operand) { plain ->
            when {
                plain === predicate.operand -> predicate
                else -> Negation(plain)
            }
        }
    }

    // a and (a or b) is a; O(k * m) expected time for k operands of m each, a list of k.
    private fun <T, U> absorbDisjunctions(operands: Set<Predicate<T, U>>) = operands.filterNot { operand ->
        operand is Disjunction && operand.operands.any(operands::contains)
    }

    // a or (a and b) is a; O(k * m) expected time for k operands of m each, a list of k.
    private fun <T, U> absorbConjunctions(operands: Set<Predicate<T, U>>) = operands.filterNot { operand ->
        operand is Conjunction && operand.operands.any(operands::contains)
    }

    // O(k) time; an unchanged predicate is kept with its hash and no allocation, as rewrite of Lucene keeps a query.
    private fun <T, U> rebuild(
        operands: List<Predicate<T, U>>,
        original: CompositePredicate<T, U>,
        build: (List<Predicate<T, U>>) -> Predicate<T, U>,
    ): Predicate<T, U> = when {
        isSame(operands, original.operands) -> original
        else -> build(operands)
    }

    // O(k) time, no allocation: the same operands by identity, in the same order.
    private fun isSame(operands: List<Predicate<*, *>>, original: List<Predicate<*, *>>) = when {
        operands.size != original.size -> false
        else -> operands.indices.all { index -> operands[index] === original[index] }
    }

    // O(1) beside its operands, O(s) to compare equal ones of size s; one node at most.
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
            left === predicate.left && right === predicate.right -> predicate
            else -> ExclusiveDisjunction(left, right)
        }
    }

    // O(1) beside its operands, O(s) to compare equal ones of size s; one node at most.
    private fun <T, U> simplifyImplication(predicate: Implication<T, U>): Predicate<T, U> {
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

    // O(1) beside its operands, O(s) to compare equal ones of size s; one node at most.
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
            left === predicate.left && right === predicate.right -> predicate
            else -> Equivalence(left, right)
        }
    }

    // O(1) time, one node at most: a predicate that knows its opposite gives it, any other one is wrapped.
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

    // O(k) expected time, a negation of each of k operands to look up.
    private fun <T, U> hasComplement(operands: Set<Predicate<T, U>>) = operands.any { operand ->
        negate(operand) in operands
    }
}
