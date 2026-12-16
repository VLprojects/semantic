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

// Rewrites a predicate bottom up by the laws of logic, as RexSimplify of Calcite rewrites a condition.
internal object PredicateSimplifier {

    // Time best O(1) for a leaf, average O(n) for n nodes, worst O(n^2) on hash collisions; memory O(depth) of stack.
    fun <T> simplify(predicate: Predicate<T>): Predicate<T> = when (predicate) {
        is Conjunction -> simplify(predicate)
        is Disjunction -> simplify(predicate)
        is ExclusiveDisjunction -> simplify(predicate)
        is Implication -> simplify(predicate)
        is Equivalence -> simplify(predicate)
        is Negation -> simplify(predicate)
        is Projection<T, *> -> simplify(predicate)
        is NamedPredicate -> simplify(predicate)
        else -> predicate
    }

    // Time and memory of the join below: the operands are simplified lazily, with no list of their own.
    private fun <T> simplify(predicate: Conjunction<T>) = predicate
        .operands
        .asSequence()
        .map(::simplify)
        .let { operands -> conjoin(operands, predicate) }

    // Time and memory of the join below: the operands are simplified lazily, with no list of their own.
    private fun <T> simplify(predicate: Disjunction<T>) = predicate
        .operands
        .asSequence()
        .map(::simplify)
        .let { operands -> disjoin(operands, predicate) }

    // Time best O(1) on an absorbing constant, average O(k + k * m), worst O(k^2 + k * m) on hash collisions; memory O(k).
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
            .let { operands -> mergeValues(operands, Set<Any?>::intersect) }
            .let { operands -> mergeProjections(operands) { inner -> conjoin(inner.asSequence(), null) } }

        return when {
            merged.size < distinct.size -> conjoin(merged.asSequence(), null)

            hasComplement(distinct) -> Never

            else -> absorbDisjunctions(distinct).let { remaining ->
                rebuild(remaining, original) { joined -> Predicate.allOf(joined) }
            }
        }
    }

    // Time best O(1) on an absorbing constant, average O(k + k * m), worst O(k^2 + k * m) on hash collisions; memory O(k).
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
            .let { operands -> mergeValues(operands, Set<Any?>::union) }
            .let { operands -> mergeProjections(operands) { inner -> disjoin(inner.asSequence(), null) } }

        return when {
            merged.size < distinct.size -> disjoin(merged.asSequence(), null)

            hasComplement(distinct) -> Always

            else -> absorbConjunctions(distinct).let { remaining ->
                rebuild(remaining, original) { joined -> Predicate.anyOf(joined) }
            }
        }
    }

    // Time best O(k) with no nested join, average O(k * m), worst O(k^2 * m) on hash collisions; memory O(k).
    private fun <T> absorbDisjunctions(operands: Set<Predicate<T>>) = operands.filterNot { operand ->
        operand is Disjunction && operand.operands.any(operands::contains)
    }

    // Time best O(k) with no nested join, average O(k * m), worst O(k^2 * m) on hash collisions; memory O(k).
    private fun <T> absorbConjunctions(operands: Set<Predicate<T>>) = operands.filterNot { operand ->
        operand is Conjunction && operand.operands.any(operands::contains)
    }

    // Time O(k) in any case; memory O(1) when nothing changed and the original is kept, as rewrite of Lucene does.
    private fun <T> rebuild(
        operands: List<Predicate<T>>,
        original: CompositePredicate<T>?,
        build: (List<Predicate<T>>) -> Predicate<T>,
    ): Predicate<T> = when {
        original == null -> build(operands)
        isSame(operands, original.operands) -> original
        else -> build(operands)
    }

    // Time best O(1) on the first difference, worst O(k) for the same operands; memory O(1).
    private fun isSame(operands: List<Predicate<*>>, original: List<Predicate<*>>) = when {
        operands.size != original.size -> false
        else -> operands.indices.all { index -> operands[index] === original[index] }
    }

    // Time beside its operands best O(1), worst O(s) to compare equal ones of size s; memory O(1).
    private fun <T> simplify(predicate: ExclusiveDisjunction<T>): Predicate<T> {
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
    private fun <T> simplify(predicate: Implication<T>): Predicate<T> {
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
    private fun <T> simplify(predicate: Equivalence<T>): Predicate<T> {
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

    // Time O(1) in any case beside its operand; memory O(1), one node at most.
    private fun <T> simplify(predicate: Negation<T>): Predicate<T> {
        val operand = simplify(predicate.operand)

        return negate(operand) { plain ->
            when {
                plain === predicate.operand -> predicate
                else -> Negation(plain)
            }
        }
    }

    // Time O(1) in any case beside its operand; memory O(1), one node at most.
    private fun <T, R> simplify(predicate: Projection<T, R>): Predicate<T> {
        val simplified = simplify(predicate.predicate)

        return when {
            simplified.isAlways() -> Always
            simplified.isNever() -> Never
            simplified === predicate.predicate -> predicate
            else -> Projection(simplified, predicate.selector)
        }
    }

    // Time O(1) in any case beside its operand; memory O(1), one node at most.
    private fun <T> simplify(predicate: NamedPredicate<T>): Predicate<T> {
        val simplified = simplify(predicate.predicate)

        return when {
            simplified === predicate.predicate -> predicate
            else -> NamedPredicate(predicate.name, simplified)
        }
    }

    // Time O(1) and memory O(1) in any case; a predicate that knows its opposite gives it.
    private fun <T> negate(
        predicate: Predicate<T>,
        wrap: (Predicate<T>) -> Predicate<T> = { plain -> Negation(plain) },
    ): Predicate<T> = when (predicate) {
        Always -> Never
        Never -> Always
        IsNull -> IsNotNull
        IsNotNull -> IsNull
        is Negation -> predicate.operand
        is ExclusiveDisjunction -> Equivalence(predicate.left, predicate.right)
        is Equivalence -> ExclusiveDisjunction(predicate.left, predicate.right)
        else -> wrap(predicate)
    }

    // Time best O(1) on the first complement, average O(k), worst O(k^2) on hash collisions; memory O(k).
    private fun <T> hasComplement(operands: Set<Predicate<T>>) = operands.any { operand ->
        negate(operand) in operands
    }

    // Time best O(k) with one leaf at most, average O(k + v), worst O(k + v^2) on hash collisions; memory O(k + v).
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

    // Time average O(v) for v values, worst O(v^2) on hash collisions; memory O(v).
    private fun <T> combineValues(
        leaves: List<Predicate<T>>,
        combine: (Set<Any?>, Set<Any?>) -> Set<Any?>,
    ): Predicate<T> = leaves
        .map { leaf -> leaf.toValues() }
        .reduce(combine)
        .let { values -> Predicate.oneOf(values) }

    // Time O(k) and memory O(k) in any case; the merged one stands in the place of the first leaf.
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

    // Time best and average O(k), worst O(k^2) on hash collisions; memory O(k).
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

    // Time average O(1), worst O(k) on hash collisions; memory O(1).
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

    // Time and memory O(g) for g projections; one selector reads one type, which the compiler does not see.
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

    // Time O(1) and memory O(1) in any case.
    private fun Predicate<*>.hasValues() = when (this) {
        IsNull -> true
        is Equality -> true
        is Membership -> true
        else -> false
    }

    // Time O(1) and memory O(1) in any case: a set of one value for an equality.
    private fun Predicate<*>.toValues(): Set<Any?> = when (this) {
        IsNull -> setOf(null)
        is Equality -> setOf(value)
        is Membership -> values
        else -> emptySet()
    }
}
