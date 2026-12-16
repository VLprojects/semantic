package pro.vlprojects.semantic.design.add.structure

public fun interface BinaryOperation<A> : (A, A) -> A {
    public fun apply(left: A, right: A): A

    override fun invoke(left: A, right: A): A = apply(left, right)
}
