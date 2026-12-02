package maelise.castel.adventofcode.year2026

import maelise.castel.adventofcode.common.utils.readLines

fun main() {
    val idsByOccurrences = readLines("/year2026/day01.txt").map { it.toInt() }.groupBy { it }.mapValues { it.value.size }.entries.sortedByDescending { it.value }

    val threeMostCommons = idsByOccurrences.take(3)
    val multiplicationOfMostCommons = threeMostCommons.fold(1) { acc, entry -> acc * entry.key }

    println(multiplicationOfMostCommons)

    val threeLeastCommons = idsByOccurrences.takeLast(3)
    val multiplicationOfLeastCommons = threeLeastCommons.fold(1) { acc, entry -> acc * entry.key }
    println(multiplicationOfLeastCommons)
}
