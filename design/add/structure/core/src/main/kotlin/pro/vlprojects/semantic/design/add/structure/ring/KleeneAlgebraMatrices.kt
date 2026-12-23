package pro.vlprojects.semantic.design.add.structure.ring

internal fun <A> KleeneAlgebra<A>.createZeroMatrix(size: Int) = List(size) { List(size) { addition.neutral } }

internal fun <A> KleeneAlgebra<A>.createIdentityMatrix(size: Int) = List(size) { row ->
    List(size) { column ->
        when (row) {
            column -> multiplication.neutral
            else -> addition.neutral
        }
    }
}

internal fun <A> KleeneAlgebra<A>.addMatrices(left: List<List<A>>, right: List<List<A>>) =
    left.zip(right) { leftRow, rightRow -> leftRow.zip(rightRow, addition) }

internal fun <A> KleeneAlgebra<A>.multiplyMatrices(left: List<List<A>>, right: List<List<A>>) = left.map { row ->
    right.indices.map { column ->
        right.indices
            .map { middle -> multiplication(row[middle], right[middle][column]) }
            .let(addition::over)
    }
}

internal fun <A> KleeneAlgebra<A>.starMatrix(matrix: List<List<A>>) = matrix.indices
    .fold(matrix) { paths, vertex -> routeThrough(paths, vertex) }
    .let { closure -> addMatrices(createIdentityMatrix(matrix.size), closure) }

private fun <A> KleeneAlgebra<A>.routeThrough(paths: List<List<A>>, vertex: Int): List<List<A>> {
    val loop = star.over(paths[vertex][vertex])

    return paths.indices.map { row ->
        paths.indices.map { column ->
            multiplication
                .over(paths[row][vertex], loop, paths[vertex][column])
                .let { detour -> addition(paths[row][column], detour) }
        }
    }
}
