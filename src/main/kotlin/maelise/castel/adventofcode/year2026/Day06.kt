package maelise.castel.adventofcode.year2026

import java.util.*
import kotlin.math.sqrt
import maelise.castel.adventofcode.common.utils.Matrix
import maelise.castel.adventofcode.common.utils.readLines

fun main() {
    val connectionsByLight = mutableMapOf<Int, MutableList<Int>>()
    readLines("/year2026/day06.txt").forEach { line ->
        val splitLine = line.split("-")
        val light = splitLine[0].toInt()
        val connections = splitLine[1].split(",").map { it.toInt() }
        connectionsByLight[light] =
            connectionsByLight.getOrDefault(light, mutableListOf()).apply {
                addAll(connections)
            }
        connections.forEach { connection ->
            connectionsByLight[connection] =
                connectionsByLight.getOrDefault(connection, mutableListOf()).apply {
                    add(light)
                }
        }
    }

    // it's a square matrix, so we can calculate the length of the matrix by taking the square root of the number of
    // lights
    val matrixLength = sqrt(connectionsByLight.size.toDouble()).toInt()
    val emptyMatrixLight =
        Matrix(
            (0 until matrixLength).map {
                (0 until matrixLength).map { -1 }
            }
        )

    val matrixLight = fillMatrixWithConnections(emptyMatrixLight, connectionsByLight)
    println(matrixLight.getMiddlePoint())
}

private fun Matrix<Int>.getMiddlePoint() = this.grid[this.numberOfRows / 2][this.numberOfColumns / 2]

private fun Map<Int, List<Int>>.getCorners(): List<Pair<Int, List<Int>>> =
    this.mapNotNull { (light, connections) ->
        if (connections.size == 2) light to connections else null
    }

private fun Map<Int, List<Int>>.getBorders(): Map<Int, List<Int>> =
    this.mapNotNull { (light, connections) ->
            if (connections.size == 3) light to connections else null
        }
        .toMap()

private fun fillMatrixWithConnections(
    matrix: Matrix<Int>,
    connectionsByLight: Map<Int, List<Int>>,
): Matrix<Int> {
    val corners = connectionsByLight.getCorners()
    val borders = connectionsByLight.getBorders()
    val cornerAndBordersFilledMatrix =
        fillMatrixWithCornerAndBorders(matrix, corners, borders + corners.associate { it.first to it.second })
    return fillMatrixWithInnerLights(cornerAndBordersFilledMatrix, connectionsByLight)
}

private fun fillMatrixWithCornerAndBorders(
    matrix: Matrix<Int>,
    corners: List<Pair<Int, List<Int>>>,
    connectionsByLight: Map<Int, List<Int>>,
): Matrix<Int> {
    val cornerAndBordersFilledMatrix =
        matrix.grid.map { row ->
            mutableListOf(*row.toTypedArray())
        }

    val maximumDistance = matrix.numberOfRows

    val leftTopCorner = corners[0].first
    var rightTopCorner: Int? = null
    var topBorder: List<Int>?
    var index = 0
    val connectionsByLight = connectionsByLight + corners.associate { it.first to it.second }
    do {
        index++
        topBorder = findPath(leftTopCorner, corners[index].first, connectionsByLight, maximumDistance)
        if (topBorder != null) {
            rightTopCorner = corners[index].first
        }
    } while (rightTopCorner == null)

    var leftBottomCorner: Int? = null
    var leftBorder: List<Int>? = null
    index = 0
    do {
        index++
        if (corners[index].first == rightTopCorner) continue
        leftBorder = findPath(leftTopCorner, corners[index].first, connectionsByLight, maximumDistance)
        if (leftBorder != null) {
            leftBottomCorner = corners[index].first
        }
    } while (leftBottomCorner == null)

    var rightBottomCorner: Int? = null
    var bottomBorder: List<Int>? = null
    index = 0
    do {
        index++
        if (corners[index].first == rightTopCorner || corners[index].first == leftBottomCorner) continue
        bottomBorder = findPath(leftBottomCorner, corners[index].first, connectionsByLight, maximumDistance)
        if (bottomBorder != null) {
            rightBottomCorner = corners[index].first
        }
    } while (rightBottomCorner == null)

    val rightBorder = findPath(rightTopCorner, rightBottomCorner, connectionsByLight, maximumDistance)!!

    topBorder!!.forEachIndexed { index, light ->
        cornerAndBordersFilledMatrix[0][index] = light
    }

    rightBorder.forEachIndexed { index, light ->
        cornerAndBordersFilledMatrix[index][cornerAndBordersFilledMatrix[0].lastIndex] = light
    }

    bottomBorder!!.forEachIndexed { index, light ->
        cornerAndBordersFilledMatrix[cornerAndBordersFilledMatrix.lastIndex][index] = light
    }

    leftBorder!!.forEachIndexed { index, light ->
        cornerAndBordersFilledMatrix[index][0] = light
    }

    return Matrix(cornerAndBordersFilledMatrix)
}

private fun fillMatrixWithInnerLights(
    matrix: Matrix<Int>,
    connectionsByLight: Map<Int, List<Int>>,
): Matrix<Int> {
    val innerLightsFilledMatrix =
        matrix.grid.map { row ->
            mutableListOf(*row.toTypedArray())
        }

    val maximumDistance = matrix.numberOfRows
    (1 until maximumDistance - 1).forEach { line ->
        val path =
            findPath(
                innerLightsFilledMatrix[line][0],
                innerLightsFilledMatrix[line][maximumDistance - 1],
                connectionsByLight,
                maximumDistance,
            )
        path?.forEachIndexed { index, light ->
            innerLightsFilledMatrix[line][index] = light
        }
    }

    return Matrix(innerLightsFilledMatrix)
}

// Dijkstra algorithm to find the shortest path between two lights, given the connections between them
private fun findPath(
    startLight: Int,
    goalLight: Int,
    connectionsByLight: Map<Int, List<Int>>,
    maximumDistance: Int,
): List<Int>? {
    val unvisitedNodes = PriorityQueue<PathState>(compareBy { it.distance })
    unvisitedNodes.addAll(connectionsByLight[startLight]!!.map { PathState(it, 1, PathState(startLight, 0, null)) })
    val alreadyVisitedNodes = mutableSetOf<Int>()
    while (unvisitedNodes.isNotEmpty()) {
        val currentNode = unvisitedNodes.poll()
        if (currentNode.light == goalLight && currentNode.distance < maximumDistance) {
            return buildPath(currentNode)
        }
        if (currentNode.light in alreadyVisitedNodes) continue
        alreadyVisitedNodes.add(currentNode.light)
        val nextLights =
            connectionsByLight[currentNode.light]?.filter { it != currentNode.previousState?.light } ?: emptyList()
        unvisitedNodes.addAll(nextLights.map { PathState(it, currentNode.distance + 1, currentNode) })
    }
    return null
}

private data class PathState(
    val light: Int,
    val distance: Int,
    val previousState: PathState?,
)

private fun buildPath(
    currentNode: PathState,
): List<Int> {
    val path = mutableListOf(currentNode.light)
    var previousLight = currentNode.previousState
    while (previousLight != null) {
        path.add(previousLight.light)
        previousLight = previousLight.previousState
    }
    return path.reversed()
}
