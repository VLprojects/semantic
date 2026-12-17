package pro.vlprojects.semantic.design.add.structure.collection

/**
 * `O(n)` hashing, one per element: counts the elements, `[a, b, a]` gives `{a: 2, b: 1}`.
 *
 * Before a fold by a commutative semigroup it pays only when the operation costs more than hashing an
 * element and the elements repeat: a list folds in `n - 1` operations anyway.
 */
public fun <A> Iterable<A>.toMultiset(): Multiset<A> = groupingBy { element -> element }
    .eachCount()
    .let(Multiset.Factory::of)
