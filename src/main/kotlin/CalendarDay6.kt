package main.kotlin

private const val UP = '^'
private const val DOWN = 'v'
private const val RIGHT = '>'
private const val LEFT = '<'
private const val OBSTACLE = '#'
private const val VISITED_ONCE = '1'
private const val VISITED_TWICE = '2'
private const val VISITED_THREE = '3'
private const val VISITED_FOUR = '4'
private const val NOT_VISITED = '.'

fun calendarDay6PartOne() {
    val flatMap = {}.javaClass.getResource("/calendar_day_6.txt")!!.readText()
    val startingDirection = flatMap.getDirection()
    val matrixMap = flatMap.lines()
    val (startingLine, startingColumn) = startingDirection.getMatrixCoordinates(matrixMap)
    var guardCoordinates = Pair(startingLine, startingColumn)
    var guardDirection = startingDirection
    val placesVisitedByGuard = mutableSetOf<Pair<Int, Int>>()
    while (isGuardOnMap(guardCoordinates, matrixMap)) {
        placesVisitedByGuard.add(guardCoordinates)
        val nextPosition = computeNextPosition(guardCoordinates, guardDirection)
        if (!isGuardOnMap(nextPosition, matrixMap)) break
        if (matrixMap[nextPosition.first][nextPosition.second] == OBSTACLE) {
            guardDirection = guardDirection.nextDirection()
            continue
        }
        guardCoordinates = nextPosition
    }
    println(placesVisitedByGuard.size)
}

fun calendarDay6PartTwo() {
    val flatMap = {}.javaClass.getResource("/calendar_day_6.txt")!!.readText()
    val startingDirection = flatMap.getDirection()
    val matrixMap = flatMap.lines().toList()
    val (startingLine, startingColumn) = startingDirection.getMatrixCoordinates(matrixMap)
    var loops = 0
    matrixMap.forEachIndexed { lineIndex, line ->
        line.forEachIndexed { columnIndex, _ ->
            var guardCoordinates = Pair(startingLine, startingColumn)
            var guardDirection = startingDirection
            val mapValueAtCoordinates = matrixMap[lineIndex].toList()[columnIndex]
            if ((lineIndex == startingLine && columnIndex == startingColumn) || mapValueAtCoordinates == OBSTACLE) {
                return@forEachIndexed
            }
            val matrixMapWithObstacle = matrixMap.toMutableList()
            val lineAsMutableList = matrixMapWithObstacle[lineIndex].toMutableList()
            lineAsMutableList[columnIndex] = OBSTACLE
            val lineWithAddedObstacle = StringBuilder().apply {
                lineAsMutableList.forEach { append(it) }
            }.toString()
            matrixMapWithObstacle[lineIndex] = lineWithAddedObstacle

            while (isGuardOnMap(guardCoordinates, matrixMapWithObstacle) || !isGuardInLoop(
                    guardCoordinates,
                    matrixMapWithObstacle,
                )
            ) {
                val nextPosition = computeNextPosition(guardCoordinates, guardDirection)
                if (!isGuardOnMap(nextPosition, matrixMapWithObstacle)) break
                if (matrixMapWithObstacle[nextPosition.first][nextPosition.second] == OBSTACLE) {
                    guardDirection = guardDirection.nextDirection()
                    val currentLineToMutableList = matrixMapWithObstacle[guardCoordinates.first].toMutableList()
                    currentLineToMutableList[guardCoordinates.second] =
                        setVisited(guardCoordinates, matrixMapWithObstacle)
                    matrixMapWithObstacle[guardCoordinates.first] = StringBuilder().apply {
                        currentLineToMutableList.forEach { append(it) }
                    }.toString()
                    continue
                }
                guardCoordinates = nextPosition
                if (isGuardInLoop(guardCoordinates, matrixMapWithObstacle)) {
                    loops++
                    break
                }
                val currentLineToMutableList = matrixMapWithObstacle[nextPosition.first].toMutableList()
                currentLineToMutableList[nextPosition.second] =
                    setVisited(nextPosition, matrixMapWithObstacle)
                matrixMapWithObstacle[nextPosition.first] = StringBuilder().apply {
                    currentLineToMutableList.forEach { append(it) }
                }.toString()
            }

        }
    }
    println(loops)
}

private fun isGuardOnMap(guardCoordinates: Pair<Int, Int>, matrixMap: List<String>) =
    guardCoordinates.first >= 0 &&
        guardCoordinates.second >= 0 &&
        guardCoordinates.first < matrixMap.size &&
        guardCoordinates.second < matrixMap.size

private fun String.getDirection() = when {
    contains(UP) -> Direction.UP
    contains(DOWN) -> Direction.DOWN
    contains(RIGHT) -> Direction.RIGHT
    else -> Direction.LEFT
}

private fun Direction.toStringDirection() = when (this) {
    Direction.UP -> UP
    Direction.DOWN -> DOWN
    Direction.LEFT -> LEFT
    Direction.RIGHT -> RIGHT
}

private fun Direction.getMatrixCoordinates(matrixMap: List<String>): Pair<Int, Int> {
    matrixMap.forEachIndexed { index, line ->
        val stringDirection = this.toStringDirection()
        if (line.contains(stringDirection)) {
            return index to line.indexOf(stringDirection)
        }
    }
    return 0 to 0
}

enum class Direction {
    UP, DOWN, LEFT, RIGHT
}

private fun computeNextPosition(guardCoordinates: Pair<Int, Int>, guardDirection: Direction): Pair<Int, Int> =
    when (guardDirection) {
        Direction.UP -> guardCoordinates.first - 1 to guardCoordinates.second
        Direction.DOWN -> guardCoordinates.first + 1 to guardCoordinates.second
        Direction.LEFT -> guardCoordinates.first to guardCoordinates.second - 1
        Direction.RIGHT -> guardCoordinates.first to guardCoordinates.second + 1
    }

private fun Direction.nextDirection() = when (this) {
    Direction.UP -> Direction.RIGHT
    Direction.DOWN -> Direction.LEFT
    Direction.LEFT -> Direction.UP
    Direction.RIGHT -> Direction.DOWN
}

private fun isGuardInLoop(
    guardCoordinates: Pair<Int, Int>,
    matrixMap: List<String>,
): Boolean {
    val currentState = matrixMap[guardCoordinates.first][guardCoordinates.second]
    return currentState == setVisited(guardCoordinates, matrixMap)
}

private fun setVisited(guardCoordinates: Pair<Int, Int>, matrixMap: List<String>): Char {
    val currentState = matrixMap[guardCoordinates.first][guardCoordinates.second]
    return visitedState(currentState)
}

private fun visitedState(currentState: Char) = when (currentState) {
    NOT_VISITED -> VISITED_ONCE
    UP -> VISITED_ONCE
    DOWN -> VISITED_ONCE
    LEFT -> VISITED_ONCE
    RIGHT -> VISITED_ONCE
    VISITED_ONCE -> VISITED_TWICE
    VISITED_TWICE -> VISITED_THREE
    VISITED_THREE -> VISITED_FOUR
    else -> currentState
}
