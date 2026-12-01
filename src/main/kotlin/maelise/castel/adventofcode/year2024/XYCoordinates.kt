package maelise.castel.adventofcode.year2024

data class XYCoordinates(val x: Long, val y: Long) {
    operator fun plus(other: XYCoordinates): XYCoordinates = XYCoordinates(x + other.x, y + other.y)
    operator fun minus(other: XYCoordinates): XYCoordinates = XYCoordinates(x - other.x, y - other.y)
}
