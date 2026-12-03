package year2026

import common.BaseSolution
import common.Cell
import common.Grid
import common.Position

fun main() = println(SolutionDay03().result())

class SolutionDay03 : BaseSolution() {

    override val day = 3

    private val map = Grid(input()) { value, position -> Point(position, value) }

    override fun task1(): String {
        return findSquares { topLeft, topRight -> topRight.x > topLeft.x && topRight.y == topLeft.y }.toString()
    }

    override fun task2(): String {
        return findSquares { topLeft, topRight -> topRight.x > topLeft.x && topRight.y >= topLeft.y }.toString()
    }

    private fun findSquares(topVertexPredicate: (Position, Position) -> Boolean): Int {
        var squares = 0
        map.cells.filter { topLeft -> topLeft.isTree() }.forEach { topLeft ->
            map.cells.filter { topRight -> topVertexPredicate(topLeft.position, topRight.position) && topRight.isTree() }.forEach { topRight ->
                val xDiff = topRight.position.x - topLeft.position.x
                val yDiff = topRight.position.y - topLeft.position.y
                val bottomLeftPos = topLeft.position.shift(-1 * yDiff, xDiff)
                val bottomLeft = map.getCell(bottomLeftPos)
                if (!(bottomLeft?.isTree() ?: false)) {
                    return@forEach
                }

                val bottomRightPos = topRight.position.shift(-1 * yDiff, xDiff)
                val bottomRight = map.getCell(bottomRightPos)
                if (!(bottomRight?.isTree() ?: false)) {
                    return@forEach
                }

                squares++
            }
        }

        return squares
    }

    private class Point(position: Position, c: Char) : Cell<Point>(position, c) {
        fun isTree() = value == '#'
    }
}
