package pro.vlprojects.semantic.design.add.predicate.unary

// Time: best O(n), average O(n), worst O(n); memory: O(n).
public fun <T> Iterable<T>.splitWith(predicate: Predicate<T>): Pair<List<T>, List<T>> = partition(predicate)

// Time: best O(n), average O(n), worst O(n); memory: O(n).
public fun <T> Sequence<T>.splitWith(predicate: Predicate<T>): Pair<List<T>, List<T>> = partition(predicate)
