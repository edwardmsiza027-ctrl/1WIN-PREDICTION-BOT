package com.onewin.predictionbot

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.drawable.GradientDrawable
import java.util.Locale
import kotlin.random.Random

class MainActivity : Activity() {

    private val totalTiles = 25
    private var mineCount = 3
    private val suggestionCount = 3
    private val suggestions = mutableSetOf<Int>()

    private lateinit var board: GridLayout
    private lateinit var mineText: TextView
    private lateinit var probabilityText: TextView
    private lateinit var resultText: TextView

    private val dark = Color.rgb(12, 18, 35)
    private val panel = Color.rgb(29, 42, 65)
    private val green = Color.rgb(30, 180, 105)
    private val white = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showScreen()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun background(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(12).toFloat()
        }
    }

    private fun text(
        value: String,
        size: Float,
        color: Int = white,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
    }

    private fun showScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(16), dp(20), dp(16), dp(20))
            setBackgroundColor(dark)
        }

        val scroll = ScrollView(this)
        scroll.addView(root)

        root.addView(
            text("💣 MINES PREDICTION", 25f, green, true),
            matchWrap()
        )

        root.addView(
            text("Probability-based Mines assistant", 14f,
                Color.LTGRAY),
            matchWrap()
        )

        root.addView(space(20))

        root.addView(
            text("SELECT NUMBER OF MINES", 17f, white, true),
            matchWrap()
        )

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val minus = Button(this).apply {
            text = "−"
            setOnClickListener {
                if (mineCount > 1) {
                    mineCount--
                    updateScreen()
                }
            }
        }

        mineText = text("$mineCount MINES", 18f, green, true)

        val plus = Button(this).apply {
            text = "+"
            setOnClickListener {
                if (mineCount < 24) {
                    mineCount++
                    updateScreen()
                }
            }
        }

        controls.addView(minus)
        controls.addView(mineText, LinearLayout.LayoutParams(
            0, dp(55), 1f
        ))
        controls.addView(plus)

        root.addView(controls, matchWrap())
        root.addView(space(18))

        probabilityText = text("", 15f, white, true)
        probabilityText.setPadding(dp(10), dp(14), dp(10), dp(14))
        probabilityText.background = background(panel)

        root.addView(probabilityText, matchWrap())
        root.addView(space(20))

        root.addView(
            text("MINES BOARD — 5 × 5", 19f, white, true),
            matchWrap()
        )

        root.addView(space(10))

        board = GridLayout(this).apply {
            columnCount = 5
            rowCount = 5
        }

        root.addView(board, matchWrap())

        root.addView(space(16))

        val predict = Button(this).apply {
            text = "GENERATE SUGGESTED TILES"
            textSize = 15f
            setOnClickListener {
                generateSuggestions()
            }
        }

        root.addView(predict, matchWrap())

        val reset = Button(this).apply {
            text = "RESET BOARD"
            setOnClickListener {
                suggestions.clear()
                updateScreen()
            }
        }

        root.addView(reset, matchWrap())

        resultText = text(
            "Choose your mine count and generate sample tiles.",
            15f, green, true
        )
        resultText.setPadding(dp(8), dp(18), dp(8), dp(10))

        root.addView(resultText, matchWrap())

        root.addView(space(12))

        root.addView(
            text(
                "IMPORTANT: These are random sample selections, " +
                "not verified safe tiles. Random games cannot be " +
                "predicted with certainty.",
                12f, Color.LTGRAY
            ),
            matchWrap()
        )

        setContentView(scroll)
        updateScreen()
    }

    private fun matchWrap(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
    }

    private fun space(height: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                1, dp(height)
            )
        }
    }

    private fun generateSuggestions() {
        suggestions.clear()

        val picks = (0 until totalTiles)
            .shuffled()
            .take(suggestionCount)

        suggestions.addAll(picks)

        resultText.text =
            "3 RANDOM SAMPLE TILES SELECTED\n" +
            picks.sorted().joinToString("  •  ") {
                "Tile ${it + 1}"
            }

        updateScreen()
    }

    private fun updateScreen() {
        mineText.text = "$mineCount MINES"

        val safeTiles = totalTiles - mineCount
        val singleChance = safeTiles.toDouble() / totalTiles

        var allChance = 1.0
        repeat(suggestionCount) { index ->
            allChance *=
                (safeTiles - index).toDouble() /
                (totalTiles - index)
        }

        probabilityText.text =
            "SAFE TILES: $safeTiles / 25\n" +
            "CHANCE ONE RANDOM TILE IS SAFE: " +
            String.format(Locale.US, "%.1f%%", singleChance * 100) +
            "\nCHANCE ALL 3 RANDOM PICKS ARE SAFE: " +
            String.format(Locale.US, "%.1f%%", allChance * 100)

        board.removeAllViews()

        for (i in 0 until totalTiles) {
            val selected = suggestions.contains(i)

            val tile = TextView(this).apply {
                text = if (selected) "✓" else "?"
                textSize = 22f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setTextColor(white)
                background = background(
                    if (selected) green else panel
                )
            }

            val params = GridLayout.LayoutParams(
                GridLayout.spec(i / 5, 1f),
                GridLayout.spec(i % 5, 1f)
            ).apply {
                width = 0
                height = dp(55)
                setMargins(dp(3), dp(3), dp(3), dp(3))
            }

            board.addView(tile, params)
        }
    }
}
