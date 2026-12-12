package maelise.castel.adventofcode.year2026

import maelise.castel.adventofcode.common.utils.readLines

fun main() {
    val input = readLines("/year2026/day08.txt")
    val seed = input.first().split(": ").last()
    val start = input[1].split(": ").last().toLong()
    val length = input[2].split(": ").last().toInt()

    val password = generatePassword(seed, start, length)
    println("Password: $password")
}

private fun generatePassword(seed: String, start: Long, length: Int): String {
    var extendedSeed = seed
    var step = 1
    var cursor = 0
//    val addedSoFar = mutableSetOf<String>()
    while (extendedSeed.length < start + length) {
        var partToAdd = ""
            for (i in 0 until step) {
                partToAdd += extendedSeed[(cursor + i) % extendedSeed.length]
            }
//        if(partToAdd.containedIn(addedSoFar)) {
//            return "I made it here"
//        }
//        addedSoFar.add(partToAdd)
        extendedSeed += partToAdd.reversed()
        cursor++
        step++
    }
    return extendedSeed.substring((start-1).toInt(), (start + length-1).toInt())
}

//private fun String.containedIn(addedSoFar: Set<String>): Boolean {
//    for (added in addedSoFar) {
//        if (this.length % added.length == 0) {
//            val times = this.length / added.length
//            if (added.repeat(times) == this) {
//                return true
//            }
//        }
//    }
//    return false
//}
