# semantic-design-add-relation

Relations between two values of one type and the laws they obey: a preorder, a partial order, a
total order, an equivalence. Plain Kotlin.

As in `semantic-design-add-structure`, a relation is its test itself, `(A, A) -> Boolean`, so a
lambda is one, and a law is a type of its own.

| Package | What is there |
| --- | --- |
| `relation` | `Relation` and its laws: `ReflexiveRelation`, `SymmetricRelation`, `AntisymmetricRelation`, `TransitiveRelation` |
| `relation.order` | `Preorder`, `PartialOrder` and `PartialComparison`, the answer of a partial comparison; `TotalOrder`, a `Comparator` itself |
| `relation.equivalence` | `Equivalence` and its factories: `equality`, `identity`, `by` a key |

## Orders

The test of an order is `a ≤ b`; `<`, `≥`, `>` and comparability come from it.

```kotlin
val byPriority = Preorder<Task> { left, right -> left.priority <= right.priority }

byPriority.isLess(minor, critical) // true
byPriority.isEquivalent(first, second) // true for two tasks of one priority

val inclusion = PartialOrder<Set<String>> { left, right -> right.containsAll(left) }

inclusion.isLess(reader, editor) // true
inclusion.partialCompare(reader, auditor) // PartialComparison.INCOMPARABLE
```

A preorder lets distinct values stand on one level; a partial order does not, so there
`isEquivalent` is the equality. Two values may be incomparable in both, so `partialCompare` has
four answers, as `partialCompare` of Cats.

A total order is a `Comparator` itself: it sorts a list as it is, and one comparison answers
every question, where a partial order needs up to two tests. `TotalOrder.of` takes a `Comparator`
that keeps the laws.

```kotlin
val byDate = TotalOrder<LocalDate> { left, right -> left.compareTo(right) }

dates.sortedWith(byDate)
byDate.max(signedAt, paidAt) // the later date
byDate.isBetween(paidAt, low = start, high = end) // start ≤ paidAt ≤ end
```

## Equivalence

When two values count as the same, as `Equivalence` of Guava and `Eq` of Cats.

```kotlin
val sameCurrency = Equivalence.by(Money::currency)
val ignoringCase = Equivalence<String> { left, right -> left.equals(right, ignoreCase = true) }

sameCurrency(rub100, rub5) // true
Equivalence.equality<Money>() // ==
Equivalence.identity<Money>() // ===
```

This is a relation between two values, not the internal `Equivalence` of
`semantic-design-add-predicate`: that one is the connective `iff` of two predicates.
