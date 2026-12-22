package maelise.castel.adventofcode.common.utils

import kotlin.collections.map

fun readLines(filePath: String) = readText(filePath).lines()

fun readText(filePath: String) = {}.javaClass.getResource(filePath)!!.readText()

fun readColumns(filePath: String): List<String> {
    val lines = readLines(filePath)
    val numberOfColumns = lines.maxOf { it.length }
    return (0 until numberOfColumns).map { index ->
        lines.mapNotNull { line -> line.getOrNull(index) }.joinToString("")
    }
}

data class Range(val start: Long, val end: Long)

data class Matrix<T>(val grid: List<List<T>>) {
    val numberOfRows: Int = grid.size
    val numberOfColumns: Int = if (grid.isNotEmpty()) grid[0].size else 0

    fun isPointOnGrid(line: Int, column: Int): Boolean {
        return line in 0 until numberOfRows && column in 0 until numberOfColumns
    }
}

data class Point(val line: Int, val column: Int)
