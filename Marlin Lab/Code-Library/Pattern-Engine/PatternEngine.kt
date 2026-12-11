package com.marlin.codelibrary.pattern

import com.marlin.codelibrary.geometry.Rect2

enum class PatternRepeat { GRID, BRICK, MIRROR }
enum class PatternAxis { HORIZONTAL, VERTICAL }

data class PatternTile(
    val bounds: Rect2,
    val spacingX: Float = 0f,
    val spacingY: Float = 0f,
    val repeat: PatternRepeat = PatternRepeat.GRID,
    val brickAxis: PatternAxis = PatternAxis.HORIZONTAL,
    val brickOffset: Float = 0.5f,
) {
    init {
        require(bounds.width > 0f && bounds.height > 0f)
        require(spacingX.isFinite() && spacingX >= 0f && spacingY.isFinite() && spacingY >= 0f)
        require(brickOffset.isFinite() && brickOffset in 0f..1f)
    }
}

data class PatternInstance(
    val column: Int,
    val row: Int,
    val offsetX: Float,
    val offsetY: Float,
    val mirrorX: Boolean,
    val mirrorY: Boolean,
)

data class PatternEngineOptions(val maxInstances: Int = 20_000) {
    init { require(maxInstances >= 1) }
}

object PatternEngine {
    fun instances(
        tile: PatternTile,
        viewport: Rect2,
        options: PatternEngineOptions = PatternEngineOptions(),
    ): List<PatternInstance> {
        val stepX = tile.bounds.width + tile.spacingX
        val stepY = tile.bounds.height + tile.spacingY
        val minColumn = kotlin.math.floor((viewport.left - tile.bounds.right) / stepX).toInt()
        val maxColumn = kotlin.math.ceil((viewport.right - tile.bounds.left) / stepX).toInt()
        val minRow = kotlin.math.floor((viewport.top - tile.bounds.bottom) / stepY).toInt()
        val maxRow = kotlin.math.ceil((viewport.bottom - tile.bounds.top) / stepY).toInt()
        val estimated = (maxColumn.toLong() - minColumn + 1L) * (maxRow.toLong() - minRow + 1L)
        require(estimated <= options.maxInstances * 4L) { "Pattern viewport exceeds the safe instance search budget." }
        val result = ArrayList<PatternInstance>()
        for (row in minRow..maxRow) {
            for (column in minColumn..maxColumn) {
                val brickShift = when (tile.repeat) {
                    PatternRepeat.GRID -> 0f
                    PatternRepeat.BRICK -> if (tile.brickAxis == PatternAxis.HORIZONTAL && row % 2 != 0 ||
                        tile.brickAxis == PatternAxis.VERTICAL && column % 2 != 0) {
                        if (tile.brickAxis == PatternAxis.HORIZONTAL) stepX * tile.brickOffset else 0f
                    } else if (tile.brickAxis == PatternAxis.VERTICAL && column % 2 != 0) stepY * tile.brickOffset else 0f
                    PatternRepeat.MIRROR -> 0f
                }
                val x = column * stepX + if (tile.brickAxis == PatternAxis.HORIZONTAL) brickShift else 0f
                val y = row * stepY + if (tile.brickAxis == PatternAxis.VERTICAL) brickShift else 0f
                val placed = Rect2(
                    tile.bounds.left + x, tile.bounds.top + y,
                    tile.bounds.right + x, tile.bounds.bottom + y,
                )
                if (!placed.intersects(viewport)) continue
                result += PatternInstance(
                    column, row, x, y,
                    mirrorX = tile.repeat == PatternRepeat.MIRROR && column % 2 != 0,
                    mirrorY = tile.repeat == PatternRepeat.MIRROR && row % 2 != 0,
                )
                require(result.size <= options.maxInstances) { "Pattern instance budget exceeded." }
            }
        }
        return result
    }
}
