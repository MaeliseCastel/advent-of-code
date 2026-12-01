package maelise.castel.adventofcode.year2024

import java.util.PriorityQueue
import maelise.castel.adventofcode.year2024.Move.GO_AHEAD
import maelise.castel.adventofcode.year2024.Move.TURN_LEFT
import maelise.castel.adventofcode.year2024.Move.TURN_RIGHT
import kotlin.math.abs

private const val WALL = '#'

fun calendarDay16() {
    val map = {}.javaClass.getResource("/year2024/calendar_day_16.txt")!!
        .readText()
        .lines()
        .map { line -> line.map { char -> char } }
    val start = getSpecificPosition(map, 'S')!!
    val goal = getSpecificPosition(map, 'E')!!

//    val cost = aStar(map, goal, start)
    val paths = aStar(map, start, goal)
//    println(cost)
    val tiles = paths.flatMap { path -> path.map { tile -> tile } }.distinct()
    println(paths.size)
    println(tiles.size)
}

private fun aStar(map: List<List<Char>>, start: XYCoordinates, goal: XYCoordinates): List<Set<XYCoordinates>> {
    val estimatedDistanceFromStartToGoal = heuristic(start, goal)
    val startMazeNode = MazeNode(start, Direction.RIGHT, estimatedDistanceFromStartToGoal)

    val unvisitedNodes = PriorityQueue<MazeNode>(compareBy { it.estimatedCost })
    unvisitedNodes.add(startMazeNode)

    val costSoFar = mutableMapOf(startMazeNode to 0)
    var targetCost: Int? = null

    val deadEnds = mutableListOf<XYCoordinates>()
    val paths = mutableListOf<Set<XYCoordinates>>()
//    val closedList = mutableListOf<MazeNode>()

    while (unvisitedNodes.isNotEmpty()) {
        val currentNode = unvisitedNodes.poll()
//        if (currentNode.xyCoordinates in deadEnds) continue

//        val numberOfNeighbours = currentNode.xyCoordinates.getNumberNeighbours(map)
//        if (numberOfNeighbours == 1) {
//            deadEnds.add(currentNode.xyCoordinates)
//        }
        if (currentNode.xyCoordinates == goal) {
            if (targetCost == null) {
                targetCost = costSoFar[currentNode]
            }
            paths.add(reconstructPath(currentNode))
            continue
        }

        if (targetCost != null && (costSoFar[currentNode] ?: 0) >= targetCost) continue

        val nextPositionByMove = getNextPosition(map, currentNode, goal, costSoFar[currentNode]!!)
        nextPositionByMove.forEach { (move, nextNode) ->
            val tentativeCost = (costSoFar[currentNode] ?: 0) + move.cost
            val costSoFarNextNode = costSoFar[nextNode] ?: Int.MAX_VALUE
            if (tentativeCost <= costSoFarNextNode) {
                costSoFar[nextNode] = tentativeCost
//                if (nextNode !in unvisitedNodes) {
                    unvisitedNodes.add(nextNode)
//                }
            }
        }
    }
    return paths
}

private data class MazeNode(
    val xyCoordinates: XYCoordinates,
    val direction: Direction,
    val estimatedCost: Int? = null,
    val parent: MazeNode? = null,
) {
    fun move(move: Move, goal: XYCoordinates, costSoFar: Int = 0): MazeNode =
        when (move) {
            TURN_LEFT -> {
                val newDirection = direction.turn(move)
                val nextXYCoordinates = xyCoordinates.move(newDirection)
                val costToBe = costSoFar + move.cost + 1
                MazeNode(
                    xyCoordinates,
                    direction.turn(move),
                    costToBe + heuristic(nextXYCoordinates, goal),
                    this,
                )
            }

            TURN_RIGHT -> {
                val newDirection = direction.turn(move)
                val nextXYCoordinates = xyCoordinates.move(newDirection)
                val costToBe = costSoFar + move.cost + 1
                MazeNode(
                    xyCoordinates,
                    direction.turn(move),
                    costToBe + heuristic(nextXYCoordinates, goal),
                    this,
                )
            }

            GO_AHEAD -> {
                val nextXYCoordinates = xyCoordinates.move(direction)
                MazeNode(
                    nextXYCoordinates,
                    direction,
                    costSoFar + heuristic(nextXYCoordinates, goal) + move.cost,
                    this,
                )
            }
        }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as MazeNode

        if (xyCoordinates != other.xyCoordinates) return false
        if (direction != other.direction) return false

        return true
    }

    override fun hashCode(): Int {
        var result = xyCoordinates.hashCode()
        result = 31 * result + direction.hashCode()
        return result
    }
}

private fun manhattanDistance(xyCoordinates1: XYCoordinates, xyCoordinates2: XYCoordinates) =
    (abs(xyCoordinates1.x - xyCoordinates2.x) + abs(xyCoordinates1.y - xyCoordinates2.y)).toInt()

private fun heuristic(xyCoordinates1: XYCoordinates, xyCoordinates2: XYCoordinates) =
    manhattanDistance(xyCoordinates1, xyCoordinates2)

private fun getNextPosition(
    map: List<List<Char>>,
    currentNode: MazeNode,
    goal: XYCoordinates,
    costSoFar: Int,
): MutableMap<Move, MazeNode> {
    val nextPositionByMove = mutableMapOf<Move, MazeNode>()
    val goAheadNode = currentNode.move(GO_AHEAD, goal, costSoFar)
    val turnRightNode = currentNode.move(TURN_RIGHT, goal, costSoFar)
    val turnLeftNode = currentNode.move(TURN_LEFT, goal, costSoFar)

    if (isValid(currentNode, goAheadNode.xyCoordinates, map)) {
        nextPositionByMove[GO_AHEAD] = goAheadNode
    }
    if (isValid(currentNode, turnRightNode.xyCoordinates, map)) {
        nextPositionByMove[TURN_RIGHT] = turnRightNode
    }
    if (isValid(currentNode, turnLeftNode.xyCoordinates, map)) {
        nextPositionByMove[TURN_LEFT] = turnLeftNode
    }
    return nextPositionByMove
}

private enum class Move(val cost: Int) {
    TURN_LEFT(1000), TURN_RIGHT(1000), GO_AHEAD(1)
}

private fun Direction.turn(move: Move) = when (this) {
    Direction.UP -> {
        when (move) {
            TURN_LEFT -> Direction.LEFT
            TURN_RIGHT -> Direction.RIGHT
            else -> this
        }
    }

    Direction.DOWN -> {
        when (move) {
            TURN_LEFT -> Direction.RIGHT
            TURN_RIGHT -> Direction.LEFT
            else -> this
        }
    }

    Direction.LEFT -> {
        when (move) {
            TURN_LEFT -> Direction.DOWN
            TURN_RIGHT -> Direction.UP
            else -> this
        }
    }

    Direction.RIGHT -> {
        when (move) {
            TURN_LEFT -> Direction.UP
            TURN_RIGHT -> Direction.DOWN
            else -> this
        }
    }
}

private fun XYCoordinates.move(direction: Direction) = when (direction) {
    Direction.UP -> this + XYCoordinates(0, -1)
    Direction.DOWN -> this + XYCoordinates(0, 1)
    Direction.LEFT -> this + XYCoordinates(-1, 0)
    Direction.RIGHT -> this + XYCoordinates(1, 0)
}

fun getSpecificPosition(map: List<List<Char>>, specific: Char): XYCoordinates? {
    map.forEachIndexed { lineIndex, line ->
        line.forEachIndexed { columnIndex, column ->
            if (column == specific) {
                return XYCoordinates(columnIndex.toLong(), lineIndex.toLong())
            }
        }
    }
    return null
}

private fun XYCoordinates.isInMap(map: List<List<Char>>) =
    this.y < map.size && this.y >= 0 && this.x < map[0].size && this.x >= 0

private fun isValid(
    currentNode: MazeNode,
    neighbour: XYCoordinates,
    map: List<List<Char>>,
) =
    neighbour.isInMap(map) && map[neighbour.y.toInt()][neighbour.x.toInt()] != WALL && (currentNode.parent?.xyCoordinates
        ?: XYCoordinates(0, 0)) != neighbour

private fun reconstructPath(node: MazeNode): MutableSet<XYCoordinates> {
    val path = mutableSetOf<XYCoordinates>()
    var currentNode: MazeNode? = node
    while (currentNode != null) {
        path.add(currentNode.xyCoordinates)
        currentNode = currentNode.parent
    }
    return path
}
