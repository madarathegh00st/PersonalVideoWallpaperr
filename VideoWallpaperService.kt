package com.personal.videowallpaper

import android.service.wallpaper.WallpaperService
import android.media.MediaPlayer
import android.net.Uri
import android.view.SurfaceHolder

class VideoWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = VideoEngine()

    inner class VideoEngine : Engine(), SurfaceHolder.Callback {
        private var player: MediaPlayer? = null
        private var visibleNow = false
        private var surfaceReady = false

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            surfaceHolder.addCallback(this)
            setTouchEventsEnabled(false)
        }

        override fun onVisibilityChanged(visible: Boolean) {
            visibleNow = visible
            if (visible) startVideoIfReady() else releasePlayer()
        }

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            surfaceReady = true
            startVideoIfReady()
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            if (visibleNow) startVideoIfReady()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            surfaceReady = false
            releasePlayer()
        }

        override fun onDestroy() {
            releasePlayer()
            surfaceHolder.removeCallback(this)
            super.onDestroy()
        }

        private fun startVideoIfReady() {
            if (!visibleNow || !surfaceReady || player != null) return
            val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
            val uriText = prefs.getString(URI_KEY, null) ?: return
            val uri = Uri.parse(uriText)

            try {
                val media = MediaPlayer()
                player = media
                media.setDataSource(applicationContext, uri)
                media.setSurface(surfaceHolder.surface)
                media.isLooping = prefs.getBoolean(LOOP_KEY, true)
                media.setVolume(0f, 0f)
                media.setOnPreparedListener {
                    if (visibleNow && surfaceReady && player === media) {
                        try { media.start() } catch (_: IllegalStateException) { releasePlayer() }
                    } else {
                        releasePlayer()
                    }
                }
                media.setOnErrorListener { _, _, _ ->
                    releasePlayer()
                    true
                }
                media.prepareAsync()
            } catch (_: Exception) {
                releasePlayer()
            }
        }

        private fun releasePlayer() {
            val old = player
            player = null
            try { old?.setOnPreparedListener(null) } catch (_: Exception) {}
            try { old?.setOnErrorListener(null) } catch (_: Exception) {}
            try { old?.stop() } catch (_: Exception) {}
            try { old?.reset() } catch (_: Exception) {}
            try { old?.release() } catch (_: Exception) {}
        }
    }

    companion object {
        const val PREFS = "video_wallpaper_prefs"
        const val URI_KEY = "selected_video_uri"
        const val LOOP_KEY = "loop_enabled"
    }
}
