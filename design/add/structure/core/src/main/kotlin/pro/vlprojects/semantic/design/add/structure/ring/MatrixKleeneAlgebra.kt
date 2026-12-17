package pro.vlprojects.semantic.design.add.structure.ring

import pro.vlprojects.semantic.design.add.structure.group.BoundedSemilattice
import pro.vlprojects.semantic.design.add.structure.group.Monoid
import pro.vlprojects.semantic.design.add.structure.group.Semilattice
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation

internal class MatrixKleeneAlgebra<A>(private val entries: KleeneAlgebra<A>, size: Int) : KleeneAlgebra<List<List<A>>> {

    private val indices = 0 until size

    private val zero = indices.map { indices.map { entries.addition.neutral } }

    private val identity = indices.map { row ->
        indices.map { column ->
            when (row) {
                column -> entries.multiplication.neutral
                else -> entries.addition.neutral
            }
        }
    }

    override val addition = BoundedSemilattice.of(operation = Semilattice(::add), neutral = zero)

    override val multiplication = Monoid.of(operation = ::multiply, neutral = identity)

    override val star = UnaryOperation(::close)

    private fun add(left: List<List<A>>, right: List<List<A>>) = left.zip(right) { leftRow, rightRow ->
        leftRow.zip(rightRow, entries.addition)
    }

    private fun multiply(left: List<List<A>>, right: List<List<A>>) = left.map { row ->
        indices.map { column ->
            indices
                .map { middle -> entries.multiplication(row[middle], right[middle][column]) }
                .let(entries.addition::over)
        }
    }

    private fun close(matrix: List<List<A>>) = indices
        .fold(matrix, ::routeThrough)
        .let { closure -> add(identity, closure) }

    private fun routeThrough(paths: List<List<A>>, vertex: Int): List<List<A>> {
        val loop = entries.star.over(paths[vertex][vertex])

        return indices.map { row ->
            indices.map { column ->
                entries.multiplication
                    .over(paths[row][vertex], loop, paths[vertex][column])
                    .let { detour -> entries.addition(paths[row][column], detour) }
            }
        }
    }
}
