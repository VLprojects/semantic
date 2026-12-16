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

    // O(n) time for n nodes of the tree and O(depth) stack; an unchanged node is kept, not built anew.
    fun <T> simplify(predicate: Predicate<T>): Predicate<T> = when (predicate) {
        is Conjunction -> simplifyConjunction(predicate)
        is Disjunction -> simplifyDisjunction(predicate)
        is ExclusiveDisjunction -> simplifyExclusiveDisjunction(predicate)
        is Implication -> simplifyImplication(predicate)
        is Equivalence -> simplifyEquivalence(predicate)
        is Negation -> simplifyNegation(predicate)
        is Projection<T, *> -> simplifyProjection(predicate)
        is NamedPredicate -> simplifyNamed(predicate)
        else -> predicate
    }

    // O(k) time and a list of k for k operands, before conjoin.
    private fun <T> simplifyConjunction(predicate: Conjunction<T>) = predicate.operands
        .map(::simplify)
        .let { operands -> conjoin(operands, predicate) }

    // O(k) time and a list of k for k operands, before disjoin.
    private fun <T> simplifyDisjunction(predicate: Disjunction<T>) = predicate.operands
        .map(::simplify)
        .let { operands -> disjoin(operands, predicate) }

    // O(k + k * m) expected time for k operands of m each, a set and lists of k; a merge reruns it once.
    private fun <T> conjoin(operands: Collection<Predicate<T>>, original: Conjunction<T>?): Predicate<T> {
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
            .let { operands -> mergeProjections(operands) { inner -> conjoin(inner, null) } }

        return when {
            merged.size < distinct.size -> conjoin(merged, null)

            hasComplement(distinct) -> Never

            else -> absorbDisjunctions(distinct).let { remaining ->
                rebuild(remaining, original) { joined -> Predicate.allOf(joined) }
            }
        }
    }

    // O(k + k * m) expected time for k operands of m each, a set and lists of k; a merge reruns it once.
    private fun <T> disjoin(operands: Collection<Predicate<T>>, original: Disjunction<T>?): Predicate<T> {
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
            .let { operands -> mergeProjections(operands) { inner -> disjoin(inner, null) } }

        return when {
            merged.size < distinct.size -> disjoin(merged, null)

            hasComplement(distinct) -> Always

            else -> absorbConjunctions(distinct).let { remaining ->
                rebuild(remaining, original) { joined -> Predicate.anyOf(joined) }
            }
        }
    }

    // a and (a or b) is a; O(k * m) expected time for k operands of m each, a list of k.
    private fun <T> absorbDisjunctions(operands: Set<Predicate<T>>) = operands.filterNot { operand ->
        operand is Disjunction && operand.operands.any(operands::contains)
    }

    // a or (a and b) is a; O(k * m) expected time for k operands of m each, a list of k.
    private fun <T> absorbConjunctions(operands: Set<Predicate<T>>) = operands.filterNot { operand ->
        operand is Conjunction && operand.operands.any(operands::contains)
    }

    // O(k) time; an unchanged predicate is kept with its hash and no allocation, as rewrite of Lucene keeps a query.
    private fun <T> rebuild(
        operands: List<Predicate<T>>,
        original: CompositePredicate<T>?,
        build: (List<Predicate<T>>) -> Predicate<T>,
    ): Predicate<T> = when {
        original == null -> build(operands)
        isSame(operands, original.operands) -> original
        else -> build(operands)
    }

    // O(k) time, no allocation: the same operands by identity, in the same order.
    private fun isSame(operands: List<Predicate<*>>, original: List<Predicate<*>>) = when {
        operands.size != original.size -> false
        else -> operands.indices.all { index -> operands[index] === original[index] }
    }

    // O(1) beside its operands, O(s) to compare equal ones of size s; one node at most.
    private fun <T> simplifyExclusiveDisjunction(predicate: ExclusiveDisjunction<T>): Predicate<T> {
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
    private fun <T> simplifyImplication(predicate: Implication<T>): Predicate<T> {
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
    private fun <T> simplifyEquivalence(predicate: Equivalence<T>): Predicate<T> {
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

    // O(1) beside its operand; one node at most.
    private fun <T> simplifyNegation(predicate: Negation<T>): Predicate<T> {
        val operand = simplify(predicate.operand)

        return negate(operand) { plain ->
            when {
                plain === predicate.operand -> predicate
                else -> Negation(plain)
            }
        }
    }

    // O(1) beside its predicate; one node at most.
    private fun <T, R> simplifyProjection(predicate: Projection<T, R>): Predicate<T> {
        val simplified = simplify(predicate.predicate)

        return when {
            simplified.isAlways() -> Always
            simplified.isNever() -> Never
            simplified === predicate.predicate -> predicate
            else -> Projection(simplified, predicate.selector)
        }
    }

    // O(1) beside its predicate; one node at most.
    private fun <T> simplifyNamed(predicate: NamedPredicate<T>): Predicate<T> {
        val simplified = simplify(predicate.predicate)

        return when {
            simplified === predicate.predicate -> predicate
            else -> NamedPredicate(predicate.name, simplified)
        }
    }

    // O(1) time, one node at most: a predicate that knows its opposite gives it, any other one is wrapped.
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

    // O(k) expected time, a negation of each of k operands to look up.
    private fun <T> hasComplement(operands: Set<Predicate<T>>) = operands.any { operand ->
        negate(operand) in operands
    }

    // O(k + v) expected time for v values, a list of k; leaves over values fold into one oneOf.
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

    // O(v) expected time and a set of v for v values of the leaves.
    private fun <T> combineValues(
        leaves: List<Predicate<T>>,
        combine: (Set<Any?>, Set<Any?>) -> Set<Any?>,
    ): Predicate<T> = leaves
        .map { leaf -> leaf.toValues() }
        .reduce(combine)
        .let { values -> Predicate.oneOf(values) }

    // O(k) time, a list of k: the merged one stands in the place of the first leaf.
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

    // O(k) expected time, a map and a list of k; projections over one selector join under one.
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

    // O(1) expected time, no allocation: the joined one stands in the place of the first projection.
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

    // O(g) for g projections over one selector, which read one type though the compiler sees a type for each.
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

    // O(1) time, no allocation.
    private fun Predicate<*>.hasValues() = when (this) {
        IsNull -> true
        is Equality -> true
        is Membership -> true
        else -> false
    }

    // O(1) time, a set of one value for an equality.
    private fun Predicate<*>.toValues(): Set<Any?> = when (this) {
        IsNull -> setOf(null)
        is Equality -> setOf(value)
        is Membership -> values
        else -> emptySet()
    }
}
