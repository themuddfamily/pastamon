package com.pastamon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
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

    override fun onPause() {
        audioEngine.pauseMusic()
        super.onPause()
    }
}
