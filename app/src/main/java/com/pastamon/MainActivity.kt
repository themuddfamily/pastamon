package com.pastamon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.pastamon.engine.audio.AudioEngine
import com.pastamon.engine.audio.MusicTrack
import com.pastamon.presentation.navigation.PastamonNavGraph
import com.pastamon.presentation.theme.PastamonTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var audioEngine: AudioEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBars()
        setContent {
            PastamonTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PastamonNavGraph()
                }
            }
        }
        audioEngine.playMusic(MusicTrack.TITLE_THEME)
    }

    override fun onResume() {
        super.onResume()
        audioEngine.resumeMusic()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        // The system temporarily restores the bars when focus is lost (e.g.
        // after a swipe or a dialog); re-hide them once we're focused again so
        // the game stays full-screen.
        if (hasFocus) hideSystemBars()
    }

    /**
     * Hides the status and navigation bars so the game uses the full screen.
     * The bars can still be revealed with a swipe from the edge and slide back
     * away on their own (transient), keeping the top of the UI unobstructed.
     */
    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun onPause() {
        audioEngine.pauseMusic()
        super.onPause()
    }
}
