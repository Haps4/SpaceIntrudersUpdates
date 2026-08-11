package com.example.space

import android.util.Log
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.google.protobuf.duration
import kotlinx.coroutines.delay


//War alles umsonst ich schaffe das einfach nicht, ki macht alles nur noch schlimmer und will ständig die strucktur ändern von alles ich hasse es
//@Composable
//fun deathAnimationEnemy(enemy: Enemy): Modifier{
//
//    //Auslöser
//
//    val transition= updateTransition(
//        targetState = enemy.isAlive
//    )
//
//
//    val colorChange by transition.animateColor(
//        transitionSpec = {tween(enemy.timeForAnimation-1500) },
//        targetValueByState = {triggerStart->
//            if(triggerStart)
//                Color.Red.copy(alpha = 0.6f) else Color.Transparent  //ändert farbe von Rot zu grün in 2sekunden
//        }
//    )
//
//    val scaleChanger by transition.animateFloat(
//        transitionSpec = { tween(enemy.timeForAnimation) },
//        targetValueByState = { triggerStart ->
//            if (triggerStart) 0f else 1f // wird von groß zu klein in 5 sekunden
//        })
//
//    val rotateChanger by transition.animateFloat(
//        transitionSpec = { tween(enemy.timeForAnimation) },
//        targetValueByState = { triggerStart ->
//            if (triggerStart) 0f else 360f
//
//        }
//    )
//
//  return  enemy.modifier
//        .scale(scaleChanger)
//        .rotate(rotateChanger)
//      .then(
//          if (colorChange.alpha > 0f)
//              Modifier.graphicsLayer(colorFilter = ColorFilter.tint(colorChange))
//          else
//              Modifier
//      )
//
//}

@Composable
fun flyAwayAfterWinning(startY: Float, targetV: Float): Float {
    val coordinatenChanger by animateFloatAsState(
        targetValue = targetV,
        animationSpec = tween(durationMillis = 1000),
        label = "winningSpaceShuttle"
    )
    return coordinatenChanger
}

@Composable
//TODO: Diese Animation mit den neuen wissen verbessern: Ziel -> farbe und xRichtung sollen sich ändern aber in einen unendlich Loop
fun textWithColorAnimated() {

    var pauseDauer by remember { mutableStateOf((1000L..20000L).random()) }

// Bool-Trigger für Scale und Rotation
    var effekteAktiv by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            effekteAktiv = true
            delay(1000)
            effekteAktiv = false
            delay(pauseDauer)
            // Nach der Pause neue Zeit würfeln
            pauseDauer = (1000L..20000L).random()
            Log.d("Debug", "Neue Pausendauer: ${pauseDauer}ms (${pauseDauer / 1000}s)")
        }
    }

    val animX = rememberInfiniteTransition(label = "scroll")
    val offsetX by animX.animateFloat(

        initialValue = 0f,
        targetValue =100f, //aktueölöle positiom plus 20
        animationSpec = infiniteRepeatable(
            animation =tween(durationMillis = 2000),
            repeatMode = RepeatMode.Restart
        ),
        label = "textScroll"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "animation")
    val schrittDauer = 1000

    val rotationScale by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
        label = "rotation"
    )

    val scale by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
        label = "scale"
    )

    val farben = listOf(
        Color(0x404A051C),
        Color(0xFF06AED5),
        Color(0xFF52FFB8),
        Color(0x70FF7F11),
        Color(0xFFEE4B6A),
    )

    val farbe1 by infiniteTransition.animateColor(
        initialValue = farben.first(),
        targetValue = farben.last(),
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = farben.size * schrittDauer
                farben.forEachIndexed { index, farbe ->
                    farbe at (index * schrittDauer) using LinearEasing
                }
            },
            repeatMode = RepeatMode.Reverse
        ),
        label = "farbe1"
    )

    val farbe2 by infiniteTransition.animateColor(
        initialValue = farben[farben.size / 2],
        targetValue = farben.first(),
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = farben.size * schrittDauer
                val verschoben = farben.drop(farben.size / 2) + farben.take(farben.size / 2)
                verschoben.forEachIndexed { index, farbe ->
                    farbe at (index * schrittDauer) using LinearEasing
                }
            },
            repeatMode = RepeatMode.Reverse
        ),
        label = "farbe2"
    )

    val brush = Brush.linearGradient(
        colors = listOf(farbe1, farbe2, farbe1)
    )



    Text(
        modifier = Modifier
            .zIndex(5f)
            .offset { IntOffset(offsetX.toInt(), 30) }
            .graphicsLayer(
                scaleX = if (effekteAktiv) scale else 1f,
                scaleY = if (effekteAktiv) scale else 1f,
                rotationZ = if (effekteAktiv) rotationScale else 0f,
                transformOrigin = TransformOrigin.Center
            )
           ,
        style = TextStyle(
            brush = brush,
            fontSize = 30.sp
        ),
        text = stringResource(R.string.app_name)
    )
}

