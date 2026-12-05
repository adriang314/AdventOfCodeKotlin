package common

import java.util.LinkedList

object Combinatorics {

    /**
     * Appends every sequence of [size] characters selected from [input], allowing a character to
     * be selected more than once. Sequences are generated in input iteration order.
     *
     * For example, with `input = charArrayOf('*', '+')` and `size = 2`, this appends `**`, `*+`,
     * `+*`, and `++`. A size of zero appends one empty array; a positive size with empty input
     * appends no arrays. Existing entries in [result] are retained.
     *
     * @param result destination to which generated arrays are appended
     * @param input values available at each position
     * @param size length of each generated sequence
     * @throws IllegalArgumentException if [size] is negative
     */
    fun variationsWithRepetition(result: LinkedList<CharArray>, input: CharArray, size: Int) {
        require(size >= 0) { "Size must be non-negative" }

        val item = CharArray(size)

        fun generate(position: Int) {
            if (position == item.size) {
                result.add(item.clone())
                return
            }

            for (character in input) {
                item[position] = character
                generate(position + 1)
            }
        }

        generate(0)
    }

    /**
     * Returns all possibilities to choose [size] elements from [items] without regard to order.
     *
     * Each source position is used at most once. Results are represented as sets, so [items]
     * should contain unique values: equal values are collapsed by the returned [Set] and can
     * make a result contain fewer than [size] elements.
     *
     * Choosing zero elements returns one empty set; choosing more elements than are available
     * returns an empty list.
     *
     * For example, `combinations(listOf('a', 'b', 'c'), 2)` returns `[{a, b}, {a, c}, {b, c}]`.
     * With duplicates, `combinations(listOf('x', 'y', 'y'), 2)` returns `[{x, y}, {x, y}, {y}]`
     *
     * @param items source values to choose from
     * @param size number of values in each combination
     * @return combinations in source order
     * @throws IllegalArgumentException if [size] is negative
     */
    fun <T> combinations(items: Collection<T>, size: Int): List<Set<T>> {
        require(size >= 0) { "Size must be non-negative" }
        if (size == 0) return listOf(emptySet())
        if (size > items.size) return emptyList()

        val itemList = items.toList()

        fun combine(start: Int, current: MutableList<T>, result: MutableList<Set<T>>) {
            if (current.size == size) {
                result.add(current.toSet())
                return
            }

            for (i in start until itemList.size) {
                current.add(itemList[i])
                combine(i + 1, current, result)
                current.removeAt(current.lastIndex)
            }
        }

        val result = mutableListOf<Set<T>>()
        combine(0, mutableListOf(), result)
        return result
    }
}