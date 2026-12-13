package maelise.castel.adventofcode.year2026

import maelise.castel.adventofcode.common.utils.Matrix
import maelise.castel.adventofcode.common.utils.readLines

private const val OBSTRUCTION = '#'
private const val DAMAGED = '.'
private const val HORIZONTAL = '-'
private const val VERTICAL = '|'
private const val BELOW_RIGHT = 'F'
private const val BELOW_LEFT = '7'
private const val ABOVE_RIGHT = 'L'
private const val ABOVE_LEFT = 'J'

fun main() {
    val mainboard = Matrix(readLines("/year2026/day09.txt").map { line -> line.toList() })

    val filledMainBoard = mainboard.fillDamaged()

    println("filled mainboard:")
    filledMainBoard.grid.forEach { row ->
        println(row.joinToString(" "))
    }
}

private fun Matrix<Char>.fillDamaged(): Matrix<Char> {
    val filled =
        this.grid.map { row ->
            mutableListOf(*row.toTypedArray())
        }

    var previousUnplacedPositions = filled.sumOf { line ->
        line.count { it == DAMAGED }
    }
    var currentUnplacedPositions = previousUnplacedPositions
    do {
        previousUnplacedPositions = currentUnplacedPositions
        for (line in filled.indices) {
            for (column in filled[line].indices) {
                if (filled[line][column] == DAMAGED) {
                    val trace = getUniquePossibleTrace(line to column, filled)
                    if (trace != null) {
                        filled[line][column] = trace
                        currentUnplacedPositions--
                    }
                }
            }
        }
    } while (previousUnplacedPositions != currentUnplacedPositions)

    return Matrix(filled)
}

private fun getUniquePossibleTrace(position: Pair<Int, Int>, matrix: List<MutableList<Char>>): Char? {
    val neighbors = position.getNeighbors(matrix)
    return when (neighbors.size) {
        2 -> {
            getUniquePossibleTraceWhen2Neighbors(neighbors, matrix)
        }
        3 -> {
            getUniquePossibleTraceWhen3Neighbors(neighbors, matrix)
        }
        4 -> {
            getUniquePossibleTraceWhen4Neighbors(neighbors, matrix)
        }
        else -> null // not possible to have less or more neighbors
    }
}

private fun Pair<Int, Int>.getNeighbors(matrix: List<MutableList<Char>>): List<Neighbor> {
    val (line, column) = this
    val neighbors =
        listOf(
            Neighbor(line - 1 to column, Side.ABOVE),
            Neighbor(line + 1 to column, Side.BELOW),
            Neighbor(line to column - 1, Side.LEFT),
            Neighbor(line to column + 1, Side.RIGHT),
        )

    return neighbors.filter {
        it.isInBounds(matrix) && matrix[it.gridPosition.first][it.gridPosition.second] != OBSTRUCTION
    }
}

private fun Neighbor.isInBounds(matrix: List<MutableList<Char>>): Boolean {
    val (line, column) = this.gridPosition
    return line in matrix.indices && column in matrix[line].indices
}

private fun getUniquePossibleTraceWhen2Neighbors(neighbors: List<Neighbor>, matrix: List<MutableList<Char>>): Char? {
    val neighbor1 = neighbors[0]
    val neighbor2 = neighbors[1]

    return when (neighbor1.relativePosition) {
        Side.ABOVE -> {
            when (neighbor2.relativePosition) {
                Side.BELOW -> {
                    getTraceForAboveBelowNeighbors(matrix, neighbor1, neighbor2)
                }
                Side.LEFT -> {
                    getTraceForAboveLeftNeighbors(matrix, neighbor1, neighbor2)
                }
                Side.RIGHT -> {
                    getTraceForAboveRightNeighbors(matrix, neighbor1, neighbor2)
                }
                else -> null
            }
        }
        Side.BELOW -> {
            when (neighbor2.relativePosition) {
                Side.ABOVE -> {
                    getTraceForAboveBelowNeighbors(matrix, neighbor2, neighbor1)
                }
                Side.LEFT -> {
                    getTraceForBelowLeftNeighbors(matrix, neighbor1, neighbor2)
                }
                Side.RIGHT -> {
                    getTraceForBelowRightNeighbors(matrix, neighbor1, neighbor2)
                }
                else -> null
            }
        }
        Side.LEFT -> {
            when (neighbor2.relativePosition) {
                Side.ABOVE -> {
                    getTraceForAboveLeftNeighbors(matrix, neighbor2, neighbor1)
                }
                Side.BELOW -> {
                    getTraceForBelowLeftNeighbors(matrix, neighbor2, neighbor1)
                }
                Side.RIGHT -> {
                    getTraceForLeftRightNeighbors(matrix, neighbor1, neighbor2)
                }
                else -> null
            }
        }
        Side.RIGHT -> {
            when (neighbor2.relativePosition) {
                Side.ABOVE -> {
                    getTraceForAboveRightNeighbors(matrix, neighbor2, neighbor1)
                }
                Side.BELOW -> {
                    getTraceForBelowRightNeighbors(matrix, neighbor2, neighbor1)
                }
                Side.RIGHT -> {
                    getTraceForLeftRightNeighbors(matrix, neighbor2, neighbor1)
                }
                else -> null
            }
        }
    }
}

private fun getTraceForAboveBelowNeighbors(
    matrix: List<MutableList<Char>>,
    neighbor1: Neighbor,
    neighbor2: Neighbor,
): Char? =
    if (
        matrix[neighbor1.gridPosition.first][neighbor1.gridPosition.second] in
            listOf(BELOW_LEFT, BELOW_RIGHT, VERTICAL) &&
            matrix[neighbor2.gridPosition.first][neighbor2.gridPosition.second] in
                listOf(ABOVE_LEFT, ABOVE_RIGHT, VERTICAL)
    ) {
        VERTICAL
    } else null

private fun getTraceForAboveLeftNeighbors(
    matrix: List<MutableList<Char>>,
    neighbor1: Neighbor,
    neighbor2: Neighbor,
): Char? {
    val traceNeighbor1 = matrix[neighbor1.gridPosition.first][neighbor1.gridPosition.second]
    val traceNeighbor2 = matrix[neighbor2.gridPosition.first][neighbor2.gridPosition.second]
    return if (
        (traceNeighbor1 in listOf(BELOW_LEFT, BELOW_RIGHT, VERTICAL, DAMAGED) &&
            traceNeighbor2 in listOf(BELOW_RIGHT, ABOVE_RIGHT, HORIZONTAL, DAMAGED))
    ) {
        ABOVE_LEFT
    } else null
}

private fun getTraceForAboveRightNeighbors(
    matrix: List<MutableList<Char>>,
    neighbor1: Neighbor,
    neighbor2: Neighbor,
): Char? {
    val traceNeighbor1 = matrix[neighbor1.gridPosition.first][neighbor1.gridPosition.second]
    val traceNeighbor2 = matrix[neighbor2.gridPosition.first][neighbor2.gridPosition.second]
    return if (
        (traceNeighbor1 in listOf(BELOW_LEFT, BELOW_RIGHT, VERTICAL, DAMAGED) &&
            traceNeighbor2 in listOf(BELOW_LEFT, ABOVE_LEFT, HORIZONTAL, DAMAGED))
    ) {
        ABOVE_RIGHT
    } else null
}

private fun getTraceForBelowLeftNeighbors(
    matrix: List<MutableList<Char>>,
    neighbor1: Neighbor,
    neighbor2: Neighbor,
): Char? {
    val traceNeighbor1 = matrix[neighbor1.gridPosition.first][neighbor1.gridPosition.second]
    val traceNeighbor2 = matrix[neighbor2.gridPosition.first][neighbor2.gridPosition.second]
    return if (
        (traceNeighbor1 in listOf(ABOVE_LEFT, ABOVE_RIGHT, VERTICAL, DAMAGED) &&
            traceNeighbor2 in listOf(BELOW_RIGHT, ABOVE_RIGHT, HORIZONTAL, DAMAGED))
    ) {
        BELOW_LEFT
    } else null
}

private fun getTraceForBelowRightNeighbors(
    matrix: List<MutableList<Char>>,
    neighbor1: Neighbor,
    neighbor2: Neighbor,
): Char? {
    val traceNeighbor1 = matrix[neighbor1.gridPosition.first][neighbor1.gridPosition.second]
    val traceNeighbor2 = matrix[neighbor2.gridPosition.first][neighbor2.gridPosition.second]
    return if (
        (traceNeighbor1 in listOf(ABOVE_LEFT, ABOVE_RIGHT, VERTICAL, DAMAGED) &&
            traceNeighbor2 in listOf(BELOW_LEFT, ABOVE_LEFT, HORIZONTAL, DAMAGED))
    ) {
        BELOW_RIGHT
    } else null
}

private fun getTraceForLeftRightNeighbors(
    matrix: List<MutableList<Char>>,
    neighbor1: Neighbor,
    neighbor2: Neighbor,
): Char? =
    if (
        matrix[neighbor1.gridPosition.first][neighbor1.gridPosition.second] in
            listOf(BELOW_RIGHT, ABOVE_RIGHT, HORIZONTAL) &&
            matrix[neighbor2.gridPosition.first][neighbor2.gridPosition.second] in
                listOf(BELOW_LEFT, ABOVE_LEFT, HORIZONTAL)
    ) {
        HORIZONTAL
    } else null

private fun getUniquePossibleTraceWhen3Neighbors(neighbors: List<Neighbor>, matrix: List<MutableList<Char>>): Char? {
    val neighbor1 = neighbors[0]
    val neighbor2 = neighbors[1]
    val neighbor3 = neighbors[2]
    return when (neighbor1.relativePosition) {
        Side.ABOVE -> {
            when (neighbor2.relativePosition) {
                Side.BELOW -> {
                    when (neighbor3.relativePosition) {
                        Side.LEFT -> {
                            getTraceForAboveBelowLeftNeighbors(matrix, neighbor1, neighbor2, neighbor3)
                        }
                        Side.RIGHT -> {
                            getTraceForAboveBelowRightNeighbors(matrix, neighbor1, neighbor2, neighbor3)
                        }
                        else -> null // cannot happen as we have 3 neighbors, so the 4th side is not possible
                    }
                }
                Side.LEFT -> {
                    when (neighbor3.relativePosition) {
                        Side.RIGHT -> {
                            getTraceForAboveLeftRightNeighbors(matrix, neighbor1, neighbor2, neighbor3)
                        }
                        Side.BELOW -> {
                            getTraceForAboveBelowLeftNeighbors(matrix, neighbor1, neighbor3, neighbor2)
                        }
                        else -> null
                    }
                }
                Side.RIGHT -> {
                    when (neighbor3.relativePosition) {
                        Side.LEFT -> {
                            getTraceForAboveLeftRightNeighbors(matrix, neighbor1, neighbor3, neighbor2)
                        }
                        Side.BELOW -> {
                            getTraceForAboveBelowRightNeighbors(matrix, neighbor1, neighbor3, neighbor2)
                        }
                        else -> null
                    }
                }
                else -> null // cannot happen as we have 3 neighbors, so the 4th side is not possible
            }
        }
        Side.BELOW -> {
            when (neighbor2.relativePosition) {
                Side.ABOVE -> {
                    when (neighbor3.relativePosition) {
                        Side.LEFT -> {
                            getTraceForAboveBelowLeftNeighbors(matrix, neighbor2, neighbor1, neighbor3)
                        }
                        Side.RIGHT -> {
                            getTraceForAboveBelowRightNeighbors(matrix, neighbor2, neighbor1, neighbor3)
                        }
                        else -> null
                    }
                }
                Side.LEFT -> {
                    when (neighbor3.relativePosition) {
                        Side.RIGHT -> {
                            getTraceForBelowLeftRightNeighbors(matrix, neighbor1, neighbor2, neighbor3)
                        }
                        Side.ABOVE -> {
                            getTraceForAboveBelowLeftNeighbors(matrix, neighbor3, neighbor1, neighbor2)
                        }
                        else -> null
                    }
                }
                Side.RIGHT -> {
                    when (neighbor3.relativePosition) {
                        Side.LEFT -> {
                            getTraceForBelowLeftRightNeighbors(matrix, neighbor1, neighbor3, neighbor2)
                        }
                        Side.ABOVE -> {
                            getTraceForAboveBelowRightNeighbors(matrix, neighbor3, neighbor1, neighbor2)
                        }
                        else -> null
                    }
                }
                else -> null
            }
        }
        Side.LEFT -> {
            when (neighbor2.relativePosition) {
                Side.ABOVE -> {
                    when (neighbor3.relativePosition) {
                        Side.RIGHT -> {
                            getTraceForAboveLeftRightNeighbors(matrix, neighbor2, neighbor1, neighbor3)
                        }
                        Side.BELOW -> {
                            getTraceForAboveBelowLeftNeighbors(matrix, neighbor2, neighbor3, neighbor1)
                        }
                        else -> null
                    }
                }
                Side.BELOW -> {
                    when (neighbor3.relativePosition) {
                        Side.RIGHT -> {
                            getTraceForBelowLeftRightNeighbors(matrix, neighbor2, neighbor1, neighbor3)
                        }
                        Side.ABOVE -> {
                            getTraceForAboveBelowLeftNeighbors(matrix, neighbor3, neighbor2, neighbor1)
                        }
                        else -> null
                    }
                }
                Side.RIGHT -> {
                    when (neighbor3.relativePosition) {
                        Side.ABOVE -> {
                            getTraceForAboveLeftRightNeighbors(matrix, neighbor3, neighbor1, neighbor2)
                        }
                        Side.BELOW -> {
                            getTraceForBelowLeftRightNeighbors(matrix, neighbor3, neighbor1, neighbor2)
                        }
                        else -> null
                    }
                }
                else -> null
            }
        }
        Side.RIGHT -> {
            when (neighbor2.relativePosition) {
                Side.ABOVE -> {
                    when (neighbor3.relativePosition) {
                        Side.LEFT -> {
                            getTraceForAboveLeftRightNeighbors(matrix, neighbor2, neighbor3, neighbor1)
                        }
                        Side.BELOW -> {
                            getTraceForAboveBelowRightNeighbors(matrix, neighbor2, neighbor3, neighbor1)
                        }
                        else -> null
                    }
                }
                Side.BELOW -> {
                    when (neighbor3.relativePosition) {
                        Side.LEFT -> {
                            getTraceForBelowLeftRightNeighbors(matrix, neighbor2, neighbor3, neighbor1)
                        }
                        Side.ABOVE -> {
                            getTraceForAboveBelowRightNeighbors(matrix, neighbor3, neighbor2, neighbor1)
                        }
                        else -> null
                    }
                }
                Side.LEFT -> {
                    when (neighbor3.relativePosition) {
                        Side.ABOVE -> {
                            getTraceForAboveLeftRightNeighbors(matrix, neighbor3, neighbor2, neighbor1)
                        }
                        Side.BELOW -> {
                            getTraceForBelowLeftRightNeighbors(matrix, neighbor3, neighbor2, neighbor1)
                        }
                        else -> null
                    }
                }
                else -> null
            }
        }
    }
}

private fun getTraceForAboveBelowLeftNeighbors(
    matrix: List<MutableList<Char>>,
    neighbor1: Neighbor,
    neighbor2: Neighbor,
    neighbor3: Neighbor,
): Char? {
    val traceNeighbor1 = matrix[neighbor1.gridPosition.first][neighbor1.gridPosition.second]
    val traceNeighbor2 = matrix[neighbor2.gridPosition.first][neighbor2.gridPosition.second]
    val traceNeighbor3 = matrix[neighbor3.gridPosition.first][neighbor3.gridPosition.second]

    return if (
        traceNeighbor3 == DAMAGED &&
            hasAccessBelowButNotDamaged(traceNeighbor1) &&
            hasAccessAboveButNotDamaged(traceNeighbor2)
    ) {
        VERTICAL
    } else if (!hasAccessBelow(traceNeighbor1)) {
        getTraceForBelowLeftNeighbors(matrix, neighbor2, neighbor3)
    } else if (!hasAccessAbove(traceNeighbor2)) {
        getTraceForAboveLeftNeighbors(matrix, neighbor1, neighbor3)
    } else if (!hasAccessRight(traceNeighbor3)) {
        getTraceForAboveBelowNeighbors(matrix, neighbor1, neighbor2)
    } else null
}

private fun getTraceForAboveBelowRightNeighbors(
    matrix: List<MutableList<Char>>,
    neighbor1: Neighbor,
    neighbor2: Neighbor,
    neighbor3: Neighbor,
): Char? {
    val traceNeighbor1 = matrix[neighbor1.gridPosition.first][neighbor1.gridPosition.second]
    val traceNeighbor2 = matrix[neighbor2.gridPosition.first][neighbor2.gridPosition.second]
    val traceNeighbor3 = matrix[neighbor3.gridPosition.first][neighbor3.gridPosition.second]
    return if (
        traceNeighbor3 == DAMAGED &&
            hasAccessBelowButNotDamaged(traceNeighbor1) &&
            hasAccessAboveButNotDamaged(traceNeighbor2)
    ) {
        VERTICAL
    } else if (!hasAccessBelow(traceNeighbor1)) {
        getTraceForBelowRightNeighbors(matrix, neighbor2, neighbor3)
    } else if (!hasAccessAbove(traceNeighbor2)) {
        getTraceForAboveRightNeighbors(matrix, neighbor1, neighbor3)
    } else if (!hasAccessLeft(traceNeighbor3)) {
        getTraceForAboveBelowNeighbors(matrix, neighbor1, neighbor2)
    } else null
}

private fun getTraceForAboveLeftRightNeighbors(
    matrix: List<MutableList<Char>>,
    neighbor1: Neighbor,
    neighbor2: Neighbor,
    neighbor3: Neighbor,
): Char? {
    val traceNeighbor1 = matrix[neighbor1.gridPosition.first][neighbor1.gridPosition.second]
    val traceNeighbor2 = matrix[neighbor2.gridPosition.first][neighbor2.gridPosition.second]
    val traceNeighbor3 = matrix[neighbor3.gridPosition.first][neighbor3.gridPosition.second]
    return if (
        traceNeighbor1 == DAMAGED &&
            hasAccessRightButNotDamaged(traceNeighbor2) &&
            hasAccessLeftButNotDamaged(traceNeighbor3)
    ) {
        HORIZONTAL
    } else if (!hasAccessBelow(traceNeighbor1)) {
        getTraceForLeftRightNeighbors(matrix, neighbor2, neighbor3)
    } else if (!hasAccessRight(traceNeighbor2)) {
        getTraceForAboveRightNeighbors(matrix, neighbor1, neighbor3)
    } else if (!hasAccessLeft(traceNeighbor3)) {
        getTraceForAboveLeftNeighbors(matrix, neighbor1, neighbor2)
    } else null
}

private fun getTraceForBelowLeftRightNeighbors(
    matrix: List<MutableList<Char>>,
    neighbor1: Neighbor,
    neighbor2: Neighbor,
    neighbor3: Neighbor,
): Char? {
    val traceNeighbor1 = matrix[neighbor1.gridPosition.first][neighbor1.gridPosition.second]
    val traceNeighbor2 = matrix[neighbor2.gridPosition.first][neighbor2.gridPosition.second]
    val traceNeighbor3 = matrix[neighbor3.gridPosition.first][neighbor3.gridPosition.second]
    return if (
        traceNeighbor1 == DAMAGED &&
            hasAccessRightButNotDamaged(traceNeighbor2) &&
            hasAccessLeftButNotDamaged(traceNeighbor3)
    ) {
        HORIZONTAL
    } else if (!hasAccessAbove(traceNeighbor1)) {
        getTraceForLeftRightNeighbors(matrix, neighbor2, neighbor3)
    } else if (!hasAccessRight(traceNeighbor2)) {
        getTraceForBelowRightNeighbors(matrix, neighbor1, neighbor3)
    } else if (!hasAccessLeft(traceNeighbor3)) {
        getTraceForBelowRightNeighbors(matrix, neighbor1, neighbor2)
    } else null
}

private fun getUniquePossibleTraceWhen4Neighbors(neighbors: List<Neighbor>, matrix: List<MutableList<Char>>): Char? {
    val neighbor1 = neighbors[0]
    val neighbor2 = neighbors[1]
    val neighbor3 = neighbors[2]
    val neighbor4 = neighbors[3]

    return when (neighbor1.relativePosition) {
        Side.ABOVE -> {
            when (neighbor2.relativePosition) {
                Side.BELOW -> {
                    when (neighbor3.relativePosition) {
                        Side.LEFT -> {
                            getTraceFor4Neighbors(
                                aboveNeighbor = neighbor1,
                                belowNeighbor = neighbor2,
                                leftNeighbor = neighbor3,
                                rightNeighbor = neighbor4,
                                matrix = matrix,
                            )
                        }
                        Side.RIGHT -> {
                            when (neighbor4.relativePosition) {
                                Side.LEFT -> {
                                    null
                                }
                                else -> null
                            }
                        }
                        else -> null
                    }
                }
                Side.LEFT -> {
                    null
                }
                Side.RIGHT -> {
                    null
                }
                else -> null
            }
        }

        Side.BELOW -> {
            null
        }
        Side.LEFT -> {
            null
        }
        Side.RIGHT -> {
            null
        }
    }
}

private fun getTraceFor4Neighbors(
    aboveNeighbor: Neighbor,
    belowNeighbor: Neighbor,
    leftNeighbor: Neighbor,
    rightNeighbor: Neighbor,
    matrix: List<MutableList<Char>>,
): Char? {
    val traceAboveNeighbor = matrix[aboveNeighbor.gridPosition.first][aboveNeighbor.gridPosition.second]
    val traceBelowNeighbor = matrix[belowNeighbor.gridPosition.first][belowNeighbor.gridPosition.second]
    val traceLeftNeighbor = matrix[leftNeighbor.gridPosition.first][leftNeighbor.gridPosition.second]
    val traceRightNeighbor = matrix[rightNeighbor.gridPosition.first][rightNeighbor.gridPosition.second]
    val traces = listOf(traceAboveNeighbor, traceBelowNeighbor, traceLeftNeighbor, traceRightNeighbor)

    return if (
        traces.all { it == DAMAGED } ||
            (hasAccessBelow(traceAboveNeighbor) &&
                hasAccessAbove(traceBelowNeighbor) &&
                hasAccessRight(traceLeftNeighbor) &&
                hasAccessLeft(traceRightNeighbor))
    ) {
        null // cannot determine the trace if all "opened"
    } else if (!hasAccessBelow(traceAboveNeighbor)) {
        getTraceForBelowLeftRightNeighbors(
            matrix = matrix,
            neighbor1 = belowNeighbor,
            neighbor2 = leftNeighbor,
            neighbor3 = rightNeighbor,
        )
    } else if (!hasAccessAbove(traceBelowNeighbor)) {
        getTraceForAboveLeftRightNeighbors(
            matrix = matrix,
            neighbor1 = aboveNeighbor,
            neighbor2 = leftNeighbor,
            neighbor3 = rightNeighbor,
        )
    } else if (!hasAccessRight(traceLeftNeighbor)) {
        getTraceForAboveBelowRightNeighbors(
            matrix = matrix,
            neighbor1 = aboveNeighbor,
            neighbor2 = belowNeighbor,
            neighbor3 = rightNeighbor,
        )
    } else if (!hasAccessLeft(traceRightNeighbor)) {
        getTraceForAboveBelowLeftNeighbors(
            matrix = matrix,
            neighbor1 = aboveNeighbor,
            neighbor2 = belowNeighbor,
            neighbor3 = leftNeighbor,
        )
    } else null
}

private fun hasAccessAbove(trace: Char) = trace in listOf(ABOVE_LEFT, ABOVE_RIGHT, VERTICAL, DAMAGED)

private fun hasAccessBelow(trace: Char) = trace in listOf(BELOW_LEFT, BELOW_RIGHT, VERTICAL, DAMAGED)

private fun hasAccessLeft(trace: Char) = trace in listOf(BELOW_LEFT, ABOVE_LEFT, HORIZONTAL, DAMAGED)

private fun hasAccessRight(trace: Char) = trace in listOf(BELOW_RIGHT, ABOVE_RIGHT, HORIZONTAL, DAMAGED)

private fun hasAccessBelowButNotDamaged(trace: Char) = trace in listOf(BELOW_LEFT, BELOW_RIGHT, VERTICAL)

private fun hasAccessAboveButNotDamaged(trace: Char) = trace in listOf(ABOVE_LEFT, ABOVE_RIGHT, VERTICAL)

private fun hasAccessLeftButNotDamaged(trace: Char) = trace in listOf(BELOW_LEFT, ABOVE_LEFT, HORIZONTAL)

private fun hasAccessRightButNotDamaged(trace: Char) = trace in listOf(BELOW_RIGHT, ABOVE_RIGHT, HORIZONTAL)

private data class Neighbor(val gridPosition: Pair<Int, Int>, val relativePosition: Side)

private enum class Side {
    ABOVE,
    BELOW,
    LEFT,
    RIGHT,
}
