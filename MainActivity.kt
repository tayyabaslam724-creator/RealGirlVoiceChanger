package com.example.realgirlvoice

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.media.PlaybackParams
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.File
import java.io.IOException

class MainActivity : Activity() {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var audioFile: File? = null
    private lateinit var status: TextView
    private lateinit var mode: Spinner
    private lateinit var speed: SeekBar
    private lateinit var recordButton: Button
    private var recording = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        requestMicPermission()
    }

    private fun buildUi() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 24)
        }
        val title = TextView(this).apply {
            text = "Real Girl Voice Changer"
            textSize = 25f
            setTextColor(0xFF9C3D75.toInt())
        }
        status = TextView(this).apply {
            text = "Record a voice note, preview an effect, then share it."
            textSize = 15f
            setPadding(0, 18, 0, 18)
        }
        mode = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                listOf("Offline: Higher-pitch preview", "Offline: Original voice", "Online AI (API setup required)")
            )
        }
        val speedLabel = TextView(this).apply {
            text = "Offline preview pitch / speed"
            textSize = 16f
            setPadding(0, 16, 0, 4)
        }
        speed = SeekBar(this).apply {
            max = 100
            progress = 65
        }
        recordButton = Button(this).apply {
            text = "Start recording"
            setOnClickListener { if (recording) stopRecording() else startRecording() }
        }
        val play = Button(this).apply {
            text = "Preview"
            setOnClickListener { preview() }
        }
        val share = Button(this).apply {
            text = "Share audio (WhatsApp)"
            setOnClickListener { shareAudio() }
        }
        val online = Button(this).apply {
            text = "Online AI conversion setup"
            setOnClickListener {
                status.text = "Online AI is a prepared integration point. Add your own HTTPS voice-conversion API endpoint and API key in the app source. Do not put a private API key in a public APK."
            }
        }
        layout.addView(title)
        layout.addView(status)
        layout.addView(mode)
        layout.addView(speedLabel)
        layout.addView(speed)
        layout.addView(recordButton)
        layout.addView(play)
        layout.addView(share)
        layout.addView(online)
        setContentView(ScrollView(this).apply { addView(layout) })
    }

    private fun requestMicPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 41)
        }
    }

    private fun startRecording() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            requestMicPermission()
            status.text = "Allow microphone permission to record."
            return
        }
        val dir = getExternalFilesDir(Environment.DIRECTORY_MUSIC) ?: filesDir
        audioFile = File(dir, "voice_note_${System.currentTimeMillis()}.m4a")
        try {
            val r = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(this) else MediaRecorder()
            recorder = r
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioSamplingRate(44100)
            r.setAudioEncodingBitRate(128000)
            r.setOutputFile(audioFile!!.absolutePath)
            r.prepare()
            r.start()
            recording = true
            recordButton.text = "Stop recording"
            status.text = "Recording…"
        } catch (e: Exception) {
            status.text = "Could not start recording: ${e.localizedMessage}"
            recorder?.release()
            recorder = null
        }
    }

    private fun stopRecording() {
        try {
            recorder?.stop()
            status.text = "Saved voice note. Preview it or share the original recording."
        } catch (_: RuntimeException) {
            status.text = "Recording was too short. Please record again."
            audioFile?.delete()
            audioFile = null
        } finally {
            recorder?.release()
            recorder = null
            recording = false
            recordButton.text = "Start recording"
        }
    }

    private fun preview() {
        val file = audioFile
        if (file == null || !file.exists()) {
            status.text = "Record a voice note first."
            return
        }
        try {
            player?.release()
            player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnPreparedListener { mp ->
                    val selected = mode.selectedItemPosition
                    if (selected == 0 && Build.VERSION.SDK_INT >= 23) {
                        // Playback-rate/pitch demonstration only; does not create a converted file.
                        val rate = 1.0f + (speed.progress / 100f) * 0.35f
                        mp.playbackParams = PlaybackParams().setSpeed(rate).setPitch(rate)
                    }
                    mp.start()
                    status.text = "Playing preview. This is a pitch/speed effect, not AI female-voice conversion."
                }
                setOnCompletionListener { it.release(); player = null }
                prepareAsync()
            }
        } catch (e: Exception) {
            status.text = "Preview failed: ${e.localizedMessage}"
        }
    }

    private fun shareAudio() {
        val file = audioFile
        if (file == null || !file.exists()) {
            status.text = "Record a voice note first."
            return
        }
        // FileProvider can be added for production builds. For this starter app,
        // sharing a content URI requires a provider; use ACTION_SEND with a file URI
        // only on older Android versions is not safe. Show setup note instead.
        status.text = "WhatsApp sharing needs AndroidX FileProvider configuration. The recording is saved inside the app. See README for the production sharing step."
    }

    override fun onDestroy() {
        player?.release()
        recorder?.release()
        super.onDestroy()
    }
}
