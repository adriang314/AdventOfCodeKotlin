package common

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RangeExtensionsTest {

    @Test
    fun intMidValueReturnsLowerMiddleWithoutOverflow() {
        assertEquals(2, (1..4).midValue())
        assertEquals(-3, (-4..-1).midValue())
        assertEquals(-1, (Int.MIN_VALUE..Int.MAX_VALUE).midValue())
    }

    @Test
    fun longMidValueReturnsLowerMiddleWithoutOverflow() {
        assertEquals(2L, (1L..4L).midValue())
        assertEquals(-3L, (-4L..-1L).midValue())
        assertEquals(-1L, (Long.MIN_VALUE..Long.MAX_VALUE).midValue())
    }

    @Test
    fun intRangesDetectAndReturnIntersections() {
        assertTrue((1..5).hasIntersection(5..10))
        assertFalse((1..4).hasIntersection(5..10))
        assertEquals(3..5, (1..5).intersection(3..10))
        assertEquals(IntRange.EMPTY, (1..4).intersection(5..10))
    }

    @Test
    fun longRangesDetectAndReturnIntersections() {
        assertTrue((1L..5L).hasIntersection(5L..10L))
        assertFalse((1L..4L).hasIntersection(5L..10L))
        assertEquals(3L..5L, (1L..5L).intersection(3L..10L))
        assertEquals(LongRange.EMPTY, (1L..4L).intersection(5L..10L))
    }

    @Test
    fun intRangeInsideChecksBothEndpoints() {
        assertTrue((2..4).inside(1..5))
        assertTrue((1..5).inside(1..5))
        assertFalse((0..4).inside(1..5))
        assertFalse((2..6).inside(1..5))
    }

    @Test
    fun longRangeInsideChecksBothEndpoints() {
        assertTrue((2L..4L).inside(1L..5L))
        assertTrue((1L..5L).inside(1L..5L))
        assertFalse((0L..4L).inside(1L..5L))
        assertFalse((2L..6L).inside(1L..5L))
    }

    @Test
    fun longRangesCanBeMergedWhenOverlappingOrAdjacent() {
        assertTrue((1L..5L).canBeMergedIntoSingleRange(5L..8L))
        assertTrue((1L..5L).canBeMergedIntoSingleRange(6L..8L))
        assertFalse((1L..5L).canBeMergedIntoSingleRange(7L..8L))
        assertFalse(
            (Long.MIN_VALUE..Long.MIN_VALUE)
                .canBeMergedIntoSingleRange(Long.MAX_VALUE..Long.MAX_VALUE)
        )
    }

    @Test
    fun tryMergeReturnsMergedRangeOrNull() {
        assertEquals(1L..8L, (1L..5L).tryMergeIntoSingleRange(5L..8L))
        assertNull((1L..5L).tryMergeIntoSingleRange(7L..8L))
    }

    @Test
    fun combineTwoLongRangesMergesOrReturnsSortedRanges() {
        assertEquals(listOf(1L..8L), (1L..5L).combine(6L..8L))
        assertEquals(listOf(1L..5L, 7L..8L), (1L..5L).combine(7L..8L))
        assertEquals(listOf(1L..5L, 7L..8L), (7L..8L).combine(1L..5L))
    }

    @Test
    fun combineLongRangeWithListMergesAllRanges() {
        assertEquals(
            listOf(1L..8L, 10L..12L),
            (1L..3L).combine(listOf(5L..6L, 4L..4L, 10L..12L, 7L..8L))
        )
        assertEquals(listOf(1L..3L), (1L..3L).combine(emptyList()))
    }

    @Test
    fun mergeCombinesOverlappingAndAdjacentLongRanges() {
        assertEquals(
            listOf(1L..8L, 10L..12L),
            listOf(5L..6L, 1L..3L, 4L..5L, 10L..12L, 7L..8L).merge()
        )
        assertEquals(emptyList(), emptyList<LongRange>().merge())
        assertEquals(listOf(1L..3L), listOf(1L..3L).merge())
    }

    @Test
    fun intRangeDifferenceReturnsRemainingParts() {
        assertEquals(listOf(1..2, 6..10), (1..10).difference(3..5))
        assertEquals(listOf(1..10), (1..10).difference(11..12))
        assertEquals(emptyList(), (1..10).difference(1..10))
        assertEquals(listOf(4..10), (1..10).difference(1..3))
        assertEquals(listOf(1..7), (1..10).difference(8..10))
    }

    @Test
    fun longRangeDifferenceReturnsRemainingParts() {
        assertEquals(listOf(1L..2L, 6L..10L), (1L..10L).difference(3L..5L))
        assertEquals(listOf(1L..10L), (1L..10L).difference(11L..12L))
        assertEquals(emptyList(), (1L..10L).difference(1L..10L))
        assertEquals(listOf(4L..10L), (1L..10L).difference(1L..3L))
        assertEquals(listOf(1L..7L), (1L..10L).difference(8L..10L))
    }

    @Test
    fun rangeLengthsCountInclusiveEndpointsAndEmptyRanges() {
        assertEquals(5, (1..5).length())
        assertEquals(0, (5..1).length())
        assertEquals(5L, (1L..5L).length())
        assertEquals(0L, (5L..1L).length())
    }
}
