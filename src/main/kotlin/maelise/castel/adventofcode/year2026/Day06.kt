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

    val knownCoordinates = mutableSetOf(1 to Pair(47, 30), 2 to Pair(29, 59), 3 to Pair(56, 35))
    val rotatedMatrix = rotateMatrixToFitCoordinates(matrixLight, knownCoordinates)

    val light1Coordinates =
        rotatedMatrix.grid
            .flatMapIndexed { lineIndex, line ->
                line.mapIndexedNotNull { columnIndex, light ->
                    if (light == 1) {
                        lineIndex to columnIndex
                    } else null
                }
            }
            .first()

    val shiftOfCoordinates =
        Pair(
            knownCoordinates.single { it.first == 1 }.second.first - light1Coordinates.first,
            knownCoordinates.single { it.first == 1 }.second.second - light1Coordinates.second,
        )

    val coordinatesOf2026 =
        rotatedMatrix.grid
            .flatMapIndexed { lineIndex, line ->
                line.mapIndexedNotNull { columnIndex, light ->
                    if (light == 2026) {
                        lineIndex + shiftOfCoordinates.first to columnIndex + shiftOfCoordinates.second
                    } else null
                }
            }
            .first()
    println("Coordinates of light 2026: $coordinatesOf2026")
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

private fun rotateMatrixToFitCoordinates(
    matrix: Matrix<Int>,
    knownCoordinates: Set<Pair<Int, Pair<Int, Int>>>,
): Matrix<Int> {
    val distancesBetweenKnownCoordinates =
        knownCoordinates
            .flatMap { (light, coordinates) ->
                knownCoordinates.mapNotNull { (otherLight, otherCoordinates) ->
                    if (light == otherLight) return@mapNotNull null
                    LightDistance.create(
                        light to coordinates,
                        otherLight to otherCoordinates,
                    )
                }
            }
            .toSet()

    var rotatedMatrix = matrix.grid
    var isMatrixWellOriented = false
    do {
        val light1 =
            rotatedMatrix
                .flatMapIndexed { lineIndex, line ->
                    line.mapIndexedNotNull { columnIndex, light ->
                        if (light == 1) {
                            1 to (lineIndex to columnIndex)
                        } else null
                    }
                }
                .first()
        val light2 =
            rotatedMatrix
                .flatMapIndexed { lineIndex, line ->
                    line.mapIndexedNotNull { columnIndex, light ->
                        if (light == 2) {
                            2 to (lineIndex to columnIndex)
                        } else null
                    }
                }
                .first()
        val light3 =
            rotatedMatrix
                .flatMapIndexed { lineIndex, line ->
                    line.mapIndexedNotNull { columnIndex, light ->
                        if (light == 3) {
                            3 to (lineIndex to columnIndex)
                        } else null
                    }
                }
                .first()

        if (areDistancesEqual(light1, light2, distancesBetweenKnownCoordinates, light3)) {
            isMatrixWellOriented = true
        } else {
            rotatedMatrix = rotatedMatrix.rotate90DegreesClockwise()
        }
    } while (!isMatrixWellOriented)

    return Matrix(rotatedMatrix)
}

private fun areDistancesEqual(
    light1: Pair<Int, Pair<Int, Int>>,
    light2: Pair<Int, Pair<Int, Int>>,
    distancesBetweenKnownCoordinates: Set<LightDistance>,
    light3: Pair<Int, Pair<Int, Int>>,
): Boolean {
    val distanceLight1And2 = LightDistance.create(light1, light2) == distancesBetweenKnownCoordinates.get(1, 2)
    val distanceLight1And3 = LightDistance.create(light1, light3) == distancesBetweenKnownCoordinates.get(1, 3)
    val distanceLight2And3 = LightDistance.create(light2, light3) == distancesBetweenKnownCoordinates.get(2, 3)
    return distanceLight1And2 && distanceLight1And3 && distanceLight2And3
}

private data class LightDistance(val light1: Int, val light2: Int, val lineDistance: Int, val columnDistance: Int) {
    companion object {
        fun create(light1: Pair<Int, Pair<Int, Int>>, light2: Pair<Int, Pair<Int, Int>>): LightDistance {
            return LightDistance(
                light1.first,
                light2.first,
                distance(light1.second.first, light1.second.second, light2.second.first, light2.second.second).first,
                distance(light1.second.first, light1.second.second, light2.second.first, light2.second.second).second,
            )
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is LightDistance) return false

        return ((light1 == other.light1 && light2 == other.light2) ||
            (light1 == other.light2 && light2 == other.light1)) &&
            lineDistance == other.lineDistance &&
            columnDistance == other.columnDistance
    }

    override fun hashCode(): Int {
        var result = light1.hashCode() + light2.hashCode()
        result = 31 * result + lineDistance
        result = 31 * result + columnDistance
        return result
    }
}

private fun distance(line1: Int, column1: Int, line2: Int, column2: Int): Pair<Int, Int> {
    return Pair(
        kotlin.math.abs(line1 - line2),
        kotlin.math.abs(column1 - column2),
    )
}

private fun Set<LightDistance>.get(light1: Int, light2: Int): LightDistance? {
    return this.singleOrNull { (l1, l2) -> (l1 == light1 && l2 == light2) || (l1 == light2 && l2 == light1) }
}

private fun List<List<Int>>.rotate90DegreesClockwise(): MutableList<MutableList<Int>> {
    val numberOfRows = this.size
    val numberOfColumns = this[0].size
    val rotatedMatrix = mutableListOf<MutableList<Int>>()
    for (column in 0 until numberOfColumns) {
        val newRow = mutableListOf<Int>()
        for (row in numberOfRows - 1 downTo 0) {
            newRow.add(this[row][column])
        }
        rotatedMatrix.add(newRow)
    }
    return rotatedMatrix
}
