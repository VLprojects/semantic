# semantic-design-add-structure

Algebraic structures: the vocabulary of algebra-driven design. A type names
its operations by a structure, and the structure brings the laws those
operations obey. Plain Kotlin, no dependencies.

| Package | What is there |
| --- | --- |
| `structure.operation` | `UnaryOperation` and `BinaryOperation`: the operations a structure is made of |
| `structure.group` | `Semigroup` and `Monoid`, their factories `of`, and the folds of a collection in `SemigroupExtensions` and `MonoidExtensions` |

A structure is a set with operations and distinguished elements, as in
algebra: a monoid `(S, ·, e)` holds a `BinaryOperation` and a `neutral`
element. An operation is a `fun interface`, so a lambda or a function
reference is one. An instance of a structure lives apart from the type it
describes, as a `Comparator` does: one type may carry several, `Int` a monoid
of addition and one of multiplication.

## Semigroup and monoid

A semigroup `(S, ·)` is a set with an associative operation:
`(a · b) · c = a · (b · c)`. `Semigroup.operation` is the operation.

A monoid `(S, ·, e)` is a semigroup with a neutral element:
`e · a = a · e = a`. `Monoid.neutral` is the element: `0` for addition, `1`
for multiplication, the empty string for concatenation.

```kotlin
val addition = Monoid.of(operation = Int::plus, neutral = 0)

addition.operation(2, 3)
// 5
listOf(1, 2, 3).combineAll(addition)
// 6
emptyList<Int>().combineAll(addition)
// 0
```

`combineAll` folds a collection from the neutral element; a semigroup has
none, so `combineAllOrNull` answers `null` for no values. Both keep the order
of the values: a monoid need not be commutative, and `"a" · "b"` is not
`"b" · "a"`.

Kotlin does not check a law: an instance keeps it by its code, and
`semantic-design-add-laws` will check it in tests. `Double` breaks
associativity by rounding, so it has no instance here.

## Planned

- `structure.group`: `CommutativeSemigroup`, `CommutativeMonoid`, `Group`, `AbelianGroup`, `Band`, `Semilattice`, `BoundedSemilattice`.
- `structure.lattice`: `Lattice`, `BoundedLattice`, `DistributiveLattice`, `BooleanAlgebra`.
- `structure.ring`: `Semiring`, `Ring`, `CommutativeRing`, `Field`.
- `structure.action`: `Torsor`, `Module`, `VectorSpace`.
- Instances for the standard types.
