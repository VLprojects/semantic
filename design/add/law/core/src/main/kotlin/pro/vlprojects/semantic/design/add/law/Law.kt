package pro.vlprojects.semantic.design.add.law

public interface Law<A> {
    public val name: String

    public fun verify(samples: List<A>)
}
