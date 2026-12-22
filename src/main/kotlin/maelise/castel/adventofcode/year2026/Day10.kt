package maelise.castel.adventofcode.year2026

import maelise.castel.adventofcode.common.utils.Matrix
import maelise.castel.adventofcode.common.utils.Point
import maelise.castel.adventofcode.common.utils.readLines
import java.util.PriorityQueue

private const val ROBOT = '@'
private const val CRISTAL = '#'
private const val SHELTER = 'S'

fun main() {
    val regions = mutableListOf<Matrix<Char>>()
    val currentRegion = mutableListOf<MutableList<Char>>()
    readLines("/year2026/day10.txt").forEach { line ->
        if (line.isEmpty()) {
            val regionToAdd = currentRegion.map { it.toList() }.toList()
            regions.add(Matrix(regionToAdd))
            currentRegion.clear()
        } else {
            currentRegion.add(line.toMutableList())
        }
    }

    val minimumInstructionsByRegion = regions.map { region ->
        val paths = region
            .putRobotsToShelters()

        paths.entries.sumOf { (_, path) -> path.size - 1 }
    }

    var totalInstructions = 1L
    minimumInstructionsByRegion.forEach { instructions ->
        totalInstructions *= instructions
    }

    println(minimumInstructionsByRegion)
    println("multiplication of all minimum instructions: $totalInstructions")
}

private fun Matrix<Char>.putRobotsToShelters(): Map<Point, List<Point>> {
    val robots = mutableListOf<Point>()
    val shelters = mutableListOf<Point>()

    for (i in 0 until numberOfRows) {
        for (j in 0 until numberOfColumns) {
            when (grid[i][j]) {
                ROBOT -> robots.add(Point(i, j))
                SHELTER -> shelters.add(Point(i, j))
            }
        }
    }

    val pathsToSheltersByRobots = robots.associateWith { robot ->
        val accessibleShelters = shelters.mapNotNull { shelter ->
            val pathToShelter = getPath(robot, shelter, this)
            if (pathToShelter != null) shelter to pathToShelter else null
        }
        accessibleShelters
    }

    val minimizedPaths = pathsToSheltersByRobots.map { (robot, shelterPaths) ->
        robot to shelterPaths.minBy { (_, path) -> path.size }.second
    }.associate { (robot, path) -> robot to path }


    return minimizedPaths
}

private fun getPath(start: Point, end: Point, matrix: Matrix<Char>): List<Point>? {
    val visited = mutableSetOf<Point>()
    val unvisitedNodes = PriorityQueue<Node>(compareBy { it.distance })
    unvisitedNodes.add(Node(start, null, 0))
    visited.add(start)

    while (unvisitedNodes.isNotEmpty()) {
        val current = unvisitedNodes.remove()
        if (current.point == end) return buildPath(current)

        val neighbors =
            listOf(
                Point(current.point.line - 1, current.point.column),
                Point(current.point.line + 1, current.point.column),
                Point(current.point.line, current.point.column - 1),
                Point(current.point.line, current.point.column + 1),
            )

        for (neighbor in neighbors) {
            if (isValidMove(neighbor, matrix) && neighbor !in visited) {
                visited.add(neighbor)
                unvisitedNodes.add(Node(neighbor, current, current.distance + 1))
            }
        }
    }

    return null
}

private fun buildPath(current: Node?): MutableList<Point> {
    val path = mutableListOf<Point>()
    var node: Node? = current
    while (node != null) {
        path.add(0, node.point)
        node = node.previousNode
    }
    return path
}

private fun isValidMove(point: Point, matrix: Matrix<Char>): Boolean {
    return matrix.isPointOnGrid(point.line, point.column) && matrix.grid[point.line][point.column] != CRISTAL
}

private fun Map<Point, List<Point>>.transformPathsInDirections(): Map<Point, List<Direction>> {
    return this.mapValues { (_, path) ->
        path.zipWithNext { previousPoint, nextPoint ->
            when {
                nextPoint.line > previousPoint.line -> Direction.DOWN
                nextPoint.line < previousPoint.line -> Direction.UP
                nextPoint.column > previousPoint.column -> Direction.RIGHT
                nextPoint.column < previousPoint.column -> Direction.LEFT
                else -> throw IllegalStateException("Invalid move from $previousPoint to $nextPoint")
            }
        }
    }
}

private enum class Direction {
    UP, DOWN, LEFT, RIGHT
}

private data class Node(val point: Point, val previousNode: Node?, val distance: Int)
