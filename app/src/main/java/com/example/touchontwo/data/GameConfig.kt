package com.example.touchontwo.data

import android.graphics.PointF

data class GameConfig(
    val id: String,
    val packageName: String,
    val gameName: String,
    val touchPoint1: PointF,
    val touchPoint2: PointF,
    val enabled: Boolean = true,
    val opacity: Float = 0.5f,
    val circleSize: Int = 100 // Size in dp
)

