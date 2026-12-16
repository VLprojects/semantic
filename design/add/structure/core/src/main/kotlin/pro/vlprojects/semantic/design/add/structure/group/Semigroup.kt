package pro.vlprojects.semantic.design.add.structure.group

public fun interface Semigroup<A> {
    public fun combine(left: A, right: A): A
}
