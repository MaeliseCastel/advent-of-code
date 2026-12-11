package maelise.castel.adventofcode.year2026

import maelise.castel.adventofcode.common.utils.readLines

fun main() {
    val elvesInstructions = readLines("/year2026/day07.txt")
    val instructions = elvesInstructions.map {
        if (it.contains("between")) {
            val withoutWords = it.replace(" is between ", ",").replace(" and ", ",")
            val (name, place1, place2) = withoutWords.split(",")
            IsBetween(name, place1, place2)
        } else if (it.contains("at")) {
            val withoutWords = it.replace(" is at ", ",")
            val (name, line, column) = withoutWords.split(",")
            IsAt(name, line.toInt(), column.toInt())
        } else {
            val withoutWords = it.replace(" is ", ",").replace(" from ", ",")
            val (name, deltaLine, deltaColumn, place) = withoutWords.split(",")
            IsFrom(name, place, deltaLine.toInt(), deltaColumn.toInt())
        }
    }

    val shovelInstruction = getShovelInstruction(instructions)
    val equations = buildEquationSystem(shovelInstruction, instructions)
    val solvedPositions = solveEquationSystem(equations)

    println("Shovel position: ${solvedPositions[shovelInstruction.name]}")

    val xInstruction = instructions.single { it.name == "X" }
    val otherEquations = buildEquationSystem(xInstruction, instructions)
    println(otherEquations.size)
    val solvedXPositions = solveEquationSystem(otherEquations)
    println("X position: ${solvedXPositions[xInstruction.name]}")
}

private sealed class Instruction(open val name: String)

private data class IsBetween(override val name: String, val place1: String, val place2: String) : Instruction(name)

private data class IsAt(override val name: String, val line: Int, val column: Int) : Instruction(name)

private data class IsFrom(override val name: String, val place: String, val deltaLine: Int, val deltaColumn: Int) :
    Instruction(name)

private fun getShovelInstruction(instructions: List<Instruction>) = instructions.single { it.name == "SHOVEL" }

private fun buildEquationSystem(start: Instruction, instructions: List<Instruction>): List<Pair<String, InstructionEquation>> {
    val equations = mutableListOf<Pair<String, InstructionEquation>>()
    val unknowns = ArrayDeque<String>()
    unknowns.add(start.name)
    do {
        val unknown = unknowns.removeFirst()
        val instructionsForVariable = instructions.filter { it.name == unknown }
        if (instructionsForVariable.isEmpty()) {
            val relatedInstructions = instructions.filter {
                when (it) {
                    is IsBetween -> it.place1 == unknown || it.place2 == unknown
                    is IsAt -> false
                    is IsFrom -> it.place == unknown
                }
            }
            relatedInstructions.forEach { relatedInstruction ->
                when (relatedInstruction) {
                    is IsBetween -> {
                        val otherPlace =
                            if (relatedInstruction.place1 == unknown) {
                                relatedInstruction.place2
                            } else {
                                relatedInstruction.place1
                            }

                        equations.add(unknown to ReverseBetweenEquation(relatedInstruction.name, otherPlace))

                        if (equations.none { it.first == relatedInstruction.name }) {
                            unknowns.add(relatedInstruction.name)
                        }
                        if (equations.none { it.first == otherPlace }) {
                            unknowns.add(otherPlace)
                        }
                    }

                    is IsAt -> {
                        // this should not happen, because it would mean that the unknown is at a specific position
                        throw IllegalStateException(
                            "Unknown instruction ${unknown} has no direct instruction and is not between or from any other instruction"
                        )
                    }

                    is IsFrom -> {
                        equations.add(
                            unknown to
                                FromEquation(
                                    relatedInstruction.name,
                                    -relatedInstruction.deltaLine,
                                    -relatedInstruction.deltaColumn,
                                )
                        )
                        if (equations.none { it.first == relatedInstruction.name }) {
                            unknowns.add(relatedInstruction.name)
                        }
                    }
                }
            }
        } else {
            instructionsForVariable.forEach { instructionForVariable ->
                when (instructionForVariable) {
                    is IsBetween -> {
                        equations.add(
                            instructionForVariable.name to
                                BetweenEquation(instructionForVariable.place1, instructionForVariable.place2)
                        )
                        if (equations.none { it.first == instructionForVariable.place1 }) {
                            unknowns.add(instructionForVariable.place1)
                        }
                        if (equations.none { it.first == instructionForVariable.place2 }) {
                            unknowns.add(instructionForVariable.place2)
                        }
                    }

                    is IsAt -> {
                        equations.add(
                            instructionForVariable.name to
                                AtEquation(instructionForVariable.line, instructionForVariable.column)
                        )
                    }

                    is IsFrom -> {
                        equations.add(
                            instructionForVariable.name to
                                FromEquation(
                                    instructionForVariable.place,
                                    instructionForVariable.deltaLine,
                                    instructionForVariable.deltaColumn,
                                )
                        )
                        if (equations.none { it.first == instructionForVariable.place }) {
                            unknowns.add(instructionForVariable.place)
                        }
                    }
                }
            }
        }
    } while (unknowns.isNotEmpty())
    return equations.removeDuplicates()
}

private fun List<Pair<String, InstructionEquation>>.removeDuplicates(): List<Pair<String, InstructionEquation>> {
    val uniqueEquations = mutableListOf<Pair<String, InstructionEquation>>()
    forEach { (name, equation) ->
        if (uniqueEquations.none { it.first == name && it.second == equation }) {
            uniqueEquations.add(name to equation)
        }
    }
    return uniqueEquations
}

private fun solveEquationSystem(equations: List<Pair<String, InstructionEquation>>): Map<String, Pair<Int, Int>> {
    val solvedPositions = mutableMapOf<String, Pair<Int, Int>>()
    val unsolvedEquations = equations.toMutableList()

    while (unsolvedEquations.isNotEmpty()) {
        val iterator = unsolvedEquations.iterator()
        while (iterator.hasNext()) {
            val (name, equation) = iterator.next()
            if (solvedPositions.containsKey(name)) {continue}
            when (equation) {
                is AtEquation -> {
                    solvedPositions[name] = Pair(equation.line, equation.column)
                    iterator.remove()
                }

                is FromEquation -> {
                    val placePosition = solvedPositions[equation.place]
                    if (placePosition != null) {
                        val newPosition =
                            Pair(
                                placePosition.first + equation.deltaLine,
                                placePosition.second + equation.deltaColumn,
                            )
                        solvedPositions[name] = newPosition
                        iterator.remove()
                    }
                }

                is BetweenEquation -> {
                    val place1Position = solvedPositions[equation.place1]
                    val place2Position = solvedPositions[equation.place2]
                    if (place1Position != null && place2Position != null) {
                        val newPosition =
                            Pair(
                                (place1Position.first + place2Position.first) / 2,
                                (place1Position.second + place2Position.second) / 2,
                            )
                        solvedPositions[name] = newPosition
                        iterator.remove()
                    }
                }

                is ReverseBetweenEquation -> {
                    val place1Position = solvedPositions[equation.place1]
                    val place2Position = solvedPositions[equation.place2]
                    if (place1Position != null && place2Position != null) {
                        val newPosition =
                            Pair(
                                2 * place1Position.first - place2Position.first,
                                2 * place1Position.second - place2Position.second,
                            )
                        solvedPositions[name] = newPosition
                        iterator.remove()
                    }
                }
            }
        }
    }

    return solvedPositions
}

private sealed class InstructionEquation

private data class BetweenEquation(val place1: String, val place2: String) : InstructionEquation()

private data class AtEquation(val line: Int, val column: Int) : InstructionEquation()

private data class FromEquation(val place: String, val deltaLine: Int, val deltaColumn: Int) : InstructionEquation()

private data class ReverseBetweenEquation(val place1: String, val place2: String) : InstructionEquation()
