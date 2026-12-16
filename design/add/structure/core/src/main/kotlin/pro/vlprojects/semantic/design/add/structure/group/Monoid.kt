package pro.vlprojects.semantic.design.add.structure.group

public interface Monoid<A> : Semigroup<A> {
    public val neutral: A
}
