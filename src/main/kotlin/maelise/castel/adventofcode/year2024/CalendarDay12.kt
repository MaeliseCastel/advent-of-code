package maelise.castel.adventofcode.year2024

fun calendarDay12() {
    val garden = {}.javaClass.getResource("/year2024/calendar_day_12.txt")!!.readText().lines()
    val regions = mutableListOf<Region>()

    garden.forEachIndexed { indexLine, line ->
        line.forEachIndexed { indexColumn, plant ->
            val regionsOfPlant = regions.filter { it.plant == plant }
            val plantCoordinates = Coordinates(indexLine, indexColumn)
            var index = 0
            while (index < regionsOfPlant.size) {
                if (regionsOfPlant[index].hasNeighbours(plantCoordinates)) {
                    regionsOfPlant[index].coordinates.add(plantCoordinates)
                    break
                }
                index++
            }
            if (index == regionsOfPlant.size) {
                regions.add(Region(plant, mutableSetOf(plantCoordinates)))
            }
        }
    }

    val regionsByPlants = regions.groupBy(Region::plant)
    val mergedRegions = mutableListOf<Region>()
    regionsByPlants.forEach { (_, regionsByPlant) ->
        regionsByPlant.forEach { currentRegion ->
            regionsByPlant.forEach { otherRegion ->
                if (mergedRegions.containsCoordinates(currentRegion.coordinates)) {
                    val englobingRegion = mergedRegions.getRegion(currentRegion.coordinates)
                    if (otherRegion.isNeighbour(englobingRegion)) {
                        val indexOfEnglobingRegion = mergedRegions.indexOf(englobingRegion)
                        mergedRegions[indexOfEnglobingRegion] = otherRegion.merge(englobingRegion)
                    }
                } else if (mergedRegions.containsCoordinates(otherRegion.coordinates)) {
                    val englobingRegion = mergedRegions.getRegion(otherRegion.coordinates)
                    if (currentRegion.isNeighbour(englobingRegion)) {
                        val indexOfEnglobingRegion = mergedRegions.indexOf(englobingRegion)
                        mergedRegions[indexOfEnglobingRegion] = currentRegion.merge(englobingRegion)
                    }
                } else if (currentRegion == otherRegion || mergedRegions.containsCoordinates(otherRegion.coordinates)) return@forEach
                else if (currentRegion.isNeighbour(otherRegion)) {
                    mergedRegions.add(currentRegion.merge(otherRegion))
                }
            }
        }
    }

    regionsByPlants.forEach { (_, regionsByPlant) ->
        regionsByPlant.forEach { currentRegion ->
            if (mergedRegions.containsCoordinates(currentRegion.coordinates)) return@forEach
            mergedRegions.add(currentRegion)
        }
    }

//    val areaPerimeterByPlantRegion =
//        mergedRegions.map { region -> region.plant to Pair(region.coordinates.size, region.getPerimeter()) }
//    val price = areaPerimeterByPlantRegion.sumOf { (_, areaPerimeter) ->
//        areaPerimeter.first * areaPerimeter.second
//    }
//    println("Price: $price")

//    println(mergedRegions.map { it.getLineSides() }.joinToString("\n"))

    val numberOfSidesPerRegion = mergedRegions.map { region ->
        val lineSides = region.getLineSides()
        var numberOfSides = 0
        lineSides.forEach { lineSide ->
            val previousLine = lineSides.groupBy { it.start.line }[lineSide.start.line - 1]
            if (previousLine.isNullOrEmpty()) {
                numberOfSides += 4
                return@forEach
            }
            val nextColumns = lineSides.groupBy { it.start.line }[lineSide.start.line + 1]?.flatMap {
                setOf(
                    it.start.column,
                    it.end!!.column,
                )
            }
            val previousColumns = previousLine.flatMap { setOf(it.start.column, it.end!!.column) }
            val startNumberOfNeighbours = lineSide.start.getNumberOfNeighbours(region.coordinates)
            val endNumberOfNeighbours = lineSide.end!!.getNumberOfNeighbours(region.coordinates)
            val isMapLineBorderStart = (lineSide.start.line == 0 || lineSide.start.line == garden.size - 1)
            val isMapColumnBorderStart = (lineSide.start.column == 0 || lineSide.start.column == garden.size - 1)
            val isMapLineBorderEnd = (lineSide.end!!.line == 0 || lineSide.end!!.line == garden.size - 1)
            val isMapColumnBorderEnd = (lineSide.end!!.column == 0 || lineSide.end!!.column == garden.size - 1)
//            val startBordersToConsider = if (isMapLineBorderStart && isMapColumnBorderStart) {
//                4
//            } else if (isMapLineBorderStart || isMapColumnBorderStart) {
//                3
//            } else {
//                4
//            }
//            val endBordersToConsider = if (isMapLineBorderEnd && isMapColumnBorderEnd) {
//                4
//            } else if (isMapLineBorderEnd || isMapColumnBorderEnd) {
//                3
//            } else {
//                4
//            }
            if (lineSide.start == lineSide.end!!) {
                val identical =
                    previousLine.firstOrNull { it.start == it.end && it.start.column == lineSide.start.column }
                if (identical != null) {
                    if (isMapLineBorderStart && isMapColumnBorderStart) {
                        numberOfSides += 2
                    }
                } else {
                    val numberToRemove =
                        if (lineSide.start.column in previousColumns && isMapLineBorderStart && isMapColumnBorderStart) {
                            2
                        } else {
                            1
                        }
                    numberOfSides += 4 - numberToRemove - startNumberOfNeighbours
                }
                return@forEach
            }
            if (nextColumns.isNullOrEmpty()) {
                if (lineSide.start.column !in previousColumns) {
                    numberOfSides += 4 - startNumberOfNeighbours
                }
                if (lineSide.end!!.column !in previousColumns) {
                    numberOfSides += 4 - endNumberOfNeighbours
                }
            } else {
                if (lineSide.start.column !in previousColumns || lineSide.start.column !in nextColumns) {
                    numberOfSides += 4 - startNumberOfNeighbours
                }
                if (lineSide.end!!.column !in previousColumns || lineSide.end!!.column !in nextColumns) {
                    numberOfSides += 4 - endNumberOfNeighbours
                }
            }
        }
        region to numberOfSides
    }

    println(numberOfSidesPerRegion)
}


private data class Region(val plant: Char, val coordinates: MutableSet<Coordinates>) {
    fun hasNeighbours(plantCoordinates: Coordinates): Boolean {
        val neighbours = this.coordinates.filter { coordinates -> coordinates.isNeighbour(plantCoordinates) }
        return neighbours.isNotEmpty()
    }

    fun getPerimeter() =
        coordinates.sumOf { currentCoordinates -> 4 - currentCoordinates.getNumberOfNeighbours(coordinates) }

    fun orderedByLineThenColumnCoordinates(): Set<Coordinates> =
        coordinates.sortedWith(
            compareBy({ it.line }, { it.column }),
        ).toSet()

    fun getLineSides(): List<Side> {
        val lineSides = mutableListOf<Side>()
        orderedByLineThenColumnCoordinates().forEach { coordinates ->
            if (lineSides.isEmpty()) {
                lineSides.add(Side(coordinates, null))
                return@forEach
            }
            val containingLineSide = lineSides.singleOrNull { lineSide -> lineSide.contains(coordinates) }
            if (containingLineSide != null) {
                val indexLineSide = lineSides.indexOf(containingLineSide)
                lineSides[indexLineSide].end = coordinates
                lineSides[indexLineSide].coordinates.add(coordinates)
            } else {
                lineSides.add(Side(coordinates, null))
            }
        }
        val notNullEndLineSides =
            lineSides.map { lineSide -> Side(start = lineSide.start, end = lineSide.end ?: lineSide.start) }
        return notNullEndLineSides
    }
}

private fun Region.isNeighbour(other: Region) =
    this.coordinates.flatMap { coordinates ->
        other.coordinates.map { otherCoordinates ->
            coordinates.isNeighbour(otherCoordinates)
        }
    }.any { it }

private data class Side(val start: Coordinates, var end: Coordinates?) {
    val coordinates = mutableListOf(start)
    fun contains(coordinate: Coordinates): Boolean {
        val common = coordinate.line == start.line
        return if (end != null) {
            common && coordinate.column == end!!.column + 1
        } else {
            common && coordinate.column == start.column + 1
        }
    }

}

private fun Coordinates.isNeighbour(plantCoordinates: Coordinates) = (
    (this.line == plantCoordinates.line && this.column == plantCoordinates.column - 1) ||
        (this.line == plantCoordinates.line && this.column == plantCoordinates.column + 1) ||
        (this.line == plantCoordinates.line - 1 && this.column == plantCoordinates.column) ||
        (this.line == plantCoordinates.line + 1 && this.column == plantCoordinates.column)
    )

private fun Region.merge(other: Region) = Region(this.plant, (this.coordinates + other.coordinates).toMutableSet())

private fun List<Region>.containsCoordinates(coordinates: Set<Coordinates>) =
    this.any { it.coordinates.containsAll(coordinates) }

private fun List<Region>.getRegion(otherCoordinates: Set<Coordinates>): Region =
    this.single { it.coordinates.containsAll(otherCoordinates) }

private fun Coordinates.getNumberOfNeighbours(coordinates: Set<Coordinates>): Int {
    var nbNeighbours = 0
    val upNeighbour = Coordinates(this.line - 1, this.column)
    val downNeighbour = Coordinates(this.line + 1, this.column)
    val rightNeighbour = Coordinates(this.line, this.column + 1)
    val leftNeighbour = Coordinates(this.line, this.column - 1)
    if (coordinates.contains(upNeighbour)) {
        nbNeighbours++
    }
    if (coordinates.contains(downNeighbour)) {
        nbNeighbours++
    }
    if (coordinates.contains(rightNeighbour)) {
        nbNeighbours++
    }
    if (coordinates.contains(leftNeighbour)) {
        nbNeighbours++
    }
    return nbNeighbours
}

// TODO modify so that the null end is considered for both this and other !
// AND it doesn't work
//private fun List<Side>.computeCommonSide(other: Side): Int {
//    val sideLines = if (start.line != other.start.line - 1) 0 else 2
//    val leftSideColumn = if (start.column != other.start.column) 0 else 1
//    val rightSideColumn = if (end!!.column != other.end!!.column) 0 else 1
//    return sideLines + leftSideColumn + rightSideColumn
//}
