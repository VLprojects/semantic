package pro.vlprojects.semantic.design.add.law

public abstract class CompositeLaw<A>(public val laws: List<Law<A>>) : Law<A> {
    override fun verify(samples: List<A>): Unit = laws.forEach { law -> law.verify(samples) }
}
