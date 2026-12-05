package com.rabolista.kiddiexylophone

import android.app.Application
import com.rabolista.kiddiexylophone.audio.ToneEngine

class KiddieXylophoneApp : Application() {
    val tones: ToneEngine by lazy { ToneEngine(this) }
}
