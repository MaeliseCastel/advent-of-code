package maelise.castel.adventofcode.year2026

import maelise.castel.adventofcode.common.utils.readText

private val sequence = "roygbv".toList().mapIndexed { index, ch -> ch to index }.toMap()
private val maximalDistanceSequence = "rvbgyo".toList().mapIndexed { index, ch -> ch to index }.toMap()

fun main() {
    val originalProgram = readText("/year2026/day02.txt").toList().addFirstPosition()
    val rearrangedProgram = rearrange(originalProgram)

    var distance = 0
    rearrangedProgram.zipWithNext { currentPosition, nextPosition ->
        val currentDistance = distance(sequence[currentPosition]!!, sequence[nextPosition]!!)
        distance += currentDistance
    }

    println(distance)
}

private fun distance(position1: Int, position2: Int): Int {
    if (position1 == position2) return sequence.size
    if (position2 > position1) return position2 - position1
    return sequence.size - (position1 - position2)
}

private fun List<Char>.addFirstPosition(): List<Char> {
    return listOf('r') + this
}

private fun rearrange(program: List<Char>): List<Char> {
    val occurrencesByInstruction = program.groupBy { it }.mapValues { it.value.size }.entries.sortedBy { ch -> maximalDistanceSequence[ch.key] }
    val rearrangedProgram = mutableListOf<Char>()
    occurrencesByInstruction.forEach { (instruction, occurrences) ->
        repeat(occurrences) {
            rearrangedProgram.add(instruction)
        }
    }
    return rearrangedProgram
}
