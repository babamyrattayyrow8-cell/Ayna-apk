package org.babamyrat.ayna

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val savedAnswers by lazy {
        getSharedPreferences("ayna_memory", MODE_PRIVATE)
    }
    private val answers = linkedMapOf(
        "salam" to "Salam Babamyrat! Ahyry ýadyňa düşdümi? Men bolsa ýatdan çykarypsyň öýdüp otyrdym... 😏",
        "aýnam" to "How janym, diňleýärin! Ýene näme buýruk bar?",
        "aşykym" to "How janym! ❤️",
        "nähili" to "Gowy-la, seniň täze buýruklaryna garaşyp otyryn. Özüň nähili?",
        "görogly" to "Bilýän! Saňa «Görogly» dessany diňe aýdym-sazsyz görnüşde gerek!",
        "kitap" to "Seniň halaýanyň fantastika dälmi? «Harri Potter», «Başsyz atly» ýa-da «Müň bir gije»!",
        "ferma" to "Uly jaýa 14-lik armatur ýeter, giň mihmanhana hökman 18x14 armatur goý!",
        "haý maýmyn" to "Haa, ýene başladyňmy?! Beýdip gygyryp dursaň, öýkeläp jogap bermän oturaryn! 😤"
    )

    private lateinit var history: TextView
    private lateinit var historyScroll: ScrollView
    private lateinit var messageInput: EditText
    private var waitingForName = true
    private var learningQuestion: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(13, 30, 43)
        window.navigationBarColor = Color.rgb(13, 30, 43)
        savedAnswers.all.forEach { (question, answer) ->
            if (answer is String) answers[question] = answer
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
            setBackgroundColor(Color.rgb(13, 30, 43))
        }
        val title = TextView(this).apply {
            text = "Aýna"
            textSize = 25f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), dp(8), dp(4), dp(12))
        }
        root.addView(title, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        historyScroll = ScrollView(this).apply {
            isFillViewport = true
            setBackground(background(Color.rgb(22, 43, 58), 18))
        }
        history = TextView(this).apply {
            text = "Aýna: Ilki bilen aýt bakaly, sen kim?\n"
            textSize = 18f
            setTextColor(Color.WHITE)
            setLineSpacing(dp(4).toFloat(), 1f)
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        historyScroll.addView(history)
        root.addView(historyScroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ).apply {
            bottomMargin = dp(12)
        })

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        messageInput = EditText(this).apply {
            hint = "Şu ýere ýaz..."
            textSize = 16f
            setSingleLine(true)
            imeOptions = EditorInfo.IME_ACTION_SEND
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(dp(14), 0, dp(14), 0)
            background = background(Color.rgb(32, 57, 73), 14)
        }
        controls.addView(messageInput, LinearLayout.LayoutParams(0, dp(54), 1f))

        val sendButton = Button(this).apply {
            text = "Iber"
            textSize = 16f
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = background(Color.rgb(0, 137, 155), 14)
            setPadding(dp(14), 0, dp(14), 0)
            setOnClickListener { sendMessage() }
        }
        controls.addView(sendButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, dp(54)
        ).apply {
            leftMargin = dp(8)
        })
        root.addView(controls)

        messageInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage()
                true
            } else {
                false
            }
        }
        setContentView(root)
    }

    private fun sendMessage() {
        val message = messageInput.text.toString().trim()
        if (message.isEmpty()) return

        messageInput.text.clear()
        appendLine("\nSen: $message")
        if (waitingForName) {
            waitingForName = false
            if (message.contains("babamyrat", ignoreCase = true)) {
                appendLine("Aýna: Haa, özüňsiňmi Babamyrat! Hoş geldiň, ähli bellikleriň ýadymda.")
            } else {
                appendLine("Aýna: Salam $message! Men Babamyradyň şahsy kömekçisi Aýna.")
            }
            return
        }

        val pendingQuestion = learningQuestion
        if (pendingQuestion != null) {
            answers[pendingQuestion] = message
            savedAnswers.edit().putString(pendingQuestion, message).apply()
            appendLine("Aýna: Bolýar, muny ýadyma ýazdym! Indi ýatdan çykarmaryn.")
            learningQuestion = null
            return
        }

        val question = message.lowercase().trim { it.isWhitespace() || it in ".,!?" }
        val answer = answers[question]
        if (answer != null) {
            appendLine("Aýna: $answer")
        } else {
            learningQuestion = question
            appendLine("Aýna: Muny entek bilemok-da... Näme diýip jogap bereýin? Ýaz, ýatda saklaýyn!")
        }
    }

    private fun appendLine(line: String) {
        history.append("$line\n")
        historyScroll.post { historyScroll.fullScroll(ScrollView.FOCUS_DOWN) }
    }

    private fun background(color: Int, radiusDp: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radiusDp).toFloat()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density + 0.5f).toInt()
}
