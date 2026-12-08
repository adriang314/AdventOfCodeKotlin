package year2026

import common.BaseSolution
import common.sumFromOne

fun main() = println(SolutionDay08().result())

class SolutionDay08 : BaseSolution() {

    override val day = 8

    private val password = input().let {
        val lines = it.split("\r\n")
        val seed = lines[0].replace("Seed: ", "")
        var pwdStart = lines[1].replace("Password start: ", "").toLong()
        var pwdLength = lines[2].replace("Password length: ", "").toLong()
        Password(seed, pwdStart, pwdLength)
    }

    override fun task1(): String {
        return password.find(password.indexRange)
    }

    override fun task2(): String {
        return password.find(password.extendedIndexRange)
    }

    private data class Password(val seed: String, val startIdx: Long, val length: Long) {
        val indexRange = startIdx - 1..<startIdx + length - 1
        val extendedIndexRange = 100_000_000_000_000L + startIdx - 1..<100_000_000_000_000L + startIdx + length - 1

        // seed = abcde (len = 5)
        // step [1] - [0,1)  <- [5,6)
        // step [2] - [1,3)  <- [6,8)
        // step [3] - [2,5)  <- [8,11)
        // step [4] - [3,7)  <- [11,15)
        // step [5] - [4,9)  <- [15,2)
        // step [6] - [5,11) <- [20,26)
        // step [7] - [6,13) <- [26,33)
        // step [8] - [7,15) <- [33,41)
        // step [9] - [8,17) <- [41,50)
        // ............................................
        // step [N] - [N-1, 2N -1) <- [seed.len + sumFromOne(N-1); seed.len + sumFronOne(N))

        fun find(range: LongRange) = range.map { find(it) }.joinToString("")

        private fun find(charIdx: Long): Char {
            if (charIdx < seed.length) {
                return seed[charIdx.toInt()]
            }

            val thisStep = findStep(charIdx)
            val prevStep = thisStep - 1L
            val thisStepStartIdx = seed.length + prevStep.sumFromOne()
            val offset = charIdx - thisStepStartIdx
            val prevCharIdx = 2L * prevStep - offset

            return find(prevCharIdx)
        }

        private fun findStep(charIdx: Long): Long {
            var step = 0L
            var chars = seed.length.toLong()
            while (chars <= charIdx) {
                chars += ++step
            }
            return step
        }
    }
}
