package maelise.castel.adventofcode.year2024

fun calendarDay19() {
    val patternsAndDesigns = {}.javaClass.getResource("/year2024/calendar_day_19.txt")!!.readText().split("\n\n")
    val patterns = patternsAndDesigns[0].split(", ")
    val designs = patternsAndDesigns[1].split("\n")

    val designFromPatterns = patterns
        .associateWith { pattern ->
        val combinationsForPattern = combinationsForPattern(pattern, patterns)
        combinationsForPattern
    }
    println(designFromPatterns)

    val validDesigns = designs.associateWith { design ->
        combinationsForDesign(design, designFromPatterns.toMutableMap())
    }
    println(validDesigns)
    println(validDesigns.values.sum())
}

private fun combinationsForPattern(pattern: String, patterns: List<String>): Long {
    if (pattern.isEmpty()) {
        return 1L
    }

    var counter = 0L
    if (pattern in patterns) {
        counter++
        for (stripeNumbers in 1..<pattern.length) {
            val subDesign = pattern.substring(0, stripeNumbers)
            if (subDesign !in patterns) continue
            counter += combinationsForPattern(pattern.substring(stripeNumbers, pattern.length), patterns)
        }
        return counter
    }

    for (stripeNumbers in 1..<pattern.length) {
        val subDesign = pattern.substring(0, stripeNumbers)
        if (subDesign !in patterns) continue
        counter += combinationsForPattern(pattern.substring(stripeNumbers, pattern.length), patterns)
    }

    return counter
}

private fun combinationsForDesign(design: String, patterns: MutableMap<String, Long>): Long {
    if (design.isEmpty()) {
        return 1L
    }

    var counter = 0L
    if (design in patterns.keys) {
        return patterns[design]!!
    }

    for (stripeNumbers in 1..<design.length) {
        val subDesign = design.substring(0, stripeNumbers)
        if (subDesign in patterns.keys) {
            val postDesign = design.substring(stripeNumbers, design.length)
            val combinationsForDesign = combinationsForDesign(postDesign, patterns)
            counter += combinationsForDesign
        }
    }

    patterns[design] = counter

    return counter
}
