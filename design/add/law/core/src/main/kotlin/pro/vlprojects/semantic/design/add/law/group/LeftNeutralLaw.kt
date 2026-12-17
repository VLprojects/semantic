package pro.vlprojects.semantic.design.add.law.group

import pro.vlprojects.semantic.design.add.law.Law
import pro.vlprojects.semantic.design.add.law.assertHolds
import pro.vlprojects.semantic.design.add.law.forEachSample
import pro.vlprojects.semantic.design.add.law.isEqual
import pro.vlprojects.semantic.design.add.structure.group.Monoid

public class LeftNeutralLaw<A>(
    private val monoid: Monoid<A>,
    private val equivalence: (A, A) -> Boolean = ::isEqual,
) : Law<A> {

    override val name: String = "left neutral"

    override fun verify(samples: List<A>): Unit = samples.forEachSample { a ->
        val result = monoid(monoid.neutral, a)

        assertHolds(equivalence(result, a)) {
            "Left neutrality is violated, [neutral: ${monoid.neutral}, a: $a, result: $result]"
        }
    }
}
