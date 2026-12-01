package year2026

import common.BaseSolution

fun main() = println(SolutionDay01().result())

class SolutionDay01 : BaseSolution() {

    override val day = 1

    private val containerNumbers = input().split("\r\n").map { line -> line.toInt() }

    override fun task1(): String {
        return containerNumbers.groupBy { it }.mapValues { it.value.size }.entries.sortedByDescending { it.value }.take(3).fold(1) { acc, entry -> acc * entry.key }.toString()
    }

    override fun task2(): String {
        return containerNumbers.groupBy { it }.mapValues { it.value.size }.entries.sortedBy { it.value }.take(3).fold(1) { acc, entry -> acc * entry.key }.toString()
    }
}