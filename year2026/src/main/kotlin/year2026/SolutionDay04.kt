package year2026

import common.BaseSolution

fun main() = println(SolutionDay04().result())

class SolutionDay04 : BaseSolution() {

    override val day = 4

    private val barcodes = input().split("\r\n").map { line -> Barcode(line) }
    private val fullBarcode = Barcode(input().split("\r\n").joinToString(""))

    override fun task1(): String {
        return barcodes.sumOf { it.shortestInstruction().length }.toString()
    }

    override fun task2(): String {
        return fullBarcode.shortestInstruction().length.toString()
    }

    private data class Barcode(private val pattern: String) {

        fun shortestInstruction(): String {
            instructionSizeLoop@
            for (instructionSize in 1..pattern.length) {
                val constructedInstruction = CharArray(instructionSize) { '?' }
                for ((patternIdx, code) in pattern.withIndex()) {
                    if (code == '?') continue

                    // no match, so need longer instruction
                    val instructionIdx = patternIdx % instructionSize
                    if (constructedInstruction[instructionIdx] != '?' && constructedInstruction[instructionIdx] != code) {
                        continue@instructionSizeLoop
                    }

                    constructedInstruction[instructionIdx] = code
                }

                return String(constructedInstruction)
            }

            throw IllegalStateException("Should not happen")
        }
    }
}
