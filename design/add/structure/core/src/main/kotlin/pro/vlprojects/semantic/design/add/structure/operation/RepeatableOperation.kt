package pro.vlprojects.semantic.design.add.structure.operation

public fun interface RepeatableOperation<A> {
    public fun repeat(times: Int): A
}
