package com.breasy.prank

import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.AlertDialog
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsetsController
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class WalletActivity : AppCompatActivity() {

    private lateinit var tvWalletAmount: TextView
    private lateinit var btnCoinsTopup: View
    private lateinit var coinSearchSheet: View
    private var isCoinSearchOpen = false
    private var dotsStarted = false
    private var currentCents: Long = 10L
    private var secretTapCount = 0
    private var lastTapTime = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wallet)

        currentCents = BalanceStore.getCents(this)
        tvWalletAmount = findViewById(R.id.tvWalletAmount)
        btnCoinsTopup = findViewById(R.id.btnCoinsTopup)
        coinSearchSheet = findViewById(R.id.coinSearchSheet)

        tvWalletAmount.text = BalanceStore.formatCents(currentCents)

        findViewById<View>(R.id.btnWalletBack).setOnClickListener {
            if (isCoinSearchOpen) {
                closeCoinSearchSheet()
            } else {
                finish()
            }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isCoinSearchOpen) {
                    closeCoinSearchSheet()
                } else {
                    finish()
                }
            }
        })

        findViewById<View>(R.id.walletBalanceTrigger).setOnClickListener {
            registerSecretTap()
        }

        findViewById<View>(R.id.coinTopupContainer).setOnClickListener {
            if (isCoinSearchOpen) {
                closeCoinSearchSheet()
            } else {
                openCoinSearchSheet()
            }
        }

        // Toccando lo spazio libero del foglio bianco sopra il pannello blu si richiude la ricerca
        findViewById<View>(R.id.walletSheetRoot).setOnClickListener {
            if (isCoinSearchOpen) {
                closeCoinSearchSheet()
            }
        }

        findViewById<View>(R.id.btnWalletGpay).setOnClickListener {
            Toast.makeText(this, "Seleziona prima un distributore", Toast.LENGTH_SHORT).show()
        }

        findViewById<View>(R.id.btnWalletAddMethod).setOnClickListener {
            Toast.makeText(this, "Nessun nuovo metodo disponibile", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openCoinSearchSheet() {
        isCoinSearchOpen = true
        btnCoinsTopup.setBackgroundResource(R.drawable.bg_navy_coins_btn_active)
        setNavigationBarTheme(dark = true)

        coinSearchSheet.visibility = View.VISIBLE
        coinSearchSheet.post {
            val slideFrom = coinSearchSheet.height.toFloat().coerceAtLeast(600f)
            coinSearchSheet.translationY = slideFrom
            coinSearchSheet.animate()
                .translationY(0f)
                .setDuration(260L)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }

        if (!dotsStarted) {
            dotsStarted = true
            startCoinDotsWaveAnimation()
        }
    }

    private fun closeCoinSearchSheet() {
        isCoinSearchOpen = false
        btnCoinsTopup.setBackgroundResource(R.drawable.bg_navy_coins_btn)
        setNavigationBarTheme(dark = false)

        val slideTo = coinSearchSheet.height.toFloat().coerceAtLeast(600f)
        coinSearchSheet.animate()
            .translationY(slideTo)
            .setDuration(220L)
            .setInterpolator(DecelerateInterpolator())
            .withEndAction {
                if (!isCoinSearchOpen) {
                    coinSearchSheet.visibility = View.GONE
                }
            }
            .start()
    }

    private fun setNavigationBarTheme(dark: Boolean) {
        window.navigationBarColor = if (dark) Color.parseColor("#213550") else Color.parseColor("#F4F4F4")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.setSystemBarsAppearance(
                if (dark) 0 else WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            )
        }
    }

    private fun startCoinDotsWaveAnimation() {
        val density = resources.displayMetrics.density
        val jumpPx = -5.0f * density
        val dots = listOf<View>(
            findViewById(R.id.coinDot1),
            findViewById(R.id.coinDot2),
            findViewById(R.id.coinDot3)
        )
        dots.forEachIndexed { index, dot ->
            val jumpUp = ObjectAnimator.ofFloat(dot, "translationY", 0f, jumpPx).apply {
                duration = 320L
                interpolator = AccelerateDecelerateInterpolator()
            }
            val jumpDown = ObjectAnimator.ofFloat(dot, "translationY", jumpPx, 0f).apply {
                duration = 320L
                interpolator = AccelerateDecelerateInterpolator()
            }
            val pause = ObjectAnimator.ofFloat(dot, "translationY", 0f, 0f).apply {
                duration = 420L
            }
            val alphaPulse = ObjectAnimator.ofFloat(dot, "alpha", 0.45f, 1.0f, 0.45f).apply {
                duration = 640L
            }
            val wave = AnimatorSet().apply {
                play(jumpUp).with(alphaPulse)
                play(jumpDown).after(jumpUp)
                play(pause).after(jumpDown)
            }
            AnimatorSet().apply {
                play(wave)
                startDelay = (index * 165).toLong()
                addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: android.animation.Animator) {
                        if (dot.isAttachedToWindow) {
                            startDelay = 0L
                            start()
                        }
                    }
                })
                start()
            }
        }
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }

    private fun registerSecretTap() {
        val now = System.currentTimeMillis()
        if (now - lastTapTime > 1500L) {
            secretTapCount = 0
        }
        lastTapTime = now
        secretTapCount++
        if (secretTapCount >= 5) {
            secretTapCount = 0
            showSecretBalancePanel()
        }
    }

    private fun showSecretBalancePanel() {
        val currentDecimal = String.format(Locale.US, "%.2f", currentCents / 100.0)

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(52, 28, 52, 12)
        }

        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = "Es. 5.00 oppure 2.30"
            setText(currentDecimal)
            setSelection(text.length)
        }
        container.addView(input)

        val presetRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 20, 0, 4)
        }

        val presets = listOf("0,10 €" to "0.10", "5,00 €" to "5.00", "50,00 €" to "50.00", "950 €" to "950.00")
        for ((label, rawVal) in presets) {
            val btn = Button(this).apply {
                text = label
                textSize = 11f
                setPadding(4, 8, 4, 8)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginEnd = 6
                }
                setOnClickListener {
                    input.setText(rawVal)
                    input.setSelection(input.text.length)
                }
            }
            presetRow.addView(btn)
        }
        container.addView(presetRow)

        AlertDialog.Builder(this)
            .setTitle("Imposta Credito (€)")
            .setMessage("Inserisci qualsiasi importo da mostrare:")
            .setView(container)
            .setPositiveButton("Applica") { _, _ ->
                val newCents = BalanceStore.parseToCents(input.text.toString())
                if (newCents != null) {
                    animateToCents(newCents)
                }
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    private fun animateToCents(targetCents: Long) {
        val startCents = currentCents
        currentCents = targetCents
        BalanceStore.setCents(this, targetCents)

        ValueAnimator.ofFloat(startCents.toFloat(), targetCents.toFloat()).apply {
            duration = 450L
            addUpdateListener { anim ->
                val centsNow = (anim.animatedValue as Float).toLong()
                tvWalletAmount.text = BalanceStore.formatCents(centsNow)
            }
            start()
        }
    }
}
