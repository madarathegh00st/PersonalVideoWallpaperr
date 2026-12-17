package com.personal.videowallpaper

import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.VideoView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var preview: VideoView
    private lateinit var status: TextView
    private var selectedUri: Uri? = null
    private var loopEnabled = true

    private val prefs by lazy {
        getSharedPreferences(VideoWallpaperService.PREFS, MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            gravity = Gravity.CENTER_HORIZONTAL
        }

        val heading = TextView(this).apply {
            text = "Personal Video Wallpaper"
            textSize = 23f
            setTextColor(0xFF17233C.toInt())
            gravity = Gravity.CENTER
        }
        root.addView(heading, match(WRAP, 60))

        status = TextView(this).apply {
            text = "पहले अपनी वीडियो चुनें"
            textSize = 15f
            gravity = Gravity.CENTER
        }
        root.addView(status, match(WRAP, 48))

        preview = VideoView(this)
        root.addView(preview, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        addButton(root, "Select Video") { chooseVideo() }
        addButton(root, "Preview") { playPreview() }
        addButton(root, "Loop: ON") {
            loopEnabled = !loopEnabled
            (it as Button).text = if (loopEnabled) "Loop: ON" else "Loop: OFF"
            prefs.edit().putBoolean(VideoWallpaperService.LOOP_KEY, loopEnabled).apply()
        }
        addButton(root, "Set Live Wallpaper") { setLiveWallpaper() }
        addButton(root, "Stop / Change Wallpaper") { openWallpaperPicker() }

        val note = TextView(this).apply {
            text = "नोट: Android की सिस्टम स्क्रीन पर जाकर Apply करना होगा।"
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(4, 12, 4, 0)
        }
        root.addView(note, match(WRAP, WRAP))
        setContentView(root)

        selectedUri = prefs.getString(VideoWallpaperService.URI_KEY, null)?.let(Uri::parse)
        loopEnabled = prefs.getBoolean(VideoWallpaperService.LOOP_KEY, true)
        if (selectedUri != null) status.text = "वीडियो चुनी गई है"
        (root.getChildAt(5) as Button).text = if (loopEnabled) "Loop: ON" else "Loop: OFF"
    }

    private fun chooseVideo() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "video/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, REQUEST_VIDEO)
    }

    @Deprecated("Handled for compatibility with Android document picker")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_VIDEO && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
                // Some document providers grant only temporary access.
            }
            selectedUri = uri
            prefs.edit().putString(VideoWallpaperService.URI_KEY, uri.toString()).apply()
            status.text = "वीडियो चुनी गई है ✓"
            preview.setVideoURI(uri)
            preview.seekTo(1)
        }
    }

    private fun playPreview() {
        val uri = selectedUri
        if (uri == null) {
            toast("पहले Select Video दबाएँ")
            return
        }
        preview.setVideoURI(uri)
        preview.setOnPreparedListener { player ->
            player.isLooping = loopEnabled
            player.setVolume(0f, 0f)
            preview.start()
        }
    }

    private fun setLiveWallpaper() {
        if (selectedUri == null) {
            toast("पहले वीडियो चुनें")
            return
        }
        val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(
                WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                ComponentName(this@MainActivity, VideoWallpaperService::class.java)
            )
        }
        try {
            startActivity(intent)
        } catch (_: Exception) {
            startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER))
        }
    }

    private fun openWallpaperPicker() {
        try {
            startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER))
        } catch (_: Exception) {
            toast("Wallpaper settings फोन की Settings से खोलें")
        }
    }

    private fun addButton(parent: LinearLayout, label: String, action: (Button) -> Unit) {
        val button = Button(this).apply {
            text = label
            textSize = 15f
            isAllCaps = false
            setOnClickListener { action(this) }
        }
        parent.addView(button, match(WRAP, 56))
    }

    private fun match(width: Int, height: Int) =
        LinearLayout.LayoutParams(
            if (width == WRAP) ViewGroup.LayoutParams.MATCH_PARENT else width,
            if (height == WRAP) ViewGroup.LayoutParams.WRAP_CONTENT else height
        )

    private fun toast(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    companion object {
        private const val REQUEST_VIDEO = 101
        private const val WRAP = -1
    }
}
