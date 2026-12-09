package de.betterandroid.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

// ---------------------------------------------------------------------------------------------
// Eigene Dialoge statt AlertDialog: Sie liegen im selben Fenster wie alles andere, damit der
// Drei-Finger-Notausgang IMMER funktioniert (echte Dialoge sind eigene Fenster und schlucken
// die Berührungen).
// ---------------------------------------------------------------------------------------------

val ChromaStyle = TextStyle(shadow = Shadow(Color.Cyan, Offset(5f, 2f), 0f))

@Composable
fun UglyDialog(title: String, content: @Composable ColumnScope.() -> Unit) {
    val rot = remember { Random.nextFloat() * 8f - 4f }
    val bg = remember { listOf(Color(0xFFFFFFA0), Color(0xFFA0FFFF), Color(0xFFFFA0FF), Color(0xFFA0FFA0)).random() }
    val frame = remember { listOf(Color(0xFFFF00FF), Color(0xFF00FF00), Color(0xFFFF6600), Color(0xFF0000FF)).random() }
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f))
            .clickable(indication = null, interactionSource = null) { }
            .systemBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.padding(18.dp).rotate(rot).background(bg).border(6.dp, frame).padding(16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                title, fontFamily = FontFamily.Cursive, fontSize = 24.sp, fontWeight = FontWeight.Black,
                color = Color.Red, style = ChromaStyle,
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
fun DialogButton(text: String, color: Color, small: Boolean = false, onClick: () -> Unit) {
    Text(
        text,
        color = if (small) Color.Gray else Color.White,
        fontWeight = FontWeight.Bold,
        fontSize = if (small) 9.sp else 16.sp,
        modifier = Modifier.padding(4.dp).clip(RoundedCornerShape(50))
            .background(if (small) Color.Transparent else color)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
    )
}

// ---------------------------------------------------------------------------------------------
// Verneinungs-Roulette: Mal doppelt, mal einfach, mal gar nicht. Auch auf den Knöpfen.
// Logisch auflösbar ist es immer. Man muss nur lesen. Jedes. Mal.
// ---------------------------------------------------------------------------------------------

/** [yesMeansDo]: Bedeutet ein zustimmendes „Ja“ auf diese Frage, dass die Aktion passiert? */
data class Phrase(val text: String, val yesMeansDo: Boolean)

private val yesLabels = listOf("Ja", "Nicht nein", "Jawohl", "Nicht nicht ja", "Klar", "Auf keinen Fall nicht", "Durchaus", "Nicht nicht nicht nein")
private val noLabels = listOf("Nein", "Nicht ja", "Bloß nicht", "Nicht nicht nein", "Keinesfalls", "Lieber nicht", "Nö", "Nicht nicht nicht ja")

private val Green = Color(0xFF00AA00)
private val Red = Color(0xFFDD0000)
private val Blue = Color(0xFF0000CC)

fun openPhrases(n: String) = listOf(
    Phrase("Möchtest du „$n“ öffnen?", true),
    Phrase("Möchtest du „$n“ wirklich nicht nicht öffnen?", true),
    Phrase("Soll „$n“ nicht ungeöffnet bleiben?", true),
    Phrase("Bist du dafür, „$n“ zu öffnen?", true),
    Phrase("Ist es nicht so, dass du „$n“ nicht nicht nicht ungeöffnet lassen willst?", true),
    Phrase("Möchtest du „$n“ nicht öffnen?", false),
    Phrase("Möchtest du darauf verzichten, „$n“ zu öffnen?", false),
    Phrase("Möchtest du „$n“ nicht nicht nicht öffnen?", false),
    Phrase("Soll „$n“ lieber ungeöffnet bleiben?", false),
    Phrase("Willst du das Öffnen von „$n“ abbrechen?", false),
    Phrase("Wäre es dir lieber, „$n“ nicht zu öffnen?", false),
)

val newsletterPhrases = listOf(
    Phrase("Möchtest du unseren Newsletter abonnieren? Höchstens 14 Mails am Tag!", true),
    Phrase("Möchtest du unseren Newsletter nicht nicht abonnieren?", true),
    Phrase("Möchtest du auf unseren Newsletter verzichten und ahnungslos bleiben?", false),
    Phrase("Willst du unseren Newsletter nicht bekommen?", false),
)

val stillTherePhrases = listOf(
    Phrase("Bist du noch da?", true),
    Phrase("Ist dein Daumen noch anwesend?", true),
    Phrase("Bist du weg?", false),
    Phrase("Bist du nicht mehr da?", false),
)

/**
 * Ja/Nein-Frage mit zufälliger Verneinung, zufälligen Knopftexten, zufälliger Reihenfolge,
 * zufälligen Farben und zufälliger Halte-Pflicht. [onDo] = die Aktion passiert, [onDont] = nicht.
 */
@Composable
fun TrickDialog(
    title: String,
    phrases: List<Phrase>,
    onDo: () -> Unit,
    onDont: () -> Unit,
) {
    val context = LocalContext.current
    val phrase = remember { phrases.random() }
    val plain = remember { Random.nextFloat() < 0.3f }
    val yesLabel = remember { if (plain) "Ja" else yesLabels.random() }
    val noLabel = remember { if (plain) "Nein" else noLabels.random() }
    val yesFirst = remember { Random.nextBoolean() }
    val yesHold = remember { Random.nextFloat() < 0.45f }
    val noHold = remember { Random.nextFloat() < 0.45f }
    val holdMs = remember { Random.nextInt(900, 2600) }
    // Der Hinweis „(halten)“ stimmt meistens. Meistens.
    val yesHint = remember { if (yesHold) Random.nextFloat() < 0.8f else Random.nextFloat() < 0.15f }
    val noHint = remember { if (noHold) Random.nextFloat() < 0.8f else Random.nextFloat() < 0.15f }
    val colors = remember { listOf(Green to Red, Red to Green, Green to Green, Red to Red, Blue to Blue).random() }
    val align = remember { listOf(Alignment.Start, Alignment.CenterHorizontally, Alignment.End).random() }

    val yesAction = { if (phrase.yesMeansDo) onDo() else onDont() }
    val noAction = { if (phrase.yesMeansDo) onDont() else onDo() }

    @Composable
    fun Answer(label: String, hold: Boolean, hint: Boolean, color: Color, action: () -> Unit) {
        val text = if (hint) "$label (halten)" else label
        if (hold) {
            Box(Modifier.padding(4.dp)) {
                HoldButton(
                    text = text, color = color, holdMs = holdMs,
                    onTooShort = { nag(context, listOf("Länger halten! Mit Gefühl!", "Das war nicht nicht zu kurz.", "Halten. Nicht tippen. Halten.").random()) },
                    onDone = action,
                )
            }
        } else {
            DialogButton(text, color, onClick = action)
        }
    }

    UglyDialog(title) {
        Text(phrase.text, fontSize = 18.sp)
        Spacer(Modifier.height(16.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = align) {
            if (yesFirst) {
                Answer(yesLabel, yesHold, yesHint, colors.first, yesAction)
                Answer(noLabel, noHold, noHint, colors.second, noAction)
            } else {
                Answer(noLabel, noHold, noHint, colors.second, noAction)
                Answer(yesLabel, yesHold, yesHint, colors.first, yesAction)
            }
        }
    }
}
