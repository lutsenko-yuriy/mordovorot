package web.presentation

/** GH-380: a change of the page that its frame glides into rather than jumping to: Speedrun switched on or off, or a New of another size. */
enum class Glide { SPEEDRUN_ON, SPEEDRUN_OFF, NEW_SIZE }

/** The way a cell only one of two boards has comes in or goes out: a column's, a row's, or both's corner. */
enum class Edge { RIGHT, BELOW, CORNER }

/** A cell, by its [cellName], that arrives with the new board or leaves with the old one. */
data class EdgeCell(val name: String, val edge: Edge, val arriving: Boolean)

/** What a glide knows the cell at [row], [col] by, so that it blends into the cell of that name on the next board. */
fun cellName(row: Int, col: Int) = "cell-$row-$col"

/** The cells that one board of the two, [from] and [to] cells a side, has and the other doesn't. */
fun edgeCells(from: Int, to: Int): List<EdgeCell> {
    val shared = minOf(from, to)
    val larger = maxOf(from, to)
    return (0 until larger).flatMap { row ->
        (0 until larger).mapNotNull { col ->
            val edge = when {
                row >= shared && col >= shared -> Edge.CORNER
                col >= shared -> Edge.RIGHT
                row >= shared -> Edge.BELOW
                else -> return@mapNotNull null
            }
            EdgeCell(cellName(row, col), edge, arriving = to > from)
        }
    }
}

/** This frame in place of [waiting], which it overtook before that was drawn: [waiting]'s focus still stands unless this one moves it. */
fun WebState.replacing(waiting: WebState): WebState = copy(focus = focus ?: waiting.focus)
