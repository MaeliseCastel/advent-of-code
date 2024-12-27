package main.kotlin

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.util.*
import kotlin.math.floor

fun calendarDay13() {
    val jsonData = {}.javaClass.getResource("/calendar_day_13.json")!!.readText()
    val gson = Gson()
    val clawMachines = gson.fromJson(jsonData, ClawMachines::class.java)

    val cheapestDivisorsByClawMachine = clawMachines.clawMachines.mapNotNull { clawMachine ->
        computeCost(clawMachine, XYCoordinates(clawMachine.prize.x + 10000000000000, clawMachine.prize.y + 10000000000000))
    }

    println(cheapestDivisorsByClawMachine.sum())

//    val totalTokens = clawMachines
//        .clawMachines
//        .map { clawMachine -> clawMachine to dijkstra(clawMachine) }
//        .mapNotNull { it.second }
//        .sum()
//
//    println("Total tokens: $totalTokens")
}

private fun computeCost(clawMachine: ClawMachine, target: XYCoordinates): Long? {
    val aXYCoordinates = clawMachine.buttonA
    val bXYCoordinates = clawMachine.buttonB
    return linearEquationsSolver(aXYCoordinates, bXYCoordinates, target)
}

private fun linearEquationsSolver(buttonA: XYCoordinates, buttonB: XYCoordinates, target: XYCoordinates): Long? {
    val determinant = buttonA.x * buttonB.y - buttonA.y * buttonB.x
    if (determinant == 0L) return null

    val numberOfA = (target.x * buttonB.y - target.y * buttonB.x).toDouble() / determinant
    val numberOfB = (buttonA.x * target.y - buttonA.y * target.x).toDouble() / determinant

    return if (floor(numberOfA) == numberOfA && floor(numberOfB) == numberOfB && numberOfA >= 0 && numberOfB >= 0) {
        numberOfA.toLong() * 3 + numberOfB.toLong()
    } else null
}

private data class ClawMachines(val clawMachines: List<ClawMachine>)

private data class ClawMachine(
    @SerializedName("Button A") val buttonA: XYCoordinates,
    @SerializedName("Button B") val buttonB: XYCoordinates,
    @SerializedName("Prize") val prize: XYCoordinates,
)

private data class XYCoordinates(val x: Long, val y: Long) {
    operator fun plus(other: XYCoordinates): XYCoordinates = XYCoordinates(x + other.x, y + other.y)
    operator fun minus(other: XYCoordinates): XYCoordinates = XYCoordinates(x - other.x, y - other.y)

}

private data class Node(
    val xyCoordinates: XYCoordinates,
    val distance: Long,
    val buttonADistance: Int,
    val buttonBDistance: Int,
)

private fun dijkstra(clawMachine: ClawMachine): Int? {
    val start = XYCoordinates(0, 0)
    val aXYCoordinates = clawMachine.buttonA
    val bXYCoordinates = clawMachine.buttonB
    val target = clawMachine.prize
    val distanceTokens = mutableMapOf<XYCoordinates, Int>()
    distanceTokens[start] = 0
    val unvisitedNodes = PriorityQueue<Node>(compareBy { it.distance })
    unvisitedNodes.add(Node(start, 0, 0, 0))
    while (unvisitedNodes.isNotEmpty()) {
        val currentNode = unvisitedNodes.poll()
        if (currentNode.xyCoordinates == target) {
            return currentNode.buttonADistance * 3 + currentNode.buttonBDistance
        }
//        if (currentNode.buttonADistance > 100 && currentNode.buttonBDistance > 100) {
//            continue
//        }

        val (nextA, nextB) = currentNode.xyCoordinates + aXYCoordinates to currentNode.xyCoordinates + bXYCoordinates
        if (nextB.x > target.x || nextB.y > target.y) {
            continue
        } else {
            val newDistanceB = distanceTokens[currentNode.xyCoordinates]!! + 1
            if (newDistanceB < distanceTokens.getOrPut(nextB) { Int.MAX_VALUE }) {
                distanceTokens[nextB] = newDistanceB
                unvisitedNodes.add(
                    Node(
                        nextB,
                        newDistanceB.toLong(),
                        currentNode.buttonADistance,
                        currentNode.buttonBDistance + 1,
                    ),
                )
            }
        }

        if (nextA.x > target.x || nextA.y > target.y) {
            continue
        } else {
            val newDistanceA = distanceTokens[currentNode.xyCoordinates]!! + 3
            if (newDistanceA < distanceTokens.getOrPut(nextA) { Int.MAX_VALUE }) {
                distanceTokens[nextA] = newDistanceA
                unvisitedNodes.add(
                    Node(
                        nextA,
                        newDistanceA.toLong(),
                        currentNode.buttonADistance + 1,
                        currentNode.buttonBDistance,
                    ),
                )
            }
        }
    }
    return null
}
