package org.example.project

import androidx.compose.ui.graphics.Color

const val MAX_ITER = 500

fun colorPoint(iteration: Int): Color =
    if (iteration >= MAX_ITER) Color.Black
    else Color.hsv((iteration * 8f) % 360f, 0.8f, 1f)