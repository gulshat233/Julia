package org.example.project

import kotlin.math.sqrt

data class Complex(val re: Double, val im: Double) {

    operator fun plus(o: Complex) = Complex(re + o.re, im + o.im)

    operator fun times(o: Complex) =
        Complex(re * o.re - im * o.im, re * o.im + im * o.re)

    fun abs() = sqrt(re * re + im * im)
}
