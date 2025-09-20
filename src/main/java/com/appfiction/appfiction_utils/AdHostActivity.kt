package com.appfiction.appfiction_utils

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.appfiction.appfiction_utils.databinding.ActivityAdHostBinding

class AdHostActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdHostBinding

    private val handler = Handler(Looper.getMainLooper())
    private val timeoutRunnable = Runnable { finish() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)

        binding = ActivityAdHostBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configurable background (optional, defaults to white)
        val bgColor = intent.getIntExtra(AdHostExtras.BG_COLOR, Color.WHITE)
        binding.adHostRoot.setBackgroundColor(bgColor)

        val eventKey = intent.getStringExtra(AdHostExtras.EVENT) ?: ""
        val adUnitId = intent.getStringExtra(AdHostExtras.AD_UNIT_ID)
        val frequency = intent.getIntExtra(AdHostExtras.FREQUENCY, 1)

        // fallback auto-close (23s)
        handler.postDelayed(timeoutRunnable, 23000)

        // Call your ad manager with full parameters
        InterstitialAdManager.showAdIfNeeded(
            activity = this,
            eventKey = eventKey,
            adUnitId = adUnitId,
            frequency = frequency,
            false
        ) {
            handler.removeCallbacks(timeoutRunnable)
            finish()
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(timeoutRunnable)
    }

    companion object {
        fun launch(
            context: Context,
            event: String,
            adUnitId: String?,
            frequency: Int = 1,
            bgColor: Int = Color.WHITE
        ) {
            val intent = Intent(context, AdHostActivity::class.java).apply {
                putExtra(AdHostExtras.EVENT, event)
                putExtra(AdHostExtras.AD_UNIT_ID, adUnitId)
                putExtra(AdHostExtras.FREQUENCY, frequency)
                putExtra(AdHostExtras.BG_COLOR, bgColor)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }


    object AdHostExtras {
        const val EVENT = "EVENT"
        const val AD_UNIT_ID = "AD_UNIT_ID"
        const val FREQUENCY = "FREQUENCY"
        const val BG_COLOR = "BG_COLOR"
    }

}
