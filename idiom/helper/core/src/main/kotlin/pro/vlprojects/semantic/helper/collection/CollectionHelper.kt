package pro.vlprojects.semantic.helper.collection

// O(n) expected time, O(k) memory for k distinct elements; unequal sizes are refused in O(1).
public fun <T> Collection<T>.isEqualByElementsTo(other: Collection<T>): Boolean = when {
    this.size != other.size -> false
    else -> this.toCardinalityMap() == other.toCardinalityMap()
}

// O(n) time, O(1) memory; a sum does not depend on the order of the elements.
public fun <T> Collection<T>.unorderedHashCode(): Int = this.sumOf { element -> element.hashCode() }

// O(n) expected time, O(k) memory for k distinct elements.
public fun <T> Collection<T>.toCardinalityMap(): Map<T, Int> = this
    .groupingBy { element -> element }
    .eachCount()
