package maelise.castel.adventofcode.year2024

import java.time.OffsetDateTime
import java.util.*
import kotlin.math.abs

private const val WALL = '#'

fun calendarDay20() {
    val map = {}.javaClass.getResource("/year2024/calendar_day_20.txt")!!
        .readText()
        .lines()
        .map { line -> line.map { char -> char } }

    val start = getSpecificPosition(map, 'S')!!
    val goal = getSpecificPosition(map, 'E')!!
    val path = dijkstra(map, start, goal)
//    println(path.size - 1)

//    println(path)
    val now = OffsetDateTime.now()
    val cheatingPaths = cheatingPathsStartEnd(50, path, map)
    println(OffsetDateTime.now().toInstant().epochSecond - now.toInstant().epochSecond)
    println(cheatingPaths.size)
}

private fun dijkstra(map: List<List<Char>>, start: XYCoordinates, goal: XYCoordinates): Set<XYCoordinates> {
    val distance = mutableMapOf(start to 0)
    val unvisitedNodes = PriorityQueue<XYNode>(compareBy { it.tilesToGetThere })
    unvisitedNodes.add(XYNode(start, distance[start]!!))
    while (unvisitedNodes.isNotEmpty()) {
        val current = unvisitedNodes.poll()
        if (current.xyCoordinates == goal) {
            return reconstructPath(current)
        }

        val neighbours = getNeighbours(map, current.xyCoordinates)
        neighbours.forEach { neighbour ->
            val newDistance = distance[current.xyCoordinates]!! + 1
            if (newDistance < distance.getOrPut(neighbour) { Int.MAX_VALUE }) {
                unvisitedNodes.add(XYNode(neighbour, newDistance, current))
                distance[neighbour] = newDistance
            }
        }
    }
    return emptySet()
}

private data class XYNode(val xyCoordinates: XYCoordinates, val tilesToGetThere: Int, val parent: XYNode? = null)

private fun reconstructPath(current: XYNode): Set<XYCoordinates> {
    val path = mutableSetOf<XYCoordinates>()
    var currentNode: XYNode? = current
    while (currentNode != null) {
        path.add(currentNode.xyCoordinates)
        currentNode = currentNode.parent
    }
    return path.reversed().toSet()
}

private fun getNeighbours(map: List<List<Char>>, xyCoordinates: XYCoordinates): List<XYCoordinates> {
    val upNeighbour = xyCoordinates + XYCoordinates(0, -1)
    val downNeighbour = xyCoordinates + XYCoordinates(0, 1)
    val leftNeighbour = xyCoordinates + XYCoordinates(-1, 0)
    val rightNeighbour = xyCoordinates + XYCoordinates(1, 0)
    val neighbours = mutableListOf<XYCoordinates>()
    if (upNeighbour.isValid(map)) {
        neighbours.add(upNeighbour)
    }
    if (downNeighbour.isValid(map)) {
        neighbours.add(downNeighbour)
    }
    if (leftNeighbour.isValid(map)) {
        neighbours.add(leftNeighbour)
    }
    if (rightNeighbour.isValid(map)) {
        neighbours.add(rightNeighbour)
    }
    return neighbours
}

private fun XYCoordinates.isValid(map: List<List<Char>>) =
    this.inMap(map[0].size, map.size) && map[y.toInt()][x.toInt()] != WALL


private fun cheatingPathsStartEnd(
    minimumSavedMoves: Int,
    path: Set<XYCoordinates>,
    map: List<List<Char>>,
): Set<Pair<XYCoordinates, XYCoordinates>> {
//    println(path.size)
    val neighboursThoughWalls = mutableSetOf<Pair<XYCoordinates, XYCoordinates>>()
    val maxPath = path.toList().subList(path.size - minimumSavedMoves, path.size)
    path.forEachIndexed { index, xyCoordinates ->
        println(index)
        if (!atLeastOneOkManhattanDistance(xyCoordinates, maxPath, 0)) return@forEachIndexed
        val pathFromIndex = path.toList().subList(index, path.size)
        val pathToConsider = if (maxPath.size > pathFromIndex.size) pathFromIndex else maxPath
//        println(pathToConsider.size)
        val neighboursThroughWall = getNeighboursThroughWalls(xyCoordinates, pathToConsider, map)
//        getNeighboursThroughWall(xyCoordinates, path.toList().subList(index, path.size))
        if (neighboursThroughWall.isNotEmpty()) {
            neighboursThroughWall.forEach { neighbour ->
                val indexNeighbour = path.indexOf(neighbour.second)
                val savedMoves = indexNeighbour - index - neighbour.first
                if (savedMoves >= minimumSavedMoves) {
                    neighboursThoughWalls.add(Pair(xyCoordinates, neighbour.second))
//                    neighboursThoughWalls.add(neighbour)
                }
            }
        }
    }
    return neighboursThoughWalls
}


private fun getNeighboursThroughWall(
    xyCoordinates: XYCoordinates,
    path: List<XYCoordinates>,
): List<Pair<XYCoordinates, XYCoordinates>> {
    val upNeighbours = Pair(xyCoordinates + XYCoordinates(0, -1), xyCoordinates + XYCoordinates(0, -2))
    val downNeighbours = Pair(xyCoordinates + XYCoordinates(0, 1), xyCoordinates + XYCoordinates(0, 2))
    val leftNeighbours = Pair(xyCoordinates + XYCoordinates(-1, 0), xyCoordinates + XYCoordinates(-2, 0))
    val rightNeighbours = Pair(xyCoordinates + XYCoordinates(1, 0), xyCoordinates + XYCoordinates(2, 0))

    val neighbours = mutableListOf<Pair<XYCoordinates, XYCoordinates>>()
    if (upNeighbours.areValid(path)) {
        neighbours.add(upNeighbours)
    }
    if (downNeighbours.areValid(path)) {
        neighbours.add(downNeighbours)
    }
    if (leftNeighbours.areValid(path)) {
        neighbours.add(leftNeighbours)
    }
    if (rightNeighbours.areValid(path)) {
        neighbours.add(rightNeighbours)
    }
    return neighbours
}

private fun Pair<XYCoordinates, XYCoordinates>.areValid(path: List<XYCoordinates>): Boolean =
    this.first !in path && this.second in path

private fun getNeighboursThroughWalls(
    xyCoordinates: XYCoordinates,
    path: List<XYCoordinates>,
    map: List<List<Char>>,
): Set<Pair<Int, XYCoordinates>> {
    val validNeighbours = mutableSetOf<Pair<Int, XYCoordinates>>()
    val possibleNeighboursNodes = PriorityQueue<Pair<Int, XYCoordinates>>(compareBy { (depth, _) -> depth })
    val neighboursDepth1 = getNeighboursDepthOneThroughWall(xyCoordinates, path, map)
    neighboursDepth1.forEach { neighbour ->
        possibleNeighboursNodes.add(Pair(1, neighbour))
    }
    val visitedCoordinates = mutableSetOf<XYCoordinates>()
    while (possibleNeighboursNodes.isNotEmpty()) {
        val current = possibleNeighboursNodes.poll()
        visitedCoordinates.add(current.second)
        if (current.second in path) {
            validNeighbours.add(Pair(current.first, current.second))
        }
        val neighbours = getNeighboursOfNeighboursThroughWalls(current.first + 1, current.second, map)
        neighbours.forEach { neighbour ->
            if (neighbour !in visitedCoordinates && atLeastOneOkManhattanDistance(neighbour, path, current.first + 1)) {
                possibleNeighboursNodes.add(Pair(current.first + 1, neighbour))
            }
        }
    }
    return validNeighbours
}

private fun getNeighboursDepthOneThroughWall(
    xyCoordinates: XYCoordinates,
    path: List<XYCoordinates>,
    map: List<List<Char>>,
): Set<XYCoordinates> {
    val upNeighbour = xyCoordinates + XYCoordinates(0, -1)
    val downNeighbour = xyCoordinates + XYCoordinates(0, 1)
    val leftNeighbour = xyCoordinates + XYCoordinates(-1, 0)
    val rightNeighbour = xyCoordinates + XYCoordinates(1, 0)

    val neighbours = mutableSetOf<XYCoordinates>()
    if (upNeighbour !in path && upNeighbour.inMap(map[0].size, map.size)) neighbours.add(upNeighbour)
    if (downNeighbour !in path && downNeighbour.inMap(map[0].size, map.size)) neighbours.add(downNeighbour)
    if (leftNeighbour !in path && leftNeighbour.inMap(map[0].size, map.size)) neighbours.add(leftNeighbour)
    if (rightNeighbour !in path && rightNeighbour.inMap(map[0].size, map.size)) neighbours.add(rightNeighbour)
    return neighbours
}

private fun atLeastOneOkManhattanDistance(xyCoordinates: XYCoordinates, path: List<XYCoordinates>, depth: Int) =
    path.any { partOnPath -> computeManhattanDistanceWithDepth(xyCoordinates, partOnPath, depth) <= 20 }

private fun computeManhattanDistanceWithDepth(
    xyCoordinates1: XYCoordinates,
    xyCoordinates2: XYCoordinates,
    depth: Int,
) = (abs(xyCoordinates1.x - xyCoordinates2.x) + abs(xyCoordinates1.y - xyCoordinates2.y)).toInt() + depth - 1

private fun getNeighboursOfNeighboursThroughWalls(
    depth: Int,
    xyCoordinates: XYCoordinates,
    map: List<List<Char>>,
): Set<XYCoordinates> {
    val neighbours = mutableSetOf<XYCoordinates>()
    if (depth > 21) return neighbours
    val upNeighbour = xyCoordinates + XYCoordinates(0, -1)
    val downNeighbour = xyCoordinates + XYCoordinates(0, 1)
    val leftNeighbour = xyCoordinates + XYCoordinates(-1, 0)
    val rightNeighbour = xyCoordinates + XYCoordinates(1, 0)
    if (upNeighbour.inMap(map[0].size, map.size)) neighbours.add(upNeighbour)
    if (downNeighbour.inMap(map[0].size, map.size)) neighbours.add(downNeighbour)
    if (leftNeighbour.inMap(map[0].size, map.size)) neighbours.add(leftNeighbour)
    if (rightNeighbour.inMap(map[0].size, map.size)) neighbours.add(rightNeighbour)
    return neighbours
}
