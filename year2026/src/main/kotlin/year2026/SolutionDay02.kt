package year2026

import common.BaseSolution

fun main() = println(SolutionDay02().result())

class SolutionDay02 : BaseSolution() {

    override val day = 2

    private val program = Program(input().map { Waypoint.from(it) })

    override fun task1(): String {
        return program.execute().toString()
    }

    override fun task2(): String {
        return program.findLongestDistanceProgram().execute().toString()
    }

    private class Program(val waypoints: List<Waypoint>) {
        fun execute(): Int {
            var distance = 0
            var waypointPosition = 0
            var currWaypoint = waypoints.first()
            while (true) {
                val nextWaypoint = waypoints.getOrNull(waypointPosition++) ?: return distance
                distance += currWaypoint.distance(nextWaypoint)
                currWaypoint = nextWaypoint
            }
        }

        fun findLongestDistanceProgram(): Program {
            val longestDistanceProgram = mutableListOf<Waypoint>()
            val currWaypoints = waypoints.toMutableList()
            var currWaypoint = currWaypoints.first()
            while (true) {
                currWaypoints.remove(currWaypoint)
                longestDistanceProgram.add(currWaypoint)
                currWaypoint = nextWaypoint(currWaypoints, currWaypoint) ?: return Program(longestDistanceProgram)
            }
        }

        private fun nextWaypoint(waypoints: List<Waypoint>, currWaypoint: Waypoint): Waypoint? {
            var nextWaypoint: Waypoint? = currWaypoint
            var coveredWaypoints = 0
            while (nextWaypoint != null && !waypoints.contains(nextWaypoint)) {
                nextWaypoint = nextWaypoint.previous()
                if (++coveredWaypoints > Waypoint.entries.size) {
                    return null
                }
            }
            return nextWaypoint
        }
    }

    private enum class Waypoint(val c: Char, val position: Int) {
        RED('r', 0),
        ORANGE('o', 1),
        YELLOW('y', 2),
        GREEN('g', 3),
        BLUE('b', 4),
        VIOLET('v', 5);

        fun previous(): Waypoint {
            return entries.single { it.position == (entries.size + this.position - 1) % entries.size }
        }

        fun distance(next: Waypoint): Int {
            return if (next.position > this.position) {
                next.position - this.position
            } else {
                next.position - this.position + entries.size
            }
        }

        companion object {
            fun from(c: Char): Waypoint {
                return entries.single { it.c == c }
            }
        }
    }
}
