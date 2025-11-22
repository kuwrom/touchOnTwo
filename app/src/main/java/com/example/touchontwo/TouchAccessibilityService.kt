package com.example.touchontwo

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.util.Log
import android.view.accessibility.AccessibilityEvent

class TouchAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        setInstance(this)
        Log.d(TAG, "Accessibility service connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Monitor events if needed
    }

    override fun onInterrupt() {
        Log.d(TAG, "Service interrupted")
    }

    /**
     * Perform a touch gesture at the specified coordinates
     */
    fun performTouch(x: Float, y: Float, duration: Long = 100) {
        val path = Path()
        path.moveTo(x, y)
        
        val gestureBuilder = GestureDescription.Builder()
        val strokeDescription = GestureDescription.StrokeDescription(path, 0, duration)
        gestureBuilder.addStroke(strokeDescription)
        
        val gesture = gestureBuilder.build()
        
        dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {
                super.onCompleted(gestureDescription)
                Log.d(TAG, "Single touch completed at ($x, $y)")
            }

            override fun onCancelled(gestureDescription: GestureDescription?) {
                super.onCancelled(gestureDescription)
                Log.w(TAG, "Single touch cancelled")
            }
        }, null)
    }

    /**
     * Perform multi-touch gestures simultaneously
     * This is the key function for gaming assistance
     */
    fun performMultiTouch(points: List<Pair<Float, Float>>, duration: Long = 50) {
        try {
            val gestureBuilder = GestureDescription.Builder()
            
            points.forEach { (x, y) ->
                val path = Path()
                path.moveTo(x, y)
                // Add a tiny movement to make it register better
                path.lineTo(x + 0.1f, y + 0.1f)
                
                val strokeDescription = GestureDescription.StrokeDescription(path, 0, duration)
                gestureBuilder.addStroke(strokeDescription)
            }
            
            val gesture = gestureBuilder.build()
            
            dispatchGesture(gesture, object : GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription?) {
                    super.onCompleted(gestureDescription)
                    Log.d(TAG, "Multi-touch completed for ${points.size} points")
                }

                override fun onCancelled(gestureDescription: GestureDescription?) {
                    super.onCancelled(gestureDescription)
                    Log.w(TAG, "Multi-touch cancelled")
                }
            }, null)
        } catch (e: Exception) {
            Log.e(TAG, "Error performing multi-touch", e)
        }
    }

    /**
     * Perform a long press at multiple points
     */
    fun performMultiTouchLongPress(points: List<Pair<Float, Float>>, duration: Long = 500) {
        performMultiTouch(points, duration)
    }

    /**
     * Perform a swipe gesture at multiple points simultaneously
     */
    fun performMultiSwipe(
        startPoints: List<Pair<Float, Float>>,
        endPoints: List<Pair<Float, Float>>,
        duration: Long = 300
    ) {
        if (startPoints.size != endPoints.size) {
            Log.e(TAG, "Start and end points must have same size")
            return
        }
        
        try {
            val gestureBuilder = GestureDescription.Builder()
            
            startPoints.forEachIndexed { index, (startX, startY) ->
                val (endX, endY) = endPoints[index]
                val path = Path()
                path.moveTo(startX, startY)
                path.lineTo(endX, endY)
                
                val strokeDescription = GestureDescription.StrokeDescription(path, 0, duration)
                gestureBuilder.addStroke(strokeDescription)
            }
            
            val gesture = gestureBuilder.build()
            
            dispatchGesture(gesture, object : GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription?) {
                    super.onCompleted(gestureDescription)
                    Log.d(TAG, "Multi-swipe completed")
                }

                override fun onCancelled(gestureDescription: GestureDescription?) {
                    super.onCancelled(gestureDescription)
                    Log.w(TAG, "Multi-swipe cancelled")
                }
            }, null)
        } catch (e: Exception) {
            Log.e(TAG, "Error performing multi-swipe", e)
        }
    }

    companion object {
        private const val TAG = "TouchAccessibility"
        private var instance: TouchAccessibilityService? = null

        fun getInstance(): TouchAccessibilityService? = instance

        private fun setInstance(service: TouchAccessibilityService?) {
            instance = service
        }
    }

    override fun onCreate() {
        super.onCreate()
        setInstance(this)
        Log.d(TAG, "Service created")
    }

    override fun onDestroy() {
        super.onDestroy()
        setInstance(null)
        Log.d(TAG, "Service destroyed")
    }
}
