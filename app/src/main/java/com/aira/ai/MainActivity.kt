
package com.aira.ai

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.AlarmClock
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var root: LinearLayout
    private lateinit var status: TextView
    private lateinit var input: EditText
    private lateinit var tts: TextToSpeech

    private var recognizer: SpeechRecognizer? = null
    private var muted = false
    private var waitingForMessage = false
    private var voiceNoteMode = false
    private var ttsReady = false

    private val scope = MainScope()

    private val navy = Color.rgb(3, 7, 28)
    private val blue = Color.rgb(0, 170, 255)
    private val purple = Color.rgb(125, 45, 255)
    private val white = Color.WHITE

    private val model by lazy {
        Firebase.ai(
            backend = GenerativeBackend.googleAI()
        ).generativeModel("gemini-2.5-flash")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = navy
        window.navigationBarColor = navy

        tts = TextToSpeech(this, this)

        createInterface()
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            val language = tts.setLanguage(Locale("hi", "IN"))

            ttsReady =
                language != TextToSpeech.LANG_MISSING_DATA &&
                language != TextToSpeech.LANG_NOT_SUPPORTED

            if (!ttsReady) {
                ttsReady = tts.setLanguage(Locale.US) >=
                    TextToSpeech.LANG_AVAILABLE
            }
        }
    }

    private fun createInterface() {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(navy)

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(16, 20, 16, 25)
        }

        scroll.addView(root)
        setContentView(scroll)

        addText("AIRA AI", 34, blue)
        addText("YOUR PERSONAL AI ASSISTANT", 14, white)

        val avatar = TextView(this).apply {
            text = "👩🏻‍💻"
            textSize = 76f
            gravity = Gravity.CENTER
            background = rounded(Color.rgb(15, 25, 75), 100)
        }

        val avatarParams = LinearLayout.LayoutParams(190, 190)
        avatarParams.setMargins(0, 22, 0, 15)
        root.addView(avatar, avatarParams)

        addText("नमस्ते! मैं AIRA AI हूँ", 22, white)
        addText("Ankaj, आपका क्या आदेश है?", 18, white)

        status = addText("● AIRA READY", 18, Color.GREEN)

        input = EditText(this).apply {
            hint = "यहाँ अपना आदेश लिखें..."
            setHintTextColor(Color.LTGRAY)
            setTextColor(white)
            textSize = 17f
            setSingleLine(false)
            minLines = 1
            maxLines = 3
            setPadding(15, 12, 15, 12)
            background = rounded(Color.rgb(22, 37, 67), 16)
        }

        root.addView(input, matchParams())

        addButton("SEND", blue) {
            val message = input.text.toString().trim()
            input.text.clear()
            handleCommand(message)
        }

        addButton("🎙 START LISTENING", purple) {
            startListening()
        }

        addButton("■ STOP", Color.RED) {
            recognizer?.cancel()
            tts.stop()
            status.text = "AIRA STOPPED"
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

        addText("QUICK ACCESS", 23, blue)

        val grid = GridLayout(this).apply {
            columnCount = 2
        }

        root.addView(grid, matchParams())

        addTile(grid, "▶ YouTube", blue) {
            openYouTube("")
        }

        addTile(grid, "🟢 WhatsApp", Color.GREEN) {
            openWhatsApp()
        }

        addTile(grid, "📷 Camera", blue) {
            openCamera()
        }

        addTile(grid, "📞 Calling", purple) {
            openDialer()
        }

        addTile(grid, "🌤 Weather", blue) {
            openWeather()
        }

        addTile(grid, "⏰ Alarm", purple) {
            setAlarm()
        }

        addTile(grid, "📅 Date & Time", blue) {
            tellDateTime()
        }

        addTile(grid, "🧮 Calculator", purple) {
            openCalculator()
        }

        addTile(grid, "📝 Voice Notes", blue) {
            voiceNoteMode = true
            speak("अपना नोट बोलिए")
            startListening()
        }

        addTile(grid, "🎵 ElevenLabs Voice", purple) {
            showMessage(
                "ElevenLabs",
                "ElevenLabs की API integration अभी बाकी है।"
            )
        }

        addTile(grid, "🧠 Gemini AI", blue) {
            status.text = "GEMINI SELECTED"
            speak("Gemini AI चुना गया है")
        }

        addTile(grid, "▦ More Apps", purple) {
            showMoreApps()
        }

        addText("⚙ SETTINGS", 21, blue)

        addButton("OPEN SETTINGS", purple) {
            showSettings()
        }

        addText("AIRA AI • PERSONAL ASSISTANT", 14, Color.LTGRAY)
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
        val view = TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setPadding(5, 10, 5, 10)
        }

        root.addView(view, matchParams())
        return view
    }

    private fun addButton(
        label: String,
        color: Int,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            textSize = 16f
            setTextColor(white)
            isAllCaps = false
            background = rounded(color, 18)
        }

        val params = matchParams()
        params.setMargins(0, 7, 0, 7)

        root.addView(button, params)
        button.setOnClickListener {
            action()
        }
    }

    private fun addTile(
        grid: GridLayout,
        label: String,
        color: Int,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            textSize = 14f
            setTextColor(white)
            isAllCaps = false
            background = rounded(Color.rgb(9, 22, 65), 18)
        }

        val params = GridLayout.LayoutParams().apply {
            width = 0
            height = 105
            columnSpec = GridLayout.spec(
                GridLayout.UNDEFINED, 1f
            )
            setMargins(5, 5, 5, 5)
        }

        grid.addView(button, params)

        button.setOnClickListener {
            action()
        }
    }

    private fun speak(message: String) {
        if (!muted && ttsReady) {
            tts.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "AIRA_SPEECH"
            )
        }
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            speak("इस फोन में वॉइस पहचान उपलब्ध नहीं है")
            return
        }

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                100
            )
            return
        }

        try {
            recognizer?.destroy()

            recognizer = SpeechRecognizer.createSpeechRecognizer(this)

            recognizer?.setRecognitionListener(
                object : RecognitionListener {

                    override fun onReadyForSpeech(params: Bundle?) {
                        status.text = "● LISTENING..."
                    }

                    override fun onBeginningOfSpeech() {}

                    override fun onRmsChanged(rmsdB: Float) {}

                    override fun onBufferReceived(buffer: ByteArray?) {}

                    override fun onEndOfSpeech() {
                        status.text = "● PROCESSING..."
                    }

                    override fun onError(error: Int) {
                        status.text = "VOICE ERROR - TRY AGAIN"
                    }

                    override fun onResults(results: Bundle?) {
                        val words = results?.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION
                        )

                        val spoken = words?.firstOrNull()

                        if (!spoken.isNullOrBlank()) {
                            if (voiceNoteMode) {
                                voiceNoteMode = false
                                saveVoiceNote(spoken)
                            } else {
                                handleCommand(spoken)
                            }
                        }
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
            ).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE,
                    "hi-IN"
                )
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,
                    "hi-IN"
                )
            }

            recognizer?.startListening(intent)

        } catch (e: Exception) {
            status.text = "MIC NOT AVAILABLE"
            speak("माइक्रोफोन शुरू नहीं हो पाया")
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == 100 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            startListening()
        } else {
            speak("माइक्रोफोन की अनुमति जरूरी है")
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
                status.text = "PLEASE SPEAK OR TYPE YOUR MESSAGE"
            }

            command.contains("camera") ||
            command.contains("कैमरा") -> {
                speak("कैमरा खोल रही हूँ")
                openCamera()
            }

            command.contains("calculator") ||
            command.contains("कैलकुलेटर") -> {
                openCalculator()
            }

            command.contains("calling") ||
            command.contains("call") ||
            command.contains("फोन") -> {
                openDialer()
            }

            command.contains("alarm") ||
            command.contains("अलार्म") -> setAlarm()

            command.contains("weather") ||
            command.contains("मौसम") -> openWeather()

            command.contains("time") ||
            command.contains("समय") ||
            command.contains("date") ||
            command.contains("तारीख") -> tellDateTime()

            command.contains("note") ||
            command.contains("नोट") -> {
                voiceNoteMode = true
                speak("अपना नोट बोलिए")
                startListening()
            }

            else -> askGemini(raw)
        }
    }

    private fun askGemini(question: String) {
        status.text = "GEMINI THINKING..."

        scope.launch {
            try {
                val prompt = """
                    You are AIRA, Ankaj's personal AI assistant.
                    Understand Hindi, English and Hinglish.
                    Reply in the language used by the user.
                    Be helpful, clear and friendly.

                    User: $question
                """.trimIndent()

                val response = model.generateContent(prompt)
                val answer = response.text ?: "मुझे जवाब नहीं मिला।"

                status.text = "● GEMINI READY"
                speak(answer)

                showMessage("AIRA AI", answer)

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                status.text = "GEMINI CONNECTION ERROR"

                showMessage(
                    "AI Connection Error",
                    "Gemini से कनेक्शन नहीं हो पाया। इंटरनेट, Firebase setup और App Check जाँचें।\n\n${e.message ?: "Unknown error"}"
                )
            }
        }
    }

    private fun openYouTube(query: String) {
        try {
            if (query.isNotBlank()) {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val url =
                    "https://www.youtube.com/results?search_query=$encoded"

                startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(url))
                )
            } else {
                val launch = packageManager.getLaunchIntentForPackage(
                    "com.google.android.youtube"
                )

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
            val launch = packageManager.getLaunchIntentForPackage(
                "com.whatsapp"
            )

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
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                setPackage("com.whatsapp")
                putExtra(Intent.EXTRA_TEXT, message)
            }

            startActivity(intent)
            status.text = "MESSAGE READY IN WHATSAPP"
            speak("मैसेज व्हाट्सएप में तैयार है। भेजने से पहले जाँच लें।")

        } catch (e: Exception) {
            try {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                }

                startActivity(
                    Intent.createChooser(intent, "Send message")
                )
            } catch (ex: Exception) {
                speak("मैसेज शेयर नहीं हो पाया")
            }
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
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_APP_CALCULATOR)
            }
            startActivity(intent)
        } catch (e: Exception) {
            speak("कैलकुलेटर नहीं मिला")
        }
    }

    private fun setAlarm() {
        try {
            val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_MESSAGE, "AIRA Alarm")
            }
            startActivity(intent)
        } catch (e: Exception) {
            speak("अलार्म ऐप उपलब्ध नहीं है")
        }
    }

    private fun openWeather() {
        try {
            val query = URLEncoder.encode("weather near me", "UTF-8")
            val url = "https://www.google.com/search?q=$query"

            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
            )
        } catch (e: Exception) {
            speak("मौसम की जानकारी नहीं खुल पाई")
        }
    }

    private fun tellDateTime() {
        val time = SimpleDateFormat(
            "hh:mm a",
            Locale.getDefault()
        ).format(Date())
                val date = SimpleDateFormat(
            "dd MMMM yyyy",
            Locale.getDefault()
        ).format(Date())

        speak("अभी समय है $time और आज तारीख है $date")
    }
}

  
