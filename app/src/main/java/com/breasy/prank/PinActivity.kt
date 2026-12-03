package com.breasy.prank

import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.SimpleColorFilter
import com.airbnb.lottie.model.KeyPath

class PinActivity : AppCompatActivity() {

    private val enteredDigits = StringBuilder()
    private lateinit var boxes: List<TextView>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pin)

        val lottieFingerprint = findViewById<LottieAnimationView>(R.id.lottieFingerprint)
        lottieFingerprint.addValueCallback(
            KeyPath("**"),
            LottieProperty.COLOR_FILTER
        ) { SimpleColorFilter(Color.WHITE) }

        boxes = listOf(
            findViewById(R.id.pinBox1),
            findViewById(R.id.pinBox2),
            findViewById(R.id.pinBox3),
            findViewById(R.id.pinBox4),
            findViewById(R.id.pinBox5),
            findViewById(R.id.pinBox6)
        )

        val digitIds = listOf(
            R.id.key0 to "0",
            R.id.key1 to "1",
            R.id.key2 to "2",
            R.id.key3 to "3",
            R.id.key4 to "4",
            R.id.key5 to "5",
            R.id.key6 to "6",
            R.id.key7 to "7",
            R.id.key8 to "8",
            R.id.key9 to "9"
        )

        for ((id, digit) in digitIds) {
            findViewById<TextView>(id).setOnClickListener {
                if (enteredDigits.length < 6) {
                    enteredDigits.append(digit)
                    updateBoxes()
                    if (enteredDigits.length == 6) {
                        boxes[5].postDelayed({ finish() }, 180L)
                    }
                }
            }
        }

        findViewById<android.view.View>(R.id.keyBackspace).setOnClickListener {
            if (enteredDigits.isNotEmpty()) {
                enteredDigits.deleteCharAt(enteredDigits.length - 1)
                updateBoxes()
            }
        }

        findViewById<android.view.View>(R.id.keyFingerprint).setOnClickListener {
            finish()
        }

        findViewById<android.view.View>(R.id.tvForgotPin).setOnClickListener {
            Toast.makeText(this, "Inserisci un PIN qualsiasi a 6 cifre", Toast.LENGTH_SHORT).show()
        }

        updateBoxes()
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }

    private fun updateBoxes() {
        for (i in 0 until 6) {
            boxes[i].text = if (i < enteredDigits.length) "•" else ""
            boxes[i].setBackgroundResource(
                if (i == enteredDigits.length) R.drawable.bg_pin_box_active else R.drawable.bg_pin_box_normal
            )
        }
    }
}
