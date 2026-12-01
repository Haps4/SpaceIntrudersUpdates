package com.example.space

import android.content.res.Resources
import android.graphics.Rect
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.draw.scale
import com.google.protobuf.copy

fun Int.toDp(): Dp=(this/ Resources.getSystem().displayMetrics.density).dp
fun Int.toPx(): Int=(this* Resources.getSystem().displayMetrics.density).toInt()

//Diese KLasse erhält ihren mutablestateof durch die liste im viewmodel, das heisst man kann selbst bei der deklartion /erstellung entscheiden

//Es gibt 4 ver Enemey Typen die unterschiedlcihe Scores geben, 1=Standart/Default,2=
data class Enemy(
    val timeForAnimation:Int=3000,
    val enemiesSpeedMovement:Float=2500f,
    val enenmyShootSpeed:Long=30,
    val categoryEnemy:Int,
    val width: Int=90,
    val height: Int=90,
    val posX: Float = 0f,
    val posY: Float = 0f,
    var hitboxColor: Color=Color.Red,
    var isAlive: Boolean=true,
){
    val imgRes: Int = when (categoryEnemy) {
        1 -> R.drawable.enemy1
        12->R.drawable.enemy1frame2
        2 -> R.drawable.enemy2
        3->R.drawable.enemyhelathupv2
        else -> R.drawable.enemy1 // fallback
    }
    val scoreWert:Int= when (categoryEnemy) {
        1 -> 50
        2 -> 80
        3->0
        else -> 50 // fallback
    }

    val scaleAdjusterEnemy: Float = when (categoryEnemy){
        2->1.4f
        3->1.5f
        else->1f
    }
}



//Render für den EnemyWave
@Composable
fun enemyWaveRender(vm: GameViewModel) {
    Box() {
        vm.enemies.forEach { e ->
            if (e.isAlive ) {
                Box(
                    modifier = Modifier
                        .size(e.width.toDp(), e.height.toDp())
                        .offset {
                            IntOffset(e.posX.toInt(), e.posY.toInt())
                        }
                ) {
                    //Enemy img
                    Image(
                        painter = painterResource(e.imgRes),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(e.scaleAdjusterEnemy)
                    )

                }

            }

        }
    }

}



//Nur Logik hier!!!
fun GameViewModel.moveEnemies() {

    //BewegungsMusterLogik:
 enemyMovementLoop=   viewModelScope.launch {

     var direction = 1

        while (true) {
            delay(currentenemiesSpeedMovement.toLong())
            waitIfPaused()

            val reachedRight = enemies.any { it.posX >= maxWidth-it.width*2 }//rechter Bildschirmrand
            val reachedLeft = enemies.any { it.posX <= it.width }//linker Bildschirmrand

            //When ist das Kotlin switch wie bei c# , es kann aber auch if/else ketten ersetzen wie hier in den beispiel
            when {
                reachedRight && direction == 1 -> {
                    downMovement()
                    direction = -1  // jetzt nach links
                }

                reachedLeft && direction == -1 -> {
                    downMovement()
                    direction = 1   // jetzt nach rechts
                }

            }

            horizontalMovement(direction)
            enemyWasHit()

            if (hasFirstWaveSpawned && enemies.isEmpty()) {
                gewonnen()
            }
        }
 }
}

//rechts oder links bewegen (-1=links,1=rechts)
fun GameViewModel.horizontalMovement(directions:Int) {

    val toogleHelperNumber =enemyAnimationPictureToogleHelper()

    val updated = enemies.map { e ->
        val newCategory = if (e.categoryEnemy == 2||e.categoryEnemy==3) e.categoryEnemy else toogleHelperNumber

        when (directions) {
            -1 -> e.copy(posX = e.posX - e.width, categoryEnemy = newCategory)
            1 -> e.copy(posX = e.posX + e.width, categoryEnemy = newCategory)
            else -> e
        }
    }

    enemies.clear()
    enemies.addAll(updated)

    }

fun GameViewModel.enemyAnimationPictureToogleHelper():Int{
animationForEnemyPicture = !animationForEnemyPicture
    if(animationForEnemyPicture){
        return 1
    }
    else return 12
}

//Diese Mehtode erst aufrufen wenn die Gegner den Linken oder rechten Rand erreicht haben
fun GameViewModel.downMovement() {
    val updated = enemies.map { e -> e.copy(posY = e.posY + e.height * 2) }
    enemies.clear()      // State-Änderung 1 (wird nur "vorgemerkt")
    enemies.addAll(updated)  // State-Änderung 2 (wird nur "vorgemerkt")
}  // ← ERST HIER, nachdem beide Änderungen passiert sind, plant Compose EINE Recomposition



//Kollisionsabfrage von enemy und projectile
fun GameViewModel.enemyWasHit(): Boolean {

    var hit = false

    projectiles.forEach { p ->
        val projectileRect: Rect = Rect(
            p.posX.toInt(),
            p.posY.toInt(),
            p.posX.toInt() + p.width,
            p.posY.toInt() + p.height
        )

        enemies.forEachIndexed { index, e ->
            val enemyRect = Rect(
                e.posX.toInt(),
                e.posY.toInt(),
                e.posX.toInt() + e.width,
                e.posY.toInt() + e.height
            )

            if (e.isAlive && projectileRect.intersect(enemyRect)) {

                hit = true
                e.isAlive = false
                isPaused = true

                Log.d(
                    "debug3",
                    "Treffer! Projektil(X:${p.posX} Y:${p.posY})" +
                            "hat Enemy [$index] bei (X:${e.posX} Y:${e.posY}) getroffen. " +
                            "Es Hat die Kategorie ${e.categoryEnemy}"
                )
                //Es wird mesiten immer zuerst der ausnahmefall überprüft
                if (e.categoryEnemy == 3) {
                    increaseHealthPoints()
                } else {
                    addScore(e.scoreWert) //addScore() erst hier damit die heilung !keine! Punkte gibt
                }

            }
        }
    }
    return hit
}


//Den enemy aus der liste entfernen damit der enemy nicht mehr gerendert werden kann und damit gelöscht wird
fun GameViewModel.executeEnemy() {

    val aliveEnemies = enemies.filter { e -> e.isAlive }
    enemies.clear()
    enemies.addAll(aliveEnemies)
}


//Die mehtode geht wie sie soll der log beweist es , nur der invicble frame verhindert das zufügen von mehr als einen schaden weil es in zu kurzer zeit passiert
var counterForDeadEnemeies=0
fun GameViewModel.areEnemeiesOverSpaceShuttleHeight() {

    enemies.forEach { e ->
        if (e.isAlive && e.posY > posYSpaceShuttle - e.height) {
            e.isAlive = false
            counterForDeadEnemeies++
        }
    }

    if (counterForDeadEnemeies != 0) {
        repeat(counterForDeadEnemeies) {
            decreaseHealthPoints()
        }
        counterForDeadEnemeies = 0
    }
}

//Fehler: Die Objeckte haben sich nicht bewegt
//Erklärung: Die Objeckte haben sich nicht bewegt weil mutabeleListOf() nur listen befehle/mutationen erkennt,
//das heisst das wenn man nur das objekt anspricht wird nichst neu geladen, aber wenn man die liste ändert dann schon weil dann ein recompsoe getriggert wird
//Lösung-> die Liste ändern, zb objeckte ersetzen /copieren etc


//Erkenntnis Composable und ViewModel trennen-> das bedeutet das das rendern und die Logik getrennt sein soll
//Composable=rendern,UI,Images etc (Oberfläche) <---> ViewModel=Logik,Schleifen,Events,Abfragen, Gameloop