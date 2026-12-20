package org.example.project

import androidx.compose.ui.geometry.Offset

data class ScreenPoint(val x: Float, val y: Float) {

    constructor(o: Offset) : this(o.x, o.y)

    fun toCartesianPoint(area: SizeInfo): CartesianPoint {
        val mx = area.xMin + x / area.width * (area.xMax - area.xMin)
        val my = area.yMax - y / area.height * (area.yMax - area.yMin)
        return CartesianPoint(mx, my)
    }
}
