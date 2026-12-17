package pro.vlprojects.semantic.design.add.law

internal fun <A> isEqual(left: A, right: A) = left == right

internal inline fun assertHolds(condition: Boolean, message: () -> String) {
    if (!condition) throw AssertionError(message())
}

internal inline fun <A> List<A>.forEachSample(action: (A) -> Unit) {
    require(isNotEmpty()) { "A law requires at least one sample" }

    forEach(action)
}

// O(n²) checks for n samples
internal inline fun <A> List<A>.forEachPair(action: (A, A) -> Unit) = forEachSample { first ->
    forEach { second -> action(first, second) }
}

// O(n³) checks for n samples
internal inline fun <A> List<A>.forEachTriple(action: (A, A, A) -> Unit) = forEachPair { first, second ->
    forEach { third -> action(first, second, third) }
}
