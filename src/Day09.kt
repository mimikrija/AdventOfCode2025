import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

fun main() {
    val redTiles = readInput("Day09")
        .map { it.split(",").toCoordinateLong() }

    val rectangles = redTiles
        .flatMapIndexed { i, first ->
            redTiles.slice(i + 1 until redTiles.size)
                .map { second -> first to second }
        }
    

    val sortedRectangles = rectangles.filter { it.first.areaBetween(it.second) > 4755429952.div(3) && it.first.areaBetween(it.second) < 4755429952.div(2)}
        .sortedByDescending { it.first.areaBetween(it.second) }
    
    println(sortedRectangles.map{it.first.areaBetween(it.second)}.max())

    
    val yToXs = mutableMapOf<Long, Set<Long>>()
    (redTiles + redTiles.first()).zipWithNext {first, second ->
        val line = Line(x = min(first.x, second.x)..max(first.x, second.x),
            y = min(first.y, second.y)..max(first.y, second.y))
        if (line.isHorizontal()) yToXs[line.y.first] = yToXs.getOrDefault(line.y.first, emptySet()) + line.x
        else line.y.map{ y -> yToXs[y] = yToXs.getOrDefault(y, emptySet()) + line.x}
    }
    
    println(yToXs.size)
    
    println("mapping done")

    val part1 = rectangles.maxOf { (first, second) -> first.areaBetween(second) }


    println("Part 1 solution is: $part1")

    val part2 = sortedRectangles.
    first { (first, second) -> 
        val rectangleHorizontalRanges =
            // avoid top an bottom row - for them just check the perimeter
            (min(first.y, second.y) + 1..max(first.y, second.y) - 1)
                .associateWith { y -> min(first.x, second.x)..max(first.x, second.x) }
        println("checking rectangle ${first}-$second...")
        rectangleHorizontalRanges.all { (y, xRange) -> 
            // maybe I can also cache  checks?
            val perimeter = yToXs[y]!!
            // first condition - rectangle within perimeter
            (perimeter.min() <= xRange.first) && (xRange.last <= perimeter.max()) &&
            // second condition, no intersections:
            xRange.count{ it in perimeter } <= 2
        } && (yToXs[first.y]!!.min() <= min(first.x, second.x)) && (yToXs[first.y]!!.max() >= max(first.x, second.x))
                && (yToXs[second.y]!!.min() <= min(first.x, second.x)) && (yToXs[second.y]!!.max() >= max(first.x, second.x))
    
    }.let { (first, second) -> first.areaBetween(second) }
    
    
    assert(part1 == 4755429952)
    

    println("Part 2 solution is: $part2")

}

// 4664839112 too high
// 4667093750 too high
// 4537161860 not right



data class Line(
    val x: LongRange,
    val y: LongRange,
)
{
    fun isHorizontal() = y.first == y.last
    fun isVertical() = x.first == x.last
    
}

private fun CoordinateLong.areaBetween(other: CoordinateLong) =
    (abs(x - other.x) + 1) * (abs(y - other.y) + 1)
