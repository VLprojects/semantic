package pro.vlprojects.semantic.collection

/** `O(n)` hashing, one per element: counts the elements, `[a, b, a]` gives `{a: 2, b: 1}`. */
public fun <A> Iterable<A>.toMultiset(): Multiset<A> = this
    .groupingBy { element -> element }
    .eachCount()
    .let(Multiset.Factory::of)
