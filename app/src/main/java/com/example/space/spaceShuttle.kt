package com.example.space

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset


// WICHTIG: posXSpaceShuttle wird bereits BEIM SETZEN (im Touch-Handler)
// auf den gültigen Bereich [0, maxWidth] begrenzt (coerceIn).
// NIRGENDWO sonst im Code nochmal begrenzen! Sonst laufen Rendering
// und Kollisionsprüfung wieder auseinander, wenn jemand die Begrenzung
// vergisst oder an einer dritten Stelle anders anwendet.

@Composable
fun spaceShuttleRender(vm: GameViewModel,farbe:Int) {

    val imgRes: Int = when (farbe) {
        1 -> R.drawable.spaceshuttlev2
        2->R.drawable.spaceshuttlev2blau
        3 -> R.drawable.spaceshuttlev2rot
        else -> R.drawable.spaceshuttlev2 // fallback
    }
    Image(
        modifier = Modifier
            .size(vm.spaceSuttleWidth.toDp(), vm.spaceSuttleHeight.toDp())
            .offset {
                IntOffset(
                    vm.posXSpaceShuttle.toInt(),
                    vm.posYSpaceShuttle.toInt()
                )
            },
        painter = painterResource(imgRes),
        contentDescription = null
    )
}

fun GameViewModel.spaceShuttleMover(startY: Float) {
    posXSpaceShuttle = 40f
    posYSpaceShuttle = startY

}

//Anmerkung Kotlin hat keine Tupel wäh :c

/**
 * Berechnet die Bildschirmgröße in Prozent der tatsächlichen Displaygröße.
 *
 * @param prozentInt Prozentwert (0–100).
 * @return Ein [Pair] aus (Höhe, Breite) in Pixel. First ist Höhe und Second ist Breite.
 */
fun getScreenSizeInPercent(prozentInt: Int, context: Context): Pair<Int, Int> {
    val displayMetrics = context.resources.displayMetrics
    val heightPx = displayMetrics.heightPixels
    val widthPx = displayMetrics.widthPixels

    val resultHeight = (heightPx * prozentInt) / 100
    val resultWidth = (widthPx * prozentInt) / 100

    return Pair(resultHeight, resultWidth)
}
