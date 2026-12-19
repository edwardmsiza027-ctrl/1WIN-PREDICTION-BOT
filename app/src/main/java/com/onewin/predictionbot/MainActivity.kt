package com.onewin.predictionbot

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.graphics.Typeface

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.rgb(12, 18, 35))
        }

        val title = TextView(this).apply {
            text = "1WIN PREDICTION BOT"
            textSize = 26f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        layout.addView(title)

        val subtitle = TextView(this).apply {
            text = "Choose your game"
            textSize = 17f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 25)
        }

        layout.addView(subtitle)

        val games = listOf(
            "AVIATOR ✈️",
            "MINES 💣",
            "DICE 🎲",
            "COIN 🪙"
        )

        games.forEach { game ->
            val button = Button(this).apply {
                text = game
                textSize = 18f
                setOnClickListener {
                    Toast.makeText(
                        this@MainActivity,
                        "$game selected",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            layout.addView(
                button,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    65
                ).apply {
                    bottomMargin = 12
                }
            )
        }

        setContentView(layout)
    }
}
