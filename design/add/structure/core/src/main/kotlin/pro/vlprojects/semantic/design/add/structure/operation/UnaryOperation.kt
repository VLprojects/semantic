package pro.vlprojects.semantic.design.add.structure.operation

public fun interface UnaryOperation<A> : (A) -> A {
    public fun over(operand: A): A = invoke(operand)
}
