package pro.vlprojects.semantic.helper.collection

// O(n) time and memory: one map of counts per collection.
public fun <T> Collection<T>.hasSameElementsAs(other: Collection<T>): Boolean = when {
    this.size != other.size -> false
    else -> this.countOccurrences() == other.countOccurrences()
}

// O(n) time, O(1) memory; a sum does not depend on the order of the elements.
public fun <T> Collection<T>.unorderedHashCode(): Int = this.sumOf { element -> element.hashCode() }

private fun <T> Collection<T>.countOccurrences(): Map<T, Int> = this
    .groupingBy { element -> element }
    .eachCount()
