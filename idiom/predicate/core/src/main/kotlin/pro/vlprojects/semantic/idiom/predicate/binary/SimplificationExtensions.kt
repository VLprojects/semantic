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

// Time: best O(1), average O(k * m), worst O(k^2 * m); memory: O(k).
private fun <T, U> Conjunction<T, U>.simplify(): Predicate<T, U> {
    val simplified = operands
        .asSequence()
        .map(Predicate<T, U>::simplify)
        .let(::conjoin)

    return when (simplified) {
        this -> this
        else -> simplified
    }
}

// Time: best O(1), average O(k * m), worst O(k^2 * m); memory: O(k).
private fun <T, U> Disjunction<T, U>.simplify(): Predicate<T, U> {
    val simplified = operands
        .asSequence()
        .map(Predicate<T, U>::simplify)
        .let(::disjoin)

    return when (simplified) {
        this -> this
        else -> simplified
    }
}

// Time: best O(1), average O(1), worst O(s); memory: O(1).
private fun <T, U> ExclusiveDisjunction<T, U>.simplify(): Predicate<T, U> {
    val simplifiedLeft = left.simplify()
    val simplifiedRight = right.simplify()

    return when {
        simplifiedLeft.isNever() -> simplifiedRight
        simplifiedRight.isNever() -> simplifiedLeft
        simplifiedLeft.isAlways() -> simplifiedRight.negate()
        simplifiedRight.isAlways() -> simplifiedLeft.negate()
        simplifiedLeft == simplifiedRight -> Never
        simplifiedLeft == simplifiedRight.negate() -> Always
        simplifiedLeft == left && simplifiedRight == right -> this
        else -> ExclusiveDisjunction(simplifiedLeft, simplifiedRight)
    }
}

// Time: best O(1), average O(1), worst O(s); memory: O(1).
private fun <T, U> Implication<T, U>.simplify(): Predicate<T, U> {
    val simplifiedAntecedent = antecedent.simplify()
    val simplifiedConsequent = consequent.simplify()

    return when {
        simplifiedAntecedent.isNever() -> Always
        simplifiedConsequent.isAlways() -> Always
        simplifiedAntecedent.isAlways() -> simplifiedConsequent
        simplifiedConsequent.isNever() -> simplifiedAntecedent.negate()
        simplifiedAntecedent == simplifiedConsequent -> Always
        simplifiedAntecedent == antecedent && simplifiedConsequent == consequent -> this
        else -> Implication(simplifiedAntecedent, simplifiedConsequent)
    }
}

// Time: best O(1), average O(1), worst O(s); memory: O(1).
private fun <T, U> Equivalence<T, U>.simplify(): Predicate<T, U> {
    val simplifiedLeft = left.simplify()
    val simplifiedRight = right.simplify()

    return when {
        simplifiedLeft.isAlways() -> simplifiedRight
        simplifiedRight.isAlways() -> simplifiedLeft
        simplifiedLeft.isNever() -> simplifiedRight.negate()
        simplifiedRight.isNever() -> simplifiedLeft.negate()
        simplifiedLeft == simplifiedRight -> Always
        simplifiedLeft == simplifiedRight.negate() -> Never
        simplifiedLeft == left && simplifiedRight == right -> this
        else -> Equivalence(simplifiedLeft, simplifiedRight)
    }
}

// Time: best O(1), average O(1), worst O(s); memory: O(1).
private fun <T, U> Negation<T, U>.simplify(): Predicate<T, U> {
    val simplified = operand.simplify().negate()

    return when (simplified) {
        this -> this
        else -> simplified
    }
}

// Time: best O(1), average O(1), worst O(s); memory: O(1).
private fun <T, U> NamedPredicate<T, U>.simplify(): Predicate<T, U> {
    val simplified = predicate.simplify()

    return when (simplified) {
        predicate -> this
        else -> NamedPredicate(name, simplified)
    }
}

// Time: best O(1), average O(k * m), worst O(k^2 * m); memory: best O(1), worst O(k).
private fun <T, U> conjoin(simplifiedOperands: Sequence<Predicate<T, U>>): Predicate<T, U> {
    val uniqueOperands = mutableSetOf<Predicate<T, U>>()

    for (predicate in simplifiedOperands) {
        when (predicate) {
            Never -> return Never
            Always -> Unit
            is Conjunction -> uniqueOperands.addAll(predicate.operands)
            else -> uniqueOperands.add(predicate)
        }
    }

    return when {
        uniqueOperands.hasComplementaryPair() -> {
            Never
        }
        else -> {
            uniqueOperands
                .reduceDisjunctions()
                .let { remaining -> Predicate.allOf(remaining) }
        }
    }
}

// Time: best O(1), average O(k * m), worst O(k^2 * m); memory: best O(1), worst O(k).
private fun <T, U> disjoin(simplifiedOperands: Sequence<Predicate<T, U>>): Predicate<T, U> {
    val uniqueOperands = mutableSetOf<Predicate<T, U>>()

    for (predicate in simplifiedOperands) {
        when (predicate) {
            Always -> return Always
            Never -> Unit
            is Disjunction -> uniqueOperands.addAll(predicate.operands)
            else -> uniqueOperands.add(predicate)
        }
    }

    return when {
        uniqueOperands.hasComplementaryPair() -> {
            Always
        }
        else -> {
            uniqueOperands
                .reduceConjunctions()
                .let { remaining -> Predicate.anyOf(remaining) }
        }
    }
}

// Time: best O(k), average O(k * m), worst O(k^2 * m); memory: O(k).
private fun <T, U> Set<Predicate<T, U>>.reduceDisjunctions() = filterNot(::overlapsDisjunction)

// Time: best O(k), average O(k * m), worst O(k^2 * m); memory: O(k).
private fun <T, U> Set<Predicate<T, U>>.reduceConjunctions() = filterNot(::overlapsConjunction)

// Time: best O(1), average O(m), worst O(m); memory: O(1).
private fun Set<Predicate<*, *>>.overlapsDisjunction(predicate: Predicate<*, *>) = when (predicate) {
    is Disjunction -> predicate.operands.any(::contains)
    else -> false
}

// Time: best O(1), average O(m), worst O(m); memory: O(1).
private fun Set<Predicate<*, *>>.overlapsConjunction(predicate: Predicate<*, *>) = when (predicate) {
    is Conjunction -> predicate.operands.any(::contains)
    else -> false
}

// Time: best O(1), average O(1), worst O(1); memory: O(1).
private fun <T, U> Predicate<T, U>.negate(): Predicate<T, U> = when (this) {
    Always -> Never
    Never -> Always
    is Negation -> operand
    is ExclusiveDisjunction -> Equivalence(left, right)
    is Equivalence -> ExclusiveDisjunction(left, right)
    else -> Negation(this)
}

// Time: best O(1), average O(k), worst O(k^2); memory: best O(1), worst O(k).
private fun <T, U> Set<Predicate<T, U>>.hasComplementaryPair() = any { operand ->
    operand.negate() in this
}
