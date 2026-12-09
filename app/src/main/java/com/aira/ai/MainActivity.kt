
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var root: LinearLayout
    private lateinit var tts: TextToSpeech
    private lateinit var statusText: TextView
    private lateinit var commandInput: EditText
    private lateinit var muteButton: Button

    private var muted = false

    private val micRequest = 101
    private val speechRequest = 102

    private val navy = Color.rgb(3, 10, 31)
    private val blue = Color.rgb(0, 170, 255)
    private val purple = Color.rgb(145, 65, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = navy
        window.navigationBarColor = navy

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
        root.setPadding(16, 15, 16, 24)

        scroll.addView(root)
        setContentView(scroll)

        // HEADER

        val header = LinearLayout(this)
        header.orientation = LinearLayout.HORIZONTAL
        header.gravity = Gravity.CENTER_VERTICAL

        val logo = makeText("Ⓐ", 36f, blue, true)
        logo.gravity = Gravity.CENTER
        header.addView(logo, LinearLayout.LayoutParams(55, 60))

        val titleBox = LinearLayout(this)
        titleBox.orientation = LinearLayout.VERTICAL

        titleBox.addView(makeText("AIRA AI", 28f, Color.WHITE, true))
        titleBox.addView(
            makeText("YOUR PERSONAL AI ASSISTANT", 10f, blue, true)
        )

        header.addView(titleBox, LinearLayout.LayoutParams(0, -2, 1f))

        val settings = makeButton("⚙", purple) {
            showSettings()
        }

        header.addView(settings, LinearLayout.LayoutParams(55, 55))
        root.addView(header)

        // AVATAR PANEL

        val avatarCard = makeCard()

        val avatar = makeText("✧", 100f, blue, true)
        avatar.gravity = Gravity.CENTER
        avatarCard.addView(avatar, LinearLayout.LayoutParams(-1, 175))

        val avatarName = makeText("AIRA AI", 24f, Color.WHITE, true)
        avatarName.gravity = Gravity.CENTER
        avatarCard.addView(avatarName)

        val greeting = makeText(
            "नमस्ते! मैं AIRA AI हूँ।\nआपका क्या आदेश है?",
            17f, Color.WHITE, true
        )
        greeting.gravity = Gravity.CENTER
        avatarCard.addView(greeting)

        root.addView(avatarCard, cardParams())

        // WEATHER PANEL

        val weatherCard = makeCard()

        val weatherText = makeText(
            "☀  मौसम की जानकारी\nइंटरनेट सेवा जोड़ने के बाद उपलब्ध होगी।",
            15f, Color.WHITE, true
        )

        weatherText.gravity = Gravity.CENTER
        weatherCard.addView(weatherText)

        root.addView(weatherCard, cardParams())

        // MICROPHONE PANEL

        val micCard = makeCard()

        val micIcon = makeText("🎙", 55f, blue, true)
        micIcon.gravity = Gravity.CENTER
        micCard.addView(micIcon, LinearLayout.LayoutParams(-1, 75))

        statusText = makeText("AIRA READY", 23f, Color.GREEN, true)
        statusText.gravity = Gravity.CENTER
        micCard.addView(statusText)

        val instruction = makeText(
            "अपना संदेश या आदेश लिखें...",
            15f, Color.WHITE, false
        )

        instruction.gravity = Gravity.CENTER
        micCard.addView(instruction)

        commandInput = EditText(this)
        commandInput.hint = "यहाँ अपना आदेश लिखें"
        commandInput.setHintTextColor(Color.LTGRAY)
        commandInput.setTextColor(Color.WHITE)
        commandInput.setSingleLine(true)
        commandInput.setPadding(14, 8, 14, 8)
        commandInput.background = rounded(blue, 2, 18)

        val inputParams = LinearLayout.LayoutParams(-1, 52)
        inputParams.setMargins(0, 12, 0, 10)

        micCard.addView(commandInput, inputParams)

        val sendButton = makeButton("SEND", blue) {
            val command = commandInput.text.toString()
            commandInput.setText("")
            handleCommand(command)
        }

        micCard.addView(sendButton)

        val listenButton = makeButton("🎙 START LISTENING", purple) {
            startListening()
        }

        val listenParams = LinearLayout.LayoutParams(-1, 55)
        listenParams.setMargins(0, 10, 0, 0)

        micCard.addView(listenButton, listenParams)
        root.addView(micCard, cardParams())

        // STOP AND MUTE

        val controls = LinearLayout(this)
        controls.orientation = LinearLayout.HORIZONTAL

        val stopButton = makeButton("■ STOP", Color.RED) {
            tts.stop()
            statusText.text = "AIRA READY"
        }

        muteButton = makeButton("♪ MUTE", purple) {
            muted = !muted

            if (muted) {
                tts.stop()
                muteButton.text = "♪ UNMUTE"
            } else {
                muteButton.text = "♪ MUTE"
            }
        }

        val stopParams = LinearLayout.LayoutParams(0, 55, 1f)
        stopParams.setMargins(4, 8, 4, 8)

        val muteParams = LinearLayout.LayoutParams(0, 55, 1f)
        muteParams.setMargins(4, 8, 4, 8)

        controls.addView(stopButton, stopParams)
        controls.addView(muteButton, muteParams)

        root.addView(controls)

        // QUICK ACCESS

        val quickTitle = makeText("QUICK ACCESS", 22f, blue, true)
        quickTitle.gravity = Gravity.CENTER
        root.addView(quickTitle)

        val row1 = LinearLayout(this)
        row1.orientation = LinearLayout.HORIZONTAL

        addQuick(row1, "▶\nYouTube") { openYouTube() }
        addQuick(row1, "WhatsApp") {
            openApp("com.whatsapp")
        }
        addQuick(row1, "Camera") {
            openCamera()
        }

        root.addView(row1)

        val row2 = LinearLayout(this)
        row2.orientation = LinearLayout.HORIZONTAL

        addQuick(row2, "Calling") {
            openCalling()
        }
        addQuick(row2, "Calculator") {
            openCalculator()
        }
        addQuick(row2, "Settings") {
            showSettings()
        }

        root.addView(row2)

        // FOOTER

        val footer = makeText(
            "AIRA AI FUTURE ASSISTANT",
            18f, purple, true
        )

        footer.gravity = Gravity.CENTER

        val footerParams = LinearLayout.LayoutParams(-1, 65)
        footerParams.setMargins(0, 18, 0, 0)

        root.addView(footer, footerParams)
    }

    // TEXT DESIGN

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

        if (bold) {
            view.setTypeface(null, Typeface.BOLD)
        }

        view.setPadding(5, 7, 5, 7)
        return view
    }

    // CARD DESIGN

    private fun makeCard(): LinearLayout {

        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.gravity = Gravity.CENTER
        card.setPadding(14, 14, 14, 14)
        card.background = rounded(blue, 2, 24)

        return card
    }

    private fun cardParams(): LinearLayout.LayoutParams {

        val params = LinearLayout.LayoutParams(-1, -2)
        params.setMargins(0, 12, 0, 8)

        return params
    }

    // BACKGROUND DESIGN

    private fun rounded(
        color: Int,
        stroke: Int,
        radius: Int
    ): GradientDrawable {

        val shape = GradientDrawable()
        shape.setColor(Color.rgb(5, 18, 48))
        shape.cornerRadius = radius.toFloat()
        shape.setStroke(stroke, color)

        return shape
    }

    // BUTTON DESIGN

    private fun makeButton(
        label: String,
        color: Int,
        action: (View) -> Unit
    ): Button {

        val button = Button(this)
        button.text = label
        button.textSize = 13f
        button.setTextColor(Color.WHITE)
        button.background = rounded(color, 2, 22)
        button.setOnClickListener { action(it) }

        return button
    }

    private fun addQuick(
        row: LinearLayout,
        label: String,
        action: () -> Unit
    ) {

        val button = makeButton(label, blue) {
            action()
        }

        val params = LinearLayout.LayoutParams(0, 85, 1f)
        params.setMargins(3, 5, 3, 5)

        row.addView(button, params)
    }

    // MICROPHONE

    private fun startListening() {

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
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

        if (requestCode == speechRequest && resultCode == RESULT_OK) {

            val words = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )

            val command = words?.firstOrNull() ?: ""

            commandInput.setText(command)
            handleCommand(command)
        }

        statusText.text = "AIRA READY"
    }

    // COMMAND HANDLING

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

                val time = SimpleDateFormat(
                    "hh:mm a", Locale.getDefault()
                ).format(Date())

                speak("अभी समय है $time")
            }

            text.contains("date") ||
            text.contains("तारीख") -> {

                val date = SimpleDateFormat(
                    "dd MMMM yyyy", Locale("hi", "IN")
                ).format(Date())

                speak("आज की तारीख $date है")
            }

            text.isNotBlank() -> {
                speak("आपका आदेश मिला। इस कमांड के लिए AI सेवा जोड़नी होगी।")
            }
        }
    }

    // VOICE RESPONSE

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

    // YOUTUBE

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

    // OTHER APPS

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
            startActivity(
                Intent("android.media.action.IMAGE_CAPTURE")
            )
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

    // SETTINGS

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
                    2 -> "Hindi voice recognition उपलब्ध है।"
                    3 -> "Background Listening अभी उपलब्ध नहीं है।"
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
