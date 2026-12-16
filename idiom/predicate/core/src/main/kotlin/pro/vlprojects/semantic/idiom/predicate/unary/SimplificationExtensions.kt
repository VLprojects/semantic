package pro.vlprojects.semantic.idiom.predicate.unary

import pro.vlprojects.semantic.idiom.predicate.unary.composite.Conjunction
import pro.vlprojects.semantic.idiom.predicate.unary.composite.Disjunction
import pro.vlprojects.semantic.idiom.predicate.unary.composite.Equivalence
import pro.vlprojects.semantic.idiom.predicate.unary.composite.ExclusiveDisjunction
import pro.vlprojects.semantic.idiom.predicate.unary.composite.Implication
import pro.vlprojects.semantic.idiom.predicate.unary.composite.Negation
import pro.vlprojects.semantic.idiom.predicate.unary.decorated.NamedPredicate
import pro.vlprojects.semantic.idiom.predicate.unary.decorated.Projection
import pro.vlprojects.semantic.idiom.predicate.unary.standard.Always
import pro.vlprojects.semantic.idiom.predicate.unary.standard.Equality
import pro.vlprojects.semantic.idiom.predicate.unary.standard.IsNotNull
import pro.vlprojects.semantic.idiom.predicate.unary.standard.IsNull
import pro.vlprojects.semantic.idiom.predicate.unary.standard.Membership
import pro.vlprojects.semantic.idiom.predicate.unary.standard.Never

/**
 * Time: best O(1), average O(n), worst O(n^2); memory: best O(1), worst O(n).
 *
 * - n: nodes of the tree
 * - k: operands of a join
 * - m: operands of a nested join
 * - s: nodes of an operand
 * - v: values merged into oneOf
 * - g: projections of one selector
 */
public fun <T> Predicate<T>.simplify(): Predicate<T> = when (this) {
    is Conjunction -> simplify()
    is Disjunction -> simplify()
    is ExclusiveDisjunction -> simplify()
    is Implication -> simplify()
    is Equivalence -> simplify()
    is Negation -> simplify()
    is Projection<T, *> -> simplify()
    is NamedPredicate -> simplify()
    else -> this
}

// Time: best O(1), average O(k * m), worst O(k^2 * m); memory: O(k).
private fun <T> Conjunction<T>.simplify(): Predicate<T> {
    val simplified = operands
        .asSequence()
        .map(Predicate<T>::simplify)
        .let(::conjoin)

    return when (simplified) {
        this -> this
        else -> simplified
    }
}

// Time: best O(1), average O(k * m), worst O(k^2 * m); memory: O(k).
private fun <T> Disjunction<T>.simplify(): Predicate<T> {
    val simplified = operands
        .asSequence()
        .map(Predicate<T>::simplify)
        .let(::disjoin)

    return when (simplified) {
        this -> this
        else -> simplified
    }
}

// Time: best O(1), average O(1), worst O(s); memory: O(1).
private fun <T> ExclusiveDisjunction<T>.simplify(): Predicate<T> {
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
private fun <T> Implication<T>.simplify(): Predicate<T> {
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
private fun <T> Equivalence<T>.simplify(): Predicate<T> {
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
private fun <T> Negation<T>.simplify(): Predicate<T> {
    val simplified = operand.simplify().negate()

    return when (simplified) {
        this -> this
        else -> simplified
    }
}

// Time: best O(1), average O(1), worst O(s); memory: O(1).
private fun <T, R> Projection<T, R>.simplify(): Predicate<T> {
    val simplified = predicate.simplify()

    return when {
        simplified.isAlways() -> Always
        simplified.isNever() -> Never
        simplified == predicate -> this
        else -> Projection(simplified, selector)
    }
}

// Time: best O(1), average O(1), worst O(s); memory: O(1).
private fun <T> NamedPredicate<T>.simplify(): Predicate<T> {
    val simplified = predicate.simplify()

    return when (simplified) {
        predicate -> this
        else -> NamedPredicate(name, simplified)
    }
}

// Time: best O(1), average O(k * m), worst O(k^2 * m); memory: best O(1), worst O(k).
private fun <T> conjoin(simplifiedOperands: Sequence<Predicate<T>>): Predicate<T> {
    val uniqueOperands = mutableSetOf<Predicate<T>>()

    for (predicate in simplifiedOperands) {
        when (predicate) {
            Never -> return Never
            Always -> Unit
            is Conjunction -> uniqueOperands.addAll(predicate.operands)
            else -> uniqueOperands.add(predicate)
        }
    }

    val merged = uniqueOperands
        .mergeOneOf(Set<Any?>::intersect)
        .mergeProjections(::conjoin)

    return when {
        merged.size < uniqueOperands.size -> {
            conjoin(merged.asSequence())
        }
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
private fun <T> disjoin(simplifiedOperands: Sequence<Predicate<T>>): Predicate<T> {
    val uniqueOperands = mutableSetOf<Predicate<T>>()

    for (predicate in simplifiedOperands) {
        when (predicate) {
            Always -> return Always
            Never -> Unit
            is Disjunction -> uniqueOperands.addAll(predicate.operands)
            else -> uniqueOperands.add(predicate)
        }
    }

    val merged = uniqueOperands
        .mergeOneOf(Set<Any?>::union)
        .mergeProjections(::disjoin)

    return when {
        merged.size < uniqueOperands.size -> {
            disjoin(merged.asSequence())
        }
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
private fun <T> Set<Predicate<T>>.reduceDisjunctions() = filterNot(::overlapsDisjunction)

// Time: best O(k), average O(k * m), worst O(k^2 * m); memory: O(k).
private fun <T> Set<Predicate<T>>.reduceConjunctions() = filterNot(::overlapsConjunction)

// Time: best O(1), average O(m), worst O(m); memory: O(1).
private fun Set<Predicate<*>>.overlapsDisjunction(predicate: Predicate<*>) = when (predicate) {
    is Disjunction -> predicate.operands.any(::contains)
    else -> false
}

// Time: best O(1), average O(m), worst O(m); memory: O(1).
private fun Set<Predicate<*>>.overlapsConjunction(predicate: Predicate<*>) = when (predicate) {
    is Conjunction -> predicate.operands.any(::contains)
    else -> false
}

// Time: best O(1), average O(1), worst O(1); memory: O(1).
private fun <T> Predicate<T>.negate(): Predicate<T> = when (this) {
    Always -> Never
    Never -> Always
    IsNull -> IsNotNull
    IsNotNull -> IsNull
    is Negation -> operand
    is ExclusiveDisjunction -> Equivalence(left, right)
    is Equivalence -> ExclusiveDisjunction(left, right)
    else -> Negation(this)
}

// Time: best O(1), average O(k), worst O(k^2); memory: best O(1), worst O(k).
private fun <T> Set<Predicate<T>>.hasComplementaryPair() = any { operand ->
    operand.negate() in this
}

// Time: best O(k), average O(k + v), worst O(k + v^2); memory: O(k + v).
private fun <T> Collection<Predicate<T>>.mergeOneOf(
    operation: (Set<Any?>, Set<Any?>) -> Set<Any?>,
): List<Predicate<T>> {
    val (oneOfs, others) = partition(Predicate<T>::isOneOf)

    return when {
        oneOfs.size < 2 -> toList()
        else -> others + oneOfs.combine(operation)
    }
}

// Time: best O(v), average O(v), worst O(v^2); memory: O(v).
private fun <T> List<Predicate<T>>.combine(
    operation: (Set<Any?>, Set<Any?>) -> Set<Any?>,
): Predicate<T> = this
    .map(Predicate<T>::acceptedValues)
    .reduce(operation)
    .let { values -> Predicate.oneOf(values) }

// Time: best O(k), average O(k), worst O(k); memory: O(k).
private fun <T> Collection<Predicate<T>>.mergeProjections(
    join: (Sequence<Predicate<Any?>>) -> Predicate<Any?>,
): List<Predicate<T>> {
    val others = filterNot { operand -> operand is Projection<*, *> }
    val merged = this
        .filterIsInstance<Projection<T, Any?>>()
        .groupBy(Projection<T, Any?>::selector)
        .values
        .map { projections -> projections.combine(join) }

    return others + merged
}

// Time: best O(g), average O(g), worst O(g); memory: O(g).
private fun <T> List<Projection<T, Any?>>.combine(
    join: (Sequence<Predicate<Any?>>) -> Predicate<Any?>,
): Predicate<T> {
    val combined = this
        .asSequence()
        .map(Projection<T, Any?>::predicate)
        .let(join)

    return when (combined) {
        Always -> Always
        Never -> Never
        else -> Projection(combined, first().selector)
    }
}

// Time: best O(1), average O(1), worst O(1); memory: O(1).
private fun Predicate<*>.isOneOf() = when (this) {
    IsNull -> true
    is Equality -> true
    is Membership -> true
    else -> false
}

// Time: best O(1), average O(1), worst O(1); memory: O(1).
private val Predicate<*>.acceptedValues: Set<Any?>
    get() = when (this) {
        IsNull -> setOf(null)
        is Equality -> setOf(value)
        is Membership -> values
        else -> emptySet()
    }
