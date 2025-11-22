package com.example.touchontwo

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.core.app.NotificationCompat
import com.example.touchontwo.data.GameConfigManager

class OverlayService : Service() {
    
    private lateinit var windowManager: WindowManager
    private lateinit var overlayView: FrameLayout
    private lateinit var touchPoint1: View
    private lateinit var touchPoint2: View
    private var settingsButton: View? = null
    private lateinit var configManager: GameConfigManager
    private val handler = Handler(Looper.getMainLooper())
    private var currentGamePackage: String? = null
    private var isOverlayShown = false
    private var isEditMode = false
    
    override fun onCreate() {
        super.onCreate()
        configManager = GameConfigManager(this)
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        
        createNotificationChannel()
        
        // Start foreground with type for Android 14+
        if (Build.VERSION.SDK_INT >= 34) { // Android 14+
            startForeground(
                NOTIFICATION_ID, 
                createNotification(),
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, createNotification())
        }
        
        isRunning = true
        startAppMonitoring()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        removeOverlay()
        isRunning = false
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Touch Assistant Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Gaming touch assistant is running"
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Touch Assistant Active")
            .setContentText("Monitoring for configured games")
            .setSmallIcon(android.R.drawable.ic_menu_manage)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }
    
    private fun startAppMonitoring() {
        handler.post(object : Runnable {
            override fun run() {
                checkCurrentApp()
                handler.postDelayed(this, CHECK_INTERVAL_MS)
            }
        })
    }
    
    private fun checkCurrentApp() {
        val currentPackage = getForegroundApp()
        
        if (currentPackage != currentGamePackage) {
            currentGamePackage = currentPackage
            
            val config = currentPackage?.let { configManager.getConfigForPackage(it) }
            
            if (config != null && config.enabled) {
                showOverlay(config)
            } else {
                removeOverlay()
            }
        }
    }
    
    private fun getForegroundApp(): String? {
        val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val time = System.currentTimeMillis()
        
        val usageStatsList = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            time - 1000 * 10, // Last 10 seconds
            time
        )
        
        return usageStatsList
            ?.filter { it.lastTimeUsed > time - 1000 * 10 }
            ?.maxByOrNull { it.lastTimeUsed }
            ?.packageName
    }
    
    private fun showOverlay(config: com.example.touchontwo.data.GameConfig) {
        if (isOverlayShown) {
            updateOverlayPositions(config)
            return
        }
        
        try {
            // Create main overlay container
            overlayView = FrameLayout(this)
            
            // Create touch points - simple gray circles
            // Use config opacity and size
            touchPoint1 = createTouchPoint(
                config.touchPoint1.x,
                config.touchPoint1.y,
                "1",
                config.opacity,
                config.circleSize
            )
            touchPoint2 = createTouchPoint(
                config.touchPoint2.x,
                config.touchPoint2.y,
                "2",
                config.opacity,
                config.circleSize
            )
            
            overlayView.addView(touchPoint1)
            overlayView.addView(touchPoint2)
            
            // Set initial touch behavior (fixed, not draggable)
            setupFixedTouchPoint(touchPoint1)
            setupFixedTouchPoint(touchPoint2)
            
            // Add small settings button for quick adjustments
            settingsButton = createSettingsButton()
            overlayView.addView(settingsButton)
            
            // Overlay params - allows touches to pass through except on touch points
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                } else {
                    @Suppress("DEPRECATION")
                    WindowManager.LayoutParams.TYPE_PHONE
                },
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                        WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
                PixelFormat.TRANSLUCENT
            )
            
            windowManager.addView(overlayView, params)
            isOverlayShown = true
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun createTouchPoint(x: Float, y: Float, label: String, opacity: Float = 0.5f, sizeDp: Int = 100): View {
        val touchPoint = FrameLayout(this)
        
        // Convert dp to pixels
        val density = resources.displayMetrics.density
        val size = (sizeDp * density).toInt()
        
        val params = FrameLayout.LayoutParams(size, size)
        params.leftMargin = (x - size / 2).toInt()
        params.topMargin = (y - size / 2).toInt()
        touchPoint.layoutParams = params
        
        // Simple gray circle with opacity
        touchPoint.setBackgroundColor(android.graphics.Color.GRAY)
        touchPoint.alpha = opacity
        
        // Make circles round
        touchPoint.clipToOutline = true
        touchPoint.outlineProvider = object : android.view.ViewOutlineProvider() {
            override fun getOutline(view: View, outline: android.graphics.Outline) {
                outline.setOval(0, 0, view.width, view.height)
            }
        }
        
        // Add label text (optional, can be removed if not needed)
        val labelText = android.widget.TextView(this)
        labelText.text = label
        labelText.textSize = 20f
        labelText.setTextColor(android.graphics.Color.WHITE)
        labelText.gravity = android.view.Gravity.CENTER
        val labelParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )
        labelText.layoutParams = labelParams
        touchPoint.addView(labelText)
        
        // Initial touch listener set in setupFixedTouchPoint() after creation
        return touchPoint
    }
    
    private fun updateOverlayPositions(config: com.example.touchontwo.data.GameConfig) {
        if (!isOverlayShown) return
        
        val density = resources.displayMetrics.density
        val size = (config.circleSize * density).toInt()
        
        val params1 = touchPoint1.layoutParams as FrameLayout.LayoutParams
        params1.leftMargin = (config.touchPoint1.x - size / 2).toInt()
        params1.topMargin = (config.touchPoint1.y - size / 2).toInt()
        touchPoint1.layoutParams = params1
        
        val params2 = touchPoint2.layoutParams as FrameLayout.LayoutParams
        params2.leftMargin = (config.touchPoint2.x - size / 2).toInt()
        params2.topMargin = (config.touchPoint2.y - size / 2).toInt()
        touchPoint2.layoutParams = params2
    }
    
    private fun removeOverlay() {
        if (isOverlayShown) {
            try {
                windowManager.removeView(overlayView)
                isOverlayShown = false
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    private fun createSettingsButton(): View {
        val button = FrameLayout(this)
        val buttonSize = 100
        
        val params = FrameLayout.LayoutParams(buttonSize, buttonSize)
        params.gravity = android.view.Gravity.TOP or android.view.Gravity.END
        params.topMargin = 100
        params.rightMargin = 20
        button.layoutParams = params
        
        // Style the button
        button.setBackgroundColor(0xAA3E3E4E.toInt())
        button.alpha = 0.7f
        button.clipToOutline = true
        button.outlineProvider = object : android.view.ViewOutlineProvider() {
            override fun getOutline(view: View, outline: android.graphics.Outline) {
                outline.setOval(0, 0, view.width, view.height)
            }
        }
        
        // Add edit icon text
        val iconText = android.widget.TextView(this)
        iconText.text = "✎"
        iconText.textSize = 32f
        iconText.setTextColor(android.graphics.Color.WHITE)
        iconText.gravity = android.view.Gravity.CENTER
        val iconParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )
        iconText.layoutParams = iconParams
        button.addView(iconText)
        
        // Toggle edit mode on click
        button.setOnClickListener {
            isEditMode = !isEditMode
            if (isEditMode) {
                button.setBackgroundColor(0xAA87CEEB.toInt())
                makeTouchPointsDraggable()
            } else {
                button.setBackgroundColor(0xAA3E3E4E.toInt())
                makeTouchPointsFixed()
                saveCurrentPositions()
            }
        }
        
        return button
    }
    
    private fun makeTouchPointsDraggable() {
        setupDraggableTouchPoint(touchPoint1, true)
        setupDraggableTouchPoint(touchPoint2, false)
    }
    
    private fun makeTouchPointsFixed() {
        setupFixedTouchPoint(touchPoint1)
        setupFixedTouchPoint(touchPoint2)
    }
    
    private fun setupDraggableTouchPoint(touchPoint: View, isPoint1: Boolean) {
        var dX = 0f
        var dY = 0f
        val baseAlpha = touchPoint.alpha // Store base alpha
        
        touchPoint.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    dX = view.x - event.rawX
                    dY = view.y - event.rawY
                    view.alpha = (baseAlpha + 0.3f).coerceAtMost(1.0f)
                }
                MotionEvent.ACTION_MOVE -> {
                    view.x = event.rawX + dX
                    view.y = event.rawY + dY
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    view.alpha = baseAlpha
                }
            }
            true
        }
    }
    
    private fun setupFixedTouchPoint(touchPoint: View) {
        val baseAlpha = touchPoint.alpha // Store base alpha from config
        
        touchPoint.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    // Visual feedback only
                    touchPoint.alpha = (baseAlpha + 0.3f).coerceAtMost(1.0f)
                }
                MotionEvent.ACTION_UP -> {
                    // Reset visual
                    touchPoint.alpha = baseAlpha
                    
                    // Single click - inject touch at both points
                    currentGamePackage?.let { pkg ->
                        val config = configManager.getConfigForPackage(pkg)
                        config?.let {
                            performSingleClick(it.touchPoint1.x, it.touchPoint1.y,
                                it.touchPoint2.x, it.touchPoint2.y)
                        }
                    }
                }
                MotionEvent.ACTION_CANCEL -> {
                    touchPoint.alpha = baseAlpha
                }
                MotionEvent.ACTION_MOVE -> {
                    // Ignore move
                }
            }
            true
        }
    }
    
    private fun performSingleClick(x1: Float, y1: Float, x2: Float, y2: Float) {
        val accessibilityService = TouchAccessibilityService.getInstance()
        accessibilityService?.performMultiTouch(
            listOf(Pair(x1, y1), Pair(x2, y2)),
            duration = 50 // Short tap duration
        )
    }
    
    private fun saveCurrentPositions() {
        currentGamePackage?.let { pkg ->
            val config = configManager.getConfigForPackage(pkg)
            config?.let {
                val density = resources.displayMetrics.density
                val size = (it.circleSize * density).toInt()
                val newX1 = touchPoint1.x + size / 2
                val newY1 = touchPoint1.y + size / 2
                val newX2 = touchPoint2.x + size / 2
                val newY2 = touchPoint2.y + size / 2
                
                val updatedConfig = it.copy(
                    touchPoint1 = android.graphics.PointF(newX1, newY1),
                    touchPoint2 = android.graphics.PointF(newX2, newY2)
                )
                configManager.saveGameConfig(updatedConfig)
            }
        }
    }
    
    
    companion object {
        private const val CHANNEL_ID = "touch_assistant_channel"
        private const val NOTIFICATION_ID = 1001
        private const val CHECK_INTERVAL_MS = 500L // Check every 500ms
        
        var isRunning = false
            private set
        
        fun start(context: Context) {
            val intent = Intent(context, OverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
        
        fun stop(context: Context) {
            val intent = Intent(context, OverlayService::class.java)
            context.stopService(intent)
        }
    }
}

