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
 * - v: values of the leaves merged into oneOf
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

    for (operand in simplifiedOperands) {
        when (operand) {
            Never -> return Never
            Always -> Unit
            is Conjunction -> uniqueOperands.addAll(operand.operands)
            else -> uniqueOperands.add(operand)
        }
    }

    val foldedOperands = uniqueOperands
        .let { operands -> mergeIntoOneOf(operands, Set<Any?>::intersect) }
        .let { operands -> combineProjectionsBySelector(operands) { inner -> conjoin(inner.asSequence()) } }

    return when {
        foldedOperands.size < uniqueOperands.size -> conjoin(foldedOperands.asSequence())
        uniqueOperands.hasComplementaryPair() -> Never
        else -> reduceDisjunctions(uniqueOperands).let { remaining -> Predicate.allOf(remaining) }
    }
}

// Time: best O(1), average O(k * m), worst O(k^2 * m); memory: best O(1), worst O(k).
private fun <T> disjoin(simplifiedOperands: Sequence<Predicate<T>>): Predicate<T> {
    val uniqueOperands = mutableSetOf<Predicate<T>>()

    for (operand in simplifiedOperands) {
        when (operand) {
            Always -> return Always
            Never -> Unit
            is Disjunction -> uniqueOperands.addAll(operand.operands)
            else -> uniqueOperands.add(operand)
        }
    }

    val foldedOperands = uniqueOperands
        .let { operands -> mergeIntoOneOf(operands, Set<Any?>::union) }
        .let { operands -> combineProjectionsBySelector(operands) { inner -> disjoin(inner.asSequence()) } }

    return when {
        foldedOperands.size < uniqueOperands.size -> disjoin(foldedOperands.asSequence())
        uniqueOperands.hasComplementaryPair() -> Always
        else -> reduceConjunctions(uniqueOperands).let { remaining -> Predicate.anyOf(remaining) }
    }
}

// Time: best O(k), average O(k * m), worst O(k^2 * m); memory: O(k).
private fun <T> reduceDisjunctions(operands: Set<Predicate<T>>) = operands.filterNot { operand ->
    operand.isRedundantDisjunction(operands)
}

// Time: best O(k), average O(k * m), worst O(k^2 * m); memory: O(k).
private fun <T> reduceConjunctions(operands: Set<Predicate<T>>) = operands.filterNot { operand ->
    operand.isRedundantConjunction(operands)
}

// Time: best O(1), average O(m), worst O(k * m); memory: O(1).
private fun Predicate<*>.isRedundantDisjunction(conjunctionOperands: Set<Predicate<*>>) = when (this) {
    is Disjunction -> operands.any(conjunctionOperands::contains)
    else -> false
}

// Time: best O(1), average O(m), worst O(k * m); memory: O(1).
private fun Predicate<*>.isRedundantConjunction(disjunctionOperands: Set<Predicate<*>>) = when (this) {
    is Conjunction -> operands.any(disjunctionOperands::contains)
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

// Time: best O(k), average O(k + v), worst O(k + v^2); memory: best O(k), worst O(k + v).
private fun <T> mergeIntoOneOf(
    operands: Collection<Predicate<T>>,
    combine: (Set<Any?>, Set<Any?>) -> Set<Any?>,
): List<Predicate<T>> {
    val candidates = operands.filter(Predicate<T>::isExpressibleAsOneOf)

    return when {
        candidates.size < 2 -> operands.toList()
        else -> replaceWithOneOf(operands, candidates, combine)
    }
}

// Time: best O(k + v), average O(k + v), worst O(k + v^2); memory: O(k + v).
private fun <T> replaceWithOneOf(
    operands: Collection<Predicate<T>>,
    candidates: List<Predicate<T>>,
    combine: (Set<Any?>, Set<Any?>) -> Set<Any?>,
): List<Predicate<T>> {
    val oneOf = candidates
        .map(Predicate<T>::toOneOfValues)
        .reduce(combine)
        .let { values -> Predicate.oneOf(values) }

    return operands.mapNotNull { operand ->
        when {
            operand === candidates.first() -> oneOf
            operand.isExpressibleAsOneOf() -> null
            else -> operand
        }
    }
}

// Time: best O(k), average O(k), worst O(k^2); memory: O(k).
private fun <T> combineProjectionsBySelector(
    operands: List<Predicate<T>>,
    join: (List<Predicate<Any?>>) -> Predicate<Any?>,
): List<Predicate<T>> {
    val projectionsBySelector = operands
        .filterIsInstance<Projection<*, *>>()
        .groupBy(Projection<*, *>::selector)

    return operands.mapNotNull { operand -> operand.combineWithSameSelector(projectionsBySelector, join) }
}

// Time: best O(1), average O(1), worst O(k); memory: O(1).
private fun <T> Predicate<T>.combineWithSameSelector(
    projectionsBySelector: Map<out Function<*>, List<Projection<*, *>>>,
    join: (List<Predicate<Any?>>) -> Predicate<Any?>,
): Predicate<T>? {
    val sameSelector = (this as? Projection<*, *>)?.let { projection -> projectionsBySelector[projection.selector] }

    return when {
        sameSelector == null -> this
        sameSelector.size == 1 -> this
        this === sameSelector.first() -> combineProjections(sameSelector, join)
        else -> null
    }
}

// Time: best O(g), average O(g), worst O(g); memory: O(g).
@Suppress("UNCHECKED_CAST")
private fun <T> combineProjections(
    projections: List<Projection<*, *>>,
    join: (List<Predicate<Any?>>) -> Predicate<Any?>,
): Predicate<T> {
    val typedProjections = projections as List<Projection<T, Any?>>
    val combined = typedProjections
        .map(Projection<T, Any?>::predicate)
        .let(join)

    return when (combined) {
        Always -> Always
        Never -> Never
        else -> Projection(combined, typedProjections.first().selector)
    }
}

// Time: best O(1), average O(1), worst O(1); memory: O(1).
private fun Predicate<*>.isExpressibleAsOneOf() = when (this) {
    IsNull -> true
    is Equality -> true
    is Membership -> true
    else -> false
}

// Time: best O(1), average O(1), worst O(1); memory: O(1).
private fun Predicate<*>.toOneOfValues(): Set<Any?> = when (this) {
    IsNull -> setOf(null)
    is Equality -> setOf(value)
    is Membership -> values
    else -> emptySet()
}
