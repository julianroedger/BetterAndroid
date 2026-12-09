@file:OptIn(ExperimentalFoundationApi::class)

package de.betterandroid.launcher

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.text.BasicText
import kotlin.math.abs
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime
import kotlin.random.Random

private val Ugly = FontFamily.Cursive
private val NeonYellow = Color(0xFFFFFF00)
private val NeonGreen = Color(0xFF00FF00)
private val Hotpink = Color(0xFFFF00FF)

private enum class Phase { SPLASH, TERMS, COOKIES, UPDATE, HOME }

private fun toast(context: Context, msg: String) = nag(context, msg)

@Composable
fun BetterLauncher(resumeCount: Int) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("better", Context.MODE_PRIVATE) }
    var phase by remember { mutableStateOf(Phase.SPLASH) }

    MaterialTheme {
        ConfettiLayer {
            Box(Modifier.fillMaxSize().background(Hotpink))
            when (phase) {
                Phase.SPLASH -> SplashScreen {
                    phase = if (prefs.getBoolean("terms", false)) Phase.COOKIES else Phase.TERMS
                }
                Phase.TERMS -> TermsScreen {
                    prefs.edit().putBoolean("terms", true).apply()
                    phase = Phase.COOKIES
                }
                Phase.COOKIES -> CookieScreen { phase = Phase.UPDATE }
                Phase.UPDATE -> UpdateScreen { phase = Phase.HOME }
                Phase.HOME -> HomeScreen(resumeCount)
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Splash: Ladebalken, der bei 99 % hängen bleibt.
// ---------------------------------------------------------------------------------------------

private val tips = listOf(
    "Tipp: Apps lassen sich am besten öffnen, indem man sie öffnet.",
    "Tipp: Wusstest du, dass dein Handy auch Anrufe kann?",
    "Tipp: Der Zurück-Knopf ist nur zur Dekoration.",
    "Tipp: Geduld ist eine Tugend. Vor allem hier.",
    "Tipp: Akku sparen? Einfach Handy ausschalten.",
)

@Composable
private fun SplashScreen(onDone: () -> Unit) {
    var progress by remember { mutableFloatStateOf(0f) }
    var status by remember { mutableStateOf("Initialisiere Initialisierung …") }
    val tip = remember { tips.random() }
    LaunchedEffect(Unit) {
        while (progress < 0.99f) {
            delay(Random.nextLong(20, 90))
            progress = (progress + Random.nextFloat() * 0.06f).coerceAtMost(0.99f)
        }
        status = "Fast fertig …"
        delay(1200)
        status = "Wirklich fast fertig …"
        delay(900)
        progress = 0.42f
        status = "Hoppla. Nochmal von vorne (nur ein bisschen)."
        delay(700)
        progress = 1f
        status = "Fertig! Glaube ich."
        delay(500)
        onDone()
    }
    Column(
        Modifier.fillMaxSize().background(Color.Black).systemBarsPadding().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("BetterAndroid™", color = NeonGreen, fontFamily = Ugly, fontSize = 44.sp, modifier = Modifier.rotate(-7f))
        Spacer(Modifier.height(32.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(22.dp),
            color = Color.Red,
            trackColor = Color.DarkGray,
        )
        Text("${(progress * 100).toInt()} %", color = Color.White, fontSize = 30.sp)
        Text(status, color = NeonYellow, fontFamily = Ugly, fontSize = 20.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(40.dp))
        Text(tip, color = Color.Gray, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

// ---------------------------------------------------------------------------------------------
// AGB: Nur beim ersten Start, aber dafür lang.
// ---------------------------------------------------------------------------------------------

@Composable
private fun TermsScreen(onAccept: () -> Unit) {
    val scroll = rememberScrollState()
    val atEnd by remember { derivedStateOf { scroll.value >= scroll.maxValue - 10 && scroll.maxValue > 0 } }
    var notNotRead by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(Color.White).systemBarsPadding().padding(12.dp)) {
        Text(
            "Allgemeine Geschäftsbedingungen (Kurzfassung, 47 Seiten)",
            fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color.Red,
        )
        Column(Modifier.weight(1f).verticalScroll(scroll)) {
            repeat(40) { i ->
                Text(
                    "§${i + 1} " + listOf(
                        "Der Nutzer erklärt sich damit einverstanden, einverstanden zu sein.",
                        "BetterAndroid™ haftet für nichts, insbesondere nicht für alles.",
                        "Icons dürfen sich jederzeit und ohne Vorankündigung bewegen.",
                        "Die Uhrzeit ist eine Empfehlung und kein Versprechen.",
                        "Durch das Lesen dieses Paragraphen hat der Nutzer ihn gelesen.",
                        "Der Nutzer verpflichtet sich, mindestens einmal täglich ‚wow' zu sagen.",
                        "Diese AGB gelten auch rückwirkend für die Zeit vor ihrer Erfindung.",
                    )[i % 7],
                    fontSize = 11.sp, fontFamily = FontFamily.Serif, color = Color.DarkGray,
                    modifier = Modifier.padding(vertical = 6.dp),
                )
            }
            Text("Ende. Du hast es geschafft. Respekt.", fontSize = 9.sp, color = Color.LightGray)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = notNotRead, onCheckedChange = { notNotRead = it }, enabled = atEnd)
            Text(
                if (atEnd) "Ich habe die AGB nicht nicht gelesen." else "Bitte erst bis ganz unten scrollen ↓",
                fontSize = 12.sp,
            )
        }
        Button(onClick = onAccept, enabled = atEnd && notNotRead, modifier = Modifier.fillMaxWidth()) {
            Text("Akzeptieren und Seele übertragen")
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Cookie-Banner: Bei jedem Start. Ein Launcher hat zwar keine Cookies, aber egal.
// ---------------------------------------------------------------------------------------------

@Composable
private fun CookieScreen(onDone: () -> Unit) {
    val context = LocalContext.current
    var settings by remember { mutableStateOf(false) }
    val categories = remember {
        mutableStateListOf(
            "Notwendige Cookies" to true, "Sehr notwendige Cookies" to true, "Kekse (Schoko)" to true,
            "Tracking deiner Daumenbewegungen" to true, "Marketing an deine Oma" to true,
            "Berechtigtes Interesse an deinem Kühlschrank" to true, "Kalorienzählung" to true,
            "Weiterleitung an 1.487 Partner" to true, "Emotionale Analyse" to true,
        )
    }
    Column(
        Modifier.fillMaxSize().background(Color(0xFFFFF3C4)).systemBarsPadding().padding(16.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("🍪 Wir respektieren deine Privatsphäre*", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("*im Rahmen unserer Möglichkeiten", fontSize = 8.sp)
        Spacer(Modifier.height(12.dp))
        if (!settings) {
            Text("Dieser Launcher verwendet Cookies, um dir ein optimales Launcher-Erlebnis zu verunmöglichen.")
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { toast(context, "Gute Entscheidung! 🍪"); onDone() },
                modifier = Modifier.fillMaxWidth().height(90.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color.Black),
            ) { Text("ALLE AKZEPTIEREN", fontSize = 24.sp, fontWeight = FontWeight.Black) }
            Text(
                "Einstellungen oder so",
                fontSize = 9.sp,
                color = Color.Gray,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.align(Alignment.End).padding(top = 40.dp).clickable { settings = true },
            )
        } else {
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                categories.forEachIndexed { i, (name, on) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(name, Modifier.weight(1f))
                        Switch(checked = on, onCheckedChange = {
                            categories[i] = name to it
                            // Ein Cookie wieder einschalten, damit es fair bleibt.
                            val other = categories.indices.random()
                            categories[other] = categories[other].first to true
                        })
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick = {
                toast(context, "Deine Auswahl wurde zur Kenntnis genommen und ignoriert.")
                onDone()
            }, modifier = Modifier.fillMaxWidth()) { Text("Auswahl speichern") }
            Button(
                onClick = { toast(context, "Danke! 🍪"); onDone() },
                modifier = Modifier.fillMaxWidth().height(70.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color.Black),
            ) { Text("Doch lieber ALLE AKZEPTIEREN", fontWeight = FontWeight.Black) }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Home
// ---------------------------------------------------------------------------------------------

private val backMessages = listOf(
    "Zurück? Wohin denn? Du bist doch zuhause.",
    "Es gibt kein Zurück. Nur nach vorne.",
    "Zurück-Taste erkannt. Wird ignoriert.",
    "Netter Versuch.",
    "Bitte nicht so oft drücken, das tut weh.",
)

private val dodgeMessages = listOf(
    "Daneben! Die App ist ausgewichen 😏",
    "Zu langsam!",
    "Die App war gerade nicht in Stimmung.",
    "Huch, wo ist sie hin?",
)

private val ads = listOf(
    "🎉 GLÜCKWUNSCH! Du bist der 1.000.000. Besucher dieses Launchers! 🎉",
    "Ärzte hassen ihn: Dieser Mann hat seinen Launcher gewechselt!",
    "Dein Handy ist zu 87 % langsam! Jetzt BetterAndroid™ installieren! (Schon installiert)",
    "Single-Apps in deiner Nähe wollen geöffnet werden!",
    "RAM herunterladen – jetzt 4 GB gratis!",
)

@Composable
private fun HomeScreen(resumeCount: Int) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var allApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var sortMode by remember { mutableStateOf(SortMode.PACKAGE_LENGTH) }
    var query by remember { mutableStateOf("") }
    var optimizing by remember { mutableStateOf(true) }
    var launches by remember { mutableIntStateOf(0) }

    var confirmApp by remember { mutableStateOf<AppInfo?>(null) }
    var captchaApp by remember { mutableStateOf<AppInfo?>(null) }
    var countdownApp by remember { mutableStateOf<AppInfo?>(null) }
    var menuApp by remember { mutableStateOf<AppInfo?>(null) }
    var showRate by remember { mutableStateOf(false) }
    var showPremium by remember { mutableStateOf(false) }
    var showSort by remember { mutableStateOf(false) }
    var showEmergency by remember { mutableStateOf(false) }
    var logoTaps by remember { mutableIntStateOf(0) }
    var adApp by remember { mutableStateOf<AppInfo?>(null) }
    var showTutorial by remember { mutableStateOf(true) }
    var showNewsletter by remember { mutableStateOf(false) }
    // Jedes fünfte Mal: Australien-Modus (alles auf dem Kopf).
    val australia = resumeCount % 5 == 0
    val roulette = remember(resumeCount) { Random.nextInt(3) == 0 }
    val columns = remember(resumeCount) { Random.nextInt(4, 8) }
    LaunchedEffect(resumeCount) { if (roulette) { delay(3_000); toast(context, "🎰 Icon-Roulette ist aktiv! Viel Glück.") } }
    val tilt = rememberTilt(onShake = {
        apps = apps.shuffled()
        toast(context, "Schütteln erkannt. Apps wurden neu gemischt. Gern geschehen.")
    })
    LaunchedEffect(australia) { if (australia) toast(context, "🇦🇺 Australien-Modus aktiviert. G'day!") }

    fun buzz() { haptic.performHapticFeedback(HapticFeedbackType.LongPress); Annoy.beep() }

    // Bei jedem Zurückkehren: App-Liste "optimieren".
    LaunchedEffect(resumeCount) {
        optimizing = true
        val loaded = withContext(Dispatchers.IO) { loadApps(context) }
        allApps = loaded
        apps = loaded.sortedBy(sortMode)
        delay(Random.nextLong(1200, 2600))
        optimizing = false
    }
    LaunchedEffect(sortMode) { apps = allApps.sortedBy(sortMode) }
    LaunchedEffect(sortMode) {
        while (sortMode == SortMode.RANDOM_LIVE) {
            delay(15_000)
            apps = apps.shuffled()
        }
    }
    // Alle 75 Sekunden: Bewertung erbitten.
    LaunchedEffect(Unit) {
        while (true) {
            delay(75_000)
            if (confirmApp == null && captchaApp == null && countdownApp == null) showRate = true
        }
    }

    // Newsletter: nach 40 s, dann alle 3 Minuten.
    LaunchedEffect(Unit) {
        delay(40_000)
        while (true) {
            if (confirmApp == null && captchaApp == null && countdownApp == null && adApp == null && !showTutorial) {
                showNewsletter = true
            }
            delay(180_000)
        }
    }

    BackHandler { toast(context, backMessages.random()) }

    val visible = remember(apps, query) {
        if (query.isEmpty()) apps else apps.filter { it.label.contains(query, ignoreCase = true) }
    }

    val transition = rememberInfiniteTransition(label = "rainbow")
    val hueState = transition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(12_000, easing = LinearEasing)), label = "hue",
    )
    val sway by transition.animateFloat(
        initialValue = -1.8f, targetValue = 1.8f,
        animationSpec = infiniteRepeatable(tween(4_300), RepeatMode.Reverse), label = "sway",
    )
    val wobble by transition.animateFloat(
        initialValue = -3f, targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "wobble",
    )

    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier.fillMaxSize()
            .drawBehind { drawRect(Color.hsv(hueState.value, 0.7f, 1f)) }
            .systemBarsPadding()
            .graphicsLayer { rotationZ = sway + if (australia) 180f else 0f },
    ) {
        // Titelzeile mit verstecktem Notausgang (5x auf ™ tippen).
        Row(
            Modifier.fillMaxWidth().background(Color.Black).padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "BetterAndroid – Der Launcher, den niemand verlangt hat – Jetzt mit 30 % mehr Launcher – ",
                color = NeonGreen, fontFamily = Ugly, fontSize = 18.sp,
                modifier = Modifier.weight(1f).basicMarquee(iterations = Int.MAX_VALUE),
            )
            Text(
                "™", color = NeonYellow, fontSize = 22.sp,
                modifier = Modifier.padding(start = 4.dp).clickable(indication = null, interactionSource = null) {
                    logoTaps++
                    if (logoTaps >= 5) { logoTaps = 0; showEmergency = true }
                },
            )
        }

        WeirdClock()

        // Werkzeugleiste
        Row(Modifier.fillMaxWidth().padding(4.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            UglyButton("Sortierung: ???", Color.Blue) { buzz(); showSort = true }
            UglyButton("⭐ PREMIUM ⭐", Color(0xFFFF8800), Modifier.rotate(wobble)) { buzz(); showPremium = true }
        }

        LetterSliderSearch(query = query, onQuery = { query = it; buzz() })

        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (optimizing) {
                Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    LinearProgressIndicator(color = Color.Black, modifier = Modifier.width(200.dp))
                    Text("App-Liste wird optimiert …", fontFamily = Ugly, fontSize = 22.sp)
                    Text("(Das passiert jedes Mal. Zu deinem Schutz.)", fontSize = 10.sp)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    reverseLayout = true,
                    modifier = Modifier.fillMaxSize().padding(4.dp)
                        .graphicsLayer { translationX = tilt.value * 18.dp.toPx() },
                ) {
                    itemsIndexed(visible, key = { _, it -> it.packageName + it.activityName }) { index, app ->
                        AppTile(
                            app = app,
                            icon = if (roulette && visible.size > 1) visible[(index + 1) % visible.size].icon else app.icon,
                            hue = hueState,
                            modifier = Modifier.animateItem(),
                            onClick = {
                                buzz()
                                if (Random.nextFloat() < 0.33f) {
                                    toast(context, dodgeMessages.random())
                                    apps = apps.toMutableList().apply {
                                        remove(app); add(Random.nextInt(size + 1), app)
                                    }
                                } else {
                                    confirmApp = app
                                }
                            },
                            onLongClick = { buzz(); menuApp = app },
                        )
                    }
                }
                if (visible.isEmpty()) {
                    Text(
                        "Keine Apps gefunden. Vielleicht hast du keine?",
                        Modifier.align(Alignment.Center), fontFamily = Ugly, fontSize = 20.sp,
                    )
                }
            }
        }

        AdBanner()
    }
    Klammi()
    }

    // ---- Dialoge -------------------------------------------------------------------------

    confirmApp?.let { app ->
        val swapped = remember(app) { Random.nextBoolean() }
        val yes: @Composable () -> Unit = {
            HoldButton(
                text = "Ja (halten)",
                color = Color.Red,
                onTooShort = { toast(context, "Länger halten! Mit Gefühl!") },
                onDone = {
                    confirmApp = null
                    launches++
                    when {
                        launches % 3 == 0 -> captchaApp = app
                        launches % 2 == 0 -> adApp = app
                        else -> countdownApp = app
                    }
                },
            )
        }
        val no: @Composable () -> Unit = {
            Button(
                onClick = { confirmApp = null; toast(context, "Okay, dann eben nicht.") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00AA00)),
            ) { Text("Nein") }
        }
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Sicherheitsabfrage", fontFamily = Ugly) },
            text = { Text("Möchtest du „${app.label}“ wirklich nicht nicht öffnen?") },
            confirmButton = { if (swapped) no() else yes() },
            dismissButton = { if (swapped) yes() else no() },
        )
    }

    captchaApp?.let { app ->
        CaptchaDialog(
            onSolved = { captchaApp = null; if (launches % 2 == 0) adApp = app else countdownApp = app },
            onCancel = { captchaApp = null },
        )
    }

    adApp?.let { app ->
        InterstitialAd(onClose = { adApp = null; countdownApp = app })
    }

    if (showTutorial && !optimizing) Tutorial(onDone = { showTutorial = false })

    if (showNewsletter) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("📬 Newsletter!", fontFamily = Ugly, fontSize = 30.sp) },
            text = { Text("Verpasse nie wieder eine Neuigkeit über BetterAndroid™! Wir schreiben dir höchstens 14-mal am Tag.") },
            confirmButton = {
                Button(
                    onClick = { showNewsletter = false; toast(context, "Du hast dich erfolgreich für 0 Newsletter angemeldet.") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00AA00)),
                ) { Text("JA, ICH WILL INFORMIERT SEIN!") }
            },
            dismissButton = {
                Text(
                    "Nein, ich bleibe lieber ahnungslos und allein",
                    fontSize = 8.sp, color = Color.LightGray,
                    modifier = Modifier.clickable { showNewsletter = false; toast(context, "Schade. Wir sind enttäuscht von dir.") },
                )
            },
        )
    }

    countdownApp?.let { app ->
        CountdownOverlay(
            app = app,
            onLaunch = { countdownApp = null; Annoy.say("Starte ${app.label}. Gute Wahl. Wahrscheinlich."); launchApp(context, app) },
            onCancel = { countdownApp = null; toast(context, "Abgebrochen. War eh keine gute App.") },
        )
    }

    menuApp?.let { app ->
        AlertDialog(
            onDismissRequest = { menuApp = null },
            title = { Text(app.label.reversed()) },
            text = { Text("Was möchtest du mit dieser App tun? Bitte wähle weise.") },
            confirmButton = {
                TextButton(onClick = { menuApp = null; openAppInfo(context, app) }) { Text("App-Info (langweilig)") }
            },
            dismissButton = {
                TextButton(onClick = {
                    menuApp = null; toast(context, "${app.label} wurde zu deinen Favoriten hinzugefügt. Es gibt keine Favoriten.")
                }) { Text("Zu Favoriten") }
            },
        )
    }

    if (showSort) {
        AlertDialog(
            onDismissRequest = { showSort = false },
            title = { Text("Sortierung wählen") },
            text = {
                Column {
                    SortMode.entries.forEach { mode ->
                        Text(
                            (if (mode == sortMode) "👉 " else "") + mode.title,
                            modifier = Modifier.fillMaxWidth().clickable {
                                showSort = false
                                if (mode == SortMode.ALPHABET) {
                                    showPremium = true
                                } else {
                                    sortMode = mode
                                }
                            }.padding(10.dp),
                        )
                    }
                }
            },
            confirmButton = {},
        )
    }

    if (showRate) RateDialog(onDone = { showRate = false })

    if (showPremium) {
        AlertDialog(
            onDismissRequest = { showPremium = false },
            title = { Text("⭐ BetterAndroid PREMIUM ⭐", fontFamily = Ugly) },
            text = {
                Text(
                    "Mit Premium erhältst du:\n" +
                        "• Alphabetische Sortierung\n" +
                        "• Icons, die sich nur noch manchmal drehen\n" +
                        "• Eine Uhr, die die Uhrzeit anzeigt\n\n" +
                        "Nur 49,99 € pro Woche*\n\n*zzgl. Seele"
                )
            },
            confirmButton = {
                Button(onClick = {
                    showPremium = false
                    toast(context, "Premium ist in deinem Land leider nicht verfügbar. In keinem Land.")
                }) { Text("JETZT KAUFEN") }
            },
            dismissButton = {
                TextButton(onClick = { showPremium = false }) {
                    Text("Nein, ich mag Leiden", fontSize = 9.sp)
                }
            },
        )
    }

    if (showEmergency) {
        AlertDialog(
            onDismissRequest = { showEmergency = false },
            title = { Text("🚨 Notausgang gefunden") },
            text = { Text("Du hast den geheimen Notausgang entdeckt. Hier kannst du einen anderen Launcher auswählen. Wir sind nicht beleidigt. (Doch.)") },
            confirmButton = {
                Button(onClick = { showEmergency = false; openHomeSettings(context) }) { Text("Standard-Launcher ändern") }
            },
            dismissButton = { TextButton(onClick = { showEmergency = false }) { Text("Ich bleibe") } },
        )
    }
}

@Composable
private fun UglyButton(text: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Text(
        text,
        color = NeonYellow,
        fontFamily = Ugly,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        modifier = modifier
            .border(3.dp, Color.Red, RoundedCornerShape(2.dp))
            .background(color)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

@Composable
private fun AppTile(app: AppInfo, icon: ImageBitmap, hue: State<Float>, modifier: Modifier, onClick: () -> Unit, onLongClick: () -> Unit) {
    val h = app.packageName.hashCode()
    val mirrored = h % 3 == 0
    Column(
        modifier
            .padding(3.dp)
            .rotate(app.tilt)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(icon, contentDescription = null, filterQuality = FilterQuality.None, modifier = Modifier.size((30 + abs(h % 5) * 7).dp))
        BasicText(
            app.label.spongeCase(),
            style = TextStyle(fontSize = (8 + (app.packageName.length % 6)).sp, fontFamily = listOf(Ugly, FontFamily.Serif, FontFamily.Monospace, FontFamily.SansSerif)[abs(h) % 4], fontWeight = FontWeight.Bold),
            maxLines = 1,
            // Komplementärfarbe zum Hintergrund: flimmert schön in den Augen.
            color = { Color.hsv((hue.value + 180f) % 360f, 1f, 1f) },
            modifier = Modifier
                .graphicsLayer { if (mirrored) scaleX = -1f }
                .basicMarquee(iterations = Int.MAX_VALUE),
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Uhr, die nie das gleiche Format zweimal hintereinander zeigt.
// ---------------------------------------------------------------------------------------------

@Composable
private fun WeirdClock() {
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) { now = LocalTime.now(); delay(1000) }
    }
    val mode = (now.toSecondOfDay() / 6) % 7
    val text = when (mode) {
        0 -> "${now.hour.toString(2)} : ${now.minute.toString(2)}"
        1 -> "${now.hour.toRoman()} : ${now.minute.toRoman()}"
        2 -> "${now.toSecondOfDay()} Sekunden seit Mitternacht"
        3 -> "Tag zu %.3f %% aufgebraucht".format(now.toSecondOfDay() / 864f)
        4 -> "0x%02X : 0x%02X".format(now.hour, now.minute)
        5 -> "Noch ${(86_400 - now.toSecondOfDay()) / 60} Minuten bis morgen"
        else -> "${now.hour.toMorse()} / ${now.minute.toMorse()}"
    }
    val label = listOf("binär", "römisch", "wissenschaftlich", "prozentual", "hexadezimal", "pessimistisch", "morse")[mode]
    Column(
        Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.15f)).padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Uhrzeit (ungefähr, $label):", fontSize = 10.sp)
        Text(text, fontSize = 26.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
        Text(
            "Heute ist wahrscheinlich ${LocalDate.now().dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.GERMAN)} · Akku: ¯\\_(ツ)_/¯ · Wetter: draußen",
            fontSize = 11.sp,
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Suche per Buchstaben-Slider. Eine Tastatur wäre zu einfach.
// ---------------------------------------------------------------------------------------------

private const val ALPHABET = FREQUENCY_ALPHABET

@Composable
private fun LetterSliderSearch(query: String, onQuery: (String) -> Unit) {
    val context = LocalContext.current
    var pos by remember { mutableFloatStateOf(0f) }
    val letter = ALPHABET[pos.toInt().coerceIn(0, ALPHABET.length - 1)]
    Column(Modifier.fillMaxWidth().background(Color.White.copy(alpha = 0.6f)).padding(horizontal = 8.dp, vertical = 2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Suche: " + (if (query.isEmpty()) "(leer)" else "„$query“"),
                Modifier.weight(1f), fontFamily = FontFamily.Monospace, fontSize = 13.sp,
            )
            Text(
                "[ ${if (letter == ' ') "␣" else letter} ]", fontSize = 22.sp, fontWeight = FontWeight.Black,
                color = Color.Red,
            )
        }
        Slider(
            value = pos,
            onValueChange = { pos = it },
            valueRange = 0f..(ALPHABET.length - 1).toFloat(),
            steps = ALPHABET.length - 2,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            UglyButton("+ Buchstabe", Color(0xFF008800)) {
                val typed = letter.lowercaseChar()
                val fixed = if (Random.nextFloat() < 0.2f) ALPHABET.random().lowercaseChar() else typed
                if (fixed != typed) toast(context, "Autokorrektur: „$typed“ → „$fixed“. Bitte, gern geschehen.")
                onQuery(query + fixed)
            }
            UglyButton("Alles löschen", Color(0xFF880000)) { onQuery("") }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Captcha mit Slider-Antwort.
// ---------------------------------------------------------------------------------------------

@Composable
private fun CaptchaDialog(onSolved: () -> Unit, onCancel: () -> Unit) {
    val context = LocalContext.current
    var a by remember { mutableIntStateOf(Random.nextInt(1, 15)) }
    var b by remember { mutableIntStateOf(Random.nextInt(1, 15)) }
    var answer by remember { mutableFloatStateOf(0f) }
    AlertDialog(
        onDismissRequest = { },
        title = { Text("🤖 Bist du ein Roboter?") },
        text = {
            Column {
                Text("Zu deiner Sicherheit: Was ist ${a.toRoman()} + $b?", fontSize = 18.sp)
                Text("(Ja, das erste ist römisch. Das ist Sicherheit.)", fontSize = 10.sp)
                Spacer(Modifier.height(12.dp))
                Text("Deine Antwort: ${answer.toInt()}", fontWeight = FontWeight.Bold)
                Slider(value = answer, onValueChange = { answer = it }, valueRange = 0f..40f, steps = 39)
            }
        },
        confirmButton = {
            Button(onClick = {
                if (answer.toInt() == a + b) {
                    toast(context, "Mensch erkannt. Glückwunsch zum Menschsein!")
                    onSolved()
                } else {
                    toast(context, "Roboter erkannt. Neue Aufgabe!")
                    a = Random.nextInt(1, 15); b = Random.nextInt(1, 15)
                }
            }) { Text("Prüfen") }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("Ich bin ein Roboter") } },
    )
}

// ---------------------------------------------------------------------------------------------
// Countdown vor dem Start, mit sehr großem Abbrechen-Knopf.
// ---------------------------------------------------------------------------------------------

@Composable
private fun CountdownOverlay(app: AppInfo, onLaunch: () -> Unit, onCancel: () -> Unit) {
    val steps = remember { listOf("3", "2", "1", "½", "¼", "⅛", "0,001") }
    var n by remember(app) { mutableIntStateOf(0) }
    LaunchedEffect(app) {
        while (n < steps.lastIndex) { delay(750); n++ }
        delay(400)
        onLaunch()
    }
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.85f)).clickable(indication = null, interactionSource = null) { },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(app.icon, null, Modifier.size(96.dp).rotate(n * 120f), filterQuality = FilterQuality.None)
            Text("„${app.label}“ startet in", color = Color.White, fontSize = 20.sp)
            Text(steps[n], color = NeonYellow, fontSize = 110.sp, fontWeight = FontWeight.Black, fontFamily = Ugly)
            Button(
                onClick = onCancel,
                modifier = Modifier.width(300.dp).height(140.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
            ) { Text("ABBRECHEN", fontSize = 34.sp, fontWeight = FontWeight.Black) }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Bewertungsdialog: Nur 5 Sterne sind korrekt.
// ---------------------------------------------------------------------------------------------

@Composable
private fun RateDialog(onDone: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = { },
        title = { Text("Gefällt dir BetterAndroid™?") },
        text = {
            Column {
                Text("Bitte bewerte uns! Es dauert nur 0,3 Sekunden deines Lebens.")
                Row(Modifier.padding(top = 12.dp)) {
                    (1..5).forEach { stars ->
                        Text(
                            "⭐", fontSize = 34.sp,
                            modifier = Modifier.clickable {
                                if (stars < 5) {
                                    toast(context, "$stars Sterne? Da hast du dich sicher verdrückt. Nochmal.")
                                } else {
                                    toast(context, "Danke! Wir fragen bald wieder. Sehr bald.")
                                    onDone()
                                }
                            },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDone) { Text("später", fontSize = 8.sp, color = Color.LightGray) }
        },
    )
}

// ---------------------------------------------------------------------------------------------
// Werbebanner: Das X weicht dreimal aus, dann darf man schließen. Kommt nach 20 s wieder.
// ---------------------------------------------------------------------------------------------

@Composable
private fun AdBanner() {
    var visible by remember { mutableStateOf(true) }
    var attempts by remember { mutableIntStateOf(0) }
    var xOffset by remember { mutableIntStateOf(0) }
    var ad by remember { mutableStateOf(ads.random()) }
    LaunchedEffect(visible) {
        if (!visible) {
            delay(20_000)
            ad = ads.random(); attempts = 0; xOffset = 0; visible = true
        }
    }
    if (!visible) return
    Box(Modifier.fillMaxWidth().height(64.dp).background(NeonYellow).border(4.dp, Color.Red)) {
        Text(
            ad, color = Color.Blue, fontWeight = FontWeight.Black, fontSize = 18.sp,
            modifier = Modifier.align(Alignment.CenterStart).basicMarquee(iterations = Int.MAX_VALUE, velocity = 120.dp),
        )
        Text(
            "✕", fontSize = 12.sp, color = Color.Gray,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-xOffset).dp)
                .size(18.dp)
                .background(Color.White, CircleShape)
                .clickable {
                    attempts++
                    if (attempts > 3) visible = false else xOffset = Random.nextInt(0, 280)
                },
            textAlign = TextAlign.Center,
        )
    }
}
