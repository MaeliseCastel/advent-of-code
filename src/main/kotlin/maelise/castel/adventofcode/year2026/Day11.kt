package maelise.castel.adventofcode.year2026

import maelise.castel.adventofcode.common.utils.readLines

fun main() {
    val programInstructions = readLines("/year2026/day11.txt").map { line ->
        val lineWithoutAccEqual = line.replace("acc = ", "")
        getInstructionFromLine(lineWithoutAccEqual)
    }
    var acc = 2026L
    programInstructions.forEach { instruction ->
        acc = acc.applyInstruction(instruction)
//        println("Instruction: $instruction, Acc: $acc")
    }

    println(acc)
}

private fun getInstructionFromLine(line: String): ProgramInstruction {
    var instruction: ProgramInstruction? = null

    if (line.contains(" + ")) {
        val value = line.split(" + ")[1].split(" ").first().toLong()
        instruction = Sum(value)
    }
    if (line.contains(" - ")) {
        val value = line.split(" - ")[0].split(" ").first().toLong()
        instruction = Diff(value)
    }

    if (line.contains(" > ")) {
        val value = line.split(" > ")[1].split(" ").first().toLong()
        instruction = IfGreaterThan(value, instruction!!)
    }
    if (line.contains(" < ")) {
        val value = line.split(" < ")[1].split(" ").first().toLong()
        instruction = IfLowerThan(value, instruction!!)
    }

    return instruction!!
}

private fun Long.applyInstruction(instruction: ProgramInstruction): Long {
    return when (instruction) {
        is Sum -> this + instruction.value
        is Diff -> instruction.value - this
        is IfGreaterThan -> if (this > instruction.value) this.applyInstruction(instruction.instructionIfGreaterThan) else this
        is IfLowerThan -> if (this < instruction.value) this.applyInstruction(instruction.instructionIfLowerThan) else this
    }
}

private sealed class ProgramInstruction

private data class Sum(val value: Long) : ProgramInstruction()
private data class Diff(val value: Long) : ProgramInstruction()
private data class IfGreaterThan(val value: Long, val instructionIfGreaterThan: ProgramInstruction) : ProgramInstruction()
private data class IfLowerThan(val value: Long, val instructionIfLowerThan: ProgramInstruction) : ProgramInstruction()
