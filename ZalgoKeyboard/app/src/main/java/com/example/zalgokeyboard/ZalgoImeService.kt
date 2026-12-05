package com.example.zalgokeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputConnection
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.random.Random

class ZalgoImeService : InputMethodService() {
    private var zalgoEnabled = false
    private var russian = true
    private var upper = false
    private var marksPerLetter = 8
    private lateinit var root: LinearLayout
    private lateinit var toggleButton: Button
    private lateinit var strengthLabel: TextView

    private val ruRows = listOf(
        listOf("й","ц","у","к","е","н","г","ш","щ","з","х"),
        listOf("ф","ы","в","а","п","р","о","л","д","ж","э"),
        listOf("я","ч","с","м","и","т","ь","б","ю","ё")
    )
    private val enRows = listOf(
        listOf("q","w","e","r","t","y","u","i","o","p"),
        listOf("a","s","d","f","g","h","j","k","l"),
        listOf("z","x","c","v","b","n","m")
    )
    private val marks = listOf(
        "̍","̎","̄","̅","̿","͛","͒","͗","͑","͆","͊","͋","͌","͐",
        "̖","̗","̘","̙","̜","̝","̞","̟","̠","̤","̥","̦","̩","̪",
        "̫","̬","̭","̮","̯","̰","̱","̲","̳","̀","́","̈"
    )

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 7, 5, 7)
            setBackgroundColor(Color.rgb(25, 22, 34))
        }
        buildKeyboard()
        return root
    }

    private fun buildKeyboard() {
        root.removeAllViews()
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        toggleButton = key(if (zalgoEnabled) "Z̴A̷L̸G̵O̴: ON" else "ZALGO: OFF") {
            zalgoEnabled = !zalgoEnabled
            buildKeyboard()
        }
        top.addView(toggleButton, weightParams(2f))
        top.addView(key(if (russian) "РУ" else "EN") {
            russian = !russian
            buildKeyboard()
        }, weightParams(1f))
        top.addView(key("⇧") {
            upper = !upper
            buildKeyboard()
        }, weightParams(1f))
        root.addView(top)

        val rows = if (russian) ruRows else enRows
        rows.forEach { row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            row.forEach { letter ->
                val shown = if (upper) letter.uppercase() else letter
                line.addView(key(shown) { typeText(shown) }, weightParams(1f))
            }
            root.addView(line)
        }

        val numbers = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        "1234567890".forEach { digit ->
            numbers.addView(key(digit.toString()) { typeText(digit.toString()) }, weightParams(1f))
        }
        root.addView(numbers)

        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        controls.addView(key("−") {
            marksPerLetter = (marksPerLetter - 2).coerceAtLeast(2)
            buildKeyboard()
        }, weightParams(1f))
        strengthLabel = TextView(this).apply {
            text = "$marksPerLetter помех"
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            textSize = 12f
        }
        controls.addView(strengthLabel, weightParams(1.5f))
        controls.addView(key("+") {
            marksPerLetter = (marksPerLetter + 2).coerceAtMost(20)
            buildKeyboard()
        }, weightParams(1f))
        controls.addView(key("⌫") { currentInputConnection?.deleteSurroundingText(1, 0) }, weightParams(1f))
        controls.addView(key("↵") { currentInputConnection?.sendKeyEvent(
            android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER)
        ) }, weightParams(1f))
        root.addView(controls)

        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bottom.addView(key("🌐") {
            russian = !russian
            buildKeyboard()
        }, weightParams(1f))
        bottom.addView(key("ПРОБЕЛ") { currentInputConnection?.commitText(" ", 1) }, weightParams(4f))
        bottom.addView(key(",") { typeText(",") }, weightParams(1f))
        bottom.addView(key(".") { typeText(".") }, weightParams(1f))
        root.addView(bottom)
    }

    private fun typeText(text: String) {
        val output = if (zalgoEnabled) text.map { ch ->
            if (ch.isLetterOrDigit()) {
                buildString {
                    append(ch)
                    repeat(marksPerLetter) { append(marks[Random.nextInt(marks.size)]) }
                }
            } else ch.toString()
        }.joinToString("") else text
        currentInputConnection?.commitText(output, 1)
        if (upper) {
            upper = false
            buildKeyboard()
        }
    }

    private fun key(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 13f
            setTextColor(Color.WHITE)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(75, 48, 105)))
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(0, dp(46), 1f).apply {
                setMargins(2, 3, 2, 3)
            }
        }

    private fun weightParams(weight: Float) =
        LinearLayout.LayoutParams(0, dp(46), weight).apply { setMargins(1, 2, 1, 2) }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
