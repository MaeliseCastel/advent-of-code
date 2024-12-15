package main.kotlin

import kotlin.math.abs

private const val EMPTY = '.'

fun calendarDay8() {
    val lines = {}.javaClass.getResource("/calendar_day_8.txt")!!.readText().lines()
    val antennas = getAntennasFrequencyAndPlace(lines)
    val numberOfLines = lines.size
    val numberOfColumns = lines[0].length
    val uniqueAntinnodesOnMap = mutableSetOf<Coordinates>()
    antennas.forEach { (_, coordinates) ->
        if (coordinates.size == 1) {
            return@forEach
        }
        coordinates.forEach { currentCoordinates ->
            coordinates.forEach { coordinateToCheckAntinnodeWith ->
                if (currentCoordinates == coordinateToCheckAntinnodeWith) {
                    return@forEach
                }
//                val antinnodeBehindCurrent =
//                    computeAntinnodeBehindCurrent(currentCoordinates, coordinateToCheckAntinnodeWith)
//                if (antinnodeBehindCurrent.inMap(numberOfLines, numberOfColumns)) {
//                    uniqueAntinnodesOnMap.add(antinnodeBehindCurrent)
//                }
                val antinnodes: List<Coordinates> =
                    computeAntinnodesOnMap(
                        currentCoordinates,
                        coordinateToCheckAntinnodeWith,
                        numberOfLines,
                        numberOfColumns,
                    )
                if (antinnodes.isNotEmpty()) {
                    uniqueAntinnodesOnMap.addAll(antinnodes)
                }
            }
        }
    }
    println(uniqueAntinnodesOnMap.size)
}

private fun getAntennasFrequencyAndPlace(lines: List<String>): Map<Char, List<Coordinates>> {
    val antennasTypeAndPlaces = mutableMapOf<Char, MutableList<Coordinates>>()
    lines.forEachIndexed { indexLine, line ->
        line.forEachIndexed { indexColumn, column ->
            if (column == EMPTY) {
                return@forEachIndexed
            }
            antennasTypeAndPlaces.getOrPut(column) { mutableListOf() }.add(Coordinates(indexLine, indexColumn))
        }
    }
    return antennasTypeAndPlaces
}

private data class Coordinates(val line: Int, val column: Int) {
    fun inMap(mapNumberOfLines: Int, mapNumberOfColumns: Int): Boolean {
        val isLineInMap = line >= 0 && line <= mapNumberOfLines - 1
        val isColumnInMap = column >= 0 && column <= mapNumberOfColumns - 1
        return isLineInMap && isColumnInMap
    }
}

private fun computeAntinnodeBehindCurrent(
    currentCoordinates: Coordinates,
    coordinateToCheckAntinnodeWith: Coordinates,
): Coordinates {
    val distanceCoordinates = Coordinates(
        abs(currentCoordinates.line - coordinateToCheckAntinnodeWith.line),
        abs(currentCoordinates.column - coordinateToCheckAntinnodeWith.column),
    )
    val antinnodeLine = lineBefore(currentCoordinates, coordinateToCheckAntinnodeWith, distanceCoordinates.line)
    val antinnodeColumn = columnBefore(currentCoordinates, coordinateToCheckAntinnodeWith, distanceCoordinates.column)
    val antinnode = Coordinates(antinnodeLine, antinnodeColumn)
    return antinnode
}

private fun computeAntinnodesOnMap(
    currentCoordinates: Coordinates,
    coordinateToCheckAntinnodeWith: Coordinates,
    numberOfLines: Int,
    numberOfColumns: Int,
): List<Coordinates> {
    val distanceCoordinates = Coordinates(
        abs(currentCoordinates.line - coordinateToCheckAntinnodeWith.line),
        abs(currentCoordinates.column - coordinateToCheckAntinnodeWith.column),
    )
    val antinnodesBeforeCurrentCoordinates =
        computeAntinnodesBefore(currentCoordinates, coordinateToCheckAntinnodeWith, distanceCoordinates, numberOfLines, numberOfColumns)
    return listOf(currentCoordinates) + antinnodesBeforeCurrentCoordinates
}

private fun computeAntinnodesBefore(
    currentCoordinates: Coordinates,
    coordinateToCheckAntinnodeWith: Coordinates,
    distanceCoordinates: Coordinates,
    numberOfLines: Int,
    numberOfColumns: Int,
): List<Coordinates> {
    var index = 1
    var distanceLine = index * distanceCoordinates.line
    var distanceColumn = index * distanceCoordinates.column
    var antinnodeLine = lineBefore(currentCoordinates, coordinateToCheckAntinnodeWith, distanceLine)
    var antinnodeColumn = columnBefore(currentCoordinates, coordinateToCheckAntinnodeWith, distanceColumn)
    var onGoingAntinnodeCoordinates = Coordinates(antinnodeLine, antinnodeColumn)
    val antinnodesBefore = mutableListOf<Coordinates>()
    while (onGoingAntinnodeCoordinates.inMap(numberOfLines, numberOfColumns)) {
        index++
        antinnodesBefore.add(onGoingAntinnodeCoordinates)
        distanceLine = index * distanceCoordinates.line
        antinnodeLine = lineBefore(currentCoordinates, coordinateToCheckAntinnodeWith, distanceLine)
        distanceColumn = index * distanceCoordinates.column
        antinnodeColumn = columnBefore(currentCoordinates, coordinateToCheckAntinnodeWith, distanceColumn)
        onGoingAntinnodeCoordinates = Coordinates(antinnodeLine, antinnodeColumn)
    }
    return antinnodesBefore
}

private fun lineBefore(
    currentCoordinates: Coordinates,
    coordinateToCheckAntinnodeWith: Coordinates,
    distanceLine: Int,
) = if (currentCoordinates.line < coordinateToCheckAntinnodeWith.line) {
    currentCoordinates.line - distanceLine
} else {
    currentCoordinates.line + distanceLine
}

private fun columnBefore(
    currentCoordinates: Coordinates,
    coordinateToCheckAntinnodeWith: Coordinates,
    distanceColumn: Int,
) = if (currentCoordinates.column < coordinateToCheckAntinnodeWith.column) {
    currentCoordinates.column - distanceColumn
} else {
    currentCoordinates.column + distanceColumn
}
