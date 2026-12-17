# semantic-collection

Collections the Kotlin standard library lacks and extensions of its own.
Plain Kotlin, no dependencies.

| Package | What is there |
| --- | --- |
| `collection` | `Multiset`, elements with their counts |
| `collection.helper` | extensions of the standard collections: comparison and a hash code without the order |
| `collection.extension` | a way to a multiset from a standard collection: `toMultiset` |

## Multiset

A multiset is a collection whose elements may occur many times and keep no
order: `{a: 3, b: 2}` stands for `a, a, a, b, b`, as Guava `Multiset` does. Every
count is at least one and is checked when the multiset is built; counts of one
element listed twice are added.

A multiset is immutable: it copies the counts it is built from and gives copies
out. Its elements are keys of a hash map and must not change their `equals` or
`hashCode`.

Occurrences are not stored: the iterator repeats each element lazily, and the
counts come without iterating.

```kotlin
val cart = Multiset.of("apple" to 3, "pear" to 2)

cart.count("apple")
// 3, in O(1)
cart.size
// 5, all occurrences
cart.elements
// [apple, pear], each element once
for ((element, count) in cart.entries) { ... }
// each element with its count
cart.toList()
// [apple, apple, apple, pear, pear]
listOf("a", "b", "a").toMultiset()
// {a: 2, b: 1}
```

`toMultiset` hashes every element once, `O(n)`.

## Collections without the order

Two collections are the same when they hold the same elements as many times,
in any order. A hash code made the same way agrees with that comparison.

```kotlin
listOf(1, 2, 2).isEqualUnordered(listOf(2, 1, 2)) // true
listOf(1, 1, 2).isEqualUnordered(listOf(1, 2, 2)) // false
listOf("a", "b", "a").toCardinalityMap()    // {a=2, b=1}
listOf("a", "b").unorderedHashCode() == listOf("b", "a").unorderedHashCode() // true
```
