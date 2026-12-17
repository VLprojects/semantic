# semantic-design-add-relation

Relations between two values of one type and the laws they obey: a preorder, a partial order, a
total order, an equivalence. Plain Kotlin.

As in `semantic-design-add-structure`, a relation is its test itself, `(A, A) -> Boolean`, so a
lambda is one, and a law is a type of its own.

| Package | What is there |
| --- | --- |
| `relation` | `Relation` and its laws: `ReflexiveRelation`, `SymmetricRelation`, `AntisymmetricRelation`, `TransitiveRelation` |
| `relation.order` | `Preorder`, `PartialOrder` and `PartialComparison`, the answer of a partial comparison |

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

## Planned

| Type | What it is | Laws |
| --- | --- | --- |
| `TotalOrder` | a total order that is a `Comparator` itself, as `Order` of Cats and `Ordering` of Guava | a partial order where any two values are comparable |
| `Equivalence` | an equivalence relation: when two values count as the same, as `Equivalence` of Guava and `Eq` of Cats | reflexive, symmetric, transitive |

`Equivalence` here is a relation between two values, not the internal
`Equivalence` of `semantic-design-add-predicate`: that one is the connective
`iff` of two predicates.
