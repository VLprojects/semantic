package pro.vlprojects.semantic.design.add.structure

public fun interface UnaryOperation<A> : (A) -> A {
    public fun apply(operand: A): A

    override fun invoke(operand: A): A = apply(operand)
}
