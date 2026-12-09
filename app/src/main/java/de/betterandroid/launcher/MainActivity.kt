package de.betterandroid.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableIntStateOf

class MainActivity : ComponentActivity() {

    /** Wird bei jedem Zurückkehren hochgezählt, damit wir jedes Mal "optimieren" können. */
    val resumeCount = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Annoy.init(this)
        setContent { BetterLauncher(resumeCount = resumeCount.intValue) }
    }

    override fun onResume() {
        super.onResume()
        resumeCount.intValue++
    }
}
