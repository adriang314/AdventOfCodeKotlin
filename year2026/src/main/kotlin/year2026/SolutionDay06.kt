package year2026

import common.BaseSolution
import common.Position
import org.jgrapht.alg.interfaces.ShortestPathAlgorithm
import org.jgrapht.alg.shortestpath.BFSShortestPath
import org.jgrapht.graph.DefaultEdge
import org.jgrapht.graph.SimpleGraph

fun main() = println(SolutionDay06().result())

class SolutionDay06 : BaseSolution() {

    override val day = 6

    private val graph = SimpleGraph<String, DefaultEdge>(DefaultEdge::class.java)
    private val shortestPaths: BFSShortestPath<String, DefaultEdge>
    private val vertexCount: Int
    private val vertices: Set<String>
    private val neighbours: Map<String, List<String>>
    private val positionShifts = listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)

    init {
        input().split("\r\n").forEach { line ->
            val parts = line.split(",")
            val vertices = parts[0].split("-")

            graph.addVertex(vertices[0])
            graph.addVertex(vertices[1])
            graph.addEdge(vertices[0], vertices[1])

            for (i in 1 until parts.size) {
                graph.addVertex(parts[i])
                graph.addEdge(vertices[0], parts[i])
            }
        }

        shortestPaths = BFSShortestPath(graph)
        vertexCount = graph.vertexSet().size
        vertices = graph.vertexSet()

        neighbours = graph.vertexSet().associateWith { vertex ->
            graph.edgesOf(vertex).map { edge ->
                val source = graph.getEdgeSource(edge)
                val target = graph.getEdgeTarget(edge)
                if (source == vertex) target else source
            }
        }
    }

    override fun task1(): String {
        return graph.vertexSet().minBy { vertex ->
            val paths = shortestPaths.getPaths(vertex)

            graph.vertexSet().maxOf { other -> paths.getWeight(other) }
        }
    }

    override fun task2(): String {
        val knownPositions = mapOf(
            "1" to Position(47, 30),
            "2" to Position(29, 59),
            "3" to Position(56, 35)
        )

        return calculatePositions(knownPositions).getValue("2026").toString()
    }

    private data class VertexPaths(val name: String, val position: Position, val paths: ShortestPathAlgorithm.SingleSourcePaths<String, DefaultEdge>)

    private data class CalculationState(val calculatedPositions: Map<String, Position>)

    private fun calculatePositions(knownVertexPositions: Map<String, Position>): Map<String, Position> {
        val knownVertexPaths = knownVertexPositions.map { (vertex, position) -> VertexPaths(vertex, position, shortestPaths.getPaths(vertex)) }
        val knownVertexDistances = vertices.associateWith { vertex -> knownVertexPaths.associate { known -> known.name to known.paths.getWeight(vertex).toInt() } }

        fun isValidPosition(vertex: String, position: Position, calculationState: CalculationState): Boolean {
            if (position in calculationState.calculatedPositions.values) return false

            // testing if distance to all known vertex is equal to expected (calculated from graph)
            for ((knownVertex, graphDistance) in knownVertexDistances.getValue(vertex)) {
                val knownVertexPosition = knownVertexPositions.getValue(knownVertex)
                val distance = position.distanceTo(knownVertexPosition).toInt()
                if (distance != graphDistance) return false
            }

            // testing if distance to all known neighbours is equal to 1 (calculated from graph)
            for (neighbourPosition in neighbours.getValue(vertex).mapNotNull { calculationState.calculatedPositions[it] }) {
                val distance = position.distanceTo(neighbourPosition).toInt()
                if (distance != 1) return false
            }

            return true
        }

        // Finds valid positions adjacent to already calculated neighbours of the given vertex
        fun findNeighbourPositions(vertex: String, calculationState: CalculationState): List<Position> {
            val neighbourPositions = neighbours.getValue(vertex)
                .mapNotNull { calculationState.calculatedPositions[it] }
                .flatMap { position -> positionShifts.map { (dx, dy) -> position.shift(dx, dy) } }
                .toSet()

            return neighbourPositions.filter { isValidPosition(vertex, it, calculationState) }
        }

        // Selects the uncalculated vertex with the most already calculated neighbours
        fun findVertexToCalculate(calculatedPositions: Map<String, Position>): String {
            return vertices
                .filter { it !in calculatedPositions }
                .filter { vertex -> neighbours.getValue(vertex).any { it in calculatedPositions } }
                .maxBy { vertex -> neighbours.getValue(vertex).count { it in calculatedPositions } }
        }

        val queue = ArrayDeque(listOf(CalculationState(knownVertexPositions)))
        while (queue.isNotEmpty()) {
            val state = queue.removeLast()
            if (state.calculatedPositions.size == vertexCount) {
                return state.calculatedPositions
            }

            val vertex = findVertexToCalculate(state.calculatedPositions)
            val neighbourPositions = findNeighbourPositions(vertex, state)
            for (neighbourPosition in neighbourPositions) {
                val nextCalculationState = CalculationState(state.calculatedPositions + (vertex to neighbourPosition))
                queue.addLast(nextCalculationState)
            }
        }

        throw IllegalStateException("No solution found")
    }
}
