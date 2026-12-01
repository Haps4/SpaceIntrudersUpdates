package com.example.space

import android.os.Bundle
import android.util.DisplayMetrics
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.collection.mutableFloatListOf
import androidx.compose.animation.Animatable
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.StartOffsetType
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Interpolatable.Companion.lerp
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.space.ui.theme.DeadRed
import com.example.space.ui.theme.GoodGreen
import com.example.space.ui.theme.JuicyGreen
import com.example.space.ui.theme.LightRed
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable


// Der Text ist versetzt nach rechts (Fehler), Er soll unter dem Mauszeiger sich bewegen(dierekt)->fertig
// es wäre gut wenn es einen bereich gibt wo das raumschiff sich nicht hin bewegen darf
// damit es nicht am Bildschirmrand verschwindet ->fertig->Begrenzung wurde hinzugefügt


class GameViewModel : ViewModel() {


    // Global
   val shieldisLow: Boolean get() = spaceShuttleHeatlh <= 4
    // shieldisLow berechnet bei jeden Zugriff neu automatisch ,an hand der aktuelle anzahl der Leben von SPaceshutlle,
    // anstatt es manuel in decreaseHeatlhj() zu tun da es bei der mehtode zu komplikationen führen konnte
    var enemyMovementLoop: Job? = null
    var enemyShootLoop: Job? = null
    var spaceShuttleShootLoop: Job? = null
    var isGameOver by mutableStateOf(false)
    var isGameWon by mutableStateOf(false)
    var maxHeight by mutableFloatStateOf(0f)
    var maxWidth by mutableFloatStateOf(0f)
    var isPaused by mutableStateOf(false)
    var scorePoints by mutableStateOf(0)


    //WaveManagement
    val maxWaves by mutableStateOf(5)
    var currentWave by mutableStateOf(1)
    var hasFirstWaveSpawned by mutableStateOf(false)


    // Raumschiff
    var posXSpaceShuttle by mutableStateOf(0f)
    var posYSpaceShuttle by mutableStateOf(0f)
    var spaceSuttleHeight by mutableStateOf(200)
    var spaceSuttleWidth by mutableStateOf(200)
    var spaceShuttleHeatlh by mutableStateOf(10)
    val maxSpaceShuttleHealth: Int = 10
    var spaceShutlleImgRes by mutableStateOf(1)


    // Projektile
    var projectiles = mutableStateListOf<Projectile>()
    val shootSpeed = 4f.toLong()
    var projectilesEnemy = mutableStateListOf<ProjectileEnemy>()


    // Enemies
    var enemies = mutableStateListOf<Enemy>()
    var currentenemiesSpeedMovement by mutableStateOf(2500f)
    var currentenenmyShootSpeed by mutableStateOf(30f.toLong())
    var animationForEnemyPicture by mutableStateOf(false)


    //Globale Mehtoden
    suspend fun waitIfPaused() {
        while (isPaused) {
            delay(500)
            isPaused = false
        }
    }
    fun stopGame() {
        enemyShootLoop?.cancel()
        enemyMovementLoop?.cancel()
        spaceShuttleShootLoop?.cancel()
        projectiles.clear()
        projectilesEnemy.clear()
    }

//    Coroutinen sind hier nützlich,
//    wenn Sie Aufgaben haben,
//    die nur ausgeführt werden müssen,
//    wenn ViewModel aktiv ist. Wenn Sie beispielsweise Daten für ein Layout berechnen,
//    sollten Sie die Arbeit auf das ViewModel beschränken. Wenn das ViewModel gelöscht wird,
//    wird die Arbeit automatisch abgebrochen, um Ressourcen zu sparen.
    init {
        viewModelScope.launch { moveEnemies() }
        viewModelScope.launch { moveProjectile() }
        viewModelScope.launch { moveProjectileEnemy() }
        viewModelScope.launch {
            while (true) {
                delay(16L)
                waveComplete()
                spaceShippWasHit()
                executeEnemy()
                areEnemeiesOverSpaceShuttleHeight()
            }
        }
    }

}


@Composable
fun GetScreenDimensionsInPixels(): Pair<Float, Float> {
    val context = LocalContext.current
    val displayMetrics = context.resources.displayMetrics

    // Width and height of screen
    val width = displayMetrics.widthPixels.toFloat()
    val height = displayMetrics.heightPixels.toFloat()

    // Device density
    val density = displayMetrics.density

    // Use widthPx and heightPx for pixel-based logic
    return Pair(width, height)
}


class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            val navController = rememberNavController()
            NavHost(
                navController = navController,
                startDestination = ScreenA
            ) {
                //StartScreen mit PlayBtn
                composable<ScreenA> {

                    //Variablen um das Aussehn des Schiffes zu verändern und für ui scaling + Layout
                    val context = LocalContext.current
                    var currentImgResSpaceShuttle by remember { mutableStateOf(1) }

                    //When ist wie ein switch in unity
                    val imgResSpaceShuttle: Int = when (currentImgResSpaceShuttle) {
                        1 -> R.drawable.spaceshuttlev2
                        2 -> R.drawable.spaceshuttlev2blau
                        3 -> R.drawable.spaceshuttlev2rot
                        else -> R.drawable.spaceshuttlev2 // fallback
                    }

                    //ein vordefinierter sytle damit man nicht überall sich wiederholen muss wie die style klassen in css
                    fun Modifier.pfeilStyle(): Modifier = this
                        .scale(1.7f)
                        .padding(30.dp)

                    //BackGroundIMG
                    Image(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(1f),
                        painter = painterResource(R.drawable.hintergrund),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(3f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {

                        //TITEL vom Spiel
                        Text(
                            modifier = Modifier.offset(
                                10.dp,
                                getScreenSizeInPercent(10, context).first.toDp()
                            ),
                            text = "SpaceIntruders",
                            fontSize = 50.sp,
                            color = JuicyGreen
                        )

                        Button(
                            modifier = Modifier
                                .scale(1.5f)
                                .offset(5.dp, getScreenSizeInPercent(20, context).first.toDp()),
                            onClick = {
                                navController.navigate(
                                    ScreenB(
                                        imgRes = currentImgResSpaceShuttle
                                    )

                                )
                            },

                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoodGreen, // Background
                                contentColor = Color.Black  // Text color
                            )

                        ) {
                            Text(
                                text = "Play",
                                fontSize = 25.sp,
                            )
                        }

                        //Die Reihe für das Auswählen vom Raumschiff ist für das layout wichtig,
                        // die reihenfogle der Bilder spielt auch eine wichtige Rolle-> nicht vernachlässigen
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(0.dp, getScreenSizeInPercent(43, context).first.toDp()),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {


                            //Reihenfolge der Bilder:erst PfeilLinks, Raumschiff, PfeilRechts
                            IconButton(
                                modifier = Modifier
                                    .pfeilStyle(),
                                onClick = {
                                    if (currentImgResSpaceShuttle <= 1) {
                                        currentImgResSpaceShuttle = 3
                                    } else {
                                        currentImgResSpaceShuttle--
                                    }
                                }
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.pfeillinks),
                                    contentDescription = null,
                                )
                            }
                            Image(
                                modifier = Modifier
                                    .zIndex(5f)
                                    .scale(1.2f),
                                painter = painterResource(imgResSpaceShuttle),
                                contentDescription = null,
                            )
                            IconButton(
                                modifier = Modifier
                                    .pfeilStyle(),
                                onClick = {
                                    if (currentImgResSpaceShuttle >= 3) {
                                        currentImgResSpaceShuttle = 1
                                    } else {
                                        currentImgResSpaceShuttle++
                                    }
                                }) {
                                Image(
                                    painter = painterResource(R.drawable.pfeilrechts),
                                    contentDescription = null,
                                )
                            }
                        }

                    }
                }

                //Das hier ist der zweite Screen, Also der MainScreen
                composable<ScreenB> {
                        backStackEntry ->
                    val screenB: ScreenB = backStackEntry.toRoute()
                    val zahl = screenB.imgRes

                    StartApp(imgResForSpaceSuttle = zahl)

                }
            }
        }
    }
}

@Serializable
object ScreenA

//Das hier zur dataClass machen damit mam Informationen weitergeben kann wie in diesen fall die zahl für das Aussehen
@Serializable
data class ScreenB(
    val imgRes: Int
)

//----------------------------------------------------------------------------------------------------------------------


val spacing = 100f
fun GameViewModel.startEnemy(anzahlProReihe: Int, speedMovement: Float, shootSpeed: Long) {
    val gesamtBreite = ((anzahlProReihe) * spacing)
    val startX = (maxWidth - gesamtBreite) / 2f

    Log.d("debugGrosse", "startX ($startX) besteht aus: ( (MaxBreiteDesHandys: $maxWidth - GesamtBreite: $gesamtBreite )/2 ) ")
    val startY = maxHeight * 0.15f
    val newEnemies = mutableListOf<Enemy>()

    repeat(5) { reihe ->
        repeat(anzahlProReihe) { spalte ->
            newEnemies.add(
                Enemy(
                    categoryEnemy = 1,
                    posX = startX + spalte * spacing,
                    posY = startY + 150f * reihe,
                    enemiesSpeedMovement = speedMovement,
                    enenmyShootSpeed = shootSpeed
                )
            )

        }
    }





//welle 1-3, 5-3 heilung; danach 1-3 heilung
    val heilMenge = when (currentWave) {
        1, 2, 3 -> (3..5).random()
        else -> (1..3).random()
    }
    Log.d("debugHeilung", " die Heilung ist: $heilMenge bei wave: $currentWave")

    //position aus zufäliger reihe und spalte machen
    val minTier2Enemy = 5
    val gemischt = newEnemies.shuffled().mapIndexed { i, e ->
        when {
            i < minTier2Enemy -> e.copy(categoryEnemy = 2)
            i < minTier2Enemy + heilMenge -> e.copy(categoryEnemy = 3)
            else -> e
        }
    }

    enemies.addAll(gemischt)
    hasFirstWaveSpawned = true
    Log.d("debug", "enemies sind fertig es sind grade ${enemies.count()} elemente in der liste")
}

//Die mehtdoe startenemy() wurde zweimal aufgerufen ,weil voher werte neu gesetz wurden und eine wertänderung hat dann den launchedeffect() erneut aufgerufen
//Und die mehtode hatte keien bedienung wann sie aufgerufen werden kann, das heisst sie hat sich einfach aufgerufen wann sie bock hatte,es gab keine kontrolle

@Composable
fun StartApp(vm: GameViewModel = viewModel(), imgResForSpaceSuttle: Int) {

    vm.spaceShutlleImgRes = imgResForSpaceSuttle

    val context = LocalContext.current
    val (width, height) = GetScreenDimensionsInPixels()
    val targetFraction = (vm.spaceShuttleHeatlh.toFloat() / vm.maxSpaceShuttleHealth).coerceIn(0f, 1f)

    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "shieldHealth"
    )

    LaunchedEffect(Unit) {
        vm.maxHeight = height
        vm.maxWidth = width
        delay(16L)

        if (vm.enemies.isEmpty()) {
            vm.startEnemy(6, vm.currentenemiesSpeedMovement, vm.currentenenmyShootSpeed)
        }
        //Diese mehtode wird zweimal ausgeführt->soll nur einemal ausgeführt wernden->fertig es gibt jetz eine ABfrage ob die liste leer ist
        // und wenn es true ist wird die mehtode erst ausgeführt das verhindert mehrere aufrufe
        vm.spaceShuttleMover(getScreenSizeInPercent(80, context).first.toFloat())
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitEachGesture {
                    // Wait for the first down event
                    awaitFirstDown(requireUnconsumed = false)

                    do {
                        // Wait for the next pointer event
                        val event = awaitPointerEvent()

                        // Update position on move events
                        if (event.type == PointerEventType.Move) {
                            event.changes.forEach { change ->
                                if (change.pressed) {
                                    // Der Wert wird HIER schon begrenzt (geklemmt), BEVOR er gespeichert wird.
                                    // Das heißt: posXSpaceShuttle.value kann NIE mehr einen ungültigen Wert
                                    // außerhalb des Bildschirms enthalten (z.B. nie mehr 1150 bei maxWidth=1000).
                                    // Dadurch gibt es nur noch EINEN Wert, den alle Stellen im Code
                                    // (Rendering UND Kollisionsprüfung) gleich interpretieren.
                                    vm.posXSpaceShuttle =
                                        change.position.x.coerceIn(0f, vm.maxWidth.toFloat())
                                }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
    ) {

        //Texte die Information relevant zum Spieler anzeigen
        //Lebenanzeige

        val hpTextValue = remember { getScreenSizeInPercent(5, context).first }
        val scoreTextValue = remember { getScreenSizeInPercent(8, context).first }
        val waveTextValue = remember { getScreenSizeInPercent(11, context).first }
        val fontsizeForText = 20.sp


        //LebensAnzeige
        Text(
            modifier = Modifier
                .zIndex(5f)
                .offset { IntOffset(50, hpTextValue) },
            text = "HP: ${vm.spaceShuttleHeatlh}",
            fontSize = fontsizeForText,
            color = GoodGreen
        )

        //Score Titel
        Text(
            modifier = Modifier
                .zIndex(5f)
                .offset { IntOffset(50, scoreTextValue) },
            text = "Score: ${vm.scorePoints}",
            fontSize = fontsizeForText,
            color = GoodGreen,
        )

        //WaveAnzeige
        Text(
            modifier = Modifier
                .zIndex(5f)
                .offset { IntOffset(50, waveTextValue) },

            text = buildAnnotatedString {
                appendInlineContent("photoIcon", "photoIcon")
                append(vm.currentWave.toString())
            },
            inlineContent = mapOf(
                Pair(
                    "photoIcon", InlineTextContent(
                        Placeholder(
                            width = 1.7.em,
                            height = 23.sp,
                            placeholderVerticalAlign = PlaceholderVerticalAlign.TextTop
                        )
                    ) {
                        Image(
                            painterResource(R.drawable.enemy1), "currentwave",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 10.dp),
                            alignment = Alignment.Center,
                            contentScale = ContentScale.FillWidth
                        )
                    }
                )),
            fontSize = fontsizeForText,
            color = GoodGreen,
        )

//HintergrundBild
        Image(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(1f),
            painter = painterResource(R.drawable.hintergrund),
            contentDescription = null,
            contentScale = ContentScale.Crop
        )


//GIbt es eine Möglichkeiet von einen Vlt DIe Frabe zu verändern also das man zb den blauton rausfiltert?->fertig

//ColormatrixInfo +Animation  von colorChangerShield   ------------------------------------------------------------------------
        val transparentMatrix = floatArrayOf(
            1f, 0f, 0f, 0f, 0f, // Rot
            0f, 1f, 0f, 0f, 0f, // Grün (an)
            0f, 0f, 1f, 0f, 0f, // Blau
            0f, 0f, 0f, 1f, 0f  // Alpha
        )

        val shieldIsLowMatrix = floatArrayOf(
            20f, 0f, 0f, 0f, 0f, // Rot
            0f, 0f, 0f, 0f, 0f, // Grün (aus)
            0f, 0f, 0f, 0f, 0f, // Blau
            0f, 0f, 0f, 1f, 0f  // Alpha
        )

        val progress by animateFloatAsState(
            targetValue = if (vm.shieldisLow) 1f else 0f,
            animationSpec = tween(durationMillis = 1000)
        )

        val colorChangerForShield = remember(progress) {
            FloatArray(20) { index ->
                lerp(transparentMatrix[index], shieldIsLowMatrix[index], progress) as Float
            }
        }


//Animation Ende----------------------------------------------------------------------------------------------

        val shieldY = remember { getScreenSizeInPercent(65, context).first }
        Image(
            modifier = Modifier
                .zIndex(6f)
                .offset { IntOffset(0, shieldY) }
                .drawWithContent {
                    clipRect(right = size.width * animatedFraction) {
                        this@drawWithContent.drawContent()
                    }
                },
            painter = painterResource(R.drawable.schildschutz),
            contentDescription = null,
            colorFilter = ColorFilter.colorMatrix(ColorMatrix(colorChangerForShield))
        )





        if (vm.isGameOver) {
//Animationen Code hier WICHTIG das es hier ist NICHT weg tun ----------------------------------------------------------
// Das hier sind nur Animation Code
            val infiniteTransition = rememberInfiniteTransition(label = "winText")
            val colorChangerGameOver by infiniteTransition.animateColor(
                initialValue = DeadRed,
                targetValue = LightRed,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1000),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "ColorChangerForText"
            )

            val bouncyAnimationGameOver by infiniteTransition.animateFloat(
                initialValue = -5f,
                targetValue = 5f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 150),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "BouncyForText"
            )
//Ende Von ANimationsCode----------------------------------------------------------------------------------------------
            Text(
                text = "GAME OVER HaHa :3",
                color = colorChangerGameOver,
                fontSize = 40.sp,
                modifier = Modifier
                    .zIndex(5f)
                    .align(Alignment.Center)
                    .rotate(bouncyAnimationGameOver)
            )
        }


        if (vm.isGameWon) {
            //Das hier sind nur Animation Code---------------------------------------------------------------------
            val infiniteTransition = rememberInfiniteTransition(label = "winText")

            val scaleChangerForText by infiniteTransition.animateFloat(
                initialValue = 0.3f, targetValue = 1f, animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1500),
                    repeatMode = RepeatMode.Reverse,
                    initialStartOffset = StartOffset(
                        offsetMillis = 300, StartOffsetType.FastForward
                    )
                ), label = "scaleChangerForText"
            )

            val colorChange by infiniteTransition.animateColor(
                initialValue = GoodGreen,
                targetValue = JuicyGreen,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1000),
                    repeatMode = RepeatMode.Reverse,
                    initialStartOffset = StartOffset(
                        offsetMillis = 300, StartOffsetType.FastForward
                    )
                ),
                label = "ColorChangerForText"
            )
            //Bis hier hin-------------------------------------------------------------------------------------


            Text(
                text = "Du hast gewonnen! YaY :3",
                fontSize = 75.sp,
                color = colorChange,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .zIndex(15f)
                    .align(Alignment.Center)
                    .rotate(16f)
                    .scale(scaleChangerForText)
            )
        }

    }
    spaceShuttleRender(vm, vm.spaceShutlleImgRes)
    enemyWaveRender(vm)
    projectileRender(vm)
    enemyProjectileRenderer(vm)
}


//Für jeweils enemy,projectile, spaceshullte ein renderer und move MEhtode erstellen
// Es soll nur ein projektile gleichzeitig exitieren->fertig
//Idee1: wenn das projektile den bildschrim rand verlässt spwant ein neues
//Idee2: wenn die Liste von projektile 0 elemente besitzt wird ein neues erstellt->hat gewonnen
