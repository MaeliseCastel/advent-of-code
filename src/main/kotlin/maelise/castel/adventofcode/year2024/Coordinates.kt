package maelise.castel.adventofcode.year2024

data class Coordinates(val line: Int, val column: Int) {
    fun inMap(mapNumberOfLines: Int, mapNumberOfColumns: Int): Boolean {
        val isLineInMap = line >= 0 && line <= mapNumberOfLines - 1
        val isColumnInMap = column >= 0 && column <= mapNumberOfColumns - 1
        return isLineInMap && isColumnInMap
    }

    operator fun plus(other: Coordinates): Coordinates {
        return Coordinates(line + other.line, column + other.column)
    }
}
