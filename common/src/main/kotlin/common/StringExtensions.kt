package common

import java.util.*

/**
 * Swaps characters at two indexes.
 *
 * Example: `"abcd".swapAtIndex(0, 3)` returns `"dbca"`.
 *
 * @param idx1 index of the first character
 * @param idx2 index of the second character
 * @return the string with the characters swapped
 */
fun String.swapAtIndex(idx1: Int, idx2: Int): String {
    require(idx1 >= 0 && idx1 < this.length)
    require(idx2 >= 0 && idx2 < this.length)

    return if (idx1 == idx2) {
        this
    } else if (idx1 < idx2) {
        this.substring(0, idx1) + this[idx2] + this.substring(idx1 + 1, idx2) + this[idx1] + this.substring(idx2 + 1)
    } else {
        this.substring(0, idx2) + this[idx1] + this.substring(idx2 + 1, idx1) + this[idx2] + this.substring(idx1 + 1)
    }
}

/**
 * Swaps the first occurrences of two characters.
 *
 * Example: `"abcd".swapFirstLetters('b', 'd')` returns `"adcb"`.
 *
 * @param ch1 first character
 * @param ch2 second character
 * @return the string with the characters swapped
 */
fun String.swapFirstLetters(ch1: Char, ch2: Char): String {
    val fromIdx = this.indexOf(ch1)
    val toIdx = this.indexOf(ch2)

    require(fromIdx >= 0)
    require(toIdx >= 0)

    return if (ch1 == ch2) {
        this
    } else {
        swapAtIndex(fromIdx, toIdx)
    }
}

/**
 * Rotates the string right.
 *
 * Example: `"abcd".shiftRight(1)` returns `"dabc"`.
 *
 * @param offset number of positions to rotate
 * @return the rotated string
 */
fun String.shiftRight(offset: Int): String {
    require(offset >= 0)
    return when (offset) {
        0 -> this
        else -> this.mapIndexed { index, ch -> Pair(this.adjustIndex(index + offset), ch) }.sortedBy { it.first }.map { it.second }.joinToString("")
    }
}

/**
 * Rotates the string left.
 *
 * Example: `"abcd".shiftLeft(1)` returns `"bcda"`.
 *
 * @param offset number of positions to rotate
 * @return the rotated string
 */
fun String.shiftLeft(offset: Int): String {
    require(offset >= 0)
    return when (offset) {
        0 -> this
        else -> {
            this.mapIndexed { index, ch -> Pair(this.adjustIndex(index - offset), ch) }.sortedBy { it.first }.map { it.second }.joinToString("")
        }
    }
}

/**
 * Reverses a substring.
 *
 * Example: `"abcd".reverse(1, 2)` returns `"acbd"`.
 *
 * @param fromIdx first index to reverse
 * @param toIdx last index to reverse
 * @return the string with the substring reversed
 */
fun String.reverse(fromIdx: Int, toIdx: Int): String {
    require(fromIdx >= 0 && fromIdx < this.length)
    require(toIdx >= 0 && toIdx < this.length)
    require(fromIdx <= toIdx)

    return this.substring(0, fromIdx) + this.substring(fromIdx, toIdx + 1).reversed() + this.substring(toIdx + 1)
}

/**
 * Moves a character to another index.
 *
 * Example: `"abcd".move(0, 3)` returns `"bcda"`.
 *
 * @param fromIdx index of the character to move
 * @param toIdx destination index
 * @return the string with the character moved
 */
fun String.move(fromIdx: Int, toIdx: Int): String {
    require(fromIdx >= 0 && fromIdx < this.length)
    require(toIdx >= 0 && toIdx < this.length)

    return when {
        fromIdx == toIdx -> this
        fromIdx < toIdx -> this.substring(0, fromIdx) + this.substring(fromIdx + 1.. toIdx) + this[fromIdx] + this.substring(toIdx + 1)
        else -> this.substring(0, toIdx) + this[fromIdx] + this.substring(toIdx, fromIdx) + this.substring(fromIdx + 1)
    }
}

/**
 * Adjusts an index into this string's circular index range.
 *
 * Example: `"abcd".adjustIndex(-1)` returns `3`.
 *
 * @param idx index to adjust
 * @return an index between zero and the string length minus one
 */
fun String.adjustIndex(idx: Int): Int {
    if (idx >= 0 && idx < this.length) {
        return idx
    } else if (idx >= this.length) {
        return idx % this.length
    } else {
        var tmpIndex = idx
        while (tmpIndex < 0)
            tmpIndex += this.length
        return tmpIndex
    }
}

/**
 * Replaces each occurrence independently.
 *
 * Example: `"aba".replaceOne("a", "c")` returns `["cba", "abc"]`.
 *
 * @param from text to replace
 * @param to replacement text
 * @return one result string for each occurrence
 */
fun String.replaceOne(from: String, to: String): List<String> {
    var startIdx = 0
    val results = LinkedList<String>()
    do {
        val replacementIdx = this.indexOf(from, startIdx)
        if (replacementIdx >= 0) {
            val replaced = this.replaceRange(replacementIdx, replacementIdx + from.length, to)
            results.add(replaced)
            startIdx = replacementIdx + 1
        }
    } while (replacementIdx >= 0)

    return results
}

/**
 * Replaces all occurrences repeatedly.
 *
 * Example: `"hi hi".replaceAll("hi", "hello")` returns `("hello hello", 2)`.
 *
 * @param from text to replace
 * @param to replacement text
 * @return the final string and the number of replacements
 */
fun String.replaceAll(from: String, to: String): Pair<String, Int> {
    var currentString = this
    var count = 0
    do {
        val replacedString = currentString.replaceFirst(from, to)
        if (replacedString != currentString) {
            currentString = replacedString
            count++
        } else {
            break
        }
    } while (true)

    return Pair(currentString, count)
}
