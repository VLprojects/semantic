package pro.vlprojects.semantic.design.add.structure.operation

public fun interface AssociativeOperation<A> : BinaryOperation<A> {
    // Binary exponentiation, valid by aᵐ·aⁿ = aᵐ⁺ⁿ: O(log times) operations and O(1) memory
    override fun repeat(times: Int): UnaryOperation<A> {
        require(times >= 1) { "Repetition of an operation requires a positive count, [times: $times]" }

        return UnaryOperation { operand ->
            var result = operand
            var doubled = operand
            var remaining = times
            while (remaining > 0) {
                if (remaining % 2 == 1) result = invoke(result, doubled)
                doubled = invoke(doubled, doubled)
                remaining /= 2
            }
            result
        }
    }
}
