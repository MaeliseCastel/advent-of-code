package maelise.castel.adventofcode.year2024

import java.util.PriorityQueue

fun calendarDay18() {
    val bytesCoordinates = {}.javaClass.getResource("/year2024/calendar_day_18.txt")!!
        .readText()
        .lines()
        .map { line ->
            val xyCoordinatesAsString = line.split(",")
            XYCoordinates(x = xyCoordinatesAsString[0].toLong(), y = xyCoordinatesAsString[1].toLong())
        }

    var index = 12
    do {
        index++
        val numberOfTilesToTheGoal = dijkstra(bytesCoordinates.subList(0, index), 71, 71, XYCoordinates(0, 0), XYCoordinates(70, 70))
    } while (numberOfTilesToTheGoal != null || index == bytesCoordinates.size)
    println(bytesCoordinates[index-1])
}

private fun dijkstra(
    byteCoordinates: List<XYCoordinates>,
    mapWidth: Int,
    mapHeight: Int,
    start: XYCoordinates,
    goal: XYCoordinates,
): Int? {
    val distance = mutableMapOf(start to 0)
    val unvisitedNodes = PriorityQueue<Node2D>(compareBy { it.tilesToGetThere })
    unvisitedNodes.add(Node2D(start, distance[start]!!))
    while (unvisitedNodes.isNotEmpty()) {
        val current = unvisitedNodes.poll()
        if (current.xyCoordinates == goal) {
            return current.tilesToGetThere
        }

        val neighbours = getNeighbours(mapWidth, mapHeight, current.xyCoordinates, byteCoordinates)
        neighbours.forEach { neighbour ->
            val newDistance = distance[current.xyCoordinates]!! + 1
            if (newDistance < distance.getOrPut(neighbour) { Int.MAX_VALUE }) {
                unvisitedNodes.add(Node2D(neighbour, newDistance))
                distance[neighbour] = newDistance
            }
        }
    }
    return null
}

private data class Node2D(val xyCoordinates: XYCoordinates, val tilesToGetThere: Int)

private fun getNeighbours(
    mapWidth: Int,
    mapHeight: Int,
    current: XYCoordinates,
    byteCoordinates: List<XYCoordinates>,
): List<XYCoordinates> {
    val upNeighbour = current + XYCoordinates(0, -1)
    val downNeighbour = current + XYCoordinates(0, 1)
    val leftNeighbour = current + XYCoordinates(-1, 0)
    val rightNeighbour = current + XYCoordinates(1, 0)
    val neighbours = mutableListOf<XYCoordinates>()
    if (upNeighbour.isValid(mapWidth, mapHeight, byteCoordinates)) {
        neighbours.add(upNeighbour)
    }
    if (downNeighbour.isValid(mapWidth, mapHeight, byteCoordinates)) {
        neighbours.add(downNeighbour)
    }
    if (leftNeighbour.isValid(mapWidth, mapHeight, byteCoordinates)) {
        neighbours.add(leftNeighbour)
    }
    if (rightNeighbour.isValid(mapWidth, mapHeight, byteCoordinates)) {
        neighbours.add(rightNeighbour)
    }
    return neighbours
}

private fun XYCoordinates.isValid(mapWidth: Int, mapHeight: Int, byteCoordinates: List<XYCoordinates>) =
    this.inMap(mapWidth, mapHeight) && this !in byteCoordinates

fun XYCoordinates.inMap(mapWidth: Int, mapHeight: Int) = this.x in 0..<mapWidth && this.y in 0..<mapHeight
