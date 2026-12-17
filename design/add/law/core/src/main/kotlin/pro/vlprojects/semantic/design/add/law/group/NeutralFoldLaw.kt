package pro.vlprojects.semantic.design.add.law.group

import pro.vlprojects.semantic.design.add.law.Law
import pro.vlprojects.semantic.design.add.law.assertHolds
import pro.vlprojects.semantic.design.add.law.isEqual
import pro.vlprojects.semantic.design.add.structure.group.Monoid

public class NeutralFoldLaw<A>(
    private val monoid: Monoid<A>,
    private val equivalence: (A, A) -> Boolean = ::isEqual,
) : Law<A> {

    override val name: String = "neutral fold"

    override fun verify(samples: List<A>) {
        verify(result = monoid.over(emptyList()))
        verify(result = monoid.over())
    }

    private fun verify(result: A) = assertHolds(equivalence(result, monoid.neutral)) {
        "Neutral fold is violated, [neutral: ${monoid.neutral}, result: $result]"
    }
}
