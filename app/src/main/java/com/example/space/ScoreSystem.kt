package com.example.space


//Die punkte werden nach den scorewertr des gegner typen berechent plus die Hp des Raumschiffs als kleinen Bonus
fun GameViewModel.addScore(scoreValue:Int){
    scorePoints +=scoreValue+spaceShuttleHeatlh
}

fun GameViewModel.resetScore(){
    scorePoints=0
}

fun GameViewModel.saveHighscore(){

}

fun GameViewModel.waveComplete(){
    if (hasFirstWaveSpawned&&enemies.isEmpty()&&currentWave!=maxWaves) {

        projectiles.clear()
        projectilesEnemy.clear()

        currentWave++
        addScore(1000)
        animationForEnemyPicture = false

        when {
            currentWave >= 2 -> {
                currentenemiesSpeedMovement -= 500f
                currentenenmyShootSpeed -= 5f.toLong()
            }
        }
        startEnemy(6,currentenemiesSpeedMovement,currentenenmyShootSpeed)
    }
}

fun GameViewModel.gewonnen() {
    if (enemies.isEmpty()&&currentWave==maxWaves) {
        isGameWon = true
     stopGame()

    }
}

fun GameViewModel.gameover() {
    posYSpaceShuttle = -400f
    isGameOver = true
    stopGame()

}
