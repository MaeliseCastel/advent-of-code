package maelise.castel.adventofcode.year2026

import kotlin.math.min
import maelise.castel.adventofcode.common.utils.Matrix
import maelise.castel.adventofcode.common.utils.readLines

fun main() {
    val map =
        Matrix(
            readLines("/year2026/day03.txt").map { line ->
                line.map { point -> point == '#' }
            }
        )

    val squares = mutableListOf<Square>()
    val diagonalSquares = mutableListOf<Square>()
    for (i in 0 until map.numberOfRows) {
        for (j in 0 until map.numberOfColumns) {
            if (!map.grid[i][j]) continue
            squares.addAll(map.getDownRightRegularSquares(i, j))
            diagonalSquares.addAll(map.getDownDiagonalSquares(i, j))
        }
    }

    println("Number of squares: ${squares.size + diagonalSquares.size}")
}

private data class Square(val points: List<Point>)

private data class Point(val line: Int, val column: Int)

// we assume map is a square
private fun Matrix<Boolean>.getDownRightRegularSquares(line: Int, column: Int): List<Square> {
    val maxDistance = min(numberOfRows - line, numberOfColumns - column)
    return (1 until maxDistance).mapNotNull { index ->
        this.isRegularSquareAround(line, column, index)
    }
}

private fun Matrix<Boolean>.getDownDiagonalSquares(line: Int, column: Int): List<Square> {
    val possibleTopRightPoints = mutableListOf<Point>()
    for (i in line + 1 until numberOfRows) {
        for (j in column + 1 until numberOfColumns) {
            if (this.grid[i][j]) {
                possibleTopRightPoints.add(Point(i, j))
            }
        }
    }

    val topLeftPoint = Point(line, column)
    return possibleTopRightPoints.mapNotNull { topRightPoint ->
        this.isDiagonalSquareAround(topLeftPoint, topRightPoint)
    }
}

private fun Matrix<Boolean>.isRegularSquareAround(line: Int, column: Int, index: Int): Square? {

    val topRight = Point(line + index, column + index)
    val bottomLeft = Point(line + index, column)
    val bottomRight = Point(line, column + index)
    if (
        this.grid[topRight.line][topRight.column] &&
            this.grid[bottomLeft.line][bottomLeft.column] &&
            this.grid[bottomRight.line][bottomRight.column]
    ) {
        return Square(listOf(Point(line, column), topRight, bottomLeft, bottomRight))
    }
    return null
}

private fun Matrix<Boolean>.isDiagonalSquareAround(topLeftPoint: Point, topRightPoint: Point): Square? {
    val diffTopLines = topRightPoint.line - topLeftPoint.line
    val diffTopColumns = topRightPoint.column - topLeftPoint.column
    val bottomLeftPoint = Point(topLeftPoint.line + diffTopColumns, topLeftPoint.column - diffTopLines)
    val bottomRightPoint = Point(bottomLeftPoint.line + diffTopLines, bottomLeftPoint.column + diffTopColumns)
    if (
        !isPointOnGrid(bottomLeftPoint.line, bottomLeftPoint.column) ||
            !isPointOnGrid(bottomRightPoint.line, bottomRightPoint.column)
    ) {
        return null
    }
    if (
        this.grid[bottomLeftPoint.line][bottomLeftPoint.column] &&
            this.grid[bottomRightPoint.line][bottomRightPoint.column]
    ) {
        return Square(listOf(topLeftPoint, topRightPoint, bottomLeftPoint, bottomRightPoint))
    }
    return null
}
