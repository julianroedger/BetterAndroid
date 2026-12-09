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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shadow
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
            ) { Text("${remember { listOf("ALLE AKZEPTIEREN", "NICHT ALLE ABLEHNEN", "NICHT NICHT ALLE AKZEPTIEREN").random() }}", fontSize = 24.sp, fontWeight = FontWeight.Black) }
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
    val prefs = remember { context.getSharedPreferences("better", Context.MODE_PRIVATE) }

    var allApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var sortMode by remember { mutableStateOf(SortMode.PACKAGE_LENGTH) }
    var query by remember { mutableStateOf("") }
    var optimizing by remember { mutableStateOf(true) }
    var launches by remember { mutableIntStateOf(0) }
    var visitsToday by remember { mutableIntStateOf(0) }

    var confirmApp by remember { mutableStateOf<AppInfo?>(null) }
    var pickApp by remember { mutableStateOf<AppInfo?>(null) }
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

    // Bei jeder Rückkehr neu ausgewürfelt:
    val australia = resumeCount % 5 == 0                                   // alles auf dem Kopf
    val roulette = remember(resumeCount) { Random.nextInt(3) == 0 }       // Icons vom Nachbarn
    val columns = remember(resumeCount) { Random.nextInt(4, 8) }
    val scramble = remember(resumeCount) { Random.nextBoolean() }          // Bcuhstbaen vrstauecht
    val rtl = remember(resumeCount) { Random.nextBoolean() }               // Raster gespiegelt
    val pattern = remember(resumeCount) { Random.nextInt(3) }              // Streifen/Punkte/Schach
    var shown by remember(resumeCount) { mutableIntStateOf(12) }           // Seitenweise laden

    LaunchedEffect(resumeCount) { if (roulette) { delay(3_000); toast(context, "🎰 Icon-Roulette ist aktiv! Viel Glück.") } }
    val tilt = rememberTilt(onShake = {
        apps = apps.shuffled()
        toast(context, "Schütteln erkannt. Apps wurden neu gemischt. Gern geschehen.")
    })
    LaunchedEffect(australia) { if (australia) toast(context, "🇦🇺 Australien-Modus aktiviert. G'day!") }

    // Bei jedem Zurückkehren: App-Liste "optimieren" und Besuche zählen.
    LaunchedEffect(resumeCount) {
        val today = LocalDate.now().toString()
        val n = if (prefs.getString("day", "") == today) prefs.getInt("visits", 0) + 1 else 1
        prefs.edit().putString("day", today).putInt("visits", n).apply()
        visitsToday = n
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
    // Alle 9 Sekunden tauschen zwei sichtbare Apps heimlich die Plätze.
    LaunchedEffect(Unit) {
        while (true) {
            delay(9_000)
            val range = minOf(shown, apps.size)
            if (range > 1) {
                apps = apps.toMutableList().also { java.util.Collections.swap(it, Random.nextInt(range), Random.nextInt(range)) }
            }
        }
    }
    fun busy() = confirmApp != null || pickApp != null || captchaApp != null || countdownApp != null || adApp != null
    // Alle 75 Sekunden: Bewertung erbitten.
    LaunchedEffect(Unit) {
        while (true) {
            delay(75_000)
            if (!busy()) showRate = true
        }
    }
    // Newsletter: nach 40 s, dann alle 3 Minuten.
    LaunchedEffect(Unit) {
        delay(40_000)
        while (true) {
            if (!busy() && !showTutorial) showNewsletter = true
            delay(180_000)
        }
    }

    BackHandler { toast(context, backMessages.random()) }

    val visible = remember(apps, query) {
        if (query.isEmpty()) apps else apps.filter { it.label.contains(query, ignoreCase = true) }
    }
    val displayed = if (query.isEmpty()) visible.take(shown) else visible

    val transition = rememberInfiniteTransition(label = "rainbow")
    val hueState = transition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(8_000, easing = LinearEasing)), label = "hue",
    )
    // Langsam wanderndes Muster. Bewusst KEIN Flackern/Blitzen.
    val drift = transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5_000, easing = LinearEasing)), label = "drift",
    )
    val sway by transition.animateFloat(
        initialValue = -1.8f, targetValue = 1.8f,
        animationSpec = infiniteRepeatable(tween(4_300), RepeatMode.Reverse), label = "sway",
    )
    val wobble by transition.animateFloat(
        initialValue = -3f, targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "wobble",
    )

    fun proceed(app: AppInfo) {
        launches++
        when {
            launches % 3 == 0 -> captchaApp = app
            launches % 2 == 0 -> adApp = app
            else -> countdownApp = app
        }
    }

    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier.fillMaxSize()
            .drawBehind { drawEyeCancer(hueState.value, drift.value, pattern) }
            .systemBarsPadding()
            .graphicsLayer { rotationZ = sway + if (australia) 180f else 0f },
    ) {
        // Titelzeile mit verstecktem Notausgang (5x auf ™ tippen).
        Row(
            Modifier.fillMaxWidth().background(Color.Black).padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "BetterAndroid – Der Launcher, den niemand nicht nicht verlangt hat – Jetzt mit 30 % mehr Launcher – ",
                color = NeonGreen, fontFamily = Ugly, fontSize = 18.sp, style = ChromaStyle,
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

        WeirdClock(visitsToday)

        // Werkzeugleiste
        Row(Modifier.fillMaxWidth().padding(4.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            UglyButton("Sortierung: ???", Color.Blue) { showSort = true }
            UglyButton("⭐ PREMIUM ⭐", Color(0xFFFF8800), Modifier.rotate(wobble)) { showPremium = true }
        }

        LetterSliderSearch(query = query, onQuery = { query = it })

        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (optimizing) {
                Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    LinearProgressIndicator(color = Color.Black, modifier = Modifier.width(200.dp))
                    Text("App-Liste wird optimiert …", fontFamily = Ugly, fontSize = 22.sp)
                    Text("(Das passiert jedes Mal. Zu deinem Schutz.)", fontSize = 10.sp)
                }
            } else {
                CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        reverseLayout = true,
                        modifier = Modifier.fillMaxSize().padding(4.dp)
                            .graphicsLayer { translationX = tilt.value * 18.dp.toPx() },
                    ) {
                        itemsIndexed(displayed, key = { _, it -> it.packageName + it.activityName }) { index, app ->
                            AppTile(
                                app = app,
                                icon = if (roulette && displayed.size > 1) displayed[(index + 1) % displayed.size].icon else app.icon,
                                label = if (scramble) app.label.typoglycemia(resumeCount) else app.label,
                                hue = hueState,
                                modifier = Modifier.animateItem(),
                                onClick = {
                                    when {
                                        // Die eine Ausnahme: Karten öffnen sofort. Fürs Auto.
                                        app.packageName == MAPS_PACKAGE -> launchApp(context, app)
                                        Random.nextFloat() < 0.33f -> {
                                            toast(context, dodgeMessages.random())
                                            apps = apps.toMutableList().apply {
                                                remove(app); add(Random.nextInt(minOf(size, shown) + 1), app)
                                            }
                                        }
                                        else -> confirmApp = app
                                    }
                                },
                                onLongClick = { menuApp = app },
                            )
                        }
                    }
                }
                if (displayed.isEmpty()) {
                    Text(
                        "Keine Apps gefunden. Vielleicht hast du keine?",
                        Modifier.align(Alignment.Center), fontFamily = Ugly, fontSize = 20.sp,
                    )
                }
            }
        }

        if (!optimizing && query.isEmpty() && shown < visible.size) {
            Row(Modifier.fillMaxWidth().padding(2.dp), horizontalArrangement = Arrangement.Center) {
                UglyButton("Mehr Apps laden (${minOf(shown, visible.size)} von ${visible.size} nicht nicht angezeigt)", Color(0xFF660066)) {
                    if (Random.nextFloat() < 0.2f) {
                        toast(context, "Laden fehlgeschlagen. Bitte nicht nicht erneut versuchen.")
                    } else {
                        shown += Random.nextInt(3, 10)
                    }
                }
            }
        }

        AdBanner()
    }
    Klammi()
    }

    // ---- Dialoge (alle im selben Fenster, damit der Notausgang immer greift) ----------------

    confirmApp?.let { app ->
        androidx.compose.runtime.key(app.packageName + app.activityName) {
            TrickDialog(
                title = listOf("Sicherheitsabfrage", "Sicherheitsabfrage (nicht nicht wichtig)", "Kurze Frage", "Lies genau").random(),
                phrases = openPhrases(app.label),
                onDo = {
                    confirmApp = null
                    if (allApps.size >= 3 && Random.nextBoolean()) pickApp = app else proceed(app)
                },
                onDont = { confirmApp = null; toast(context, "Okay, dann eben nicht. Hast du ja so gesagt.") },
            )
        }
    }

    pickApp?.let { app ->
        val options = remember(app) {
            (allApps.filter { it.packageName != app.packageName }.shuffled().take(2) + app).shuffled()
        }
        val spins = remember(app) { List(3) { Random.nextInt(-40, 40).toFloat() } }
        UglyDialog("Kurze Rückfrage") {
            Text("Welche App wolltest du nochmal öffnen? Beschriftungen kosten leider extra.", fontSize = 16.sp)
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                options.forEachIndexed { i, o ->
                    Image(
                        o.icon, null, filterQuality = FilterQuality.None,
                        modifier = Modifier.size(64.dp).rotate(spins[i]).clickable {
                            pickApp = null
                            if (o.packageName == app.packageName && o.activityName == app.activityName) {
                                proceed(app)
                            } else {
                                toast(context, "Du hast gewählt. Falsch, aber gewählt. Viel Spaß mit „${o.label}“.")
                                launchApp(context, o)
                            }
                        },
                    )
                }
            }
        }
    }

    captchaApp?.let { app ->
        CaptchaDialog(
            app = app,
            onSolved = { captchaApp = null; if (launches % 2 == 0) adApp = app else countdownApp = app },
            onCancel = { captchaApp = null },
        )
    }

    adApp?.let { app ->
        InterstitialAd(onClose = { adApp = null; countdownApp = app })
    }

    if (showTutorial && !optimizing) Tutorial(onDone = { showTutorial = false })

    if (showNewsletter) {
        TrickDialog(
            title = "📬 Newsletter!",
            phrases = newsletterPhrases,
            onDo = { showNewsletter = false; toast(context, "Du hast dich erfolgreich für 0 Newsletter angemeldet.") },
            onDont = { showNewsletter = false; toast(context, "Schade. Wir sind enttäuscht von dir.") },
        )
    }

    countdownApp?.let { app ->
        CountdownOverlay(
            app = app,
            onLaunch = { countdownApp = null; toast(context, "Starte ${app.label}. Gute Wahl. Wahrscheinlich."); launchApp(context, app) },
            onCancel = { countdownApp = null; toast(context, "Abgebrochen. War eh keine gute App.") },
        )
    }

    menuApp?.let { app ->
        UglyDialog(app.label.reversed()) {
            Text("Was möchtest du mit dieser App nicht nicht tun? Bitte wähle weise.")
            Spacer(Modifier.height(12.dp))
            DialogButton("App-Info (langweilig)", Color.Gray) { menuApp = null; openAppInfo(context, app) }
            DialogButton("Zu Favoriten", Color(0xFFFF8800)) {
                menuApp = null; toast(context, "${app.label} wurde zu deinen Favoriten hinzugefügt. Es gibt keine Favoriten.")
            }
            DialogButton("doch nichts", Color.Gray, small = true) { menuApp = null }
        }
    }

    if (showSort) {
        UglyDialog("Sortierung wählen") {
            SortMode.entries.forEach { mode ->
                Text(
                    (if (mode == sortMode) "👉 " else "") + mode.title,
                    modifier = Modifier.fillMaxWidth().clickable {
                        showSort = false
                        if (mode == SortMode.ALPHABET) showPremium = true else sortMode = mode
                    }.padding(10.dp),
                )
            }
            DialogButton("Sortierung nicht ändern", Color.Gray, small = true) { showSort = false }
        }
    }

    if (showRate) RateDialog(onDone = { showRate = false })

    if (showPremium) {
        UglyDialog("⭐ BetterAndroid PREMIUM ⭐") {
            Text(
                "Mit Premium erhältst du:\n" +
                    "• Alphabetische Sortierung\n" +
                    "• Icons, die sich nur noch manchmal drehen\n" +
                    "• Eine Uhr, die die Uhrzeit anzeigt\n" +
                    "• Fragen ohne Verneinung (nicht nicht garantiert)\n\n" +
                    "Nur 49,99 € pro Woche*\n\n*zzgl. Seele"
            )
            Spacer(Modifier.height(12.dp))
            DialogButton("JETZT KAUFEN", Color(0xFF00AA00)) {
                showPremium = false
                toast(context, "Premium ist in deinem Land leider nicht verfügbar. In keinem Land.")
            }
            DialogButton("Nein, ich mag Leiden", Color.Gray, small = true) { showPremium = false }
        }
    }

    if (showEmergency) {
        // Der Notausgang bleibt ehrlich: keine Verneinungen, keine Tricks.
        UglyDialog("🚨 Notausgang gefunden") {
            Text("Hier kannst du einen anderen Launcher wählen. Wir sind nicht beleidigt. (Doch.)\n\nSchneller geht's überall: drei Finger eine Sekunde lang auf den Bildschirm.")
            Spacer(Modifier.height(12.dp))
            DialogButton("Standard-Launcher ändern", Color(0xFFDD0000)) { showEmergency = false; openHomeSettings(context) }
            DialogButton("Ich bleibe", Color.Gray) { showEmergency = false }
        }
    }
}

/** Regenbogen plus langsam wanderndes Muster in der Komplementärfarbe. Kein Blitzen. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawEyeCancer(hue: Float, drift: Float, pattern: Int) {
    drawRect(Color.hsv(hue, 0.7f, 1f))
    val c = Color.hsv((hue + 180f) % 360f, 1f, 1f, 0.35f)
    val s = 48.dp.toPx()
    when (pattern) {
        0 -> { // diagonale Streifen
            var x = -size.height - 2 * s + drift * 2 * s
            while (x < size.width + 2 * s) {
                drawLine(c, Offset(x, 0f), Offset(x + size.height, size.height), strokeWidth = s * 0.7f)
                x += 2 * s
            }
        }
        1 -> { // Punkte
            var y = -s + drift * s
            var row = 0
            while (y < size.height + s) {
                var x = if (row % 2 == 0) 0f else s / 2
                while (x < size.width + s) { drawCircle(c, s * 0.3f, Offset(x, y)); x += s }
                y += s; row++
            }
        }
        else -> { // Schachbrett
            val shift = drift * 2 * s
            var y = 0f
            var row = 0
            while (y < size.height) {
                var x = -2 * s + shift + if (row % 2 == 0) 0f else s
                while (x < size.width) { drawRect(c, Offset(x, y), Size(s, s)); x += 2 * s }
                y += s; row++
            }
        }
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
private fun AppTile(app: AppInfo, icon: ImageBitmap, label: String, hue: State<Float>, modifier: Modifier, onClick: () -> Unit, onLongClick: () -> Unit) {
    val h = app.packageName.hashCode()
    val mirrored = h % 3 == 0
    Column(
        modifier
            .padding(3.dp)
            .rotate(app.tilt)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick, hapticFeedbackEnabled = false)
            .padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(icon, contentDescription = null, filterQuality = FilterQuality.None, modifier = Modifier.size((30 + abs(h % 5) * 7).dp))
        BasicText(
            label.spongeCase(),
            style = TextStyle(
                fontSize = (8 + (app.packageName.length % 6)).sp,
                fontFamily = listOf(Ugly, FontFamily.Serif, FontFamily.Monospace, FontFamily.SansSerif)[abs(h) % 4],
                fontWeight = FontWeight.Bold,
                shadow = Shadow(Color.Black, Offset(3f, 3f), 0f),
            ),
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
// Uhr, die nie das gleiche Format zweimal hintereinander zeigt. Jetzt mit Schuldgefühlen.
// ---------------------------------------------------------------------------------------------

private fun guilt(n: Int): String = when {
    n < 5 -> "Heute erst $n× hier. Noch ist nicht alles verloren."
    n < 15 -> "Heute schon $n× hier. Das Buch neben dir weint leise."
    n < 30 -> "Heute schon $n× hier. Draußen gibt es übrigens Himmel."
    n < 60 -> "Heute schon $n× hier. Dein Daumen hat Urlaub beantragt."
    else -> "Heute schon $n× hier. Wir machen uns nicht keine Sorgen."
}

@Composable
private fun WeirdClock(visitsToday: Int) {
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) { now = LocalTime.now(); delay(1000) }
    }
    val mode = (now.toSecondOfDay() / 6) % 9
    val text = when (mode) {
        0 -> "${now.hour.toString(2)} : ${now.minute.toString(2)}"
        1 -> "${now.hour.toRoman()} : ${now.minute.toRoman()}"
        2 -> "${now.toSecondOfDay()} Sekunden seit Mitternacht"
        3 -> "Tag zu %.3f %% aufgebraucht".format(now.toSecondOfDay() / 864f)
        4 -> "0x%02X : 0x%02X".format(now.hour, now.minute)
        5 -> "Noch ${(86_400 - now.toSecondOfDay()) / 60} Minuten bis morgen"
        6 -> "${now.hour.toMorse()} / ${now.minute.toMorse()}"
        7 -> "${System.currentTimeMillis() / 1000} (Unix)"
        else -> "nicht nicht ${(now.hour + 11) % 24}:${"%02d".format(now.minute)} minus 11 Stunden"
    }
    val label = listOf("binär", "römisch", "wissenschaftlich", "prozentual", "hexadezimal", "pessimistisch", "morse", "für Nerds", "rechne selbst")[mode]
    Column(
        Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.15f)).padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Uhrzeit (ungefähr, $label):", fontSize = 10.sp)
        Text(
            text, fontSize = 26.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace,
            color = Color.Red, style = TextStyle(shadow = Shadow(Color.Cyan, Offset(7f, 0f), 0f)),
        )
        Text(
            "Heute ist wahrscheinlich ${LocalDate.now().dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.GERMAN)} · Akku: ¯\\_(ツ)_/¯ · Wetter: draußen",
            fontSize = 11.sp,
        )
        if (visitsToday > 0) Text(guilt(visitsToday), fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = Ugly)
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
// Captcha mit Slider-Antwort. Jetzt in mehreren Geschmacksrichtungen.
// ---------------------------------------------------------------------------------------------

private class Captcha(val question: String, val hint: String, val check: (Int) -> Boolean)

private fun newCaptcha(app: AppInfo): Captcha {
    val a = Random.nextInt(1, 15)
    val b = Random.nextInt(1, 15)
    val n = Random.nextInt(3, 38)
    val len = app.label.length
    return when (Random.nextInt(if (len in 1..40) 5 else 4)) {
        0 -> Captcha("Was ist ${a.toRoman()} + $b?", "(Ja, das erste ist römisch. Das ist Sicherheit.)") { it == a + b }
        1 -> Captcha("Stelle die Zahl ein, die nicht nicht $n ist.", "(Lies genau.)") { it == n }
        2 -> Captcha("Stelle eine Zahl ein, die nicht $n ist.", "(Irgendeine. Wirklich.)") { it != n }
        3 -> Captcha("Stelle $n ein.", "(Ohne Trick. Oder?)") { it == n }
        else -> Captcha("Wie viele Zeichen hat „${app.label}“?", "(Leerzeichen zählen. Natürlich.)") { it == len }
    }
}

@Composable
private fun CaptchaDialog(app: AppInfo, onSolved: () -> Unit, onCancel: () -> Unit) {
    val context = LocalContext.current
    var captcha by remember { mutableStateOf(newCaptcha(app)) }
    var answer by remember { mutableFloatStateOf(0f) }
    UglyDialog("🤖 Bist du nicht kein Roboter?") {
        Text("Zu deiner Sicherheit: ${captcha.question}", fontSize = 18.sp)
        Text(captcha.hint, fontSize = 10.sp)
        Spacer(Modifier.height(12.dp))
        Text("Deine Antwort: ${answer.toInt()}", fontWeight = FontWeight.Bold)
        Slider(value = answer, onValueChange = { answer = it }, valueRange = 0f..40f, steps = 39)
        DialogButton("Prüfen", Color(0xFF0000CC)) {
            if (captcha.check(answer.toInt())) {
                toast(context, "Mensch erkannt. Glückwunsch zum Menschsein!")
                onSolved()
            } else {
                toast(context, "Roboter erkannt. Neue Aufgabe!")
                captcha = newCaptcha(app)
            }
        }
        DialogButton("Ich bin ein Roboter", Color.Gray, small = true, onClick = onCancel)
    }
}

// ---------------------------------------------------------------------------------------------
// Countdown vor dem Start, mit sehr großem Knopf, der manchmal nicht abbricht.
// ---------------------------------------------------------------------------------------------

private val countdowns = listOf(
    listOf("3", "2", "1", "½", "¼", "⅛", "0,001"),
    listOf("III", "II", "I", "NULLA"),
    listOf("10", "9", "8", "3", "2", "1"),
    listOf("3", "2", "2,5", "1", "0", "-1"),
)

/** Knopftext und ob er wirklich abbricht. */
private val abortLabels = listOf(
    "ABBRECHEN" to true, "NICHT ABBRECHEN" to false, "NICHT NICHT ABBRECHEN" to true,
    "WEITER WARTEN" to false, "STOPP" to true, "NICHT STOPPEN" to false,
)

@Composable
private fun CountdownOverlay(app: AppInfo, onLaunch: () -> Unit, onCancel: () -> Unit) {
    val context = LocalContext.current
    val steps = remember(app) { countdowns.random() }
    val tick = remember(app) { Random.nextLong(550, 950) }
    val (abortText, aborts) = remember(app) { abortLabels.random() }
    val color = remember(app) { listOf(Color.Red, Color(0xFF00AA00), Color.Blue).random() }
    var n by remember(app) { mutableIntStateOf(0) }
    LaunchedEffect(app) {
        while (n < steps.lastIndex) { delay(tick); n++ }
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
            Text(steps[n], color = NeonYellow, fontSize = 100.sp, fontWeight = FontWeight.Black, fontFamily = Ugly, style = ChromaStyle)
            Button(
                onClick = { if (aborts) onCancel() else toast(context, "Wird nicht abgebrochen. Steht ja drauf.") },
                modifier = Modifier.width(300.dp).height(140.dp),
                colors = ButtonDefaults.buttonColors(containerColor = color),
            ) { Text(abortText, fontSize = 28.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center) }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Bewertungsdialog: Nur die "richtige" Sternzahl zählt. Welche das ist, steht in der Frage.
// ---------------------------------------------------------------------------------------------

@Composable
private fun RateDialog(onDone: () -> Unit) {
    val context = LocalContext.current
    val negated = remember { Random.nextBoolean() }
    val wanted = if (negated) 1 else 5
    UglyDialog(if (negated) "Wie sehr gefällt dir BetterAndroid™ nicht?" else "Wie sehr gefällt dir BetterAndroid™?") {
        Text(
            if (negated) "1 Stern = gefällt mir nicht nicht. 5 Sterne = gefällt mir nicht."
            else "Bitte bewerte uns! Es dauert nur 0,3 Sekunden deines Lebens."
        )
        Row(Modifier.padding(top = 12.dp)) {
            (1..5).forEach { stars ->
                Text(
                    "⭐", fontSize = 34.sp,
                    modifier = Modifier.clickable {
                        if (stars != wanted) {
                            toast(context, "$stars Sterne? Da hast du dich sicher verdrückt. Nochmal.")
                        } else {
                            toast(context, "Danke! Wir fragen bald wieder. Sehr bald.")
                            onDone()
                        }
                    },
                )
            }
        }
        DialogButton("später", Color.Gray, small = true, onClick = onDone)
    }
}

// ---------------------------------------------------------------------------------------------
// Werbebanner: Das X sitzt jedes Mal woanders und weicht dreimal aus. Kommt nach 20 s wieder.
// ---------------------------------------------------------------------------------------------

@Composable
private fun AdBanner() {
    var visible by remember { mutableStateOf(true) }
    var attempts by remember { mutableIntStateOf(0) }
    var corner by remember { mutableStateOf(Alignment.TopEnd) }
    var xOffset by remember { mutableIntStateOf(0) }
    var ad by remember { mutableStateOf(ads.random()) }
    LaunchedEffect(visible) {
        if (!visible) {
            delay(20_000)
            ad = ads.random(); attempts = 0; xOffset = Random.nextInt(0, 200)
            corner = listOf(Alignment.TopEnd, Alignment.TopStart, Alignment.BottomEnd, Alignment.BottomStart, Alignment.CenterEnd).random()
            visible = true
        }
    }
    if (!visible) return
    Box(Modifier.fillMaxWidth().height(64.dp).background(NeonYellow).border(4.dp, Color.Red)) {
        Text(
            ad, color = Color.Blue, fontWeight = FontWeight.Black, fontSize = 18.sp,
            modifier = Modifier.align(Alignment.CenterStart).basicMarquee(iterations = Int.MAX_VALUE, velocity = 120.dp),
        )
        val start = corner == Alignment.TopStart || corner == Alignment.BottomStart
        Text(
            "✕", fontSize = 12.sp, color = Color.Gray,
            modifier = Modifier
                .align(corner)
                .offset(x = (if (start) xOffset else -xOffset).dp)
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
