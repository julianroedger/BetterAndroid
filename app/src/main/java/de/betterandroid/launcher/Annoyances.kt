package de.betterandroid.launcher

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt
import kotlin.random.Random

/** Nur ein Toast. Kein Ton, keine Sprache, keine Vibration: Das Handy bleibt stumm. */
fun nag(context: Context, msg: String) {
    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
}

// ---------------------------------------------------------------------------------------------
// Konfetti bei jeder Berührung.
// ---------------------------------------------------------------------------------------------

private data class Particle(val id: Long, val x: Float, val y: Float, val emoji: String)

private val confettiEmojis = listOf("💩", "🎉", "🤡", "✨", "🔥", "😵", "🦆", "🍌", "⚠️", "👁️")

@Composable
fun ConfettiLayer(content: @Composable BoxScope.() -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val particles = remember { mutableStateListOf<Particle>() }
    var nextId by remember { mutableLongStateOf(0L) }
    var taps by remember { mutableIntStateOf(0) }
    var lastTouch by remember { mutableLongStateOf(System.currentTimeMillis()) }
    // NOTAUSGANG: Drei Finger eine Sekunde lang auf den Bildschirm -> Standard-Launcher wählen.
    // Funktioniert überall, weil alle Dialoge im selben Fenster liegen und wir hier zuerst lauschen.
    var fingers by remember { mutableIntStateOf(0) }
    val threeFingers = fingers >= 3
    // AUSNAHME: Zwei Finger eine Sekunde lang -> Google Maps, sofort, ohne Trolling. Fürs Auto.
    val twoFingers = fingers == 2
    LaunchedEffect(twoFingers) {
        if (twoFingers) {
            delay(1000)
            openMaps(context)
        }
    }
    LaunchedEffect(threeFingers) {
        if (threeFingers) {
            delay(1000)
            nag(context, "🚨 Notausgang. Wir sind nicht beleidigt. (Doch.)")
            openHomeSettings(context)
        }
    }
    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    fingers = event.changes.count { it.pressed }
                    event.changes.filter { it.changedToDown() }.forEach { c ->
                        taps++
                        lastTouch = System.currentTimeMillis()
                        onTapForAchievements(context, taps)
                        repeat(3) {
                            particles += Particle(
                                nextId++, c.position.x + Random.nextInt(-60, 60),
                                c.position.y + Random.nextInt(-60, 60), confettiEmojis.random(),
                            )
                        }
                    }
                }
            }
        },
    ) {
        content()
        particles.forEach { p ->
            androidx.compose.runtime.key(p.id) {
                val t = remember { Animatable(0f) }
                LaunchedEffect(Unit) {
                    t.animateTo(1f, tween(1100, easing = LinearEasing))
                    particles.remove(p)
                }
                Text(
                    p.emoji, fontSize = 30.sp,
                    modifier = Modifier
                        .offset { IntOffset(p.x.roundToInt() - 40, (p.y - t.value * 400f).roundToInt() - 40) }
                        .graphicsLayer { alpha = 1f - t.value; rotationZ = t.value * 360f },
                )
            }
        }
        StillThereCheck(lastTouch)
    }
}

// ---------------------------------------------------------------------------------------------
// Knopf, den man gedrückt HALTEN muss.
// ---------------------------------------------------------------------------------------------

@Composable
fun HoldButton(text: String, color: Color, holdMs: Int = 1500, onTooShort: () -> Unit, onDone: () -> Unit) {
    var pressing by remember { mutableStateOf(false) }
    val done by rememberUpdatedState(onDone)
    val short by rememberUpdatedState(onTooShort)
    val fill by animateFloatAsState(
        targetValue = if (pressing) 1f else 0f,
        animationSpec = tween(if (pressing) holdMs else 150, easing = LinearEasing),
        label = "hold",
    )
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.4f))
            .pointerInput(Unit) {
                detectTapGestures(onPress = {
                    pressing = true
                    val released = withTimeoutOrNull(holdMs.toLong()) { tryAwaitRelease() }
                    pressing = false
                    if (released == null) done() else short()
                })
            }
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.matchParentSize().graphicsLayer { scaleX = fill; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f) }.background(color))
        Text(text, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

// ---------------------------------------------------------------------------------------------
// Vollbild-Werbung mit Countdown und winzigem X an zufälliger Ecke.
// ---------------------------------------------------------------------------------------------

private val interstitials = listOf(
    "📱 HANDY FALLEN LASSEN? 📱\nJetzt BetterInsurance™ abschließen!\nNur 99 € / Tag",
    "🧠 Dieser Launcher macht dich 3 % schlauer.*\n\n*Studie wurde von uns selbst durchgeführt",
    "🦆 ENTEN HASSEN DIESEN TRICK 🦆\nKlicke hier nicht!",
    "💾 Du hast zu wenig Speicher!\nLösche einfach ein paar Fotos von Menschen, die du nicht magst.",
)

private val adSpots = listOf(
    Alignment.TopStart, Alignment.TopCenter, Alignment.TopEnd, Alignment.CenterStart,
    Alignment.CenterEnd, Alignment.BottomStart, Alignment.BottomCenter, Alignment.BottomEnd,
)

@Composable
fun InterstitialAd(onClose: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var secs by remember { mutableIntStateOf(Random.nextInt(5, 10)) }
    var round by remember { mutableIntStateOf(0) }
    val ad = remember { interstitials.random() }
    val bg = remember { listOf(Color(0xFF0000AA), Color(0xFFAA0000), Color(0xFF006600), Color(0xFF660066)).random() }
    // [0] = Countdown-Text, [1] = echtes X, Rest = falsche X. Bei jedem Fehlgriff neu gemischt.
    val spots = remember(round) { adSpots.shuffled() }
    val decoys = remember(round) { Random.nextInt(1, 4) }
    val padH = remember(round) { List(6) { Random.nextInt(4, 48) } }
    val padV = remember(round) { List(6) { Random.nextInt(4, 90) } }
    val xColor = remember(round) { listOf(Color.LightGray, Color.Gray, Color.White.copy(alpha = 0.5f), bg.copy(alpha = 0.6f).compositeOverWhite()).random() }
    LaunchedEffect(Unit) {
        while (true) { delay(1000); if (secs > 0) secs-- }
    }
    Box(
        Modifier.fillMaxSize().background(bg).clickable(indication = null, interactionSource = null) { }
            .systemBarsPadding().padding(8.dp),
    ) {
        Text(
            ad, color = Color(0xFFFFFF00), fontSize = 30.sp, fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center, modifier = Modifier.align(Alignment.Center).rotate(-4f),
        )
        Text("ANZEIGE", color = Color.White, fontSize = 10.sp, modifier = Modifier.align(Alignment.TopCenter))
        Text(
            if (secs > 0) "Werbung schließbar in $secs" else "Jetzt schließbar. Irgendwo.",
            color = Color.White, fontSize = 12.sp,
            modifier = Modifier.align(spots[0]).padding(horizontal = padH[0].dp, vertical = padV[0].dp),
        )
        if (secs == 0) {
            // Falsche X: groß, rot, verlockend. Und Teil der Werbung.
            repeat(decoys) { i ->
                Text(
                    "✕", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center,
                    modifier = Modifier.align(spots[2 + i]).padding(horizontal = padH[2 + i].dp, vertical = padV[2 + i].dp)
                        .size(48.dp).background(Color.Red, androidx.compose.foundation.shape.CircleShape)
                        .clickable {
                            secs += 3; round++
                            nag(context, "Haha, das X war Teil der Werbung. +3 Sekunden.")
                        },
                )
            }
            // Das echte X: winzig, blass, irgendwo.
            Text(
                "✕", color = xColor, fontSize = 10.sp, textAlign = TextAlign.Center,
                modifier = Modifier.align(spots[1]).padding(horizontal = padH[1].dp, vertical = padV[1].dp)
                    .size(22.dp).clickable { onClose() },
            )
        }
    }
}

private fun Color.compositeOverWhite(): Color =
    Color(red * alpha + (1 - alpha), green * alpha + (1 - alpha), blue * alpha + (1 - alpha))

// ---------------------------------------------------------------------------------------------
// Tutorial mit 12 Schritten, Überspringen erst ab Schritt 8.
// ---------------------------------------------------------------------------------------------

private val tutorialSteps = listOf(
    "Willkommen bei BetterAndroid™! Dieses kurze Tutorial dauert nur 12 Schritte.",
    "Das hier ist der Bildschirm. Du siehst ihn mit deinen Augen.",
    "Oben ist oben. Unten ist unten. Meistens.",
    "Apps sind die bunten Kreise. Tippe sie an. Oder versuche es zumindest.",
    "Die Uhr zeigt die Uhrzeit. In irgendeinem Format.",
    "Der Werbebanner unten finanziert unsere Yacht.",
    "Bei jeder Berührung gibt es Konfetti. Gern geschehen.",
    "Du kannst dieses Tutorial jetzt überspringen. Aber willst du das wirklich?",
    "Notausgang: Drei Finger eine Sekunde lang auf den Bildschirm. Das hast du nicht von mir.",
    "Wusstest du? Dieser Schritt ist der zehnte.",
    "Fast geschafft! Nur noch zwei Schritte. Oder drei.",
    "Fertig! Wir zeigen dir das Tutorial beim nächsten Start gerne wieder.",
)

@Composable
fun Tutorial(onDone: () -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f))
            .clickable(indication = null, interactionSource = null) { },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.padding(24.dp).background(Color.White, RoundedCornerShape(4.dp))
                .border(6.dp, Color(0xFFFF00FF)).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Tutorial ${step + 1} / ${tutorialSteps.size}", fontFamily = FontFamily.Cursive, fontSize = 26.sp)
            LinearProgressIndicator(
                progress = { (step + 1f) / tutorialSteps.size },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            )
            Text(tutorialSteps[step], fontSize = 18.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = { if (step < tutorialSteps.lastIndex) step++ else onDone() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00AA00)),
            ) { Text(if (step < tutorialSteps.lastIndex) listOf("Weiter", "Nicht zurück", "Nicht nicht weiter")[step % 3] else "Endlich fertig") }
            if (step >= 7) {
                Text(
                    "überspringen", fontSize = 9.sp, color = Color.LightGray,
                    modifier = Modifier.padding(top = 24.dp).clickable { onDone() },
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// "Update" bei jedem Start. Von 0.0.1 auf 0.0.1.
// ---------------------------------------------------------------------------------------------

@Composable
fun UpdateScreen(onDone: () -> Unit) {
    var progress by remember { mutableFloatStateOf(0f) }
    var status by remember { mutableStateOf("Suche nach Updates …") }
    LaunchedEffect(Unit) {
        delay(700)
        status = "Update gefunden: 0.0.1 → 0.0.1"
        while (progress < 0.63f) { delay(40); progress += 0.02f }
        status = "Fehler. Rollback …"
        while (progress > 0.12f) { delay(25); progress -= 0.03f }
        status = "Neuer Versuch mit mehr Gefühl …"
        while (progress < 1f) { delay(20); progress = (progress + 0.04f).coerceAtMost(1f) }
        status = "Update erfolgreich! Es hat sich nichts geändert."
        delay(800)
        onDone()
    }
    Column(
        Modifier.fillMaxSize().background(Color(0xFF003300)).systemBarsPadding().padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("SYSTEM-UPDATE", color = Color(0xFF00FF00), fontFamily = FontFamily.Monospace, fontSize = 28.sp)
        Text("> $status", color = Color(0xFF00FF00), fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth().height(28.dp).border(2.dp, Color(0xFF00FF00))) {
            Box(Modifier.fillMaxHeight().fillMaxWidth(progress.coerceIn(0f, 1f)).background(Color(0xFF00FF00)))
        }
        Text("${(progress * 100).toInt()} %", color = Color(0xFF00FF00), fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(24.dp))
        Button(onClick = {}, enabled = false) { Text("Später (verfügbar nach dem Update)") }
    }
}

// ---------------------------------------------------------------------------------------------
// Morsecode für die Uhr.
// ---------------------------------------------------------------------------------------------

private val morseDigits = listOf("-----", ".----", "..---", "...--", "....-", ".....", "-....", "--...", "---..", "----.")

fun Int.toMorse(): String = toString().padStart(2, '0').map { morseDigits[it - '0'] }.joinToString(" ")

/** Buchstaben nach Häufigkeit im Deutschen. Sehr intuitiv. */
const val FREQUENCY_ALPHABET = "ENISRATDHULCGMOBWFKZPVJYXQÄÖÜ "
