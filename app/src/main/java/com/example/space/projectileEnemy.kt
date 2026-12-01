package com.example.space

import android.graphics.Rect
import android.util.Log
import androidx.compose.animation.Animatable
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Interpolatable.Companion.lerp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import com.example.space.ui.theme.JuicyGreen
import com.example.space.ui.theme.LightRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.compareTo

data class ProjectileEnemy(
    val projectile: Projectile,
    val damage:Int=1,
    val size: Int=150,
)


@Composable
fun enemyProjectileRenderer(vm: GameViewModel) {

    val color = remember { Animatable(Color.Yellow) }
    var isAnimating by remember { mutableStateOf(true) }
    var time = 800

    LaunchedEffect(isAnimating) {
        while (isAnimating) {

            color.animateTo( JuicyGreen, animationSpec = tween(time))
            color.animateTo(LightRed, animationSpec = tween(time))
        }
    }

    vm.projectilesEnemy.forEach { p ->
        Image(
            modifier = Modifier
                .size(p.size.toDp())
                .offset {
                    IntOffset(p.projectile.posX.toInt(), p.projectile.posY.toInt())
                }
            ,
            painter = painterResource(R.drawable.sternkleinfunkel),
            contentDescription = null,
            colorFilter = ColorFilter.tint(color.value, blendMode = BlendMode.SrcIn)

            )
    }
}


fun GameViewModel.moveProjectileEnemy() {
    enemyShootLoop = viewModelScope.launch {
        while (true) {
            delay(currentenenmyShootSpeed)

            projectilesEnemy.forEach { it.projectile.posY += 8f }
            projectilesEnemy.removeAll { it.projectile.posY >= maxHeight }

            // Neues spawnen wenn Liste leer
            if (projectilesEnemy.isEmpty() && enemies.isNotEmpty()) {
                val spawnEnemyList = enemies.filter { it.categoryEnemy != 3 } //filter die liste und erstellt gleichzeitig eine neue gefilterte liste
                val spawnEnemy = spawnEnemyList.randomOrNull() ?: continue

                Log.d("test1", "spwanenenmylkist ist bei ${spawnEnemyList.size}  elemeneten. Die normale Enmey list ist bei ${enemies.size}")
                Log.d("test1", "es wurde der ( ${spawnEnemy?.posX} / ${spawnEnemy?.posY} ) ausgewählt er hat die kategorie: ${spawnEnemy?.categoryEnemy}")

                //TODO: hier if(enemy is category 3
                // -> dann aus liste rausnehmen
                // ->neue liste erstellen mit den übrige gebklieben erstellen


                projectilesEnemy.add(
                    ProjectileEnemy(
                        projectile = Projectile(
                            id = 1,
                            posX = spawnEnemy.posX,
                            initialPosY = spawnEnemy.posY
                        )
                    )
                )

            }
        }
    }
}


fun GameViewModel.spaceShippWasHit(): Boolean {
    var hit=false

    projectilesEnemy.forEach { p ->
        val projectileRect: Rect = Rect(
            p.projectile.posX.toInt(),
            p.projectile.posY.toInt(),
            p.projectile.posX.toInt() + p.size,
            p.projectile.posY.toInt() + p.size
        )

            val spaceShuttle = Rect(
                posXSpaceShuttle.toInt(),
                posYSpaceShuttle.toInt(),
                posXSpaceShuttle.toInt() + spaceSuttleWidth,
                posYSpaceShuttle.toInt() +spaceSuttleHeight
            )

            if (projectileRect.intersect(spaceShuttle)) {
                //Invincbible frames, 500 also eine halbe sekunde damit man nur ein leben verliert wenn man getroffen wird
            hit= decreaseHealthPoints()

            }
        }

    //Damit das projectil verschwidnet wenn es das raumschiff getroffen hat
    if(hit){
        projectilesEnemy.clear()
    }
    return hit
}

var lastHitTime = 0L
fun GameViewModel.decreaseHealthPoints(): Boolean {

    val now = System.currentTimeMillis()
    var hit = false

    when {
        now - lastHitTime < 500L && spaceShuttleHeatlh > 1 -> {
            // nicht verwundbar, nichts tun
        }

        spaceShuttleHeatlh <= 1 -> {
            spaceShuttleHeatlh = 0 //Damit das leben nicht unter 0 fällt
            gameover() //Hat keine Leben mehr=TOHT =Gameover()
        }

        else -> {
            spaceShuttleHeatlh--
            hit = true
            lastHitTime = now
            Log.d("debug3", "Treffer! Raumschiff hat noch $spaceShuttleHeatlh Leben")
        }
    }

    return hit

    Log.d("debug3", "Treffer!  Raumschiff getroffen.")
    Log.d("debug3", "Das Schild ist verwundet und hat nur noch $spaceShuttleHeatlh Leben")
}


fun GameViewModel.increaseHealthPoints(){
    if(spaceShuttleHeatlh<10){
        spaceShuttleHeatlh++
    }
}

