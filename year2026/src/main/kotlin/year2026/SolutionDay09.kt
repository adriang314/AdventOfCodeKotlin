package year2026

import common.BaseSolution
import common.Cell
import common.Direction
import common.Grid
import common.Position

fun main() = println(SolutionDay09().result())

class SolutionDay09 : BaseSolution() {

    override val day = 9

    private val mainboard = Mainboard(input())

    override fun task1(): String {
        return mainboard.repairedPrintTime().toString()
    }

    override fun task2(): String {
        check(CircuitSolver(mainboard).solve()) { "No solution found" }
        return mainboard.solvedPrintTime().toString()
    }

    private class Mainboard(input: String) : Grid<Tile>(input, { symbol, position -> Tile(position, symbol) }) {
        val tiles: List<Tile> get() = cellList
        val pipeCount: Int = cellList.count { it.shape != Shape.OBSTRUCTION }

        init {
            do {
                val anyRepaired = cellList.any { it.tryRepair() }
            } while (anyRepaired);
        }

        fun repairedPrintTime(): Long = cellList.sumOf { it.printTime(it.shape) }

        fun solvedPrintTime(): Long = cellList.sumOf { it.printTime(it.decidedShape) }
    }

    private class CircuitState {

        private class Change(val tile: Tile, val previous: ShapeSet)

        private val changes = ArrayDeque<Change>()

        fun narrow(tile: Tile, candidates: ShapeSet) {
            changes.addLast(Change(tile, tile.candidates))
            tile.candidates = candidates
        }

        fun checkpoint(): Int = changes.size

        fun rollbackTo(checkpoint: Int) {
            while (changes.size > checkpoint) {
                val change = changes.removeLast()
                change.tile.candidates = change.previous
            }
        }
    }

    private class CircuitDeductor(private val circuitState: CircuitState, private val fullLength: Int) {

        fun deduct(from: List<Tile>): Boolean {
            val queue = LinkedHashSet(from)
            val decided = from.toMutableList()

            while (queue.isNotEmpty()) {
                val tile = queue.first().also { queue.remove(it) }
                val matching = tile.candidatesMatchingNeighbours()

                if (matching.isEmpty()) return false
                if (matching == tile.candidates) continue

                circuitState.narrow(tile, matching)
                if (matching.size == 1) decided.add(tile)
                queue.addAll(tile.neighbours)
            }

            return !closesLoopTooEarly(decided)
        }

        private fun closesLoopTooEarly(tiles: List<Tile>): Boolean {
            val checked = mutableSetOf<Tile>()
            for (tile in tiles) {
                if (!tile.isDecidedPipe || tile in checked) continue

                val length = tile.loopLength(visited = checked) ?: continue
                if (length < fullLength) return true
            }

            return false
        }
    }

    private class CircuitSolver(private val mainboard: Mainboard) {

        private class Guess(val tile: Tile, val checkpoint: Int) {
            val untried = ArrayDeque(tile.candidates.toList())
        }

        private val circuitState = CircuitState()
        private val circuitDeductor = CircuitDeductor(circuitState, mainboard.pipeCount)

        fun solve(): Boolean {
            mainboard.tiles.forEach { it.resetCandidates() }
            return circuitDeductor.deduct(mainboard.tiles) && search()
        }

        private fun search(): Boolean {
            val guesses = ArrayDeque<Guess>()
            guesses.addLast(nextGuess() ?: return isSingleLoop())

            while (guesses.isNotEmpty()) {
                val guess = guesses.last()
                circuitState.rollbackTo(guess.checkpoint)

                val shape = guess.untried.removeFirstOrNull()
                if (shape == null) {
                    guesses.removeLast()
                    continue
                }

                circuitState.narrow(guess.tile, ShapeSet.of(shape))
                if (!circuitDeductor.deduct(guess.tile.neighbours + guess.tile)) continue

                val next = nextGuess()
                if (next != null) guesses.addLast(next)
                else if (isSingleLoop()) return true
            }

            return false
        }

        private fun nextGuess(): Guess? = mostConstrainedTile()?.let { Guess(it, circuitState.checkpoint()) }

        private fun mostConstrainedTile(): Tile? = mainboard.tiles
            .filter { it.isUndecided }
            .minWithOrNull(compareBy<Tile> { it.candidates.size }.thenByDescending { tile -> tile.neighbours.count { it.isUndecided } })

        private fun isSingleLoop(): Boolean {
            val start = mainboard.tiles.firstOrNull { it.isDecidedPipe } ?: return false

            return start.loopLength() == mainboard.pipeCount
        }
    }

    private class Tile(position: Position, symbol: Char) : Cell<Tile>(position, symbol) {

        var shape: Shape? = Shape.ofSymbol(symbol)
            private set

        var candidates: ShapeSet = ShapeSet.EMPTY

        private val adjacent: Map<Direction, Tile> by lazy { buildMap { forEachNeighbour { direction, tile -> put(direction, tile) } } }

        val neighbours: Collection<Tile> get() = adjacent.values

        val decidedShape: Shape? get() = candidates.single()

        val isDecidedPipe: Boolean get() = decidedShape.let { it != null && it != Shape.OBSTRUCTION }

        val isUndecided: Boolean get() = candidates.size > 1

        private val printWeight = 1L + position.x * 1000L + position.y

        fun printTime(of: Shape?): Long = (of?.printCost ?: 0) * printWeight

        fun tryRepair(): Boolean {
            if (shape != null) return false

            val certain = sidesWhere { neighbour, back -> neighbour.shape?.opens(back) == true }
            val possible = sidesWhere { neighbour, back -> neighbour.shape?.opens(back) != false }
            val repaired = Shape.connecting(if (certain.size == 2) certain else possible) ?: return false

            shape = repaired
            value = repaired.symbol
            return true
        }

        fun resetCandidates() {
            val initial = shape?.let(::listOf) ?: Shape.pipes
            candidates = ShapeSet.of(initial.filter { candidate -> candidate.openings.all { it in adjacent } })
        }

        fun candidatesMatchingNeighbours(): ShapeSet {
            var matching = candidates
            for ((side, neighbour) in adjacent) {
                val openTowardsMe = ShapeSet.openOn(side.turnBack())

                if ((neighbour.candidates and openTowardsMe).isEmpty()) matching -= ShapeSet.openOn(side)
                if ((neighbour.candidates - openTowardsMe).isEmpty()) matching = matching and ShapeSet.openOn(side)
            }

            return matching
        }

        fun linkedNeighbour(direction: Direction): Tile? =
            adjacent[direction]?.takeIf { it.decidedShape?.opens(direction.turnBack()) == true }

        fun loopLength(visited: MutableSet<Tile> = mutableSetOf()): Int? {
            var tile = this
            var exit = decidedShape!!.openings.first()
            var length = 0

            do {
                visited.add(tile)
                tile = tile.linkedNeighbour(exit) ?: return null
                if (tile != this && tile in visited) return null
                exit = tile.decidedShape!!.openings.first { it != exit.turnBack() }
                length++
            } while (tile != this)

            return length
        }

        private fun sidesWhere(predicate: (neighbour: Tile, back: Direction) -> Boolean): Set<Direction> =
            adjacent.filter { (direction, neighbour) -> predicate(neighbour, direction.turnBack()) }.keys
    }

    private enum class Shape(val symbol: Char, val printCost: Int, vararg openings: Direction) {
        OBSTRUCTION('#', 0),
        VERTICAL('|', 2, Direction.N, Direction.S),
        HORIZONTAL('-', 3, Direction.E, Direction.W),
        BELOW_RIGHT('F', 5, Direction.E, Direction.S),
        BELOW_LEFT('7', 7, Direction.S, Direction.W),
        ABOVE_RIGHT('L', 11, Direction.N, Direction.E),
        ABOVE_LEFT('J', 13, Direction.N, Direction.W);

        val openings: List<Direction> = openings.toList()

        private val openingsMask: Int = openings.fold(0) { mask, direction -> mask or direction.mask }

        fun opens(direction: Direction): Boolean = openingsMask and direction.mask != 0

        companion object {
            val pipes: List<Shape> = entries.filter { it != OBSTRUCTION }

            fun ofSymbol(symbol: Char): Shape? = entries.find { it.symbol == symbol }

            fun connecting(sides: Collection<Direction>): Shape? =
                if (sides.size == 2) pipes.find { it.openings.containsAll(sides) } else null
        }
    }

    @JvmInline
    private value class ShapeSet(private val mask: Int) {

        val size: Int get() = mask.countOneBits()

        fun isEmpty(): Boolean = mask == 0

        fun single(): Shape? = if (size == 1) Shape.entries[mask.countTrailingZeroBits()] else null

        fun toList(): List<Shape> = Shape.entries.filter { mask and bit(it) != 0 }

        infix fun and(other: ShapeSet) = ShapeSet(mask and other.mask)

        operator fun minus(other: ShapeSet) = ShapeSet(mask and other.mask.inv())

        companion object {
            val EMPTY = ShapeSet(0)

            fun of(shapes: Iterable<Shape>) = ShapeSet(shapes.fold(0) { mask, shape -> mask or bit(shape) })

            fun of(shape: Shape) = ShapeSet(bit(shape))

            fun openOn(side: Direction): ShapeSet = openBySide.getValue(side)

            private val openBySide = Direction.all.associateWith { side -> of(Shape.entries.filter { it.opens(side) }) }

            private fun bit(shape: Shape) = 1 shl shape.ordinal
        }
    }
}