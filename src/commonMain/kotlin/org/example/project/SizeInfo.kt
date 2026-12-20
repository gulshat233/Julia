package org.example.project

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset

class SizeInfo(
    xMin: Double, xMax: Double, yMin: Double, yMax: Double,
    width: Float = 0f, height: Float = 0f
) {
    private val start = doubleArrayOf(xMin, xMax, yMin, yMax)

    var xMin by mutableStateOf(xMin)
    var xMax by mutableStateOf(xMax)
    var yMin by mutableStateOf(yMin)
    var yMax by mutableStateOf(yMax)
    var width by mutableStateOf(width)     // размер окна в пикселях
    var height by mutableStateOf(height)

    fun changeX() {
        val mid = (xMin + xMax) / 2
        val half = (yMax - yMin) * width / height / 2
        xMin = mid - half; xMax = mid + half
    }

    fun changeY() {
        val mid = (yMin + yMax) / 2
        val half = (xMax - xMin) * height / width / 2
        yMin = mid - half; yMax = mid + half
    }

    private fun zoom(pos: Offset, k: Double) {
        val p = ScreenPoint(pos).toCartesianPoint(this)
        xMin = p.x - (p.x - xMin) * k
        xMax = p.x + (xMax - p.x) * k
        yMin = p.y - (p.y - yMin) * k
        yMax = p.y + (yMax - p.y) * k
    }

    fun zoomIn(pos: Offset) = zoom(pos, 0.85)
    fun zoomOut(pos: Offset) = zoom(pos, 1 / 0.85)

    fun reset() {
        xMin = start[0]; xMax = start[1]; yMin = start[2]; yMax = start[3]
        changeX()
    }
}
