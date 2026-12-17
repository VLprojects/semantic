package pro.vlprojects.semantic.design.add.law.group

import pro.vlprojects.semantic.design.add.law.CompositeLaw
import pro.vlprojects.semantic.design.add.law.isEqual
import pro.vlprojects.semantic.design.add.structure.group.Monoid

public class MonoidLaw<A>(
    monoid: Monoid<A>,
    equivalence: (A, A) -> Boolean = ::isEqual,
) : CompositeLaw<A>(
        SemigroupLaw(monoid, equivalence).laws +
            LeftNeutralLaw(monoid, equivalence) +
            RightNeutralLaw(monoid, equivalence) +
            NeutralFoldLaw(monoid, equivalence),
    ) {

    override val name: String = "monoid"
}
