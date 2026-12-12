package year2026

import common.*
import java.util.*

fun main() = println(SolutionDay12().result())

class SolutionDay12 : BaseSolution() {

    override val day = 12

    private val rooms = run {
        val lines = input().lines()
        val rooms = mutableListOf<Room>()
        var index = 0

        fun skipEmptyLines() {
            while (index < lines.size && lines[index].isBlank()) {
                index++
            }
        }

        fun readGrid(): String {
            val gridLines = mutableListOf<String>()
            while (index < lines.size && lines[index].isNotBlank()) {
                gridLines.add(lines[index])
                index++
            }

            return gridLines.joinToString("\n")
        }

        while (true) {
            skipEmptyLines()

            if (index >= lines.size) break

            val name = Regex("""Room "(.+)":""")
                .matchEntire(lines[index].trim())?.groupValues?.get(1)?.single() ?: error("Invalid room definition at line ${index + 1}: ${lines[index]}")

            index++

            skipEmptyLines()
            val recursiveMap = RecursiveMap(readGrid()) { c, position -> RecursiveMapPoint(position, c) }
            skipEmptyLines()
            val mundaneMap = MundaneMap(readGrid()) { c, position -> MundaneMapPoint(position, c) }

            rooms.add(Room(name, recursiveMap, mundaneMap))
        }

        rooms
    }

    private val maze = Maze(rooms)

    override fun task1(): String {
        maze.calculateConnectionsRecursively(8)
        return maze.findPath('T', Direction.W, Direction.E)?.toString() ?: "not found"
    }

    override fun task2(): String = ""

    private class Maze(private val rooms: List<Room>) {
        private val roomsByName = rooms.associateBy { it.name }
        private val pathFinder = PathFinder()
        private var connections = rooms.associate { it.name to RoomConnections.from(it.mundaneMap) }

        fun calculateConnectionsRecursively(count: Int) {
            repeat(count) {
                connections = rooms.associate { room -> room.name to RoomConnections.from(room.recursiveMap, connections, pathFinder::find) }
            }
        }

        fun findPath(room: Char, from: Direction, to: Direction): Long? = pathFinder.find(roomsByName.getValue(room).recursiveMap, from, to, connections)
    }

    private class PathFinder {

        fun find(recursiveMap: RecursiveMap, from: Direction, to: Direction, connections: Map<Char, RoomConnections>): Long? {
            recursiveMap.useConnections(connections)

            val distances = mutableMapOf<RoomState, Long>().withDefault { Long.MAX_VALUE }
            val priorityQueue = PriorityQueue(compareBy<Pair<RoomState, Long>> { it.second })
            val startPoint = recursiveMap.middlePoint(from)
            val endPoint = recursiveMap.middlePoint(to)
            val start = RoomState(startPoint, from)
            var bestResult: Long? = null

            distances[start] = 0L
            priorityQueue.add(start to 0L)

            while (priorityQueue.isNotEmpty()) {
                val (currentState, currentDistance) = priorityQueue.poll()

                if (currentDistance > distances.getValue(currentState)) continue
                if (bestResult != null && currentDistance >= bestResult) continue

                if (currentState.room == endPoint) {
                    val finalCost = connections[currentState.room.value]?.cost(currentState.enteredFrom, to)

                    if (finalCost != null) {
                        val totalCost = currentDistance + finalCost
                        if (bestResult == null || totalCost < bestResult) {
                            bestResult = totalCost
                        }
                    }

                    continue
                }

                currentState.neighboursWithCost(connections).forEach { (neighbor, cost) ->
                    val newDistance = currentDistance + cost
                    if (newDistance < distances.getValue(neighbor)) {
                        distances[neighbor] = newDistance
                        priorityQueue.add(neighbor to newDistance)
                    }
                }
            }

            return bestResult
        }
    }

    private class Room(val name: Char, val recursiveMap: RecursiveMap, val mundaneMap: MundaneMap)

    private class RoomConnections(val connections: List<EntranceConnection<*>>) {

        fun cost(from: Direction, to: Direction): Long? = connections.firstOrNull { it.isConnection(from, to) }?.cost

        fun hasConnectionWith(direction: Direction): Boolean = connections.any { it.from.direction == direction || it.to.direction == direction }

        companion object {
            private val directionPairs = listOf(
                Direction.W to Direction.N,
                Direction.W to Direction.E,
                Direction.W to Direction.S,
                Direction.E to Direction.N,
                Direction.E to Direction.S,
                Direction.N to Direction.S
            )

            fun from(map: MundaneMap) = RoomConnections(map.connections)

            fun from(map: RecursiveMap, connections: Map<Char, RoomConnections>, findPath: (RecursiveMap, Direction, Direction, Map<Char, RoomConnections>) -> Long?) = RoomConnections(
                directionPairs.mapNotNull { (from, to) ->
                    findPath(map, from, to, connections)?.let { cost -> EntranceConnection(Entrance(map.middlePoint(from), from), Entrance(map.middlePoint(to), to), cost) }
                }
            )
        }
    }

    private data class RoomState(val room: RecursiveMapPoint, val enteredFrom: Direction) {
        fun neighboursWithCost(connections: Map<Char, RoomConnections>) =
            room.neighboursWithDirection().mapNotNull { (direction, neighbor) ->
                if (direction == enteredFrom)
                    return@mapNotNull null

                val cost = connections[room.value]?.cost(enteredFrom, direction) ?: return@mapNotNull null

                RoomState(neighbor, direction.turnBack()) to cost + 1
            }
    }

    private class RecursiveMap(input: String, cellFactory: (Char, Position) -> RecursiveMapPoint) : Grid<RecursiveMapPoint>(input, cellFactory) {

        fun middlePoint(direction: Direction): RecursiveMapPoint =
            when (direction) {
                Direction.W -> getCell(0, height / 2)
                Direction.E -> getCell(width - 1, height / 2)
                Direction.N -> getCell(width / 2, 0)
                Direction.S -> getCell(width / 2, height - 1)
            }!!

        fun useConnections(connections: Map<Char, RoomConnections>) {
            cells.forEach { it.connections = connections }
        }
    }

    private class RecursiveMapPoint(position: Position, c: Char) : Cell<RecursiveMapPoint>(position, c) {
        lateinit var connections: Map<Char, RoomConnections>

        private fun canGo(neighbour: RecursiveMapPoint?, direction: Direction): Boolean {
            if (neighbour == null) return false

            val thisConnections = connections[value] ?: return false
            val neighbourConnections = neighbour.connections[neighbour.value] ?: return false

            return when (direction) {
                Direction.W -> thisConnections.hasConnectionWith(Direction.W) && neighbourConnections.hasConnectionWith(Direction.E)
                Direction.E -> thisConnections.hasConnectionWith(Direction.E) && neighbourConnections.hasConnectionWith(Direction.W)
                Direction.N -> thisConnections.hasConnectionWith(Direction.N) && neighbourConnections.hasConnectionWith(Direction.S)
                Direction.S -> thisConnections.hasConnectionWith(Direction.S) && neighbourConnections.hasConnectionWith(Direction.N)
            }
        }

        override fun canGoN() = canGo(n, Direction.N)
        override fun canGoS() = canGo(s, Direction.S)
        override fun canGoW() = canGo(w, Direction.W)
        override fun canGoE() = canGo(e, Direction.E)

        override fun canGoNW() = false
        override fun canGoNE() = false
        override fun canGoSW() = false
        override fun canGoSE() = false
    }

    private class MundaneMap(input: String, cellFactory: (Char, Position) -> MundaneMapPoint) : Grid<MundaneMapPoint>(input, cellFactory) {
        private val entrances = findEntrances()
        val connections = findConnections()

        private fun findEntrances() = cells.filter { isPositionOnEdge(it.position) && it.isWalkable }.map { Entrance(it, entranceDirection(it)) }

        private fun findConnections() =
            entrances.indices.flatMap { i ->
                (i + 1 until entrances.size).mapNotNull { j ->
                    val from = entrances[i]
                    val to = entrances[j]
                    from.point.findShortestPath(to.point)?.let { path -> EntranceConnection(from = from, to = to, cost = path.connections.toLong()) }
                }
            }

        private fun entranceDirection(point: MundaneMapPoint): Direction =
            when {
                point.position.x == 0 -> Direction.W
                point.position.x == width - 1 -> Direction.E
                point.position.y == 0 -> Direction.N
                point.position.y == height - 1 -> Direction.S
                else -> error("Point is not an entrance: ${point.position}")
            }
    }

    private class MundaneMapPoint(position: Position, c: Char) : Cell<MundaneMapPoint>(position, c) {
        val isWalkable = value == '.'

        override fun canGoN() = n?.isWalkable == true
        override fun canGoS() = s?.isWalkable == true
        override fun canGoW() = w?.isWalkable == true
        override fun canGoE() = e?.isWalkable == true

        override fun canGoNW() = false
        override fun canGoNE() = false
        override fun canGoSW() = false
        override fun canGoSE() = false
    }

    private class Entrance<T : Cell<T>>(val point: T, val direction: Direction)

    private class EntranceConnection<T : Cell<T>>(val from: Entrance<T>, val to: Entrance<T>, val cost: Long) {
        fun isConnection(first: Direction, second: Direction): Boolean =
            (from.direction == first && to.direction == second) || (from.direction == second && to.direction == first)
    }
}
