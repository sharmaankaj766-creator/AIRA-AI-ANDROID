package com.aira.ai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.*
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var root: LinearLayout
    private lateinit var status: TextView
    private lateinit var input: EditText
    private lateinit var tts: TextToSpeech

    private var recognizer: SpeechRecognizer? = null
    private var muted = false
    private var waitingForMessage = false

    private val navy = Color.rgb(5, 12, 30)
    private val blue = Color.rgb(0, 170, 255)
    private val purple = Color.rgb(120, 65, 255)
    private val white = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = navy
        window.navigationBarColor = navy

        tts = TextToSpeech(this, this)
        createInterface()
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            tts.language = Locale("hi", "IN")
        }
    }

    private fun createInterface() {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(navy)

        root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.gravity = Gravity.CENTER_HORIZONTAL
        root.setPadding(18, 22, 18, 25)

        scroll.addView(root)
        setContentView(scroll)

        addText("AIRA AI", 32, blue)
        addText("YOUR PERSONAL AI ASSISTANT", 13, white)

        val avatar = TextView(this)
        avatar.text = "✧"
        avatar.textSize = 82f
        avatar.gravity = Gravity.CENTER
        avatar.setTextColor(blue)
        avatar.background = rounded(purple, 180)
        val avatarParams = LinearLayout.LayoutParams(190, 190)
        avatarParams.setMargins(0, 20, 0, 20)
        root.addView(avatar, avatarParams)

        addText("नमस्ते! मैं AIRA AI हूँ।", 22, white)
        addText("आपका क्या आदेश है?", 17, white)

        addText(
            "मौसम की जानकारी इंटरनेट सेवा जोड़ने के बाद उपलब्ध होगी।",
            13, Color.LTGRAY
        )

        status = addText("● AIRA READY", 19, Color.GREEN)

        input = EditText(this)
        input.hint = "यहाँ अपना आदेश लिखें..."
        input.setHintTextColor(Color.LTGRAY)
        input.setTextColor(white)
        input.textSize = 17f
        input.setSingleLine(false)
        input.minLines = 1
        input.maxLines = 3
        input.setPadding(15, 12, 15, 12)
        input.background = rounded(Color.rgb(22, 37, 67), 16)

        root.addView(input, matchParams())

        addButton("SEND", blue) {
            handleCommand(input.text.toString())
            input.text.clear()
        }

        addButton("🎙 START LISTENING", purple) {
            startListening()
        }

        addButton("■ STOP", Color.RED) {
            recognizer?.cancel()
            status.text = "AIRA STOPPED"
            tts.stop()
        }

        addButton("♪ MUTE / UNMUTE", purple) {
            muted = !muted
            if (muted) {
                tts.stop()
                status.text = "VOICE MUTED"
            } else {
                status.text = "AIRA READY"
                speak("आवाज़ चालू है")
            }
        }

        addText("QUICK ACCESS", 21, blue)

        addButton("▶ YOUTUBE", blue) {
            openYouTube("")
        }

        addButton("WHATSAPP", Color.rgb(20, 150, 80)) {
            openWhatsApp()
        }

        addButton("CAMERA", blue) {
            openCamera()
        }

        addButton("CALLING", Color.rgb(20, 150, 80)) {
            openDialer()
        }

        addButton("CALCULATOR", purple) {
            openCalculator()
        }

        addButton("SETTINGS", blue) {
            showSettings()
        }

        addText("AIRA AI FUTURE ASSISTANT", 17, purple)
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
            setStroke(2, blue)
        }
    }

    private fun matchParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
    }

    private fun addText(
        value: String,
        size: Int,
        color: Int
    ): TextView {
        val view = TextView(this)
        view.text = value
        view.textSize = size.toFloat()
        view.setTextColor(color)
        view.gravity = Gravity.CENTER
        view.setTypeface(null, Typeface.BOLD)
        view.setPadding(5, 10, 5, 10)
        root.addView(view, matchParams())
        return view
    }

    private fun addButton(
        label: String,
        color: Int,
        action: () -> Unit
    ) {
        val button = Button(this)
        button.text = label
        button.textSize = 16f
        button.setTextColor(white)
        button.isAllCaps = false
        button.background = rounded(color, 18)
        button.setOnClickListener { action() }

        val params = matchParams()
        params.setMargins(0, 6, 0, 6)
        root.addView(button, params)
    }

    private fun startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                101
            )
            return
        }

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "VOICE SERVICE NOT AVAILABLE"
            speak("फोन में आवाज पहचानने की सेवा उपलब्ध नहीं है")
            return
        }

        try {
            recognizer?.destroy()
            recognizer = SpeechRecognizer.createSpeechRecognizer(this)

            recognizer?.setRecognitionListener(
                object : RecognitionListener {

                    override fun onReadyForSpeech(params: Bundle?) {
                        status.text = "● AIRA LISTENING..."
                    }

                    override fun onBeginningOfSpeech() {}

                    override fun onRmsChanged(rmsdB: Float) {}

                    override fun onBufferReceived(buffer: ByteArray?) {}

                    override fun onEndOfSpeech() {
                        status.text = "PROCESSING..."
                    }

                    override fun onError(error: Int) {
                        status.text = "VOICE ERROR - TRY AGAIN"
                    }

                    override fun onResults(results: Bundle?) {
                        val words = results?.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION
                        )

                        val command = words?.firstOrNull() ?: ""
                        input.setText(command)
                        handleCommand(command)
                    }

                    override fun onPartialResults(
                        partialResults: Bundle?
                    ) {}

                    override fun onEvent(
                        eventType: Int,
                        params: Bundle?
                    ) {}
                }
            )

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
                RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,
                "hi-IN"
            )

            intent.putExtra(
                RecognizerIntent.EXTRA_MAX_RESULTS,
                3
            )

            recognizer?.startListening(intent)

        } catch (e: Exception) {
            status.text = "MICROPHONE ERROR"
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

        if (requestCode == 101 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startListening()
        } else {
            status.text = "MICROPHONE PERMISSION REQUIRED"
        }
    }

    private fun handleCommand(raw: String) {
        val command = raw.lowercase(Locale.ROOT).trim()

        if (command.isBlank()) {
            speak("कृपया अपना आदेश बताइए")
            return
        }

        status.text = "COMMAND: $raw"

        if (waitingForMessage) {
            waitingForMessage = false
            shareWhatsAppMessage(raw)
            return
        }

        when {
            command.contains("youtube") ||
            command.contains("यूट्यूब") -> {
                val query = raw
                    .replace("youtube", "", true)
                    .replace("यूट्यूब", "")
                    .replace("खोलो", "")
                    .replace("चलाओ", "")
                    .trim()

                speak("यूट्यूब खोल रही हूँ")
                openYouTube(query)
            }

            command.contains("whatsapp") ||
            command.contains("व्हाट्सएप") -> {
                speak("व्हाट्सएप खोल रही हूँ")
                openWhatsApp()
            }

            command.contains("message") ||
            command.contains("मैसेज") ||
            command.contains("संदेश") -> {
                waitingForMessage = true
                speak("बताइए क्या मैसेज भेजना है")
                status.text = "PLEASE SPEAK YOUR MESSAGE"
            }

            command.contains("camera") ||
            command.contains("कैमरा") -> {
                speak("कैमरा खोल रही हूँ")
                openCamera()
            }

            command.contains("calculator") ||
            command.contains("कैलकुलेटर") -> {
                speak("कैलकुलेटर खोल रही हूँ")
                openCalculator()
            }

            command.contains("calling") ||
            command.contains("call") ||
            command.contains("फोन") -> {
                speak("फोन खोल रही हूँ")
                openDialer()
            }

            command.contains("time") ||
            command.contains("समय") -> {
                val time = SimpleDateFormat(
                    "hh:mm a",
                    Locale.getDefault()
                ).format(Date())

                speak("अभी समय है $time")
            }

            command.contains("date") ||
            command.contains("तारीख") -> {
                val date = SimpleDateFormat(
                    "dd MMMM yyyy",
                    Locale("hi", "IN")
                ).format(Date())

                speak("आज की तारीख $date है")
            }

            else -> {
                speak("यह कमांड अभी उपलब्ध नहीं है")
                status.text = "COMMAND NOT AVAILABLE"
            }
        }
    }

    private fun openYouTube(query: String) {
        try {
            if (query.isNotBlank()) {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val url = "https://www.youtube.com/results?search_query=$encoded"
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } else {
                val launch = packageManager
                    .getLaunchIntentForPackage("com.google.android.youtube")

                if (launch != null) {
                    startActivity(launch)
                } else {
                    startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://www.youtube.com")
                        )
                    )
                }
            }
        } catch (e: Exception) {
            speak("यूट्यूब नहीं खुल पाया")
        }
    }

    private fun openWhatsApp() {
        try {
            val launch = packageManager
                .getLaunchIntentForPackage("com.whatsapp")

            if (launch != null) {
                startActivity(launch)
            } else {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://www.whatsapp.com")
                    )
                )
            }
        } catch (e: Exception) {
            speak("व्हाट्सएप नहीं खुल पाया")
        }
    }

    private fun shareWhatsAppMessage(message: String) {
        try {
            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "text/plain"
            intent.setPackage("com.whatsapp")
            intent.putExtra(Intent.EXTRA_TEXT, message)

            startActivity(intent)
            status.text = "MESSAGE READY IN WHATSAPP"
            speak("मैसेज व्हाट्सएप में तैयार है। भेजने से पहले जाँच लें।")

        } catch (e: Exception) {
            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "text/plain"
            intent.putExtra(Intent.EXTRA_TEXT, message)
            startActivity(
                Intent.createChooser(intent, "Send message")
            )
        }
    }

    private fun openCamera() {
        try {
            startActivity(
                Intent("android.media.action.IMAGE_CAPTURE")
            )
        } catch (e: Exception) {
            speak("कैमरा उपलब्ध नहीं है")
        }
    }

    private fun openDialer() {
        try {
            startActivity(Intent(Intent.ACTION_DIAL))
        } catch (e: Exception) {
            speak("फोन ऐप नहीं खुल पाया")
        }
    }

    private fun openCalculator() {
        try {
            val intent = Intent(Intent.ACTION_MAIN)
            intent.addCategory(Intent.CATEGORY_APP_CALCULATOR)
            startActivity(intent)
        } catch (e: Exception) {
            speak("कैलकुलेटर नहीं मिला")
        }
    }

    private fun showSettings() {
        val items = arrayOf(
            "Voice: Hindi",
            "AI service: Not connected",
            "Always listening: Not enabled"
        )

        android.app.AlertDialog.Builder(this)
            .setTitle("AIRA SETTINGS")
            .setItems(items) { _, _ -> }
            .setPositiveButton("OK", null)
            .show()
    }

    private fun speak(message: String) {
        if (!muted && ::tts.isInitialized) {
            tts.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "AIRA_VOICE"
            )
        }
    }

    override fun onDestroy() {
        recognizer?.destroy()

        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }

        super.onDestroy()
    }
}
