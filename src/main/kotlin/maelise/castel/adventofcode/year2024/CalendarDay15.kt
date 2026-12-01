package maelise.castel.adventofcode.year2024

private const val ROBOT = '@'
private const val WALL = '#'
private const val BOX = 'O'
private const val LEFT_SIDE_BOX = '['

fun calendarDay15() {
    val mapAndMoves = {}.javaClass.getResource("/year2024/calendar_day_15.txt")!!.readText().split("\n\n")
    val mapNotDoubledUp = mapAndMoves[0].split("\n").map { line -> line.map { column -> column }.toMutableList() }
        .toMutableList()

    val map = doubleUpMap(
        mapNotDoubledUp,
    )

    val readableMoves = mapAndMoves[1]
    val moves = readableMoves.replace("\n", "")

    val nbOfLines = map.size
    val nbOfColumns = map[0].size

    val wallPositions = getWallPositions(map)
    var robotPosition = getRobotPosition(map)!!
    var boxes = getBoxesPosition(map)

    printMap(nbOfLines, nbOfColumns, robotPosition, boxes, wallPositions)

    moves.forEach { move ->
        val direction = getDirection(move)!!
        val robotPotentialNewPosition = robotPosition.getNextPosition(direction)
        if (!robotPotentialNewPosition.inMap(nbOfLines, nbOfColumns)) return@forEach
        if (robotPotentialNewPosition.isWall(wallPositions)) return@forEach
        if (robotPotentialNewPosition.isBox(boxes)) {
            val box = boxes.firstOrNull { box -> box.coordinates.contains(robotPotentialNewPosition) }!!
            if (canMoveBoxes(wallPositions, boxes, direction, box)) {
                boxes = computeNewBoxesPosition(boxes, box, direction)
                robotPosition = robotPotentialNewPosition
            }
        } else {
            robotPosition = robotPotentialNewPosition
        }
    }

    printMap(nbOfLines, nbOfColumns, robotPosition, boxes, wallPositions)
    val gPSCoordinates = boxes.map { box -> computeGPSCoordinate(box) }
    println(gPSCoordinates.sum())
}

private fun printMap(
    nbOfLines: Int,
    nbOfColumns: Int,
    robotPosition: Coordinates,
    boxes: List<Box>,
    wallPositions: List<Coordinates>,
) {
    for (nbOfLine in 0..<nbOfLines) {
        var line = ""
        for (nbOfColumn in 0..<nbOfColumns) {
            val coordinates = Coordinates(nbOfLine, nbOfColumn)
            line += when (coordinates) {
                robotPosition -> {
                    '@'
                }

                in boxes.map { it.coordinates[0] } -> {
                    '['
                }

                in boxes.map { it.coordinates[1] } -> {
                    ']'
                }

                in wallPositions -> {
                    '#'
                }

                else -> {
                    '.'
                }
            }
        }
        println(line)
    }
}

private fun getRobotPosition(map: List<List<Char>>): Coordinates? {
    map.forEachIndexed { lineIndex, line ->
        line.forEachIndexed { columnIndex, column ->
            if (column == ROBOT) {
                return Coordinates(lineIndex, columnIndex)
            }
        }
    }
    return null
}

private fun getBoxesPosition(map: List<List<Char>>): List<Box> {
    val boxes = mutableListOf<Box>()
    map.forEachIndexed { lineIndex, line ->
        line.forEachIndexed { columnIndex, column ->
            if (column == BOX) {
                boxes.add(Box(listOf(Coordinates(lineIndex, columnIndex))))
            } else if (column == LEFT_SIDE_BOX) {
                boxes.add(
                    Box(
                        listOf(
                            Coordinates(lineIndex, columnIndex),
                            Coordinates(lineIndex, columnIndex + 1),
                        ),
                    ),
                )
            }
        }
    }
    return boxes
}

private fun getWallPositions(map: List<List<Char>>): List<Coordinates> {
    val wallPosition = mutableListOf<Coordinates>()
    map.forEachIndexed { lineIndex, line ->
        line.forEachIndexed { columnIndex, column ->
            if (column == WALL) {
                wallPosition.add(Coordinates(lineIndex, columnIndex))
            }
        }
    }
    return wallPosition
}

private fun Coordinates.getNextPosition(direction: Direction) =
    when (direction) {
        Direction.UP -> this.copy(line = line - 1)
        Direction.DOWN -> this.copy(line = line + 1)
        Direction.LEFT -> this.copy(column = column - 1)
        Direction.RIGHT -> this.copy(column = column + 1)
    }

private fun Coordinates.isWall(wallPositions: List<Coordinates>) = this in wallPositions
private fun Coordinates.isBox(boxes: List<Box>): Boolean {
    val existingBox = boxes.filter { box -> box.coordinates.contains(this) }
    return existingBox.isNotEmpty()
}

private fun getDirection(move: Char) =
    when (move) {
        '<' -> Direction.LEFT
        '>' -> Direction.RIGHT
        '^' -> Direction.UP
        'v' -> Direction.DOWN
        else -> null
    }

private fun canMoveBoxes(
    wallPositions: List<Coordinates>,
    boxes: List<Box>,
    direction: Direction,
    box: Box,
): Boolean {
    val boxesConcerned = getBoxesToMove(boxes, box, direction)
    val movedBoxes = boxesConcerned.flatMap { it.coordinates.map { it.getNextPosition(direction) }}

    return movedBoxes.none { coordinates -> coordinates in wallPositions }
}

private fun computeNewBoxesPosition(
    boxes: List<Box>,
    box: Box,
    direction: Direction,
): List<Box> {
    val boxesConcerned = getBoxesToMove(boxes, box, direction)
    return boxes.map { currentBox ->
        if (currentBox !in boxesConcerned) {
            currentBox
        } else {
            Box(currentBox.getNextPosition(direction))
        }
    }
}

private fun getBoxesToMove(
    boxes: List<Box>,
    box: Box,
    direction: Direction,
): Set<Box> {
    val boxesToMoves = mutableSetOf(box)
    var currentBox = box
    var neighbours = boxes
        .filter { neighbour ->
            currentBox.getNextPosition(direction).any { neighbour.containingCoordinates(it) }
        }
        .filter { it != currentBox }
        .toMutableSet()
    while (neighbours.isNotEmpty()) {
        val nextBox = neighbours.first()

        neighbours.remove(nextBox)
        boxesToMoves.add(nextBox)
        currentBox = nextBox
        neighbours.addAll(
            boxes
                .filter { neighbour ->
                    currentBox.getNextPosition(direction).any { neighbour.containingCoordinates(it) }
                }
                .filter { it != currentBox }
                .filter { it !in boxesToMoves },
        )
    }
    return boxesToMoves
}

private fun computeGPSCoordinate(box: Coordinates) = box.line * 100 + box.column
private fun computeGPSCoordinate(box: Box) =
    box.coordinates.firstOrNull()!!.line * 100 + box.coordinates.firstOrNull()!!.column

private fun doubleUpMap(map: List<List<Char>>) =
    map.map { line ->
        line.flatMap { column ->
            when (column) {
                WALL -> "##".toList()
                BOX -> "[]".toList()
                ROBOT -> "@.".toList()
                else -> "..".toList()
            }
        }
    }

data class Box(val coordinates: List<Coordinates>) {
    fun getNextPosition(direction: Direction) = coordinates.map {
        it.getNextPosition(direction)
    }

    fun containingCoordinates(coordinates: Coordinates) = this.coordinates.contains(coordinates)
}
