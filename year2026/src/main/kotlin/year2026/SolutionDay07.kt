package year2026

import com.microsoft.z3.Context
import com.microsoft.z3.Status
import common.BaseSolution
import common.Position

fun main() = println(SolutionDay07().result())

class SolutionDay07 : BaseSolution() {

    override val day = 7

    private val locations = input().lines().filter { it.isNotBlank() }
        .map { line ->
            val (name, description) = line.split(" is ", limit = 2)
            Location(name, description)
        }
    private val locationsByName = locations.associateBy { it.name }
    private val xLocation = locations.single { it.name == "X" }

    init {
        SimpleLocalizer().findAll()
    }

    override fun task1(): String {
        return locationsByName["SHOVEL"]?.pos?.toString() ?: "No location found"
    }

    override fun task2(): String {
        return EquationsBasedLocalizer().find(xLocation).toString()
    }

    private inner class SimpleLocalizer {

        fun findAll() {
            val queue = locations.filter { it.pos == null }.toMutableList()
            while (queue.isNotEmpty()) {
                val next = queue.firstOrNull { location -> location.args.all { locationsByName[it]?.pos != null } } ?: return
                val args = next.args.associateWith { name -> locationsByName.getValue(name).pos!! }
                next.calcPosition(args).let { next.pos = it }
                queue.remove(next)
            }
        }
    }

    private inner class EquationsBasedLocalizer {

        fun find(target: Location): Position {
            Context().use { ctx ->
                val solver = ctx.mkSolver()
                val allLocations = locations.map { it.name }.toSet() + locations.flatMap { it.args }
                val allVariables = allLocations.associateWith { name -> ctx.mkIntConst("${name}_x") to ctx.mkIntConst("${name}_y") }

                val (targetX, targetY) = allVariables.getValue(target.name)

                // Add equations for all locations.
                locations.forEach { location ->
                    val (x, y) = allVariables.getValue(location.name)

                    when {
                        // x = a.x
                        // y = a.y
                        location.isExact -> {
                            val a = location.pos!!
                            solver.add(
                                ctx.mkEq(x, ctx.mkInt(a.x)),
                                ctx.mkEq(y, ctx.mkInt(a.y))
                            )
                        }

                        // x = a.x + dx
                        // y = a.y + dy
                        location.isShifted -> {
                            val (dx, dy) = location.shiftOffset!!
                            val (ax, ay) = allVariables.getValue(location.args.first())
                            solver.add(
                                ctx.mkEq(x, ctx.mkAdd(ax, ctx.mkInt(dx))),
                                ctx.mkEq(y, ctx.mkAdd(ay, ctx.mkInt(dy)))
                            )
                        }

                        // x = (a.x + b.x) / 2
                        // y = (a.y + b.y) / 2
                        location.isBetween -> {
                            val (a, b) = location.args.map { allVariables.getValue(it) }
                            val ax = a.first
                            val ay = a.second
                            val bx = b.first
                            val by = b.second
                            solver.add(
                                ctx.mkEq(x, ctx.mkDiv(ctx.mkAdd(ax, bx), ctx.mkInt(2))),
                                ctx.mkEq(y, ctx.mkDiv(ctx.mkAdd(ay, by), ctx.mkInt(2)))
                            )
                        }
                    }
                }

                check(solver.check() == Status.SATISFIABLE) {
                    "Cannot solve position for ${target.name}"
                }

                return Position(
                    solver.model.eval(targetX, true).toString().toInt(),
                    solver.model.eval(targetY, true).toString().toInt()
                )
            }
        }
    }

    private data class Location(val name: String, val description: String, var pos: Position? = null) {
        val isExact = description.startsWith("at")
        val isShifted = description.startsWith("+") || description.startsWith("-")
        val isBetween = description.startsWith("between")

        val args: List<String> = when {
            isExact -> emptyList()
            isShifted -> listOf(description.substringAfter("from ").trim())
            isBetween -> description.substringAfter("between ").split(" and ").map { it.trim() }
            else -> error("Unknown location description: $description")
        }

        val shiftOffset: Pair<Int, Int>? = if (isShifted) {
            val (dx, dy) = description.substringBefore(" from ").replace(",", " ").trim().split(Regex("\\s+")).map { it.toInt() }
            dx to dy
        } else {
            null
        }

        init {
            if (isExact) {
                val (x, y) = description.substringAfterLast("at ").replace(",", " ").trim().split(Regex("\\s+"))
                pos = Position(x.toInt(), y.toInt())
            }
        }

        fun calcPosition(argValues: Map<String, Position>): Position {
            return when {
                isShifted -> {
                    argValues.getValue(args.first()).shift(shiftOffset!!)
                }

                isBetween -> {
                    val (pos1, pos2) = args.map { argValues.getValue(it) }
                    Position((pos1.x + pos2.x) / 2, (pos1.y + pos2.y) / 2)
                }

                else -> error("Cannot calculate position for $name")
            }
        }
    }
}
