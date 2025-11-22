package com.example.touchontwo

import android.graphics.PointF
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.shadow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.touchontwo.data.GameConfig
import com.example.touchontwo.data.GameConfigManager
import com.example.touchontwo.ui.theme.TouchOnTwoTheme
import java.util.UUID
import kotlin.math.roundToInt

class ConfigureGameActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val gameId = intent.getStringExtra("game_id")
        val packageName = intent.getStringExtra("package_name") ?: ""
        val gameName = intent.getStringExtra("game_name") ?: ""
        
        setContent {
            TouchOnTwoTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ConfigureGameScreen(
                        gameId = gameId,
                        packageName = packageName,
                        gameName = gameName,
                        onSave = { finish() },
                        onCancel = { finish() }
                    )
                }
            }
        }
    }
}

@Composable
fun ConfigureGameScreen(
    gameId: String?,
    packageName: String,
    gameName: String,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val configManager = remember { GameConfigManager(context) }
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    
    // Screen dimensions
    val screenWidth = with(density) { configuration.screenWidthDp.dp.toPx() }
    val screenHeight = with(density) { configuration.screenHeightDp.dp.toPx() }
    
    // Load existing config first
    val existingConfig = gameId?.let { configManager.getConfigForPackage(packageName) }
    
    // Load size from config or default
    var circleSizeDp by remember { mutableStateOf(existingConfig?.circleSize ?: 100) }
    val circleSize = circleSizeDp.dp
    val circleSizePx = with(density) { circleSize.toPx() }
    
    var circle1Position by remember {
        mutableStateOf(
            existingConfig?.touchPoint1?.let { Offset(it.x, it.y) }
                ?: Offset(screenWidth * 0.3f, screenHeight * 0.45f)
        )
    }
    var circle2Position by remember {
        mutableStateOf(
            existingConfig?.touchPoint2?.let { Offset(it.x, it.y) }
                ?: Offset(screenWidth * 0.7f, screenHeight * 0.45f)
        )
    }
    
    // Transparency control (0.2f to 0.9f) - load from existing config
    var circleOpacity by remember { mutableStateOf(existingConfig?.opacity ?: 0.5f) }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E2E))
    ) {
        // Instructions
        Card(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF2E2E3E).copy(alpha = 0.95f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Configure: $gameName",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Drag the circles to position your touch points",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Drag the gray circles to position them",
                    color = Color(0xFF87CEEB),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        // Touch Point 1 - Simple gray circle
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        (circle1Position.x - circleSizePx / 2).roundToInt(),
                        (circle1Position.y - circleSizePx / 2).roundToInt()
                    )
                }
                .size(circleSize)
                .background(
                    color = Color.Gray.copy(alpha = circleOpacity),
                    shape = CircleShape
                )
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        circle1Position += dragAmount
                        
                        // Keep within bounds
                        circle1Position = Offset(
                            circle1Position.x.coerceIn(
                                circleSizePx / 2,
                                screenWidth - circleSizePx / 2
                            ),
                            circle1Position.y.coerceIn(
                                circleSizePx / 2,
                                screenHeight - circleSizePx / 2
                            )
                        )
                    }
                }
        ) {
            // Simple label
            Text(
                text = "1",
                modifier = Modifier.align(Alignment.Center),
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }
        
        // Touch Point 2 - Simple gray circle
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        (circle2Position.x - circleSizePx / 2).roundToInt(),
                        (circle2Position.y - circleSizePx / 2).roundToInt()
                    )
                }
                .size(circleSize)
                .background(
                    color = Color.Gray.copy(alpha = circleOpacity),
                    shape = CircleShape
                )
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        circle2Position += dragAmount
                        
                        // Keep within bounds
                        circle2Position = Offset(
                            circle2Position.x.coerceIn(
                                circleSizePx / 2,
                                screenWidth - circleSizePx / 2
                            ),
                            circle2Position.y.coerceIn(
                                circleSizePx / 2,
                                screenHeight - circleSizePx / 2
                            )
                        )
                    }
                }
        ) {
            // Simple label
            Text(
                text = "2",
                modifier = Modifier.align(Alignment.Center),
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }
        
        // Bottom controls - Transparency slider and buttons
        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF2E2E3E).copy(alpha = 0.95f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Transparency slider
                Text(
                    text = "Transparency: ${(circleOpacity * 100).toInt()}%",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.material3.Slider(
                    value = circleOpacity,
                    onValueChange = { circleOpacity = it },
                    valueRange = 0.2f..0.9f,
                    colors = androidx.compose.material3.SliderDefaults.colors(
                        thumbColor = Color(0xFF87CEEB),
                        activeTrackColor = Color(0xFF87CEEB),
                        inactiveTrackColor = Color(0xFF3E3E4E)
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                // Size slider
                Text(
                    text = "Circle Size: ${circleSizeDp}dp",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.material3.Slider(
                    value = circleSizeDp.toFloat(),
                    onValueChange = { circleSizeDp = it.toInt() },
                    valueRange = 60f..200f,
                    colors = androidx.compose.material3.SliderDefaults.colors(
                        thumbColor = Color(0xFF87CEEB),
                        activeTrackColor = Color(0xFF87CEEB),
                        inactiveTrackColor = Color(0xFF3E3E4E)
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = onCancel,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF3E3E4E)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel", color = Color.White)
                }
                Spacer(modifier = Modifier.size(16.dp))
                    Button(
                        onClick = {
                            val id = gameId ?: UUID.randomUUID().toString()
                            val config = GameConfig(
                                id = id,
                                packageName = packageName,
                                gameName = gameName,
                                touchPoint1 = PointF(circle1Position.x, circle1Position.y),
                                touchPoint2 = PointF(circle2Position.x, circle2Position.y),
                                enabled = true,
                                opacity = circleOpacity,
                                circleSize = circleSizeDp
                            )
                            configManager.saveGameConfig(config)
                            onSave()
                        },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF87CEEB)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

