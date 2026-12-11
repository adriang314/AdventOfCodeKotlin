package year2026

import common.BaseSolution
import common.intersection
import common.length
import common.merge

fun main() = println(SolutionDay11().result())

class SolutionDay11 : BaseSolution() {

    override val day = 11

    private val executor = FormulaExecutor(Formula.parseFormulas(input()))

    override fun task1(): String {
        return executor.executeForward(2026L).toString()
    }

    override fun task2(): String {
        return executor.executeBackward(2026L).sumOf { it.length() }.toString()
    }

    private class FormulaExecutor(private val formulas: List<Formula>) {

        fun executeForward(initAcc: Long): Long = formulas.fold(initAcc) { acc, formula -> formula.executeForward(acc) }

        fun executeBackward(target: Long): List<LongRange> = executeBackward(formulas.lastIndex, listOf(target..target))

        private fun executeBackward(index: Int, ranges: List<LongRange>): List<LongRange> {
            if (index < 0) return ranges

            val previousRanges = ranges.flatMap { formulas[index].executeBackward(it) }.merge()
            return executeBackward(index - 1, previousRanges)
        }
    }

    private data class Formula(val type: Char, val arg: Long, val conditionType: Char? = null, val conditionValue: Long? = null) {

        fun executeForward(acc: Long): Long {
            if (conditionType != null) {
                val conditionMet = when (conditionType) {
                    '<' -> acc < conditionValue!!
                    '>' -> acc > conditionValue!!
                    else -> error("Unknown condition: $conditionType")
                }

                if (!conditionMet) return acc
            }

            return when (type) {
                '+' -> acc + arg
                '-' -> arg - acc
                else -> error("Unknown operation: $type")
            }
        }

        fun executeBackward(output: LongRange): List<LongRange> {
            // Reverse the arithmetic operation to obtain possible input values.
            val input = transformBackward(output)

            if (conditionType == null)
                return listOf(input)

            // Split the possible input values into two cases:
            // 1. The condition was satisfied, so the operation was executed.
            // 2. The condition was not satisfied, so the accumulator remained unchanged.
            val inputMatchingCondition = conditionRange(true)
            val inputNotMatchingCondition = conditionRange(false)

            // Reverse the operation for the matching case.
            // For the non-matching case, the input must equal the output.
            // Merge overlapping and adjacent ranges to reduce the number of ranges
            return listOf(input.intersection(inputMatchingCondition), output.intersection(inputNotMatchingCondition)).filter { !it.isEmpty() }
        }

        private fun transformBackward(output: LongRange): LongRange {
            // Apply the inverse operation to the output range
            return when (type) {
                '+' -> output.first - arg..output.last - arg
                '-' -> arg - output.last..arg - output.first
                else -> error("Unknown formula type")
            }
        }

        private fun conditionRange(matches: Boolean): LongRange {
            // Return the range of values for which the original condition is either satisfied or not satisfied
            val value = conditionValue!!
            return when (conditionType) {
                '<' -> if (matches) Long.MIN_VALUE..<value else value..Long.MAX_VALUE
                '>' -> if (matches) (value + 1)..Long.MAX_VALUE else Long.MIN_VALUE..value
                else -> error("Unknown condition type")
            }
        }

        companion object {
            fun parseFormulas(input: String): List<Formula> {
                val regex = Regex("""acc\s*=\s*(?:(?:acc\s*([+-])\s*(-?\d+))|(-?\d+)\s*-\s*acc)(?:\s+if\s+acc\s*([<>])\s*(-?\d+))?""")

                return input.lines()
                    .filter { it.isNotBlank() }
                    .map { line ->
                        val match = regex.matchEntire(line) ?: throw IllegalArgumentException("Invalid formula")
                        val isStandard = match.groupValues[1].isNotEmpty()

                        Formula(
                            type = if (isStandard) match.groupValues[1][0] else '-',
                            arg = (if (isStandard) match.groupValues[2] else match.groupValues[3]).toLong(),
                            conditionType = match.groupValues[4].firstOrNull(),
                            conditionValue = match.groupValues[5].takeIf { it.isNotEmpty() }?.toLong()
                        )
                    }
            }
        }
    }
}
