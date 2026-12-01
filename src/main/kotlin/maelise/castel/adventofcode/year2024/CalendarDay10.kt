package maelise.castel.adventofcode.year2024

fun calendarDay10() {
    val topographicMapAsString = {}.javaClass.getResource("/year2024/calendar_day_10.txt")!!.readText().lines()
    val topographicMap = topographicMapAsString.map { line -> line.map { column -> column.toString().toInt() } }
    val trailheads = mutableListOf<Coordinates>()

    topographicMap.forEachIndexed { indexLine, line ->
        line.forEachIndexed { indexColumn, column ->
            if (column == 0) {
                trailheads.add(Coordinates(indexLine, indexColumn))
            }
        }
    }

    val hikes = trailheads.map { trailhead -> trailhead.getNumberOfHikes(topographicMap) }

    println(hikes.sum())
}

private fun Coordinates.getNumberOfHikes(map: List<List<Int>>): Int {
    var currentCoordinates: Coordinates?
    val possiblePaths = mutableListOf(this)
    var numberOfHikes = 0
    val visitedPaths = mutableListOf<Coordinates>()
//    val hikesEnd = mutableSetOf<Coordinates>()
    while (possiblePaths.isNotEmpty()) {
        val nextMove = possiblePaths.removeLast()
        if (map[nextMove.line][nextMove.column] == 9) {
//            if (nextMove in hikesEnd) {continue}
//            hikesEnd.add(nextMove)
            numberOfHikes++
            continue
        }
//        visitedPaths.add(nextMove)
        currentCoordinates = nextMove
        val nextMoves =
            getNextMoves(currentCoordinates, map[currentCoordinates.line][currentCoordinates.column], map, visitedPaths)
        possiblePaths.addAll(nextMoves)
    }
    return numberOfHikes
}

private fun getNextMoves(
    coordinates: Coordinates,
    level: Int,
    map: List<List<Int>>,
    visitedPaths: List<Coordinates>,
): List<Coordinates> {
    val nbLines = map.size
    val nbColumns = map[0].size
    val up = Coordinates(coordinates.line - 1, coordinates.column)
    val down = Coordinates(coordinates.line + 1, coordinates.column)
    val right = Coordinates(coordinates.line, coordinates.column + 1)
    val left = Coordinates(coordinates.line, coordinates.column - 1)
    val inMapMoves = mutableListOf<Coordinates>()
    if (up.inMap(nbLines, nbColumns)) inMapMoves.add(up)
    if (down.inMap(nbLines, nbColumns)) inMapMoves.add(down)
    if (right.inMap(nbLines, nbColumns)) inMapMoves.add(right)
    if (left.inMap(nbLines, nbColumns)) inMapMoves.add(left)

    val nextMoves = inMapMoves.filter { (line, column) -> map[line][column] == level + 1 }
//        .filter { inMapMove -> !visitedPaths.contains(inMapMove) }

    return nextMoves
}
