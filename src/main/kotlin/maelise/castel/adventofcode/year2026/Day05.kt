package maelise.castel.adventofcode.year2026

// not parsing the input file
fun main() {
//    val buttons = listOf("9", "*9", "/2", "1->9", "oct", "bksp")
    val buttons = listOf("0->9", "oct", "1->9", "*6", "7", "bksp", "5", "*9", "/2")

    val totalOfThreePressesResults = sumOfAllPossibleThreePressesResults(buttons)
    println("totalOfThreePressesResults: $totalOfThreePressesResults")

    val totalResults = allPossiblePressesSequencesAtMost4Digits(buttons)
    println("totalResults: $totalResults")
}

private fun sumOfAllPossibleThreePressesResults(buttons: List<String>): Int {
    val possibleThreePresses = getAllTriples(buttons)
    val startingNumber = "0"
    var totalOfThreePressesResults = 0
    val encounteredNumbers = mutableListOf<Int>()
    possibleThreePresses.forEach { (firstPress, secondPress, thirdPress) ->
        val currentResult =
            startingNumber
                .applyButton(buttons[firstPress])
                .applyButton(buttons[secondPress])
                .applyButton(buttons[thirdPress])
                .toInt()
        if (currentResult in encounteredNumbers) return@forEach
        totalOfThreePressesResults += currentResult
        encounteredNumbers.add(currentResult)
    }
    return totalOfThreePressesResults
}

private fun getAllTriples(buttons: List<String>): Set<Triple<Int, Int, Int>> {
    val triples = mutableSetOf<Triple<Int, Int, Int>>()
    for (i in buttons.indices) {
        for (j in buttons.indices) {
            for (k in buttons.indices) {
                triples.add(Triple(i, j, k))
            }
        }
    }
    return triples
}

private fun String.applyButton(button: String): String {
    val buttonType = readButtonType(button)
    return when (buttonType) {
        ButtonType.NUMBER -> this + button
        ButtonType.MULTIPLY -> (this.toInt() * button.drop(1).toInt()).toString()
        ButtonType.DIVIDE -> (this.toInt() / button.drop(1).toInt()).toString()
        ButtonType.REPLACE -> this.replace(button.split("->")[0], button.split("->")[1])
        ButtonType.OCTAL -> this.toInt().toString(8)
        ButtonType.BACKSPACE ->
            if (this.length == 1) {
                "0"
            } else this.dropLast(1)
    }
}

private fun readButtonType(button: String): ButtonType =
    when {
        button == "oct" -> ButtonType.OCTAL
        button == "bksp" -> ButtonType.BACKSPACE
        button.startsWith("*") -> ButtonType.MULTIPLY
        button.startsWith("/") -> ButtonType.DIVIDE
        button.contains("->") -> ButtonType.REPLACE
        else -> ButtonType.NUMBER
    }

private enum class ButtonType {
    NUMBER,
    DIVIDE,
    MULTIPLY,
    REPLACE,
    OCTAL,
    BACKSPACE,
}

private fun allPossiblePressesSequencesAtMost4Digits(buttons: List<String>): Int {
    val startingNumber = "0"
    val encounteredNumbers = mutableSetOf<Int>()
    val remainingButtonToPressToCurrentResult = ArrayDeque<Pair<Int, String>>()
    remainingButtonToPressToCurrentResult.addAll(buttons.indices.map { it to startingNumber })
    while (remainingButtonToPressToCurrentResult.isNotEmpty()) {
        val (currentButton,currentResult) = remainingButtonToPressToCurrentResult.removeFirst()
        val newResult = currentResult.applyButton(buttons[currentButton])
        if (newResult.length > 4) {
            continue
        }
        if (newResult.toInt() !in encounteredNumbers) {
            encounteredNumbers.add(newResult.toInt())
            remainingButtonToPressToCurrentResult.addAll(buttons.indices.map { it to newResult })
        }
    }
    return encounteredNumbers.sum()
}
