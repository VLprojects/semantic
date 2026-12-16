package pro.vlprojects.semantic.design.dbc.invariant

public fun <T> Iterable<Invariant<T>>.check(target: T) {
    this.forEach { invariant -> invariant.check(target) }
}

public fun <T> T.change(invariants: Iterable<Invariant<T>>, mutation: T.() -> Unit): T = this.apply {
    this.mutation()
    invariants.check(this)
}
