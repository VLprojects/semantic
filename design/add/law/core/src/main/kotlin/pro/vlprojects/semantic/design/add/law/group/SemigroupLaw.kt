package pro.vlprojects.semantic.design.add.law.group

import pro.vlprojects.semantic.design.add.law.CompositeLaw
import pro.vlprojects.semantic.design.add.law.isEqual
import pro.vlprojects.semantic.design.add.law.operation.AssociativityLaw
import pro.vlprojects.semantic.design.add.law.operation.FoldLaw
import pro.vlprojects.semantic.design.add.law.operation.RepetitionLaw
import pro.vlprojects.semantic.design.add.structure.group.Semigroup

public class SemigroupLaw<A>(
    semigroup: Semigroup<A>,
    equivalence: (A, A) -> Boolean = ::isEqual,
) : CompositeLaw<A>(
        listOf(
            AssociativityLaw(semigroup, equivalence),
            FoldLaw(semigroup, equivalence),
            RepetitionLaw(semigroup, equivalence),
        ),
    ) {

    override val name: String = "semigroup"
}
