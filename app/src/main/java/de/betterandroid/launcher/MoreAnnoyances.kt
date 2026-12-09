package de.betterandroid.launcher

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.sqrt
import kotlin.random.Random

// ---------------------------------------------------------------------------------------------
// Neigungssensor: Das App-Raster rutscht, wenn man das Handy kippt. Schütteln mischt die Apps.
// ---------------------------------------------------------------------------------------------

@Composable
fun rememberTilt(onShake: () -> Unit): State<Float> {
    val context = LocalContext.current
    val tilt = remember { mutableFloatStateOf(0f) }
    val shake by rememberUpdatedState(onShake)
    DisposableEffect(Unit) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var lastShake = 0L
        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                val (x, y, z) = Triple(e.values[0], e.values[1], e.values[2])
                tilt.floatValue = tilt.floatValue * 0.85f + (-x) * 0.15f
                val g = sqrt(x * x + y * y + z * z)
                val now = System.currentTimeMillis()
                if (g > 24f && now - lastShake > 1500) {
                    lastShake = now
                    shake()
                }
            }

            override fun onAccuracyChanged(s: Sensor?, a: Int) {}
        }
        if (sensor != null) sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm.unregisterListener(listener) }
    }
    return tilt
}

// ---------------------------------------------------------------------------------------------
// Erfolge fürs Tippen.
// ---------------------------------------------------------------------------------------------

private val achievements = mapOf(
    1 to "Erste Berührung! Wie aufregend.",
    10 to "Zehnfinger-System",
    25 to "Tipp-Tourist",
    50 to "Daumen-Athlet",
    100 to "Hast du nichts Besseres zu tun?",
    250 to "Dein Daumen hat jetzt einen eigenen Fitness-Tracker",
    500 to "Bitte geh raus. Ernsthaft.",
)

fun onTapForAchievements(context: Context, taps: Int) {
    achievements[taps]?.let { nag(context, "🏆 Erfolg freigeschaltet: $it") }
}

// ---------------------------------------------------------------------------------------------
// "Bist du noch da?" nach 30 Sekunden ohne Berührung. Der Knopf weicht zweimal aus.
// ---------------------------------------------------------------------------------------------

@Composable
fun BoxScope.StillThereCheck(lastTouch: Long) {
    val context = LocalContext.current
    var show by remember { mutableStateOf(false) }
    var round by remember { mutableIntStateOf(0) }
    LaunchedEffect(lastTouch) {
        delay(30_000)
        show = true
    }
    if (!show) return
    androidx.compose.runtime.key(round) {
        TrickDialog(
            title = "👀 Hallo?",
            phrases = stillTherePhrases,
            onDo = { show = false; nag(context, "Schön. Also, schön für dich.") },
            onDont = { round++; nag(context, "Du bist also weg. Dann fragen wir eben nochmal.") },
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Klammi, dein hilfloser Assistent.
// ---------------------------------------------------------------------------------------------

private val klammiTips = listOf(
    "Es sieht so aus, als wolltest du eine App öffnen. Soll ich dir dabei im Weg stehen?",
    "Wusstest du, dass Apps auch geschlossen werden können? Ich auch nicht.",
    "Ich bin Klammi! Ich wohne jetzt hier.",
    "Tipp: Halte 'Ja' länger. Noch länger. Ja, genau so.",
    "Du siehst müde aus. Hast du schon mal über Schlaf nachgedacht?",
    "Ich habe deine Apps neu sortiert. Nein, hab ich nicht. Oder doch?",
    "Kipp mal dein Handy. Na, macht Spaß?",
    "Schüttel dein Handy! Nichts passiert. Außer doch.",
    "Ich verdecke gerade eine App, oder? Sorry. Nicht sorry.",
    "Du warst heute schon oft hier. Draußen gibt es übrigens Himmel.",
    "Notausgang? Drei Finger, eine Sekunde. Pssst.",
    "Im Auto? Zwei Finger, eine Sekunde: Karten. Ich bin ja kein Unmensch.",
    "Ich lese gerade nicht nicht nichts vor. Also doch. Lautlos.",
    "Weniger Handy, mehr Leben! Sagt der Launcher. Ironisch, oder?",
)

@Composable
fun BoxScope.Klammi() {
    var tip by remember { mutableStateOf<String?>(null) }
    var align by remember { mutableStateOf(Alignment.BottomStart) }
    var counter by remember { mutableIntStateOf(0) }
    LaunchedEffect(counter) {
        if (counter == 0) delay(15_000)
        align = listOf(Alignment.BottomStart, Alignment.BottomEnd, Alignment.CenterStart, Alignment.CenterEnd).random()
        val t = klammiTips.random()
        tip = t
        delay(7_000)
        tip = null
        delay(Random.nextLong(20_000, 35_000))
        counter++
    }
    val current = tip ?: return
    Column(
        Modifier.align(align).padding(bottom = 80.dp, start = 8.dp, end = 8.dp)
            .clickable { counter++ },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            current, fontSize = 14.sp, textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 220.dp)
                .background(Color(0xFFFFFFCC), RoundedCornerShape(12.dp))
                .border(2.dp, Color.Black, RoundedCornerShape(12.dp))
                .padding(10.dp),
        )
        Text("📎", fontSize = 64.sp, modifier = Modifier.offset(y = (-6).dp))
    }
}
