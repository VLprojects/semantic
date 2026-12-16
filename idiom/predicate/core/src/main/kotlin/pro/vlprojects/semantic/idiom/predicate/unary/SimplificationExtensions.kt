package pro.vlprojects.semantic.idiom.predicate.unary

import pro.vlprojects.semantic.idiom.predicate.unary.composite.CompositePredicate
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

// Complexity: n nodes of the tree, k operands of a join, m operands of a nested join, s nodes of an operand,
// v values of the leaves, g projections of one property.

// Time: best O(1), average O(n), worst O(n^2); memory: best O(1), worst O(n).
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

// Time: best O(1), average O(k * m), worst O(k^2 * m); memory: best O(1), worst O(k).
private fun <T> Conjunction<T>.simplify() = operands
    .asSequence()
    .map { operand -> operand.simplify() }
    .let { simplified -> conjoin(simplified, this) }

// Time: best O(1), average O(k * m), worst O(k^2 * m); memory: best O(1), worst O(k).
private fun <T> Disjunction<T>.simplify() = operands
    .asSequence()
    .map { operand -> operand.simplify() }
    .let { simplified -> disjoin(simplified, this) }

// Time: best O(1), average O(1), worst O(s); memory: O(1).
private fun <T> ExclusiveDisjunction<T>.simplify(): Predicate<T> {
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
private fun <T> Implication<T>.simplify(): Predicate<T> {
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
private fun <T> Equivalence<T>.simplify(): Predicate<T> {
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
private fun <T> Negation<T>.simplify(): Predicate<T> {
    val simplified = operand.simplify()

    return simplified.negate { plain ->
        when {
            plain === operand -> this
            else -> Negation(plain)
        }
    }
}

// Time: best O(1), average O(1), worst O(1); memory: O(1).
private fun <T, R> Projection<T, R>.simplify(): Predicate<T> {
    val simplified = predicate.simplify()

    return when {
        simplified.isAlways() -> Always
        simplified.isNever() -> Never
        simplified === predicate -> this
        else -> Projection(simplified, selector)
    }
}

// Time: best O(1), average O(1), worst O(1); memory: O(1).
private fun <T> NamedPredicate<T>.simplify(): Predicate<T> {
    val simplified = predicate.simplify()

    return when {
        simplified === predicate -> this
        else -> NamedPredicate(name, simplified)
    }
}

// Time: best O(1), average O(k * m), worst O(k^2 * m); memory: best O(1), worst O(k).
private fun <T> conjoin(operands: Sequence<Predicate<T>>, original: Conjunction<T>?): Predicate<T> {
    val distinct = mutableSetOf<Predicate<T>>()

    for (operand in operands) {
        when (operand) {
            Never -> return Never
            Always -> Unit
            is Conjunction -> distinct.addAll(operand.operands)
            else -> distinct.add(operand)
        }
    }

    val merged = distinct
        .let { candidates -> mergeValues(candidates, Set<Any?>::intersect) }
        .let { candidates -> mergeProjections(candidates) { inner -> conjoin(inner.asSequence(), null) } }

    return when {
        merged.size < distinct.size -> conjoin(merged.asSequence(), null)
        hasComplement(distinct) -> Never
        else -> absorbDisjunctions(distinct).let { remaining ->
            rebuild(remaining, original) { joined -> Predicate.allOf(joined) }
        }
    }
}

// Time: best O(1), average O(k * m), worst O(k^2 * m); memory: best O(1), worst O(k).
private fun <T> disjoin(operands: Sequence<Predicate<T>>, original: Disjunction<T>?): Predicate<T> {
    val distinct = mutableSetOf<Predicate<T>>()

    for (operand in operands) {
        when (operand) {
            Always -> return Always
            Never -> Unit
            is Disjunction -> distinct.addAll(operand.operands)
            else -> distinct.add(operand)
        }
    }

    val merged = distinct
        .let { candidates -> mergeValues(candidates, Set<Any?>::union) }
        .let { candidates -> mergeProjections(candidates) { inner -> disjoin(inner.asSequence(), null) } }

    return when {
        merged.size < distinct.size -> disjoin(merged.asSequence(), null)
        hasComplement(distinct) -> Always
        else -> absorbConjunctions(distinct).let { remaining ->
            rebuild(remaining, original) { joined -> Predicate.anyOf(joined) }
        }
    }
}

// Time: best O(k), average O(k * m), worst O(k^2 * m); memory: O(k).
private fun <T> absorbDisjunctions(operands: Set<Predicate<T>>) = operands.filterNot { operand ->
    operand is Disjunction && operand.operands.any(operands::contains)
}

// Time: best O(k), average O(k * m), worst O(k^2 * m); memory: O(k).
private fun <T> absorbConjunctions(operands: Set<Predicate<T>>) = operands.filterNot { operand ->
    operand is Conjunction && operand.operands.any(operands::contains)
}

// Time: best O(k), average O(k), worst O(k); memory: best O(1), worst O(k).
private fun <T> rebuild(
    operands: List<Predicate<T>>,
    original: CompositePredicate<T>?,
    build: (List<Predicate<T>>) -> Predicate<T>,
): Predicate<T> = when {
    original == null -> build(operands)
    isSame(operands, original.operands) -> original
    else -> build(operands)
}

// Time: best O(1), average O(k), worst O(k); memory: O(1).
private fun isSame(operands: List<Predicate<*>>, original: List<Predicate<*>>) = when {
    operands.size != original.size -> false
    else -> operands.indices.all { index -> operands[index] === original[index] }
}

// Time: best O(1), average O(1), worst O(1); memory: O(1).
private fun <T> Predicate<T>.negate(
    wrap: (Predicate<T>) -> Predicate<T> = { plain -> Negation(plain) },
): Predicate<T> = when (this) {
    Always -> Never
    Never -> Always
    IsNull -> IsNotNull
    IsNotNull -> IsNull
    is Negation -> operand
    is ExclusiveDisjunction -> Equivalence(left, right)
    is Equivalence -> ExclusiveDisjunction(left, right)
    else -> wrap(this)
}

// Time: best O(1), average O(k), worst O(k^2); memory: best O(1), worst O(k).
private fun <T> hasComplement(operands: Set<Predicate<T>>) = operands.any { operand ->
    operand.negate() in operands
}

// Time: best O(k), average O(k + v), worst O(k + v^2); memory: best O(k), worst O(k + v).
private fun <T> mergeValues(
    operands: Collection<Predicate<T>>,
    combine: (Set<Any?>, Set<Any?>) -> Set<Any?>,
): List<Predicate<T>> {
    val leaves = operands.filter { operand -> operand.hasValues() }

    return when {
        leaves.size < 2 -> operands.toList()
        else -> combineValues(leaves, combine).let { merged -> placeValues(operands, leaves.first(), merged) }
    }
}

// Time: best O(v), average O(v), worst O(v^2); memory: O(v).
private fun <T> combineValues(
    leaves: List<Predicate<T>>,
    combine: (Set<Any?>, Set<Any?>) -> Set<Any?>,
): Predicate<T> = leaves
    .map { leaf -> leaf.toValues() }
    .reduce(combine)
    .let { values -> Predicate.oneOf(values) }

// Time: best O(k), average O(k), worst O(k); memory: O(k).
private fun <T> placeValues(
    operands: Collection<Predicate<T>>,
    first: Predicate<T>,
    merged: Predicate<T>,
) = operands.mapNotNull { operand ->
    when {
        operand === first -> merged
        operand.hasValues() -> null
        else -> operand
    }
}

// Time: best O(k), average O(k), worst O(k^2); memory: best O(1), worst O(k).
private fun <T> mergeProjections(
    operands: List<Predicate<T>>,
    join: (List<Predicate<Any?>>) -> Predicate<Any?>,
): List<Predicate<T>> {
    val groups = operands
        .filterIsInstance<Projection<*, *>>()
        .groupBy { projection -> projection.selector }
        .filterValues { group -> group.size > 1 }

    return when {
        groups.isEmpty() -> operands
        else -> operands.mapNotNull { operand -> placeProjection(operand, groups, join) }
    }
}

// Time: best O(1), average O(1), worst O(k); memory: O(1).
private fun <T> placeProjection(
    operand: Predicate<T>,
    groups: Map<out Function<*>, List<Projection<*, *>>>,
    join: (List<Predicate<Any?>>) -> Predicate<Any?>,
): Predicate<T>? {
    val group = (operand as? Projection<*, *>)?.let { projection -> groups[projection.selector] }

    return when {
        group == null -> operand
        operand === group.first() -> joinProjections(group, join)
        else -> null
    }
}

// Time: best O(g), average O(g), worst O(g); memory: O(g).
@Suppress("UNCHECKED_CAST")
private fun <T> joinProjections(
    group: List<Projection<*, *>>,
    join: (List<Predicate<Any?>>) -> Predicate<Any?>,
): Predicate<T> {
    val projections = group as List<Projection<T, Any?>>
    val joined = projections
        .map { projection -> projection.predicate }
        .let(join)

    return when {
        joined.isAlways() -> Always
        joined.isNever() -> Never
        else -> Projection(joined, projections.first().selector)
    }
}

// Time: best O(1), average O(1), worst O(1); memory: O(1).
private fun Predicate<*>.hasValues() = when (this) {
    IsNull -> true
    is Equality -> true
    is Membership -> true
    else -> false
}

// Time: best O(1), average O(1), worst O(1); memory: O(1).
private fun Predicate<*>.toValues(): Set<Any?> = when (this) {
    IsNull -> setOf(null)
    is Equality -> setOf(value)
    is Membership -> values
    else -> emptySet()
}
