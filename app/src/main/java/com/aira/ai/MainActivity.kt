
package com.aira.ai

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var root: LinearLayout
    private lateinit var tts: TextToSpeech
    private lateinit var statusText: TextView
    private lateinit var commandInput: EditText

    private var muted = false
    private val micRequest = 101
    private val speechRequest = 102

    private val navy = Color.rgb(3, 10, 31)
    private val blue = Color.rgb(0, 170, 255)
    private val purple = Color.rgb(145, 65, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this) { result ->
            if (result == TextToSpeech.SUCCESS) {
                tts.language = Locale("hi", "IN")
            }
        }

        createInterface()
    }

    private fun createInterface() {

        val scroll = ScrollView(this)
        scroll.setBackgroundColor(navy)

        root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(16, 18, 16, 24)

        scroll.addView(root)
        setContentView(scroll)

        // HEADER
        val header = LinearLayout(this)
        header.gravity = Gravity.CENTER_VERTICAL
        header.orientation = LinearLayout.HORIZONTAL

        val logo = TextView(this)
        logo.text = "Ⓐ"
        logo.textSize = 34f
        logo.setTextColor(blue)
        logo.gravity = Gravity.CENTER
        header.addView(logo, LinearLayout.LayoutParams(55, 60))

        val titleBox = LinearLayout(this)
        titleBox.orientation = LinearLayout.VERTICAL

        val title = makeText("AIRA AI", 30f, Color.WHITE, true)
        val subtitle = makeText(
            "YOUR PERSONAL AI ASSISTANT",
            11f, blue, true
        )

        titleBox.addView(title)
        titleBox.addView(subtitle)

        header.addView(titleBox,
            LinearLayout.LayoutParams(0, -2, 1f))

        val settings = makeButton("⚙", purple) {
            showSettings()
        }
        header.addView(settings, LinearLayout.LayoutParams(55, 55))

        root.addView(header)

        // AVATAR SECTION
        val avatarCard = makeCard()

        val avatar = makeText("✧", 100f, blue, true)
        avatar.gravity = Gravity.CENTER
        avatarCard.addView(avatar,
            LinearLayout.LayoutParams(-1, 190))

        val avatarName = makeText(
            "AIRA AI",
            23f, Color.WHITE, true
        )
        avatarName.gravity = Gravity.CENTER
        avatarCard.addView(avatarName)

        val greeting = makeText(
            "नमस्ते! मैं AIRA AI हूँ।\nआपका क्या आदेश है?",
            18f, Color.WHITE, true
        )
        greeting.gravity = Gravity.CENTER
        avatarCard.addView(greeting)

        root.addView(avatarCard)

        // WEATHER PANEL
        val weather = makeCard()
        val weatherText = makeText(
            "☀  मौसम की जानकारी\nइंटरनेट सेवा जोड़ने के बाद उपलब्ध होगी।",
            16f, Color.WHITE, true
        )
        weatherText.gravity = Gravity.CENTER
        weather.addView(weatherText)
        root.addView(weather)

        // MICROPHONE PANEL
        val micCard = makeCard()

        val micIcon = makeText("🎙", 65f, blue, true)
        micIcon.gravity = Gravity.CENTER
        micCard.addView(micIcon,
            LinearLayout.LayoutParams(-1, 90))

        statusText = makeText(
            "AIRA READY",
            25f, Color.rgb(0, 255, 120), true
        )
        statusText.gravity = Gravity.CENTER
        micCard.addView(statusText)

        val instruction = makeText(
            "अपना संदेश या आदेश लिखें...",
            16f, Color.WHITE, false
        )
        instruction.gravity = Gravity.CENTER
        micCard.addView(instruction)

        commandInput = EditText(this)
        commandInput.hint = "यहाँ अपना आदेश लिखें..."
        commandInput.setHintTextColor(Color.LTGRAY)
        commandInput.setTextColor(Color.WHITE)
        commandInput.setSingleLine(true)
        commandInput.setPadding(14, 8, 14, 8)
        commandInput.background = rounded(blue, 2, 18)

        val inputParams = LinearLayout.LayoutParams(-1, 52)
        inputParams.setMargins(0, 16, 0, 8)
        micCard.addView(commandInput, inputParams)

        val sendButton = makeButton("SEND", blue) {
            handleCommand(commandInput.text.toString())
            commandInput.setText("")
        }
        micCard.addView(sendButton)

        root.addView(micCard)

        // STOP AND MUTE
        val controls = LinearLayout(this)
        controls.orientation = LinearLayout.HORIZONTAL

        val stop = makeButton("■  STOP", Color.RED) {
            tts.stop()
            statusText.text = "AIRA READY"
        }

        val mute = makeButton("♪  MUTE", purple) {
            muted = !muted
            if (muted) {
                tts.stop()
                itText(mute, "♪  UNMUTE")
            } else {
                itText(mute, "♪  MUTE")
            }
        }

        controls.addView(stop,
            LinearLayout.LayoutParams(0, 55, 1f))
        controls.addView(mute,
            LinearLayout.LayoutParams(0, 55, 1f))

        root.addView(controls)

        // QUICK ACCESS
        val quickTitle = makeText(
            "QUICK ACCESS",
            23f, blue, true
        )
        quickTitle.gravity = Gravity.CENTER

        val quickParams = LinearLayout.LayoutParams(-1, 55)
        quickParams.setMargins(0, 18, 0, 5)
        root.addView(quickTitle, quickParams)

        val row1 = LinearLayout(this)
        row1.orientation = LinearLayout.HORIZONTAL

        addQuick(row1, "▶\nYouTube") { openYouTube() }
        addQuick(row1, "☘\nWhatsApp") { openApp("com.whatsapp") }
        addQuick(row1, "📷\nCamera") { openCamera() }

        root.addView(row1)

        val row2 = LinearLayout(this)
        row2.orientation = LinearLayout.HORIZONTAL

        addQuick(row2, "☎\nCalling") { openCalling() }
        addQuick(row2, "▦\nCalculator") { openCalculator() }
        addQuick(row2, "⚙\nSettings") { showSettings() }

        root.addView(row2)

        val footer = makeText(
            "AIRA AI FUTURE ASSISTANT",
            19f, purple, true
        )
        footer.gravity = Gravity.CENTER

        val footerParams = LinearLayout.LayoutParams(-1, 65)
        footerParams.setMargins(0, 20, 0, 0)
        root.addView(footer, footerParams)
    }

    private fun makeText(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean
    ): TextView {
        val view = TextView(this)
        view.text = value
        view.textSize = size
        view.setTextColor(color)
        if (bold) view.setTypeface(null, Typeface.BOLD)
        view.setPadding(5, 8, 5, 8)
        return view
    }

    private fun makeCard(): LinearLayout {
        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.gravity = Gravity.CENTER
        card.setPadding(14, 14, 14, 14)
        card.background = rounded(blue, 2, 24)

        val params = LinearLayout.LayoutParams(-1, -2)
        params.setMargins(0, 16, 0, 8)
        root.addView(card, params)

        return card
    }

    private fun rounded(color: Int, stroke: Int, radius: Int)
        : GradientDrawable {
        val shape = GradientDrawable()
        shape.setColor(Color.rgb(5, 18, 48))
        shape.cornerRadius = radius.toFloat()
        shape.setStroke(stroke, color)
        return shape
    }

    private fun makeButton(
        label: String,
        color: Int,
        action: (View) -> Unit
    ): Button {
        val button = Button(this)
        button.text = label
        button.textSize = 14f
        button.setTextColor(Color.WHITE)
        button.background = rounded(color, 2, 28)
        button.setOnClickListener { action(it) }
        return button
    }

    private fun itText(button: Button, value: String) {
        button.text = value
    }

    private fun addQuick(
        row: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = makeButton(label, blue) { action() }
        val params = LinearLayout.LayoutParams(0, 90, 1f)
        params.setMargins(3, 5, 3, 5)
        row.addView(button, params)
    }

    private fun startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                micRequest
            )
            return
        }

        try {
            val intent = Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            )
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

            statusText.text = "LISTENING..."
            startActivityForResult(intent, speechRequest)

        } catch (e: Exception) {
            statusText.text = "VOICE SERVICE NOT AVAILABLE"
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        )

        if (requestCode == micRequest &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            startListening()
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == speechRequest &&
            resultCode == RESULT_OK
        ) {
            val words = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )
            val command = words?.firstOrNull() ?: ""

            commandInput.setText(command)
            handleCommand(command)
        }

        statusText.text = "AIRA READY"
    }

    private fun handleCommand(command: String) {
        val text = command.lowercase(Locale.ROOT)

        when {
            text.contains("youtube") ||
            text.contains("यूट्यूब") -> openYouTube()

            text.contains("whatsapp") ||
            text.contains("व्हाट्सएप") -> openApp("com.whatsapp")

            text.contains("camera") ||
            text.contains("कैमरा") -> openCamera()

            text.contains("call") ||
            text.contains("कॉल") ||
            text.contains("फोन") -> openCalling()

            text.contains("calculator") ||
            text.contains("कैलकुलेटर") -> openCalculator()

            text.contains("time") ||
            text.contains("समय") -> {
                val time = java.text.SimpleDateFormat(
                    "hh:mm a", Locale.getDefault()
                ).format(java.util.Date())
                speak("अभी समय है $time")
            }

            text.contains("date") ||
            text.contains("तारीख") -> {
                val date = java.text.SimpleDateFormat(
                    "dd MMMM yyyy", Locale("hi", "IN")
                ).format(java.util.Date())
                speak("आज की तारीख $date है")
            }

            text.isNotBlank() -> speak(
                "आपका आदेश मिला। इस कमांड के लिए AI सेवा जोड़नी होगी।"
            )
        }
    }

    private fun speak(message: String) {
        statusText.text = "AIRA SPEAKING..."
        if (!muted) {
            tts.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "AIRA"
            )
        }
    }

    private fun openYouTube() {
        val intent = packageManager.getLaunchIntentForPackage(
            "com.google.android.youtube"
        )
        if (intent != null) {
            startActivity(intent)
        } else {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://www.youtube.com")
                )
            )
        }
    }

    private fun openApp(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(
            packageName
        )
        if (intent != null) {
            startActivity(intent)
        } else {
            speak("यह ऐप फोन में इंस्टॉल नहीं है।")
        }
    }

    private fun openCamera() {
        try {
            startActivity(Intent("android.media.action.IMAGE_CAPTURE"))
        } catch (e: Exception) {
            speak("कैमरा उपलब्ध नहीं है।")
        }
    }

    private fun openCalling() {
        startActivity(
            Intent(Intent.ACTION_DIAL, Uri.parse("tel:"))
        )
    }

    private fun openCalculator() {
        try {
            val intent = Intent(Intent.ACTION_MAIN)
            intent.addCategory(Intent.CATEGORY_APP_CALCULATOR)
            startActivity(intent)
        } catch (e: Exception) {
            speak("कैलकुलेटर ऐप नहीं मिला।")
        }
    }

    private fun showSettings() {
        val options = arrayOf(
            "AI Brain - Gemini / Groq",
            "Voice Options",
            "Language - Hindi / English",
            "Background Listening",
            "Battery Saving"
        )

        AlertDialog.Builder(this)
            .setTitle("AIRA AI SETTINGS")
            .setItems(options) { _, which ->
                val message = when (which) {
                    0 -> "AI Brain सेवा अभी जोड़नी बाकी है।"
                    1 -> "Voice Options अभी जोड़ने बाकी हैं।"
                    2 -> "Hindi और English voice recognition उपलब्ध है।"
                    3 -> "Background Listening सेवा अभी उपलब्ध नहीं है।"
                    else -> "Battery Saving विकल्प अभी तैयार नहीं है।"
                }
                speak(message)
            }
            .setNegativeButton("CLOSE", null)
            .show()
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
