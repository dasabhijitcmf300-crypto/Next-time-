package com.example.services

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.example.MainActivity
import com.example.R
import com.example.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppMonitorAccessibilityService : AccessibilityService() {
    private var lastAppPackage: String = ""
    private val scope = CoroutineScope(Dispatchers.IO)
    private val appRewardCooldowns = mutableMapOf<String, Long>()

    private var windowManager: WindowManager? = null
    private var floatingView: View? = null
    private var timerJob: Job? = null
    
    private var currentTimerValue = 60
    private var isClaimReady = false
    private var currentlyTrackedPackage: String? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return
            val className = event.className?.toString() ?: ""

            // Ignore window state changes caused by our own floating view
            if (packageName == applicationContext.packageName) {
                if (className.startsWith("android.widget") || className.startsWith("android.view")) {
                    return
                }
                // If it's our MainActivity, remove the view and return
                scope.launch(Dispatchers.Main) { removeFloatingView() }
                lastAppPackage = packageName
                return
            }

            // Ignore system UI (notification shade) to keep timer running
            if (packageName == "com.android.systemui") {
                return
            }
            
            if (packageName != lastAppPackage) {
                lastAppPackage = packageName
                checkIfAppIsTracked(packageName)
            }
        }
    }

    private fun checkIfAppIsTracked(packageName: String) {
        val currentTime = System.currentTimeMillis()
        val lastRewardTime = appRewardCooldowns[packageName] ?: 0L
        val cooldownPeriod = 5 * 60 * 1000L // 5 minutes cooldown
        
        if (currentTime - lastRewardTime < cooldownPeriod) {
            scope.launch(Dispatchers.Main) { removeFloatingView() }
            return // Still in cooldown
        }

        scope.launch {
            val db = AppDatabase.getDatabase(applicationContext)
            val selectedApps = db.selectedAppDao().getSelectedApps()
            
            val trackedApp = selectedApps.find { it.packageName == packageName }
            if (trackedApp != null) {
                withContext(Dispatchers.Main) {
                    if (currentlyTrackedPackage != packageName) {
                        showFloatingTimer(packageName, trackedApp.appName)
                    }
                }
            } else {
                withContext(Dispatchers.Main) {
                    removeFloatingView()
                }
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun showFloatingTimer(packageName: String, appName: String) {
        removeFloatingView() // Remove any existing view
        
        currentlyTrackedPackage = packageName
        currentTimerValue = 60
        isClaimReady = false

        // Create programmatic view
        val context = this
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val paddingV = (6 * resources.displayMetrics.density).toInt()
            val paddingH = (16 * resources.displayMetrics.density).toInt()
            setPadding(paddingH, paddingV, paddingH, paddingV)
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = 100f * resources.displayMetrics.density
            }
            elevation = 8f * resources.displayMetrics.density
        }

        val logoLayout = LinearLayout(context).apply {
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#4CAF50")) // Green
                cornerRadius = 12f * resources.displayMetrics.density // Rounded square
            }
            val size = (36 * resources.displayMetrics.density).toInt()
            val marginEnd = (12 * resources.displayMetrics.density).toInt()
            layoutParams = LinearLayout.LayoutParams(size, size).apply {
                setMargins(0, 0, marginEnd, 0)
            }
        }
        
        val logoText = TextView(context).apply {
            text = "₹"
            setTextColor(Color.WHITE)
            textSize = 20f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        logoLayout.addView(logoText)
        
        val tvTimer = TextView(context).apply {
            text = "01:00"
            setTextColor(Color.parseColor("#FF9800")) // Orange/Gold
            textSize = 20f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        
        val btnClaim = Button(context).apply {
            text = "Claim Reward"
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#FFD700")) // Gold
                cornerRadius = 50f * resources.displayMetrics.density
            }
            setTextColor(Color.BLACK)
            textSize = 14f
            val btnHeight = (36 * resources.displayMetrics.density).toInt()
            val btnParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                btnHeight
            )
            layoutParams = btnParams
            setPadding(
                (16 * resources.displayMetrics.density).toInt(), 
                0, 
                (16 * resources.displayMetrics.density).toInt(), 
                0
            )
            visibility = View.GONE
            setOnClickListener {
                appRewardCooldowns[packageName] = System.currentTimeMillis()
                
                // Launch AdActivity to claim reward
                val intent = Intent(applicationContext, com.example.AdActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("reward_package", packageName)
                    putExtra("reward_app_name", appName)
                }
                startActivity(intent)
                removeFloatingView()
            }
        }

        layout.addView(logoLayout)
        layout.addView(tvTimer)
        layout.addView(btnClaim)
        
        floatingView = layout

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        params.y = (50 * resources.displayMetrics.density).toInt()

        windowManager?.addView(floatingView, params)

        // Start Timer
        timerJob?.cancel()
        timerJob = scope.launch(Dispatchers.Main) {
            while (currentTimerValue > 0) {
                val minutes = currentTimerValue / 60
                val seconds = currentTimerValue % 60
                tvTimer.text = String.format("%02d:%02d", minutes, seconds)
                delay(1000)
                
                if (currentlyTrackedPackage != packageName) break
                currentTimerValue--
            }
            
            if (currentlyTrackedPackage == packageName && currentTimerValue <= 0) {
                isClaimReady = true
                tvTimer.visibility = View.GONE
                btnClaim.visibility = View.VISIBLE
            }
        }
    }

    private fun removeFloatingView() {
        timerJob?.cancel()
        if (floatingView != null) {
            try {
                windowManager?.removeView(floatingView)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            floatingView = null
        }
        currentlyTrackedPackage = null
    }

    override fun onInterrupt() {
        removeFloatingView()
    }
}
