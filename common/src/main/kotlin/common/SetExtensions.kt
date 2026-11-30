package common

/**
 * Returns all permutations of the elements in this set.
 *
 * The returned permutations contain every element exactly once. An empty set
 * produces an empty set of permutations, while a set with one element produces
 * a single permutation containing that element.
 *
 * Example:
 * ```kotlin
 * setOf("A", "B", "C").allPermutations()
 * // [A, B, C], [A, C, B], [B, A, C],
 * // [B, C, A], [C, A, B], [C, B, A]
 * ```
 *
 * @return a set containing every possible permutation of this set's elements
 */
fun <T> Set<T>.allPermutations(): Set<List<T>> {
    if (this.isEmpty())
        return emptySet()

    fun <T> allPermutationsInternal(list: List<T>): Set<List<T>> {
        if (list.isEmpty())
            return setOf(emptyList())
        val result: MutableSet<List<T>> = mutableSetOf()
        for (i in list.indices) {
            allPermutationsInternal(list - list[i]).forEach { item -> result.add(item + list[i]) }
        }
        return result
    }
    return allPermutationsInternal(this.toList())
}