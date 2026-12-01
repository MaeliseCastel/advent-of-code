package maelise.castel.adventofcode.year2024

fun calendarDay11() {
    var stones = {}.javaClass.getResource("/year2024/calendar_day_11.txt")!!
        .readText()
        .split(" ")
        .map { it.toLong() }

    // 11.2
    val numberOfStones = mutableListOf<Long>()
    val savedResults = mutableMapOf<Pair<Int, Long>, Long>()

    stones.forEach { stone ->
        numberOfStones.add(processListRecursively(stone, 75, savedResults))

    }
    println(numberOfStones.sum())

// 11.1
//    var blinks = 0
//    while (blinks < 75) {
//        blinks++
//        val newStones = mutableListOf<Long>()
//        stones.forEach { stone ->
//            if (stone == 0L) {
//                newStones.add(1L)
//            }
//            else if (stone.hasEvenNumberOfDigits()) {
//                val numberOfDigits = stone.numberOfDigits()
//                val subStone1 = stone.toString().substring(0, numberOfDigits / 2).toLong()
//                val subStone2 = stone.toString().substring(numberOfDigits / 2).toLong()
//                newStones.add(subStone1)
//                newStones.add(subStone2)
//            }
//            else {
//                newStones.add(stone * 2024)
//            }
//        }
//        stones = newStones
//    }
////    println(stones)
//    println(stones.size)
}

private fun Long.hasEvenNumberOfDigits() = numberOfDigits() % 2 == 0

private fun Long.numberOfDigits() = this.toString().length

private fun processListRecursively(stone: Long, maxDepth: Int, recursiveList: MutableMap<Pair<Int, Long>, Long>): Long {
    if (recursiveList[Pair(maxDepth, stone)] != null) {
        return recursiveList[Pair(maxDepth, stone)]!!
    }

    if (maxDepth <= 0) {
        recursiveList[Pair(maxDepth, stone)] = 1
        return 1
    }

    recursiveList[Pair(maxDepth, stone)] = when {
        stone == 0L -> {
            processListRecursively(2024L, maxDepth - 2, recursiveList)
        }

        stone == 1L -> {
            processListRecursively(2024L, maxDepth - 1, recursiveList)
        }

        stone.hasEvenNumberOfDigits() -> {
            val numberOfDigits = stone.numberOfDigits()
            val subStone1 = stone.toString().substring(0, numberOfDigits / 2).toLong()
            val subStone2 = stone.toString().substring(numberOfDigits / 2).toLong()
            processListRecursively(subStone1, maxDepth - 1, recursiveList) + processListRecursively(
                subStone2,
                maxDepth - 1,
                recursiveList,
            )
        }

        else -> {
            processListRecursively(stone * 2024, maxDepth - 1, recursiveList)
        }
    }

    return recursiveList[Pair(maxDepth, stone)]!!
}
