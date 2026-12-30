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
        buttonCombinationsWhichProvideSolution(buttons, solution).minOf { it.size }
    }
    
    val part2Solutions = lights
        .map { light -> 
            val solution = light.joltage.map{ it.mod(2) == 1 }
            val buttons = light.buttons
            val combosToCheck = buttonCombinationsWhichProvideSolution(buttons, solution)
            if (combosToCheck.isEmpty()) println(light.joltage)
            combosToCheck
                .filter { combo -> 
                    val sums = combo.fold(initial = emptyList<Int>()){acc, button -> acc + button.map{ on -> if (on) 1 else 0}}
                    sums.all { it % 2 == 1 }
                    }
            
        }.map{it.size}

    println("Part 2 solutions is: $part2Solutions")



    println("Part 1 solution is: $part1")
    
    //assert(part1 == 524)
}

private fun buttonCombinationsWhichProvideSolution(
    buttons: List<List<Boolean>>,
    solution: List<Boolean>,
): List<Set<List<Boolean>>> = allCombinationsWithoutRepetitions(buttons)
    .filter { buttons ->
        buttons.reduce { acc, button ->
            acc.zip(button).map { (light, toggle) -> if (toggle) light xor toggle else light }
        } == solution
    }

data class Light(val pattern: String, val buttons: List<List<Boolean>>, val joltage: List<Int>)
