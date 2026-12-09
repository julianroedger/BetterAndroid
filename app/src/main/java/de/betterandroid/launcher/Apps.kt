package de.betterandroid.launcher

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

data class AppInfo(
    val label: String,
    val packageName: String,
    val activityName: String,
    val icon: ImageBitmap,
) {
    /** Stabile, aber völlig willkürliche Drehung pro App. */
    val tilt: Float get() = ((packageName.hashCode() % 41) - 20).toFloat()
}

fun loadApps(context: Context): List<AppInfo> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(intent, 0)
        .filter { it.activityInfo.packageName != context.packageName }
        .map {
            AppInfo(
                label = it.loadLabel(pm).toString(),
                packageName = it.activityInfo.packageName,
                activityName = it.activityInfo.name,
                icon = it.loadIcon(pm).toBitmap(14, 14).asImageBitmap(),
            )
        }
}

fun launchApp(context: Context, app: AppInfo) {
    val intent = Intent(Intent.ACTION_MAIN)
        .addCategory(Intent.CATEGORY_LAUNCHER)
        .setClassName(app.packageName, app.activityName)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
    context.startActivity(intent)
}

const val MAPS_PACKAGE = "com.google.android.apps.maps"

/** Die eine Ausnahme: Navi muss im Winter im Auto sofort gehen. */
fun openMaps(context: Context) {
    val intent = context.packageManager.getLaunchIntentForPackage(MAPS_PACKAGE)
        ?: Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q="))
    try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED))
    } catch (_: Exception) {
        android.widget.Toast.makeText(context, "Keine Karten-App gefunden.", android.widget.Toast.LENGTH_SHORT).show()
    }
}

fun String.typoglycemia(seed: Int): String {
    val rnd = kotlin.random.Random(seed xor hashCode())
    return split(" ").joinToString(" ") { w ->
        if (w.length <= 3) w else w.first() + w.substring(1, w.length - 1).toList().shuffled(rnd).joinToString("") + w.last()
    }
}

fun openAppInfo(context: Context, app: AppInfo) {
    context.startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${app.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}

fun openHomeSettings(context: Context) {
    val intent = Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

enum class SortMode(val title: String) {
    PACKAGE_LENGTH("Nach Länge des Paketnamens"),
    VOWELS("Nach Anzahl der Vokale"),
    SECOND_LAST("Nach vorletztem Buchstaben, rückwärts"),
    RANDOM_LIVE("Zufällig (live, alle 15 s)"),
    ALPHABET("Alphabetisch (Premium only)"),
}

fun List<AppInfo>.sortedBy(mode: SortMode): List<AppInfo> = when (mode) {
    SortMode.PACKAGE_LENGTH -> sortedBy { it.packageName.length }
    SortMode.VOWELS -> sortedBy { app -> app.label.count { it.lowercaseChar() in "aeiouäöü" } }
    SortMode.SECOND_LAST -> sortedByDescending { it.label.getOrNull(it.label.length - 2)?.lowercaseChar() ?: ' ' }
    SortMode.RANDOM_LIVE -> shuffled()
    SortMode.ALPHABET -> shuffled() // Premium nicht gekauft.
}

/** "Hallo Welt" -> "hAlLo wElT" */
fun String.spongeCase(): String =
    mapIndexed { i, c -> if (i % 2 == 0) c.lowercaseChar() else c.uppercaseChar() }.joinToString("")

fun Int.toRoman(): String {
    if (this == 0) return "NULLA"
    val values = listOf(50 to "L", 40 to "XL", 10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I")
    var n = this
    return buildString {
        for ((v, s) in values) while (n >= v) { append(s); n -= v }
    }
}
