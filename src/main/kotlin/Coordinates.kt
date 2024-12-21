package main.kotlin

data class Coordinates(val line: Int, val column: Int) {
    fun inMap(mapNumberOfLines: Int, mapNumberOfColumns: Int): Boolean {
        val isLineInMap = line >= 0 && line <= mapNumberOfLines - 1
        val isColumnInMap = column >= 0 && column <= mapNumberOfColumns - 1
        return isLineInMap && isColumnInMap
    }
}
