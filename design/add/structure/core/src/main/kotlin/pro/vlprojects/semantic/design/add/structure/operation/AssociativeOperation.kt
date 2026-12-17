package pro.vlprojects.semantic.design.add.structure.operation

public fun interface AssociativeOperation<A> : BinaryOperation<A> {
    // Binary exponentiation, valid by aᵐ·aⁿ = aᵐ⁺ⁿ: O(log times) operations and O(1) memory
    override fun over(value: A): RepeatableOperation<A> = RepeatableOperation { times ->
        require(times >= 1) { "Repetition of an operation requires a positive count, [times: $times]" }

        var result = value
        var square = value
        var remaining = times
        while (remaining > 0) {
            if (remaining % 2 == 1) result = invoke(result, square)
            square = invoke(square, square)
            remaining /= 2
        }
        result
    }
}
