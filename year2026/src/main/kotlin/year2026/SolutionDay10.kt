package year2026

import common.BaseSolution
import common.Cell
import common.Direction
import common.Grid
import common.Position
import java.util.ArrayDeque
import java.util.PriorityQueue

fun main() = println(SolutionDay10().result())

class SolutionDay10 : BaseSolution() {

    override val day = 10

    private val regions: List<Region> = input().trim()
        .split(Regex("\\n\\s*\\n"))
        .map { table -> Region(table) { value, position -> Point(position, value) } }

    override fun task1(): String {
        val instructionCounts = regions.map { region -> region.robotAndShelters.sumOf { it.shortestPathLength } }
        return instructionCounts.fold(1L, Long::times).toString()
    }

    override fun task2(): String {
        val instructionCounts = regions.map { region -> RobotMovementPlanner(RobotGroup(region)).findBestPlan() }
        return instructionCounts.fold(1L, Long::times).toString()
    }

    private class Region(input: String, cellFactory: (Char, Position) -> Point) : Grid<Point>(input, cellFactory) {
        val robotAndShelters = run {
            val robots = cells.filter { it.isRobot() }
            val shelters = cells.filter { it.isShelter() }
            shelters.map { shelter ->
                robots.mapNotNull { robot -> robot.findShortestPath(shelter)?.run { RobotAndShelter(robot, shelter, connections) } }.single()
            }
        }

        val robotStartPositions = RobotPositions(robotAndShelters.map { it.robot.position })
        val shelterPositions = RobotPositions(robotAndShelters.map { it.shelter.position })
        val robotDistancesToShelters = shelterPositions.positions.map { distanceMapToShelter(it) }

        fun move(currentPosition: Position, direction: Direction): Position =
            currentPosition.next(direction).let { neighbourPosition -> return if (isPositionWalkable(neighbourPosition)) neighbourPosition else currentPosition }

        private fun isPositionWalkable(position: Position) = getCell(position)?.isWalkable == true

        private fun distanceMapToShelter(shelterPosition: Position): RobotDistancesToShelter {
            val distances = mutableMapOf<Position, Int>()
            val queue = ArrayDeque<Position>()

            distances[shelterPosition] = 0
            queue.addLast(shelterPosition)

            while (queue.isNotEmpty()) {
                val currentPosition = queue.removeFirst()
                val nextDistance = distances.getValue(currentPosition) + 1

                val currentCell = getCell(currentPosition)!!

                currentCell.neighbours().forEach { neighbour ->
                    val neighbourPosition = neighbour.position

                    if (neighbourPosition !in distances) {
                        distances[neighbourPosition] = nextDistance
                        queue.addLast(neighbourPosition)
                    }
                }
            }

            return RobotDistancesToShelter(distances)
        }
    }

    private class RobotDistancesToShelter(private val distances: Map<Position, Int>) {
        operator fun get(position: Position): Int? = distances[position]
    }

    private data class RobotPositions(val positions: List<Position>) {
        operator fun get(index: Int) = positions[index]

        fun move(region: Region, direction: Direction) = RobotPositions(positions.map { region.move(it, direction) })

        fun maxDistanceFromShelters(distanceFromShelters: List<RobotDistancesToShelter>): Int =
            positions.indices.map { distanceFromShelters[it][positions[it]] ?: return Int.MAX_VALUE }.maxOrNull() ?: 0
    }

    private data class RobotAndShelter(val robot: Point, val shelter: Point, val shortestPathLength: Int)

    private class RobotGroup(private val region: Region) {

        fun initialPositions() = region.robotStartPositions

        fun moveIfPossible(positions: RobotPositions, direction: Direction): RobotPositions? = positions.move(region, direction).let { newPositions -> if (newPositions != positions) newPositions else null }

        fun atShelters(positions: RobotPositions): Boolean = positions == region.shelterPositions

        fun estimatedRemainingInstructions(positions: RobotPositions): Int = positions.maxDistanceFromShelters(region.robotDistancesToShelters)
    }

    private data class MovementState(val positions: RobotPositions, val executedInstructions: Int, val estimatedRemaining: Int) {
        val estimatedTotal = executedInstructions + estimatedRemaining
    }

    private class RobotMovementPlanner(private val robotGroup: RobotGroup) {

        fun findBestPlan(): Int {
            val initialPositions = robotGroup.initialPositions()
            val initialEstimate = robotGroup.estimatedRemainingInstructions(initialPositions)

            val movementStates = PriorityQueue(compareBy<MovementState> { it.estimatedTotal }.thenBy { it.estimatedRemaining })

            // Best known number of instructions for each positions
            val movementCosts = HashMap<RobotPositions, Int>()
            movementStates.add(MovementState(initialPositions, 0, initialEstimate))
            movementCosts[initialPositions] = 0

            while (movementStates.isNotEmpty()) {
                val currentMovementState = movementStates.poll()
                val currentPositions = currentMovementState.positions
                val currentExecutedInstructions = currentMovementState.executedInstructions

                // all robots in shelters
                if (robotGroup.atShelters(currentPositions)) {
                    return currentExecutedInstructions
                }

                // this positions already reached with smaller number of instructions - skipping
                if (movementCosts.getOrDefault(currentPositions, Int.MAX_VALUE) < currentExecutedInstructions) {
                    continue
                }

                // checking all direction for the next move
                Direction.entries.forEach { direction ->
                    val nextPositions = robotGroup.moveIfPossible(currentPositions, direction) ?: return@forEach
                    val nextInstructions = currentExecutedInstructions + 1
                    val previousCost = movementCosts.getOrDefault(nextPositions, Int.MAX_VALUE)
                    // skip worse movements
                    if (previousCost <= nextInstructions) {
                        return@forEach
                    }

                    val estimatedRemaining = robotGroup.estimatedRemainingInstructions(nextPositions)
                    movementCosts[nextPositions] = nextInstructions
                    movementStates.add(MovementState(nextPositions, nextInstructions, estimatedRemaining))
                }
            }

            error("No solution found")
        }
    }

    private class Point(position: Position, c: Char) : Cell<Point>(position, c) {
        val isWalkable = !isCrystal() && (isOpenSpace() || isShelter() || isRobot())

        fun isCrystal() = value == '#'
        fun isRobot() = value == '@'
        fun isOpenSpace() = value == '.'
        fun isShelter() = value == 'S'

        override fun canGoN() = n?.isWalkable == true
        override fun canGoS() = s?.isWalkable == true
        override fun canGoW() = w?.isWalkable == true
        override fun canGoE() = e?.isWalkable == true
    }
}
