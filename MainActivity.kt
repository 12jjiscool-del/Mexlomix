package com.slimrgt.mexlomix

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {
    private val sounds = mutableListOf<SoundItem>()
    private lateinit var list: LinearLayout
    private val prefs by lazy { getSharedPreferences("mexlomix", MODE_PRIVATE) }
    private val pickAudio = 41

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
        loadSounds()
        buildUi()
    }

    private fun buildUi() {
        val bg = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 22, 30, 22)
            setBackgroundColor(0xFF09090F.toInt())
        }
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val brand = TextView(this).apply {
            text = "MEXLOMIX"
            textSize = 30f
            setTextColor(0xFFFFFFFF.toInt())
            typeface = android.graphics.Typeface.create("sans-serif-black", 0)
        }
        val add = Button(this).apply {
            text = "+ ADD SOUNDS"
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF7C3AED.toInt()))
            setOnClickListener { openPicker() }
        }
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(add)
        bg.addView(header)

        val sub = TextView(this).apply {
            text = "YOUR SOUND DECK  •  MADE BY SLIMRGT"
            textSize = 12f
            letterSpacing = 0.12f
            setTextColor(0xFFB8A7D9.toInt())
            setPadding(0, 8, 0, 18)
        }
        bg.addView(sub)

        val note = TextView(this).apply {
            text = "Tap a sound to play it. Playback can continue while you switch apps when Quest allows background media playback."
            textSize = 13f
            setTextColor(0xFFAAA6B5.toInt())
            setPadding(0, 0, 0, 16)
        }
        bg.addView(note)

        val scroll = ScrollView(this)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        bg.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val footer = TextView(this).apply {
            text = "IN-GAME MIC ROUTING: NOT PROVIDED BY QUEST'S STANDARD ANDROID APP APIs"
            textSize = 10f
            setTextColor(0xFF827A91.toInt())
            setPadding(0, 14, 0, 0)
        }
        bg.addView(footer)
        setContentView(bg)
        renderSounds()
    }

    private fun renderSounds() {
        list.removeAllViews()
        if (sounds.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "No sounds yet. Choose + ADD SOUNDS to import audio."
                textSize = 16f
                setTextColor(0xFFCAC4D4.toInt())
                setPadding(10, 30, 10, 30)
            })
            return
        }
        sounds.forEachIndexed { index, item ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(12, 6, 8, 6)
                setBackgroundColor(0xFF171521.toInt())
            }
            val title = TextView(this).apply {
                text = item.title
                textSize = 16f
                setTextColor(0xFFFFFFFF.toInt())
                maxLines = 1
            }
            val play = Button(this).apply {
                text = "▶ PLAY"
                setTextColor(0xFFFFFFFF.toInt())
                setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF6D28D9.toInt()))
                setOnClickListener { playSound(item) }
            }
            val remove = Button(this).apply {
                text = "×"
                setTextColor(0xFFD8C9EA.toInt())
                setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF30283B.toInt()))
                setOnClickListener { sounds.removeAt(index); saveSounds(); renderSounds() }
            }
            row.addView(title, LinearLayout.LayoutParams(0, 58, 1f))
            row.addView(play)
            row.addView(remove)
            val lp = LinearLayout.LayoutParams(-1, -2)
            lp.bottomMargin = 10
            list.addView(row, lp)
        }
    }

    private fun openPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "audio/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, pickAudio)
    }

    @Deprecated("Deprecated by Android but supported for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickAudio && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
                val name = queryName(uri) ?: "New sound ${sounds.size + 1}"
                sounds.add(SoundItem(name.substringBeforeLast('.', name), uri.toString()))
                saveSounds()
                renderSounds()
            }
        }
    }

    private fun queryName(uri: Uri): String? {
        return try {
            contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
                if (it.moveToFirst()) it.getString(0) else null
            }
        } catch (_: Exception) { null }
    }

    private fun playSound(item: SoundItem) {
        val intent = Intent(this, PlaybackService::class.java).apply {
            action = PlaybackService.ACTION_PLAY
            putExtra(PlaybackService.EXTRA_URI, item.uri)
            putExtra(PlaybackService.EXTRA_TITLE, item.title)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
    }

    private fun loadSounds() {
        try {
            val arr = JSONArray(prefs.getString("sounds", "[]"))
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                sounds.add(SoundItem(obj.getString("title"), obj.getString("uri")))
            }
        } catch (_: Exception) {}
    }

    private fun saveSounds() {
        val arr = JSONArray()
        sounds.forEach { arr.put(JSONObject().put("title", it.title).put("uri", it.uri)) }
        prefs.edit().putString("sounds", arr.toString()).apply()
    }
}
