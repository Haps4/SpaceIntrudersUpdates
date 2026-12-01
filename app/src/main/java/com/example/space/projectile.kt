package com.example.space

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


  class Projectile(
    val width: Int=30,
    val height: Int=90,
    val id: Int,
    val posX: Float,
    initialPosY: Float
){
      var posY by mutableStateOf(initialPosY)
  }




//Das projectile wird hier gerendert
@Composable
fun projectileRender(vm: GameViewModel){
    Box() {
       vm.projectiles.forEach { p ->
            Image(
                modifier = Modifier
                    .size(p.width.toDp(), p.height.toDp())
                    .offset{
                        IntOffset(p.posX.toInt(), p.posY.toInt())
                    },
                painter = painterResource(R.drawable.geschoss),
                contentDescription = null
            )
        }
    }
}

fun GameViewModel.moveProjectile() {
    spaceShuttleShootLoop = viewModelScope.launch {
        while (true) {
            delay(shootSpeed)

            projectiles.forEach { it.posY -= 8f }
            projectiles.removeAll { it.posY <= 0f }

            if (projectiles.isEmpty()) {
                projectiles.add(
                    Projectile(
                        id = 1,
                        posX = posXSpaceShuttle + 90,
                        initialPosY = posYSpaceShuttle - 70
                    )
                )
            }

            val hit = enemyWasHit()
            if (hit) {
                projectiles.clear()
            }
        }
    }
}

