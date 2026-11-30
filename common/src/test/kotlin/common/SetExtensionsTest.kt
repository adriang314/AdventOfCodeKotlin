package common

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SetExtensionsTest {

    @Test
    fun emptySetHasNoPermutations() {
        assertEquals(emptySet<List<Int>>(), emptySet<Int>().allPermutations())
    }

    @Test
    fun singleElementSetHasOnePermutation() {
        assertEquals(setOf(listOf("a")), setOf("a").allPermutations())
    }

    @Test
    fun setWithMultipleElementsReturnsEveryPermutation() {
        val expected = setOf(
            listOf(1, 2, 3),
            listOf(1, 3, 2),
            listOf(2, 1, 3),
            listOf(2, 3, 1),
            listOf(3, 1, 2),
            listOf(3, 2, 1)
        )

        assertEquals(expected, setOf(1, 2, 3).allPermutations())
    }

    @Test
    fun permutationCountIsFactorialForThreeElements() {
        assertEquals(6, setOf("a", "b", "c").allPermutations().size)
    }
}
