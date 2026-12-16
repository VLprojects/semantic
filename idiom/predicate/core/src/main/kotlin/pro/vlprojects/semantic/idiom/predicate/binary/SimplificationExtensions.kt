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

/**
 * Time: best O(1), average O(n), worst O(n^2); memory: best O(1), worst O(n).
 *
 * - n: nodes of the tree
 * - k: operands of a join
 * - m: operands of a nested join
 * - s: nodes of an operand
 */
public fun <T, U> Predicate<T, U>.simplify(): Predicate<T, U> = when (this) {
    is Conjunction -> simplify()
    is Disjunction -> simplify()
    is ExclusiveDisjunction -> simplify()
    is Implication -> simplify()
    is Equivalence -> simplify()
    is Negation -> simplify()
    is NamedPredicate -> simplify()
    else -> this
}

// Time: best O(1), average O(k * m), worst O(k^2 * m); memory: best O(1), worst O(k).
private fun <T, U> Conjunction<T, U>.simplify(): Predicate<T, U> {
    val distinct = mutableSetOf<Predicate<T, U>>()

    for (operand in operands) {
        when (val simplified = operand.simplify()) {
            Never -> return Never
            Always -> Unit
            is Conjunction -> distinct.addAll(simplified.operands)
            else -> distinct.add(simplified)
        }
    }

    return when {
        hasComplement(distinct) -> Never
        else -> absorbDisjunctions(distinct).let { remaining ->
            rebuild(remaining, this) { joined -> Predicate.allOf(joined) }
        }
    }
}

// Time: best O(1), average O(k * m), worst O(k^2 * m); memory: best O(1), worst O(k).
private fun <T, U> Disjunction<T, U>.simplify(): Predicate<T, U> {
    val distinct = mutableSetOf<Predicate<T, U>>()

    for (operand in operands) {
        when (val simplified = operand.simplify()) {
            Always -> return Always
            Never -> Unit
            is Disjunction -> distinct.addAll(simplified.operands)
            else -> distinct.add(simplified)
        }
    }

    return when {
        hasComplement(distinct) -> Always
        else -> absorbConjunctions(distinct).let { remaining ->
            rebuild(remaining, this) { joined -> Predicate.anyOf(joined) }
        }
    }
}

// Time: best O(1), average O(1), worst O(s); memory: O(1).
private fun <T, U> ExclusiveDisjunction<T, U>.simplify(): Predicate<T, U> {
    val first = left.simplify()
    val second = right.simplify()

    return when {
        first.isNever() -> second
        second.isNever() -> first
        first.isAlways() -> second.negate()
        second.isAlways() -> first.negate()
        first == second -> Never
        first == second.negate() -> Always
        first === left && second === right -> this
        else -> ExclusiveDisjunction(first, second)
    }
}

// Time: best O(1), average O(1), worst O(s); memory: O(1).
private fun <T, U> Implication<T, U>.simplify(): Predicate<T, U> {
    val first = antecedent.simplify()
    val second = consequent.simplify()

    return when {
        first.isNever() -> Always
        second.isAlways() -> Always
        first.isAlways() -> second
        second.isNever() -> first.negate()
        first == second -> Always
        first === antecedent && second === consequent -> this
        else -> Implication(first, second)
    }
}

// Time: best O(1), average O(1), worst O(s); memory: O(1).
private fun <T, U> Equivalence<T, U>.simplify(): Predicate<T, U> {
    val first = left.simplify()
    val second = right.simplify()

    return when {
        first.isAlways() -> second
        second.isAlways() -> first
        first.isNever() -> second.negate()
        second.isNever() -> first.negate()
        first == second -> Always
        first == second.negate() -> Never
        first === left && second === right -> this
        else -> Equivalence(first, second)
    }
}

// Time: best O(1), average O(1), worst O(1); memory: O(1).
private fun <T, U> Negation<T, U>.simplify(): Predicate<T, U> {
    val simplified = operand.simplify()

    return simplified.negate { plain ->
        when {
            plain === operand -> this
            else -> Negation(plain)
        }
    }
}

// Time: best O(1), average O(1), worst O(1); memory: O(1).
private fun <T, U> NamedPredicate<T, U>.simplify(): Predicate<T, U> {
    val simplified = predicate.simplify()

    return when {
        simplified === predicate -> this
        else -> NamedPredicate(name, simplified)
    }
}

// Time: best O(k), average O(k * m), worst O(k^2 * m); memory: O(k).
private fun <T, U> absorbDisjunctions(operands: Set<Predicate<T, U>>) = operands.filterNot { operand ->
    operand is Disjunction && operand.operands.any(operands::contains)
}

// Time: best O(k), average O(k * m), worst O(k^2 * m); memory: O(k).
private fun <T, U> absorbConjunctions(operands: Set<Predicate<T, U>>) = operands.filterNot { operand ->
    operand is Conjunction && operand.operands.any(operands::contains)
}

// Time: best O(k), average O(k), worst O(k); memory: best O(1), worst O(k).
private fun <T, U> rebuild(
    operands: List<Predicate<T, U>>,
    original: CompositePredicate<T, U>,
    build: (List<Predicate<T, U>>) -> Predicate<T, U>,
): Predicate<T, U> = when {
    isSame(operands, original.operands) -> original
    else -> build(operands)
}

// Time: best O(1), average O(k), worst O(k); memory: O(1).
private fun isSame(operands: List<Predicate<*, *>>, original: List<Predicate<*, *>>) = when {
    operands.size != original.size -> false
    else -> operands.indices.all { index -> operands[index] === original[index] }
}

// Time: best O(1), average O(1), worst O(1); memory: O(1).
private fun <T, U> Predicate<T, U>.negate(
    wrap: (Predicate<T, U>) -> Predicate<T, U> = { plain -> Negation(plain) },
): Predicate<T, U> = when (this) {
    Always -> Never
    Never -> Always
    is Negation -> operand
    is ExclusiveDisjunction -> Equivalence(left, right)
    is Equivalence -> ExclusiveDisjunction(left, right)
    else -> wrap(this)
}

// Time: best O(1), average O(k), worst O(k^2); memory: best O(1), worst O(k).
private fun <T, U> hasComplement(operands: Set<Predicate<T, U>>) = operands.any { operand ->
    operand.negate() in operands
}
