package com.aira.ai

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import android.widget.*
import android.app.AlertDialog
import android.provider.AlarmClock
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var status: TextView
    private lateinit var notes: EditText
    private var tts: TextToSpeech? = null
    private var muted = false
    private var listening = false

    private val blue = Color.rgb(35, 190, 255)
    private val purple = Color.rgb(160, 90, 255)
    private val dark = Color.rgb(5, 9, 28)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)
        buildInterface()
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            tts?.language = Locale("hi", "IN")
        }
    }

    private fun rounded(color: Int, radius: Float): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
            setStroke(2, blue)
        }
    }

    private fun buildInterface() {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.gravity = Gravity.CENTER_HORIZONTAL
        root.setPadding(20, 25, 20, 20)

        val background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(dark, Color.rgb(20, 12, 55), dark)
        )
        root.background = background

        val scroll = ScrollView(this)
        val content = LinearLayout(this)
        content.orientation = LinearLayout.VERTICAL
        content.gravity = Gravity.CENTER_HORIZONTAL
        content.setPadding(0, 5, 0, 20)

        val title = TextView(this)
        title.text = "A I R A   A I"
        title.textSize = 32f
        title.setTextColor(blue)
        title.typeface = Typeface.DEFAULT_BOLD
        title.gravity = Gravity.CENTER
        content.addView(title)

        val subtitle = TextView(this)
        subtitle.text = "YOUR PERSONAL AI ASSISTANT"
        subtitle.textSize = 12f
        subtitle.setTextColor(Color.LTGRAY)
        subtitle.gravity = Gravity.CENTER
        content.addView(subtitle)

        val avatar = TextView(this)
        avatar.text = "✧"
        avatar.textSize = 105f
        avatar.gravity = Gravity.CENTER
        avatar.setTextColor(blue)
        avatar.background = rounded(Color.rgb(18, 25, 65), 180f)

        val avatarParams = LinearLayout.LayoutParams(230, 230)
        avatarParams.setMargins(0, 30, 0, 20)
        content.addView(avatar, avatarParams)

        val pulse = ScaleAnimation(
            0.94f, 1.06f, 0.94f, 1.06f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        )
        pulse.duration = 900
        pulse.repeatMode = Animation.REVERSE
        pulse.repeatCount = Animation.INFINITE
        avatar.startAnimation(pulse)

        status = TextView(this)
        status.text = "नमस्ते! मैं AIRA हूँ।\nआपकी AI असिस्टेंट।"
        status.textSize = 19f
        status.setTextColor(Color.WHITE)
        status.gravity = Gravity.CENTER
        status.setPadding(5, 15, 5, 20)
        content.addView(status)

        val listeningLabel = TextView(this)
        listeningLabel.text = "●  AIRA READY"
        listeningLabel.textSize = 15f
        listeningLabel.setTextColor(blue)
        listeningLabel.gravity = Gravity.CENTER
        content.addView(listeningLabel)

        notes = EditText(this)
        notes.hint = "अपना संदेश या आदेश लिखें..."
        notes.setTextColor(Color.WHITE)
        notes.setHintTextColor(Color.GRAY)
        notes.setPadding(18, 14, 18, 14)
        notes.background = rounded(Color.rgb(20, 25, 55), 24f)

        val noteParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        noteParams.setMargins(0, 25, 0, 12)
        content.addView(notes, noteParams)

        addButton(content, "➤  SEND COMMAND") {
            command(notes.text.toString())
        }

        addButton(content, "🎤  START LISTENING") {
            startListening()
        }

        val row1 = LinearLayout(this)
        row1.gravity = Gravity.CENTER
        addButton(row1, "■  STOP") {
            stopListening()
        }
        addButton(row1, "🔇  MUTE / UNMUTE") {
            muted = !muted
            status.text = if (muted) "आवाज़ बंद है।" else "आवाज़ चालू है।"
            if (!muted) speak("आवाज़ चालू है")
            if (muted) tts?.stop()
        }
        content.addView(row1)

        val quickTitle = TextView(this)
        quickTitle.text = "\nQUICK ACCESS"
        quickTitle.textSize = 16f
        quickTitle.setTextColor(blue)
        quickTitle.gravity = Gravity.CENTER
        quickTitle.setPadding(0, 18, 0, 12)
        content.addView(quickTitle)

        val row2 = LinearLayout(this)
        row2.gravity = Gravity.CENTER
        addButton(row2, "🌤 Weather") {
            status.text = "मौसम की जानकारी के लिए इंटरनेट सेवा जोड़नी होगी।"
        }
        addButton(row2, "⏰ Alarm") {
            openAlarm()
        }
        content.addView(row2)

        val row3 = LinearLayout(this)
        row3.gravity = Gravity.CENTER
        addButton(row3, "🧮 Calculator") {
            openCalculator()
        }
        addButton(row3, "📝 Save Note") {
            saveNote()
        }
        content.addView(row3)

        addButton(content, "⚙ SETTINGS") {
            showSettings()
        }

        val footer = TextView(this)
        footer.text = "\nAIRA AI  •  FUTURE ASSISTANT"
        footer.textSize = 11f
        footer.setTextColor(Color.GRAY)
        footer.gravity = Gravity.CENTER
        content.addView(footer)

        scroll.addView(content)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)
    }

    private fun addButton(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = Button(this)
        button.text = label
        button.textSize = 13f
        button.setTextColor(Color.WHITE)
        button.background = rounded(Color.rgb(23, 35, 78), 25f)
        button.setOnClickListener { action() }

        val params = LinearLayout.LayoutParams(
            0,
            55,
            1f
        )
        params.setMargins(5, 6, 5, 6)
        parent.addView(button, params)
    }

    private fun startListening() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "hi-IN"
            )
            intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "AIRA को अपना आदेश बोलें"
            )
            listening = true
            status.text = "🎤 सुन रही हूँ..."
            startActivityForResult(intent, 101)
        } catch (e: Exception) {
            listening = false
            status.text = "Voice service उपलब्ध नहीं है।"
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 101) {
            listening = false

            if (resultCode == RESULT_OK) {
                val result = data?.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS
                )
                result?.firstOrNull()?.let {
                    notes.setText(it)
                    command(it)
                }
            } else {
                status.text = "सुनना बंद हुआ।"
            }
        }
    }

    private fun stopListening() {
        listening = false
        status.text = "AIRA रुक गई है।"
        tts?.stop()
    }

    private fun speak(message: String) {
        if (!muted) {
            tts?.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "AIRA_SPEECH"
            )
        }
    }

    private fun command(text: String) {
        val cmd = text.lowercase(Locale.ROOT).trim()

        if (cmd.isEmpty()) {
            status.text = "कृपया कोई आदेश लिखें या बोलें।"
            return
        }

        status.text = "आपका आदेश: $text"

        when {
            cmd.contains("youtube") -> {
                openApp("com.google.android.youtube", "YouTube")
            }

            cmd.contains("google") -> {
                val intent = Intent(Intent.ACTION_WEB_SEARCH)
                intent.putExtra("query", text)
                startActivity(intent)
            }

            cmd.contains("time") ||
            cmd.contains("समय") ||
            cmd.contains("टाइम") -> {
                val time = SimpleDateFormat(
                    "hh:mm a",
                    Locale.getDefault()
                ).format(Date())
                status.text = "अभी समय है $time"
                speak("अभी समय है $time")
            }

            cmd.contains("date") ||
            cmd.contains("तारीख") -> {
                val date = SimpleDateFormat(
                    "dd MMMM yyyy",
                    Locale("hi", "IN")
                ).format(Date())
                status.text = "आज की तारीख $date है।"
                speak("आज की तारीख $date है")
            }

            cmd.contains("alarm") ||
            cmd.contains("अलार्म") -> {
                openAlarm()
            }

            cmd.contains("calculator") ||
            cmd.contains("कैलकुलेटर") -> {
                openCalculator()
            }

            else -> {
                status.text = "आदेश प्राप्त हुआ: $text\nAI Brain जोड़ने पर मैं इसका जवाब दे सकूँगी।"
                speak("आपका आदेश प्राप्त हुआ")
            }
        }
    }

    private fun openApp(packageName: String, appName: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) {
            startActivity(launch)
        } else {
            status.text = "$appName फोन में उपलब्ध नहीं है।"
        }
    }

    private fun openAlarm() {
        try {
            val intent = Intent(AlarmClock.ACTION_SET_ALARM)
            intent.putExtra(AlarmClock.EXTRA_MESSAGE, "AIRA AI Alarm")
            startActivity(intent)
        } catch (e: Exception) {
            status.text = "Alarm ऐप उपलब्ध नहीं है।"
        }
    }

    private fun openCalculator() {
        try {
            val intent = Intent(Intent.ACTION_MAIN)
            intent.addCategory(Intent.CATEGORY_APP_CALCULATOR)
            startActivity(intent)
        } catch (e: Exception) {
            status.text = "Calculator ऐप उपलब्ध नहीं है।"
        }
    }

    private fun saveNote() {
        val note = notes.text.toString().trim()
        if (note.isEmpty()) {
            status.text = "पहले नोट लिखें।"
            return
        }

        val prefs = getSharedPreferences("AIRA_NOTES", MODE_PRIVATE)
        prefs.edit().putString("latest_note", note).apply()
        status.text = "आपका नोट फोन में सेव हो गया।"
        speak("आपका नोट सेव हो गया")
    }

    private fun showSettings() {
        val options = arrayOf(
            "AI Brain",
            "Voice Options",
            "Language",
            "Microphone",
            "Background Listening",
            "Battery Saving"
        )

        AlertDialog.Builder(this)
            .setTitle("AIRA AI SETTINGS")
            .setItems(options) { _, which ->
                val message = when (which) {
                    0 -> "AI Brain जोड़ने के लिए API setup चाहिए।"
                    1 -> "अभी फोन की Text-to-Speech आवाज़ उपलब्ध है।"
                    2 -> "अभी हिंदी Voice Recognition चुना गया है।"
                    3 -> "Microphone की अनुमति Android Settings से दें।"
                    4 -> "Background Listening अलग सेवा से बनेगा।"
                    else -> "Battery Saving विकल्प अगले चरण में बनेगा।"
                }
                status.text = message
            }
            .setNegativeButton("CLOSE", null)
            .show()
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
