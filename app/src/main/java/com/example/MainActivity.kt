package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BrightnessMode
import com.example.ui.navigation.BeeMusicApp
import com.example.ui.theme.BeeMusicTheme
import com.example.ui.viewmodel.BeeMusicViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: BeeMusicViewModel by viewModels()

  private val permissionLauncher = registerForActivityResult(
    ActivityResultContracts.RequestMultiplePermissions()
  ) { grants ->
    val audioPerm = requiredAudioPermission()
    val audioGranted = grants[audioPerm] == true || hasAudioPermission()
    viewModel.onPermissionResult(audioGranted)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    if (hasAudioPermission()) {
      viewModel.onPermissionResult(true)
    }

    setContent {
      val state by viewModel.uiState.collectAsStateWithLifecycle()
      val systemDark = isSystemInDarkTheme()
      val effectiveDark = if (state.settings.themeId.supportsBrightness) {
        when (state.settings.brightnessMode) {
          BrightnessMode.SYSTEM -> systemDark
          BrightnessMode.LIGHT -> false
          BrightnessMode.DARK -> true
        }
      } else {
        false
      }

      DisposableEffect(effectiveDark) {
        enableEdgeToEdge(
          statusBarStyle = if (effectiveDark) {
            SystemBarStyle.dark(Color.TRANSPARENT)
          } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
          },
          navigationBarStyle = if (effectiveDark) {
            SystemBarStyle.dark(Color.TRANSPARENT)
          } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
          }
        )
        onDispose {}
      }

      BeeMusicTheme(
        settings = state.settings,
        albumTint = state.albumTint
      ) {
        BeeMusicApp(
          viewModel = viewModel,
          onRequestAudioPermission = { requestRequiredPermissions() }
        )
      }
    }
  }

  override fun onResume() {
    super.onResume()
    viewModel.refreshVolume()
  }

  private fun requiredAudioPermission(): String {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      Manifest.permission.READ_MEDIA_AUDIO
    } else {
      Manifest.permission.READ_EXTERNAL_STORAGE
    }
  }

  private fun hasAudioPermission(): Boolean {
    return ContextCompat.checkSelfPermission(this, requiredAudioPermission()) ==
      PackageManager.PERMISSION_GRANTED
  }

  private fun requestRequiredPermissions() {
    val perms = buildList {
      add(requiredAudioPermission())
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        add(Manifest.permission.POST_NOTIFICATIONS)
      }
    }.toTypedArray()
    permissionLauncher.launch(perms)
  }
}
