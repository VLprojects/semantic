# semantic-design-add-structure

Algebraic structures: the vocabulary of algebra-driven design. A type names
its operations by a structure, and the structure brings the laws those
operations obey. Plain Kotlin, no dependencies.

| Package | What will be there |
| --- | --- |
| `structure.group` | `Semigroup`, `Monoid`, `Group`: one operation that combines two values |
| `structure.ring` | `Ring`, later `Field`: two operations, addition and multiplication |
| `structure.lattice` | `Lattice`, `BoundedLattice`, `BooleanAlgebra`: meet and join, and a complement |

Instances for the standard types come with the structures. The laws are
checked by `semantic-design-add-laws` in tests; orders and equivalences live
in `semantic-design-add-relation`.

## Status

Planned: the module is empty, the structures come in the next pull requests.
