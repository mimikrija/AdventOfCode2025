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

    val part1 = rectangles.maxOf { (first, second) -> first.areaBetween(second) }
    

    
    val greenLines = (redTiles + redTiles.first()).zipWithNext()
        .map{(first, second) -> Line(first, second)}
   
   // val bla = listOf(CoordinateLong(2, 3) to CoordinateLong(9,5))
   // check if within polygon 
    val part2 = rectangles.filter { rectangle ->
        val first = rectangle.first
        val second = rectangle.second
        val third = CoordinateLong(first.x, second.y)
        val fourth = CoordinateLong(second.x, first.y)

        ((third in redTiles) || third.insidePolygon(greenLines))
                && ((fourth in redTiles) || fourth.insidePolygon(greenLines)) 
               // && greenLines.none { it.inRectangle(rectangle) }
    }
        .maxBy{ (first, second) -> first.areaBetween(second) }
        .let { it.first.areaBetween(it.second) }


    println("Part 1 solution is: $part1")
    assert(part1 == 4755429952)
    

    println("Part 2 solution is: $part2")

}

// 4664839112 too high
// 4667093750 too high
// 4537161860 not right



private fun CoordinateLong.areaBetween(other: CoordinateLong) =
    (abs(x - other.x) + 1) * (abs(y - other.y) + 1)

private fun CoordinateLong.paddedAreaBetween(other: CoordinateLong) =
    (abs(x - other.x) - 1) * (abs(y - other.y) - 1)


data class Line(val start: CoordinateLong, val end: CoordinateLong){
    val isHorizontal get() = start.y == end.y
    val isVertical get() = start.x == end.x
    val y get() =  start.y
    val x get() =  start.x
    
    val xRange get() = min(start.x, end.x) .. max(start.x, end.x)
    val yRange get() = min(start.y, end.y) .. max(start.y, end.y)

    fun intersects(other: Line): Boolean{
        if (this.isHorizontal && other.isHorizontal) return false
        if (this.isVertical && other.isVertical) return false
        return (this.start.x in min(other.start.x, other.end.x)..max(other.start.x, other.end.x)) ||
                (this.start.y in min(other.start.y, other.end.y)..max(other.start.y, other.end.y))
    }
    
}

private fun Line.inRectangle(rectangle: Pair<CoordinateLong, CoordinateLong>): Boolean {
    val horizontalRange = min(rectangle.first.x, rectangle.second.x)  .. max(rectangle.first.x, rectangle.second.x)
    val verticalRange = min(rectangle.first.y, rectangle.second.y)  .. max(rectangle.first.y, rectangle.second.y)
    return (this.xRange.start > horizontalRange.start || this.xRange.endInclusive < horizontalRange.endInclusive) &&
            (this.yRange.start > verticalRange.start) || this.yRange.endInclusive < verticalRange.endInclusive
    
}

private fun CoordinateLong.insidePolygon(
    greenLines: List<Line>,
): Boolean {
    val horizontalLines = greenLines.filter { it.isHorizontal }
    val verticalLines = greenLines.filter { it.isVertical }
    
    val countLeft = verticalLines.filter {
        line -> line.x <= this.x
    }.count{it.yRange.contains(this.y)} +
            horizontalLines
                .count{it.y == this.y && it.xRange.endInclusive < this.x}
    
    val countRight = verticalLines.filter {
        line -> line.x >= this.x
    }.count{it.yRange.contains(this.y)} + 
            horizontalLines
                .count{it.y == this.y && it.xRange.start > this.x}
    
    val countUp = horizontalLines.filter{
        line -> line.y <= this.y
    }.count{it.xRange.contains(this.x)} +
            verticalLines.count{it.x == this.x && it.yRange.endInclusive < this.y}
    
    val countDown = horizontalLines.filter{
        line -> line.y >= this.y
    }.count{it.xRange.contains(this.x)} +
            verticalLines
                .count{it.x == this.x && it.yRange.start > this.y}
    
    return listOf(countLeft, countRight, countUp, countDown).all { it % 2 == 1 }
    
}