import kotlin.sequences.toList



fun main() {
    val rawInput = readInput("Day10")
    
    val lights = rawInput
        .map { 
            val pattern = Regex("\\[((.+))\\]").findAll(it).map{it.groupValues[1]}.toList().first() 
            val numbers = Regex("((\\d+,?)+)").findAll(it)
                .map{it.groupValues.first().split(" ")}
                .toList()
                .flatMap { it.map { it.split(",").map{it.toInt()}} }
            
            val buttons = numbers.dropLast(1)
                .map { button ->
                    pattern.mapIndexed { index, _ -> index in button }
                }
            val joltage = numbers.takeLast(1).flatten()
            
            Light(pattern, buttons, joltage)
            
        }
    

    val part1 = lights.sumOf { light ->
        val solution = light.pattern.map { it == '#' }
        val buttons = light.buttons
        allCombinationsWithoutRepetitions(buttons)
            .filter { buttons ->
                buttons.reduce { acc, button ->
                    acc.zip(button).map { (light, toggle) -> light xor toggle }
                } == solution
            }.minOf { it.size }
    }



    println("Part 1 solution is: $part1")
    
    assert(part1 == 524)
}

data class Light(val pattern: String, val buttons: List<List<Boolean>>, val joltage: List<Int>)
