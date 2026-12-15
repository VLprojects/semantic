package pro.vlprojects.semantic.design.dbc.invariant

public fun <T> Iterable<Invariant<T>>.verify(target: T) {
    this.forEach { invariant -> invariant.verify(target) }
}

public fun <T> T.change(invariants: Iterable<Invariant<T>>, mutation: T.() -> Unit): T = this.apply {
    this.mutation()
    invariants.verify(this)
}
