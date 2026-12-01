package maelise.castel.adventofcode.year2024

fun calendarDay7() {
    val calibrationEquations = {}.javaClass.getResource("/year2024/calendar_day_7.txt")!!.readText().lines()
    val operandsByResults = calibrationEquations.map { calibrationEquation ->
        val (result, groupedOperands) = calibrationEquation.split(": ")
        val operands = groupedOperands.split(" ").map { operand -> operand.toLong() }.toMutableList()
        result.toLong() to operands
    }
    var totalCalibrationResult = 0L
    operandsByResults.forEach { (result, operands) ->
        if (!isResultPossible(result, operands)) {
            return@forEach
        }
        val numberOfOperators = operands.size - 1
        val combinationsOfOperators = getCombinationsOfOperators(numberOfOperators)
        var indexCombinationOfOperator = 0
        while (indexCombinationOfOperator < combinationsOfOperators.size) {
            var indexOperator = 0
            var mutableCombinationOfOperators = combinationsOfOperators[indexCombinationOfOperator]
            val mutableOperands = operands.toMutableList()
            var currentResult = mutableOperands[0]
            while (indexOperator < mutableCombinationOfOperators.length) {
                if (mutableCombinationOfOperators[indexOperator] == '|') {
                    mutableOperands[indexOperator] = (currentResult.toString() + mutableOperands[indexOperator + 1].toString()).toLong()
                    mutableOperands.removeAt(indexOperator+1)
                    mutableCombinationOfOperators =
                        mutableCombinationOfOperators.removeRange(indexOperator, indexOperator + 1)
                    currentResult = mutableOperands[indexOperator]
                    continue
                }
                else if (mutableCombinationOfOperators[indexOperator] == '+') {
                    currentResult += mutableOperands[indexOperator + 1]
                } else {
                    currentResult *= mutableOperands[indexOperator + 1]
                }

                indexOperator++
            }
            if (currentResult == result) {
                totalCalibrationResult += currentResult
                break
            }
            indexCombinationOfOperator++
        }

    }
    println(totalCalibrationResult)
}

private fun isResultPossible(result: Long, operands: List<Long>): Boolean {
    val sumOfOperands = operands.sum()
    val multipliedOperands = operands.fold(1L) { acc, operand -> acc * operand }
    return result >= sumOfOperands || result <= multipliedOperands
}

fun getCombinationsOfOperators(n: Int, prefix: String = ""): List<String> {
    val combinations = mutableListOf<String>()

    if (n == 0) {
        combinations.add(prefix)
    } else {
        combinations.addAll(getCombinationsOfOperators(n - 1, "$prefix+"))
        combinations.addAll(getCombinationsOfOperators(n - 1, "$prefix*"))
        combinations.addAll(getCombinationsOfOperators(n - 1, "$prefix|"))
    }

    return combinations
}
