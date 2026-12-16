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
 * - v: members of the memberships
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
    val simplifiedOperand = operand.simplify()

    return simplifiedOperand.resolveOpposite()
        ?: when (simplifiedOperand) {
            operand -> this
            else -> Negation(simplifiedOperand)
        }
}

// Time: best O(1), average O(1), worst O(s); memory: O(1).
private fun <T, R> Projection<T, R>.simplify(): Predicate<T> = when (val simplifiedPredicate = predicate.simplify()) {
    Always -> Always
    Never -> Never
    predicate -> this
    else -> Projection(simplifiedPredicate, selector)
}

// Time: best O(1), average O(1), worst O(s); memory: O(1).
private fun <T> NamedPredicate<T>.simplify(): Predicate<T> = when (val simplifiedPredicate = predicate.simplify()) {
    predicate -> this
    else -> NamedPredicate(name, simplifiedPredicate)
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
        .let { operands -> foldMemberships(operands, Set<Any?>::intersect) }
        .let { operands -> factorProjections(operands) { inner -> conjoin(inner.asSequence()) } }

    return when {
        foldedOperands.size < uniqueOperands.size -> conjoin(foldedOperands.asSequence())
        uniqueOperands.hasComplementaryPair() -> Never
        else -> removeAbsorbedDisjunctions(uniqueOperands).let { remaining -> Predicate.allOf(remaining) }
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
        .let { operands -> foldMemberships(operands, Set<Any?>::union) }
        .let { operands -> factorProjections(operands) { inner -> disjoin(inner.asSequence()) } }

    return when {
        foldedOperands.size < uniqueOperands.size -> disjoin(foldedOperands.asSequence())
        uniqueOperands.hasComplementaryPair() -> Always
        else -> removeAbsorbedConjunctions(uniqueOperands).let { remaining -> Predicate.anyOf(remaining) }
    }
}

// Time: best O(k), average O(k * m), worst O(k^2 * m); memory: O(k).
private fun <T> removeAbsorbedDisjunctions(operands: Set<Predicate<T>>) = operands.filterNot { operand ->
    operand.isAbsorbedDisjunction(operands)
}

// Time: best O(k), average O(k * m), worst O(k^2 * m); memory: O(k).
private fun <T> removeAbsorbedConjunctions(operands: Set<Predicate<T>>) = operands.filterNot { operand ->
    operand.isAbsorbedConjunction(operands)
}

// Time: best O(1), average O(m), worst O(k * m); memory: O(1).
private fun Predicate<*>.isAbsorbedDisjunction(siblings: Set<Predicate<*>>) = when (this) {
    is Disjunction -> operands.any(siblings::contains)
    else -> false
}

// Time: best O(1), average O(m), worst O(k * m); memory: O(1).
private fun Predicate<*>.isAbsorbedConjunction(siblings: Set<Predicate<*>>) = when (this) {
    is Conjunction -> operands.any(siblings::contains)
    else -> false
}

// Time: best O(1), average O(1), worst O(1); memory: O(1).
private fun <T> Predicate<T>.negate() = resolveOpposite() ?: Negation(this)

// Time: best O(1), average O(1), worst O(1); memory: O(1).
private fun <T> Predicate<T>.resolveOpposite(): Predicate<T>? = when (this) {
    Always -> Never
    Never -> Always
    IsNull -> IsNotNull
    IsNotNull -> IsNull
    is Negation -> operand
    is ExclusiveDisjunction -> Equivalence(left, right)
    is Equivalence -> ExclusiveDisjunction(left, right)
    else -> null
}

// Time: best O(1), average O(k), worst O(k^2); memory: best O(1), worst O(k).
private fun <T> Set<Predicate<T>>.hasComplementaryPair() = any { operand ->
    operand.negate() in this
}

// Time: best O(k), average O(k + v), worst O(k + v^2); memory: best O(k), worst O(k + v).
private fun <T> foldMemberships(
    operands: Collection<Predicate<T>>,
    combine: (Set<Any?>, Set<Any?>) -> Set<Any?>,
): List<Predicate<T>> {
    val memberships = operands.filter(Predicate<T>::isMembership)

    return when {
        memberships.size < 2 -> operands.toList()
        else -> buildMembership(memberships, combine).let { membership ->
            replaceMemberships(operands, memberships.first(), membership)
        }
    }
}

// Time: best O(v), average O(v), worst O(v^2); memory: O(v).
private fun <T> buildMembership(
    memberships: List<Predicate<T>>,
    combine: (Set<Any?>, Set<Any?>) -> Set<Any?>,
): Predicate<T> = memberships
    .map(Predicate<T>::toMembers)
    .reduce(combine)
    .let { members -> Predicate.oneOf(members) }

// Time: best O(k), average O(k), worst O(k); memory: O(k).
private fun <T> replaceMemberships(
    operands: Collection<Predicate<T>>,
    first: Predicate<T>,
    membership: Predicate<T>,
) = operands.mapNotNull { operand ->
    when {
        operand === first -> membership
        operand.isMembership() -> null
        else -> operand
    }
}

// Time: best O(k), average O(k), worst O(k^2); memory: best O(1), worst O(k).
private fun <T> factorProjections(
    operands: List<Predicate<T>>,
    join: (List<Predicate<Any?>>) -> Predicate<Any?>,
): List<Predicate<T>> {
    val groups = operands
        .filterIsInstance<Projection<*, *>>()
        .groupBy(Projection<*, *>::selector)
        .filterValues { projections -> projections.size > 1 }

    return when {
        groups.isEmpty() -> operands
        else -> operands.mapNotNull { operand -> replaceProjection(operand, groups, join) }
    }
}

// Time: best O(1), average O(1), worst O(k); memory: O(1).
private fun <T> replaceProjection(
    operand: Predicate<T>,
    groups: Map<out Function<*>, List<Projection<*, *>>>,
    join: (List<Predicate<Any?>>) -> Predicate<Any?>,
): Predicate<T>? {
    val projections = (operand as? Projection<*, *>)?.let { projection -> groups[projection.selector] }

    return when {
        projections == null -> operand
        operand === projections.first() -> factorOutSelector(projections, join)
        else -> null
    }
}

// Time: best O(g), average O(g), worst O(g); memory: O(g).
@Suppress("UNCHECKED_CAST")
private fun <T> factorOutSelector(
    projections: List<Projection<*, *>>,
    join: (List<Predicate<Any?>>) -> Predicate<Any?>,
): Predicate<T> {
    val typedProjections = projections as List<Projection<T, Any?>>
    val joined = typedProjections
        .map(Projection<T, Any?>::predicate)
        .let(join)

    return when (joined) {
        Always -> Always
        Never -> Never
        else -> Projection(joined, typedProjections.first().selector)
    }
}

// Time: best O(1), average O(1), worst O(1); memory: O(1).
private fun Predicate<*>.isMembership() = when (this) {
    IsNull -> true
    is Equality -> true
    is Membership -> true
    else -> false
}

// Time: best O(1), average O(1), worst O(1); memory: O(1).
private fun Predicate<*>.toMembers(): Set<Any?> = when (this) {
    IsNull -> setOf(null)
    is Equality -> setOf(value)
    is Membership -> values
    else -> emptySet()
}
