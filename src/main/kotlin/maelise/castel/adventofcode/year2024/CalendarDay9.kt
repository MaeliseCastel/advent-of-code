package maelise.castel.adventofcode.year2024

fun calendarDay9() {
    val diskMap = {}.javaClass.getResource("/year2024/calendar_day_9.txt")!!.readText()
    var currentId = 0
    val frequencyByIds = mutableListOf<Pair<Int, Int>>()
    diskMap.forEachIndexed { index, lengthAsChar ->
        val length = lengthAsChar.toString().toInt()
        if (index % 2 == 0) {
            frequencyByIds.add(currentId to length)
//            ids.addAll((0..<length).map { currentId })
            currentId++
        } else {
            frequencyByIds.add(-1 to length)
//            ids.addAll((0..<length).map { -1 })
        }
    }

    val emptyFrequencyByIdsIndexes =
        frequencyByIds.mapIndexed { frequencyByIdIndex, (_, frequency) -> if (frequency == 0) frequencyByIdIndex else null }
    emptyFrequencyByIdsIndexes.reversed().forEach { if (it != null) frequencyByIds.removeAt(it) }

    var index = frequencyByIds.size - 1
    while (index > 0) {
        if (frequencyByIds[index].first == -1) {
            index--
            continue
        }
        val frequencyById = frequencyByIds[index]
        val indexToSwapWith = getLeftMostFreeSpaces(frequencyByIds, index, frequencyById.second)
        if (indexToSwapWith != null) {
            val modifiedFrequencyId = frequencyByIds[indexToSwapWith].first to frequencyByIds[indexToSwapWith].second - frequencyById.second
            frequencyByIds[index] = frequencyByIds[indexToSwapWith].first to frequencyById.second
            frequencyByIds[indexToSwapWith] = modifiedFrequencyId
            frequencyByIds.add(indexToSwapWith, frequencyById)
            continue
        }
        index--
    }

    val flatIds = frequencyByIds.flatMap { (id, frequency) -> (0..<frequency).map { id } }

    var checksum = 0L
    index = 0
    while (index < flatIds.size) {
        if (flatIds [index] == -1) {
            index++
            continue
        }
        checksum += flatIds[index] * index
        index++
    }

    println(checksum)

//    var index = ids.size - 1
//    while (index > 0) {
//        if (ids[index] != -1) {
////            val indexToReplaceWith = getLeftMostFreeSpace(ids, index)
//            if (indexToReplaceWith != null) {
//                val tmp = ids[index]
//                ids[index] = ids[indexToReplaceWith]
//                ids[indexToReplaceWith] = tmp
//            }
//        }
//        index--
//    }
//
//    var checksum = 0L
//    while (index < ids.size) {
//        if (ids[index] == -1) {
//            index++
//            continue
//        }
//        checksum += ids[index] * index
//        index++
//    }
//
//    println(checksum)
}

private fun getLeftMostFreeSpace(ids: List<Int>, index: Int): Int? {
    ids.forEachIndexed { idIndex, id ->
        if (idIndex >= index) return null
        if (id == -1) {
            return idIndex
        }
    }
    return null
}

private fun getLeftMostFreeSpaces(frequencyByIds: List<Pair<Int, Int>>, index: Int, spaceNeeded: Int): Int? {
    frequencyByIds.forEachIndexed { idIndex, (id, frequency) ->
        if (idIndex >= index) return null
        if (id == -1 && frequency >= spaceNeeded) return idIndex
    }
    return null
}
