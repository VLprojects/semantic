package pro.vlprojects.semantic.design.add.structure.operation

internal fun <A> Iterator<A>.reduce(operation: (A, A) -> A): A {
    var result = next()
    while (hasNext()) {
        result = operation(result, next())
    }

    return result
}
