package maelise.castel.adventofcode.year2026

import maelise.castel.adventofcode.common.utils.Matrix
import maelise.castel.adventofcode.common.utils.readLines
import kotlin.math.min

fun main() {
    val map = Matrix(readLines("/year2026/day03.txt").map { line ->
        line.map { point -> point == '#' }
    })

    val squares = mutableListOf<Square>()
    for (i in 0 until map.numberOfRows) {
        for (j in 0 until map.numberOfColumns) {
            if (!map.grid[i][j]) continue
            squares.addAll(map.getRightDownSquares(i, j))
        }
    }

    println("Number of squares: ${squares.size}")
}

private data class Square(val points: List<Point>)

private data class Point(val line: Int, val column: Int)

// we assume map is a square
private fun Matrix<Boolean>.getRightDownSquares(line: Int, column: Int): List<Square> {
    val maxDistance = min(numberOfRows - line, numberOfColumns - column)
    return (1 until maxDistance).mapNotNull { index ->
        this.isSquareAround(line, column, index)
    }
}

private fun Matrix<Boolean>.isSquareAround(line: Int, column: Int, index: Int): Square? {

    val topRight = Point(line + index, column + index)
    val bottomLeft = Point(line + index, column)
    val bottomRight = Point(line, column + index)
    if (this.grid[topRight.line][topRight.column] && this.grid[bottomLeft.line][bottomLeft.column] && this.grid[bottomRight.line][bottomRight.column]) {
        return Square(listOf(Point(line, column), topRight, bottomLeft, bottomRight))
    }
    return null
}
