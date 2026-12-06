package pro.vlprojects.semantic.design.dbc.invariant

public fun <T> Iterable<Invariant<T>>.verify(target: T) {
    this.forEach { invariant -> invariant.verify(target) }
}
