package com.breasy.prank

import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.style.MetricAffectingSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var vpPaymentCards: ViewPager2
    private lateinit var dashIndicatorContainer: LinearLayout
    private var secretTapCount = 0
    private var lastTapTime = 0L
    private var initializedPage = false
    private var cardSlotSidePaddingPx = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tvLine1 = findViewById<TextView>(R.id.tvGreetingLine1)
        val poppinsBold = ResourcesCompat.getFont(this, R.font.poppins_bold)
        val poppinsItalic = ResourcesCompat.getFont(this, R.font.poppins_italic)
        val spannable = SpannableString("Ehi Rohan,")
        if (poppinsBold != null) {
            spannable.setSpan(CustomTypefaceSpan(poppinsBold), 0, 3, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        if (poppinsItalic != null) {
            spannable.setSpan(CustomTypefaceSpan(poppinsItalic), 4, 10, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        tvLine1.text = spannable

        // 5 tap rapidi su "Ehi Rohan," oppure su "I tuoi metodi di pagamento" aprono il pannello segreto
        findViewById<View>(R.id.greetingTrigger).setOnClickListener { registerSecretTap() }
        findViewById<View>(R.id.tvMethodsTitle).setOnClickListener { registerSecretTap() }

        findViewById<View>(R.id.btnGiftHex).setOnClickListener { view ->
            pulseClick(view)
            Toast.makeText(this, "Nessuna promozione attiva al momento", Toast.LENGTH_SHORT).show()
        }

        findViewById<View>(R.id.btnProfileHex).setOnClickListener { view ->
            pulseClick(view)
            startActivity(Intent(this, PinActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        vpPaymentCards = findViewById(R.id.vpPaymentCards)
        dashIndicatorContainer = findViewById(R.id.dashIndicatorContainer)

        val screenWidth = resources.displayMetrics.widthPixels
        cardSlotSidePaddingPx = (screenWidth * 0.0346f).toInt()
        val pagerSidePaddingPx = (screenWidth * 0.1818f).toInt()
        val cardHeightPx = (screenWidth * 0.351f).toInt()

        vpPaymentCards.layoutParams = vpPaymentCards.layoutParams.apply {
            height = cardHeightPx
        }
        vpPaymentCards.setPadding(pagerSidePaddingPx, 0, pagerSidePaddingPx, 0)
        vpPaymentCards.offscreenPageLimit = 4

        vpPaymentCards.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateDashIndicators(position, 4)
            }
        })

        startLoadingDotsWaveAnimation()
    }

    override fun onResume() {
        super.onResume()
        refreshCarousel()
    }

    private fun refreshCarousel() {
        val formattedBalance = BalanceStore.formatCents(BalanceStore.getCents(this))
        val targetPos = if (!initializedPage) 1 else vpPaymentCards.currentItem
        initializedPage = true

        vpPaymentCards.adapter = PaymentCarouselAdapter(
            balanceText = formattedBalance,
            slotSidePaddingPx = cardSlotSidePaddingPx,
            onWalletClick = {
                startActivity(Intent(this, WalletActivity::class.java))
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            },
            onGpayClick = {
                Toast.makeText(this, "Google Pay collegato", Toast.LENGTH_SHORT).show()
            },
            onKeyClick = {
                Toast.makeText(this, "Avvicina la chiavetta al distributore", Toast.LENGTH_SHORT).show()
            },
            onAddClick = {
                Toast.makeText(this, "Nessun nuovo metodo disponibile", Toast.LENGTH_SHORT).show()
            }
        )
        vpPaymentCards.setCurrentItem(targetPos, false)
        updateDashIndicators(targetPos, 4)
    }

    private fun updateDashIndicators(selected: Int, total: Int) {
        dashIndicatorContainer.removeAllViews()
        val density = resources.displayMetrics.density
        for (i in 0 until total) {
            val dash = View(this)
            val widthPx = ((if (i == selected) 22 else 10) * density).toInt()
            val heightPx = (3.0f * density).toInt().coerceAtLeast(3)
            val params = LinearLayout.LayoutParams(widthPx, heightPx).apply {
                marginStart = (3 * density).toInt()
                marginEnd = (3 * density).toInt()
            }
            dash.layoutParams = params
            dash.setBackgroundResource(
                if (i == selected) R.drawable.bg_dash_active else R.drawable.bg_dash_inactive
            )
            dashIndicatorContainer.addView(dash)
        }
    }

    private fun startLoadingDotsWaveAnimation() {
        val density = resources.displayMetrics.density
        val jumpPx = -5.5f * density
        val dots = listOf<View>(
            findViewById(R.id.loadDot1),
            findViewById(R.id.loadDot2),
            findViewById(R.id.loadDot3)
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

    private fun pulseClick(view: View) {
        view.animate().scaleX(0.92f).scaleY(0.92f).setDuration(80).withEndAction {
            view.animate().scaleX(1f).scaleY(1f).setDuration(80).start()
        }.start()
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
        val currentCents = BalanceStore.getCents(this)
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
                    BalanceStore.setCents(this, newCents)
                    refreshCarousel()
                }
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    private class CustomTypefaceSpan(private val newType: Typeface) : MetricAffectingSpan() {
        override fun updateDrawState(ds: TextPaint) {
            applyCustomTypeFace(ds, newType)
        }

        override fun updateMeasureState(paint: TextPaint) {
            applyCustomTypeFace(paint, newType)
        }

        private fun applyCustomTypeFace(paint: Paint, tf: Typeface) {
            paint.typeface = tf
        }
    }

    class PaymentCarouselAdapter(
        private val balanceText: String,
        private val slotSidePaddingPx: Int,
        private val onWalletClick: () -> Unit,
        private val onGpayClick: () -> Unit,
        private val onKeyClick: () -> Unit,
        private val onAddClick: () -> Unit
    ) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

        class SimpleVH(view: View) : RecyclerView.ViewHolder(view)

        override fun getItemViewType(position: Int): Int = position

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val inflater = LayoutInflater.from(parent.context)
            val layoutId = when (viewType) {
                0 -> R.layout.item_card_gpay
                1 -> R.layout.item_card_wallet
                2 -> R.layout.item_card_key
                else -> R.layout.item_card_add
            }
            val view = inflater.inflate(layoutId, parent, false)
            view.setPadding(slotSidePaddingPx, 0, slotSidePaddingPx, 0)
            return SimpleVH(view)
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            when (position) {
                0 -> holder.itemView.setOnClickListener { onGpayClick() }
                1 -> {
                    holder.itemView.findViewById<TextView>(R.id.tvCardBalance).text = balanceText
                    holder.itemView.setOnClickListener { onWalletClick() }
                }
                2 -> holder.itemView.setOnClickListener { onKeyClick() }
                else -> holder.itemView.setOnClickListener { onAddClick() }
            }
        }

        override fun getItemCount(): Int = 4
    }
}
