# semantic-design-add-relation

Relations between two values of one type and the laws they obey: a partial
order, a total order, an equivalence. Plain Kotlin.

Status: planned. The module is a skeleton: the types come in the next pull
requests, after `semantic-design-add-structure`.

## Planned

| Type | What it is | Laws |
| --- | --- | --- |
| `PartialOrder` | an order where two values may be incomparable, as `PartialOrder` of Cats | reflexive, antisymmetric, transitive |
| `Order` | a total order: any two values compare, as `Order` of Cats and `Ordering` of Guava | a partial order where any two values are comparable |
| `Equivalence` | an equivalence relation: when two values count as the same, as `Equivalence` of Guava and `Eq` of Cats | reflexive, symmetric, transitive |

`Equivalence` here is a relation between two values, not the internal
`Equivalence` of `semantic-design-add-predicate`: that one is the connective
`iff` of two predicates.
