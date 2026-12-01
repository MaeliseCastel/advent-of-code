package maelise.castel.adventofcode.year2024

import maelise.castel.adventofcode.year2024.Quadrant.FOUR
import maelise.castel.adventofcode.year2024.Quadrant.MIDDLE
import maelise.castel.adventofcode.year2024.Quadrant.ONE
import maelise.castel.adventofcode.year2024.Quadrant.THREE
import maelise.castel.adventofcode.year2024.Quadrant.TWO
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

fun calendarDay14() {
    val robotsStartingPositionAndVelocity = {}.javaClass.getResource("/year2024/calendar_day_14.txt")!!.readText().lines()
    val robots = robotsStartingPositionAndVelocity.map { positionAndVelocity ->
        val flatPositionAndVelocity = positionAndVelocity.split(" ")
        val flatPosition = flatPositionAndVelocity[0].split("p=")[1].split(",")
        val flatVelocity = flatPositionAndVelocity[1].split("v=")[1].split(",")
        Robot(
            Coordinates(flatPosition[1].toInt(), flatPosition[0].toInt()),
            Coordinates(flatVelocity[1].toInt(), flatVelocity[0].toInt()),
        )
    }
    val nbLines = 103
    val nbColumns = 101

    var index = 0
    var highestProximityScore = Pair(0, Double.MIN_VALUE)
    while (index < 10000) {
        var proximityScore = 0.0
        robots.forEach { robot ->
            robot.moveOnGrid(nbLines, nbColumns)
            proximityScore += robot.computeProximityScore(robots, nbLines, nbColumns)
        }
        index++
        if (proximityScore > highestProximityScore.second) {
            highestProximityScore = Pair(index, proximityScore)
        }
    }
    println(highestProximityScore)
    var quadrant1 = 0
    var quadrant2 = 0
    var quadrant3 = 0
    var quadrant4 = 0
    robots.forEach { robot ->
        val quadrant = robot.getQuadrant(nbLines, nbColumns)
        when (quadrant) {
            ONE -> quadrant1 += 1
            TWO -> quadrant2 += 1
            THREE -> quadrant3 += 1
            FOUR -> quadrant4 += 1
            MIDDLE -> return@forEach
        }
    }
    println(quadrant1 * quadrant2 * quadrant3 * quadrant4)
}

private data class Robot(var position: Coordinates, val velocity: Coordinates) {
    fun moveOnGrid(nbLines: Int, nbColumns: Int) {
        val line = ((position.line + velocity.line) % nbLines + nbLines) % nbLines
        val column = ((position.column + velocity.column) % nbColumns + nbColumns) % nbColumns
        position = Coordinates(line, column)
    }

    fun getQuadrant(nbLines: Int, nbColumns: Int): Quadrant {
        val middle = Coordinates(nbLines / 2, nbColumns / 2)
        if (position.line == middle.line || position.column == middle.column) return MIDDLE
        if (position.line < middle.line && position.column < middle.column) return ONE
        if (position.line < middle.line) return TWO
        if (position.column < middle.column) return THREE
        return FOUR
    }

    fun computeProximityScore(robots: List<Robot>, nbLines: Int, nbColumns: Int): Double {
        val maxDistance = sqrt(nbLines.toDouble()).pow(2) + sqrt(nbColumns.toDouble()).pow(2)
        return robots.sumOf { robot ->
            if (robot == this) 0.0
            else computeProximityScore(robot, maxDistance)
        }
    }

    private fun computeProximityScore(robot: Robot, maxDistance: Double): Double {
        val euclideanDistance =
            sqrt(abs(robot.position.line - this.position.line).toDouble()).pow(2) + sqrt(abs(robot.position.column - this.position.column).toDouble()).pow(
                2,
            )
        return 1 - (euclideanDistance / maxDistance).coerceIn(0.0, 1.0)
    }
}

private enum class Quadrant {
    ONE, TWO, THREE, FOUR, MIDDLE
}
