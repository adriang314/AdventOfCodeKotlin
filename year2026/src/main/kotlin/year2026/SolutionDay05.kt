package year2026

import common.BaseSolution
import common.replaceAll

fun main() = println(SolutionDay05().result())

class SolutionDay05 : BaseSolution() {

    override val day = 5

    private val keyboard = Keyboard(input())

    override fun task1(): String {
        return keyboard.execute1().toString()
    }

    override fun task2(): String {
        return keyboard.execute2().toString()
    }

    private class Keyboard(input: String) {
        private val operations = input.split(" ").map { Operation(it.replace("[", "").replace("]", "")) }

        fun execute1(): Long {
            val results = HashSet<Long>()
            for (operation1 in operations)
                for (operation2 in operations)
                    for (operation3 in operations)
                        results.add(operation3.execute(operation2.execute(operation1.execute(0L))))
            return results.sum()
        }

        fun execute2(): Long {
            val results = HashSet<Long>()
            val operationsToExecute = ArrayDeque<OperationToExecute>()
            operationsToExecute.addAll(operations.map { OperationToExecute(screenValue = 0L, operation = it) })

            while (operationsToExecute.isNotEmpty()) {
                val toExecute = operationsToExecute.removeFirst()
                val result = toExecute.operation.execute(toExecute.screenValue)
                if (results.contains(result)) {
                    continue
                } else {
                    results.add(result)
                    operationsToExecute.addAll(operations.map { OperationToExecute(screenValue = result, operation = it) })
                }
            }
            return results.sum()
        }
    }

    private data class OperationToExecute(val screenValue: Long, val operation: Operation)

    private data class Operation(private val op: String) {
        private val args = op.split("/", "->", "*").filter { it.isNotBlank() }

        fun isBackspace() = op == "bksp"
        fun isOct() = op == "oct"
        fun isDiv() = op.startsWith("/")
        fun isMul() = op.startsWith("*")
        fun isSwitch() = op.contains("->")
        fun isAppend() = op.first().isDigit() && !isSwitch()

        fun execute(value: Long): Long {
            val result = if (isBackspace()) {
                if (value == 0L) 0L else value / 10L
            } else if (isMul()) {
                value * args[0].toLong()
            } else if (isDiv()) {
                value / args[0].toLong()
            } else if (isSwitch()) {
                value.toString().replaceAll(args[0], args[1]).first.toLong()
            } else if (isOct()) {
                value.toString(8).toLong()
            } else if (isAppend()) {
                (value.toString() + args[0]).toLong()
            } else {
                throw IllegalStateException("unknown operation")
            }

            return if (result > 9999L) value else result
        }
    }
}