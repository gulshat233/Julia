package org.example.project

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import java.awt.image.BufferedImage
import kotlin.math.abs


fun countIterations(z0: Complex, c: Complex): Int {
    var z = z0
    var i = 0
    while (i < MAX_ITER && z.abs() < 2.0) {
        z = z * z + c
        i++
    }
    return i
}


suspend fun renderJulia(info: SizeInfo, cx: Double, cy: Double): ImageBitmap {
    // копия области, чтобы она не менялась во время расчёта
    val area = SizeInfo(info.xMin, info.xMax, info.yMin, info.yMax, info.width, info.height)
    val w = area.width.toInt()
    val h = area.height.toInt()
    val picture = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB)
    val c = Complex(cx, cy)
    val n = 8

    withContext(Dispatchers.Default) {
        coroutineScope {
            for (k in 0 until n) {
                launch {
                    for (y in k * h / n until (k + 1) * h / n) {
                        yield()   // если пришёл новый расчёт, старый здесь остановится
                        for (x in 0 until w) {
                            val p = ScreenPoint(x.toFloat(), y.toFloat()).toCartesianPoint(area)
                            // Жюлиа: z = точка экрана, c = константа
                            val iter = countIterations(Complex(p.x, p.y), c)
                            picture.setRGB(x, y, colorPoint(iter).toArgb())
                        }
                    }
                }
            }
        }
    }
    return picture.toComposeImageBitmap()
}


fun zoomToSelection(info: SizeInfo, a: Offset, b: Offset) {
    val rw = abs(b.x - a.x)
    val rh = abs(b.y - a.y)
    if (rw < 5 || rh < 5) return            // простой клик ничего не делает
    val p1 = ScreenPoint(a).toCartesianPoint(info)
    val p2 = ScreenPoint(b).toCartesianPoint(info)
    info.xMin = minOf(p1.x, p2.x); info.xMax = maxOf(p1.x, p2.x)
    info.yMin = minOf(p1.y, p2.y); info.yMax = maxOf(p1.y, p2.y)
    // расширяем одну сторону, чтобы картинка не исказилась
    if (rw / rh > info.width / info.height) info.changeY() else info.changeX()
}


@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun JuliaApp() {
    val info = remember { SizeInfo(-2.0, 2.0, -1.5, 1.5) }
    var cx by remember { mutableStateOf(-0.7) }
    var cy by remember { mutableStateOf(0.27015) }
    var image by remember { mutableStateOf<ImageBitmap?>(null) }
    var start by remember { mutableStateOf<Offset?>(null) }
    var end by remember { mutableStateOf<Offset?>(null) }

    LaunchedEffect(info.width, info.height) {
        if (info.width > 0 && info.height > 0) info.changeX()
    }

    LaunchedEffect(info.xMin, info.xMax, info.yMin, info.yMax, info.width, info.height, cx, cy) {
        if (info.width > 0 && info.height > 0) image = renderJulia(info, cx, cy)
    }

    Row {
        Column(Modifier.weight(10f)) {
            Canvas(
                Modifier.fillMaxSize().clipToBounds().background(Color.Black)
                    .onPointerEvent(PointerEventType.Scroll) {
                        val ch = it.changes.first()
                        if (ch.scrollDelta.y < 0) info.zoomIn(ch.position)
                        if (ch.scrollDelta.y > 0) info.zoomOut(ch.position)
                    }
                    .onPointerEvent(PointerEventType.Press) {
                        start = it.changes.first().position
                        end = start
                    }
                    .onPointerEvent(PointerEventType.Move) {
                        if (start != null) end = it.changes.first().position
                    }
                    .onPointerEvent(PointerEventType.Release) {
                        val a = start
                        val b = end
                        if (a != null && b != null) zoomToSelection(info, a, b)
                        start = null
                        end = null
                    }
            ) {
                info.width = size.width
                info.height = size.height
                image?.let { drawImage(it) }
                val a = start
                val b = end
                if (a != null && b != null) {
                    drawRect(
                        Color.White,
                        topLeft = Offset(minOf(a.x, b.x), minOf(a.y, b.y)),
                        size = Size(abs(b.x - a.x), abs(b.y - a.y)),
                        style = Stroke(2f)
                    )
                }
            }
        }

        Column(Modifier.weight(3f).padding(8.dp)) {
            JuliaControls { a, b -> cx = a; cy = b }
            Button(onClick = { info.reset() }) { Text("Сбросить масштаб") }
        }
    }
}

@Composable
fun JuliaControls(onBuild: (Double, Double) -> Unit) {
    var textA by remember { mutableStateOf("-0.7") }
    var textB by remember { mutableStateOf("0.27015") }
    Text("c = a + bi")
    OutlinedTextField(textA, { textA = it }, label = { Text("a") })
    OutlinedTextField(textB, { textB = it }, label = { Text("b") })
    Button(onClick = {
        val a = textA.toDoubleOrNull()
        val b = textB.toDoubleOrNull()
        if (a != null && b != null) onBuild(a, b)
    }) { Text("Построить") }
}
