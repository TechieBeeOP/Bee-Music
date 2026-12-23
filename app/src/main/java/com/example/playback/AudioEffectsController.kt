package com.example.playback

import android.content.Context
import android.content.Intent
import android.media.audiofx.AudioEffect
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.PresetReverb
import android.media.audiofx.Virtualizer
import com.example.data.model.EqSettings

class AudioEffectsController {
  private var boundSessionId: Int = 0
  private var equalizer: Equalizer? = null
  private var bassBoost: BassBoost? = null
  private var virtualizer: Virtualizer? = null
  private var presetReverb: PresetReverb? = null

  fun attachSession(audioSessionId: Int, currentSettings: EqSettings) {
    if (audioSessionId <= 0 || audioSessionId == boundSessionId) return
    release()
    boundSessionId = audioSessionId
    runCatching { equalizer = Equalizer(0, audioSessionId) }
    runCatching { bassBoost = BassBoost(0, audioSessionId) }
    runCatching { virtualizer = Virtualizer(0, audioSessionId) }
    runCatching { presetReverb = PresetReverb(0, audioSessionId) }
    applySettings(currentSettings)
  }

  fun applySettings(settings: EqSettings) {
    runCatching {
      equalizer?.let { eq ->
        eq.enabled = settings.enabled
        val bands = eq.numberOfBands.toInt()
        val range = eq.bandLevelRange
        val minMb = range.getOrElse(0) { -1200 }.toInt()
        val maxMb = range.getOrElse(1) { 1200 }.toInt()
        for (i in 0 until bands) {
          val dbIndex = ((i.toFloat() / bands.coerceAtLeast(1)) * settings.bandLevelsDb.size)
            .toInt()
            .coerceIn(0, settings.bandLevelsDb.lastIndex)
          val targetMb = (settings.bandLevelsDb[dbIndex] * 100).coerceIn(minMb, maxMb)
          eq.setBandLevel(i.toShort(), targetMb.toShort())
        }
      }
    }
    runCatching {
      bassBoost?.let { bb ->
        bb.enabled = settings.enabled && settings.bassBoostPercent > 0
        if (bb.strengthSupported) {
          bb.setStrength((settings.bassBoostPercent * 10).coerceIn(0, 1000).toShort())
        }
      }
    }
    runCatching {
      virtualizer?.let { vz ->
        vz.enabled = settings.enabled && settings.virtualizerPercent > 0
        if (vz.strengthSupported) {
          vz.setStrength((settings.virtualizerPercent * 10).coerceIn(0, 1000).toShort())
        }
      }
    }
    runCatching {
      presetReverb?.let { rv ->
        rv.enabled = settings.enabled && settings.reverb.androidPreset != 0.toShort()
        rv.preset = settings.reverb.androidPreset
      }
    }
  }

  fun isHardwareAvailable(): Boolean = equalizer != null

  fun release() {
    runCatching { equalizer?.release() }
    runCatching { bassBoost?.release() }
    runCatching { virtualizer?.release() }
    runCatching { presetReverb?.release() }
    equalizer = null
    bassBoost = null
    virtualizer = null
    presetReverb = null
    boundSessionId = 0
  }

  companion object {
    fun launchSystemAudioEffects(context: Context, audioSessionId: Int): Boolean {
      val intent = Intent(AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL).apply {
        putExtra(AudioEffect.EXTRA_AUDIO_SESSION, audioSessionId)
        putExtra(AudioEffect.EXTRA_PACKAGE_NAME, context.packageName)
        putExtra(AudioEffect.EXTRA_CONTENT_TYPE, AudioEffect.CONTENT_TYPE_MUSIC)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      return runCatching {
        context.startActivity(intent)
        true
      }.getOrDefault(false)
    }
  }
}
