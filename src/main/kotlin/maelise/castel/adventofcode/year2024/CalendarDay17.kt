package maelise.castel.adventofcode.year2024

import kotlin.math.pow

fun calendarDay17() {
    val registersAndProgram = {}.javaClass.getResource("/year2024/calendar_day_17.txt")!!.readText().split("\n\n")
    val registers = registersAndProgram[0].split("\n")
    var registerA = registers[0].split(": ")[1].toLong()
    var registerB = registers[1].split(": ")[1].toLong()
    var registerC = registers[2].split(": ")[1].toLong()
    val program = registersAndProgram[1].split(": ")[1].split(",").map { it.toInt() }
    println("A: $registerA, B: $registerB, C: $registerC")
    println(program)
    val outputs = mutableListOf<Int>()
    var instructionPointer = 0

    while (instructionPointer < program.size) {
        println(registerA)
        val currentInstruction = getInstruction(program[instructionPointer])
        val operationResult =
            currentInstruction.operate(program[instructionPointer + 1], registerA, registerB, registerC)
        registerA = operationResult.first.first
        registerB = operationResult.first.second
        registerC = operationResult.first.third
        val jump = operationResult.second
        val output = operationResult.third
        if (jump == -1) {
            instructionPointer += 2
        } else {
            instructionPointer = jump
        }
        if (output != -1) {
            outputs.add(output)
        }
    }


    println(outputs)
}

enum class Instruction {
    ADV, BXL, BST, JNZ, BXC, OUT, BDV, CDV;

    fun operate(
        operand: Int,
        registerA: Long,
        registerB: Long,
        registerC: Long,
    ): Triple<Triple<Long, Long, Long>, Int, Int> {
        val comboOperand = getComboOperand(operand, registerA, registerB, registerC)
        var newRegisterA = registerA
        var newRegisterB = registerB
        var newRegisterC = registerC
        var jump = -1
        var output = -1
        when (this) {
            ADV -> newRegisterA = divisionPowered(comboOperand, registerA)
            BXL -> newRegisterB = registerB.xor(operand.toLong())
            BST -> newRegisterB = comboOperand % 8
            JNZ -> {
                if (registerA != 0L) {
                    jump = operand
                }
            }

            BXC -> newRegisterB = registerB.xor(registerC)
            OUT -> output = comboOperand.toInt() % 8
            BDV -> newRegisterB = divisionPowered(comboOperand, registerA)
            CDV -> newRegisterC = divisionPowered(comboOperand, registerA)
        }
        return Triple(Triple(newRegisterA, newRegisterB, newRegisterC), jump, output)
    }

    private fun divisionPowered(comboOperand: Long, registerA: Long) =
        (registerA / 2.0.pow(comboOperand.toInt())).toLong()

}

private fun getInstruction(opCode: Int) = when (opCode) {
    0 -> Instruction.ADV
    1 -> Instruction.BXL
    2 -> Instruction.BST
    3 -> Instruction.JNZ
    4 -> Instruction.BXC
    5 -> Instruction.OUT
    6 -> Instruction.BDV
    7 -> Instruction.CDV
    else -> throw Exception("should never happen")
}

private fun getComboOperand(operand: Int, registerA: Long, registerB: Long, registerC: Long) = when (operand) {
    in 0..3 -> operand.toLong()
    4 -> registerA
    5 -> registerB
    6 -> registerC
    else -> -1L
}
