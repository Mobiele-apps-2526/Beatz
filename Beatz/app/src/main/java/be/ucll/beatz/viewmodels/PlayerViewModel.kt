package be.ucll.beatz.viewmodels

import android.content.Context
import be.ucll.beatz.repositories.PlaybackManager

class PlayerViewModel {

    fun initializePlayback(context: Context) {
        PlaybackManager.initialize(context)
    }
}