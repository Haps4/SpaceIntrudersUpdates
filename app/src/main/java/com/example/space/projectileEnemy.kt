package com.example.space

import android.graphics.Rect
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.compareTo

data class ProjectileEnemy(
    val projectile: Projectile,
    val damage:Int=1,
    val size: Int=150,
)

@Composable
fun enemyProjectileRenderer(vm: GameViewModel){

        vm.projectilesEnemy.forEach { p ->
            Image(
                modifier = Modifier
                    .size(p.size.toDp())
                    .absoluteOffset {
                        IntOffset(p.projectile.posX.toInt(), p.projectile.posY.toInt())
                    },
                painter = painterResource(R.drawable.sternkleinfunkel),
                contentDescription = null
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
                val spawnEnemy = enemies.randomOrNull()

                projectilesEnemy.add(
                    ProjectileEnemy(
                        projectile = Projectile(
                            id = 1,
                            posX = spawnEnemy?.posX ?: 0f,
                            initialPosY = spawnEnemy?.posY ?: (0f + 700f)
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
            hit = false  //Ist NICHT verwundbar
        }

        spaceShuttleHeatlh <= 1 -> {
            spaceShuttleHeatlh=0  //Damit das leben nicht unter 0 fällt
            gameover() //Hat keine Leben mehr=TOHT =Gameover()
        }

       !shieldisLow && spaceShuttleHeatlh <= 4 ->{
            shieldisLow = true


        }

        spaceShuttleHeatlh > 1 -> {
            spaceShuttleHeatlh--
            hit = true
            lastHitTime = now
            Log.d("debug3", "Treffer!  Raumschiff getroffen.")
            Log.d("debug3", "Das Schild ist verwundet und hat nur noch $spaceShuttleHeatlh Leben")
        }
    }

    return hit
}




