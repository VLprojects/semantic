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

// Rewrites a predicate bottom up by the laws of logic, as RexSimplify of Calcite rewrites a condition.
internal object PredicateSimplifier {

    private val VALUES = Any()

    fun <T> simplify(predicate: Predicate<T>): Predicate<T> = when (predicate) {
        is Conjunction -> simplifyConjunction(predicate)
        is Disjunction -> simplifyDisjunction(predicate)
        is ExclusiveDisjunction -> simplifyExclusiveDisjunction(predicate)
        is Implication -> simplifyImplication(predicate)
        is Equivalence -> simplifyEquivalence(predicate)
        is Negation -> predicate.operand.let(::simplify).let(::negate)
        is Projection<T, *> -> simplifyProjection(predicate)
        is NamedPredicate -> simplifyNamed(predicate)
        else -> predicate
    }

    private fun <T> simplifyConjunction(predicate: Conjunction<T>) = predicate.operands
        .map(::simplify)
        .let(::conjoin)

    private fun <T> simplifyDisjunction(predicate: Disjunction<T>) = predicate.operands
        .map(::simplify)
        .let(::disjoin)

    // O(k) expected time for k operands, but absorption, O(k * m) for m operands of each disjunction.
    private fun <T> conjoin(operands: Collection<Predicate<T>>): Predicate<T> {
        val distinct = mutableSetOf<Predicate<T>>()

        for (operand in operands) {
            when (operand) {
                Never -> return Never
                Always -> Unit
                is Conjunction -> distinct.addAll(operand.operands)
                else -> distinct.add(operand)
            }
        }

        val merged = merge(distinct, Set<Any?>::intersect) { joined -> Predicate.allOf(joined) }

        return when {
            merged.size < distinct.size -> conjoin(merged)
            hasComplement(distinct) -> Never
            else -> absorbDisjunctions(distinct)
        }
    }

    // O(k) expected time for k operands, but absorption, O(k * m) for m operands of each conjunction.
    private fun <T> disjoin(operands: Collection<Predicate<T>>): Predicate<T> {
        val distinct = mutableSetOf<Predicate<T>>()

        for (operand in operands) {
            when (operand) {
                Always -> return Always
                Never -> Unit
                is Disjunction -> distinct.addAll(operand.operands)
                else -> distinct.add(operand)
            }
        }

        val merged = merge(distinct, Set<Any?>::union) { joined -> Predicate.anyOf(joined) }

        return when {
            merged.size < distinct.size -> disjoin(merged)
            hasComplement(distinct) -> Always
            else -> absorbConjunctions(distinct)
        }
    }

    private fun <T> simplifyNamed(predicate: NamedPredicate<T>) = predicate.predicate
        .let(::simplify)
        .let { simplified -> NamedPredicate(predicate.name, simplified) }

    // a and (a or b) is a: the disjunction already holds wherever one of its operands must.
    private fun <T> absorbDisjunctions(operands: Set<Predicate<T>>) = operands
        .filterNot { operand -> operand is Disjunction && operand.operands.any(operands::contains) }
        .let { remaining -> Predicate.allOf(remaining) }

    // a or (a and b) is a: the conjunction holds only where one of its operands already does.
    private fun <T> absorbConjunctions(operands: Set<Predicate<T>>) = operands
        .filterNot { operand -> operand is Conjunction && operand.operands.any(operands::contains) }
        .let { remaining -> Predicate.anyOf(remaining) }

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
            else -> ExclusiveDisjunction(left, right)
        }
    }

    private fun <T> simplifyImplication(predicate: Implication<T>): Predicate<T> {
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
            else -> Equivalence(left, right)
        }
    }

    private fun <T, R> simplifyProjection(predicate: Projection<T, R>): Predicate<T> {
        val simplified = simplify(predicate.predicate)

        return when {
            simplified.isAlways() -> Always
            simplified.isNever() -> Never
            else -> Projection(simplified, predicate.selector)
        }
    }

    private fun <T> negate(predicate: Predicate<T>): Predicate<T> = when (predicate) {
        Always -> Never
        Never -> Always
        IsNull -> IsNotNull
        IsNotNull -> IsNull
        is Negation -> predicate.operand
        is ExclusiveDisjunction -> Equivalence(predicate.left, predicate.right)
        is Equivalence -> ExclusiveDisjunction(predicate.left, predicate.right)
        else -> Negation(predicate)
    }

    private fun <T> hasComplement(operands: Set<Predicate<T>>) = operands.any { operand ->
        negate(operand) in operands
    }

    // Leaves over values fold into one, projections over one selector into one, each in the place of its first.
    private fun <T> merge(
        operands: Collection<Predicate<T>>,
        combine: (Set<Any?>, Set<Any?>) -> Set<Any?>,
        join: (List<Predicate<Any?>>) -> Predicate<Any?>,
    ) = operands
        .groupBy { operand -> resolveMergeKey(operand) }
        .values
        .map { group ->
            when {
                group.size == 1 -> group.single()
                group.first() is Projection<*, *> -> mergeProjections(group, join)
                else -> mergeValues(group, combine)
            }
        }

    private fun resolveMergeKey(predicate: Predicate<*>) = when {
        predicate is Projection<*, *> -> predicate.selector
        predicate.toValues() != null -> VALUES
        else -> predicate
    }

    private fun <T> mergeValues(
        group: List<Predicate<T>>,
        combine: (Set<Any?>, Set<Any?>) -> Set<Any?>,
    ): Predicate<T> = group
        .mapNotNull { operand -> operand.toValues() }
        .reduce(combine)
        .let { values -> Predicate.oneOf(values) }

    // Projections over one selector read the same type, though the compiler sees each with a type of its own.
    @Suppress("UNCHECKED_CAST")
    private fun <T> mergeProjections(
        group: List<Predicate<T>>,
        join: (List<Predicate<Any?>>) -> Predicate<Any?>,
    ): Predicate<T> {
        val projections = group as List<Projection<T, Any?>>
        val joined = projections
            .map { projection -> projection.predicate }
            .let(join)

        return Projection(joined, projections.first().selector).let(::simplify)
    }

    private fun Predicate<*>.toValues(): Set<Any?>? = when (this) {
        IsNull -> setOf(null)
        is Equality -> setOf(value)
        is Membership -> values
        else -> null
    }
}
