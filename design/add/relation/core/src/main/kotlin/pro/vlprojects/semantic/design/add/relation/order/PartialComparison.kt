package pro.vlprojects.semantic.design.add.relation.order

/**
 * The answer of [PartialOrder.partialCompare]: where one element stands to another. In a partial
 * order two elements may be incomparable, so the answer has a fourth value besides the three of
 * [Comparator.compare].
 */
public enum class PartialComparison {
    LESS,
    EQUAL,
    GREATER,
    INCOMPARABLE,
}
