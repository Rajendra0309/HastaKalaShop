package com.hastakala.shop.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TextButton
import androidx.compose.ui.unit.sp
import com.hastakala.shop.ui.theme.CardWhite
import com.hastakala.shop.ui.theme.DividerColor
import com.hastakala.shop.ui.theme.PrimaryGreen
import com.hastakala.shop.ui.theme.TextPrimary
import com.hastakala.shop.ui.theme.buttonText
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.graphics.drawscope.Stroke
import com.hastakala.shop.ui.theme.PrimaryTerracotta
import com.hastakala.shop.ui.theme.TextSecondary
import com.hastakala.shop.ui.theme.Typography
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue

@Composable
fun HastaKalaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        enabled = enabled && !isLoading,
        colors = ButtonDefaults.buttonColors(
            containerColor = PrimaryGreen,
            disabledContainerColor = Color(0xFFBDBDBD)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 0.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
        } else {
            Text(text, style = buttonText, color = Color.White)
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun HastaKalaCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CardWhite,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(
        modifier = if (onClick != null || onLongClick != null) {
            modifier.combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = PrimaryGreen),
                onClick = onClick ?: {},
                onLongClick = onLongClick
            )
        } else modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        content()
    }
}

@Composable
fun HastaKalaSnackbarHost(hostState: SnackbarHostState) {
    SnackbarHost(hostState) {
        data ->
        Snackbar(
            modifier = Modifier.padding(16.dp),
            containerColor = PrimaryGreen,
            contentColor = Color.White,
            shape = RoundedCornerShape(12.dp),
            action = data.visuals.actionLabel?.let {
                {
                    TextButton(onClick = { data.performAction() }) {
                        Text(it, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(data.visuals.message, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HastaKalaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: androidx.compose.foundation.text.KeyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp),
        shape = RoundedCornerShape(12.dp),
        leadingIcon = leadingIcon,
        keyboardOptions = keyboardOptions,
        textStyle = LocalTextStyle.current.copy(fontSize = 16.sp, color = TextPrimary),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryGreen,
            unfocusedBorderColor = DividerColor,
            cursorColor = PrimaryGreen,
            focusedLabelColor = PrimaryGreen
        ),
        singleLine = true
    )
}

@Composable
fun CustomColorPickerDialog(onColorSelected: (String) -> Unit, onDismiss: () -> Unit) {
    var hsv by remember { mutableStateOf(floatArrayOf(0f, 1f, 1f)) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pick a Custom Color", style = Typography.titleMedium) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Circular Color Graph (Hue & Saturation)
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                val size = 200.dp.toPx()
                                val center = size / 2
                                val x = change.position.x - center
                                val y = change.position.y - center
                                val radius = kotlin.math.sqrt(x * x + y * y)
                                val angle = kotlin.math.atan2(y, x) * (180 / kotlin.math.PI).toFloat()
                                
                                hsv[0] = (angle + 360) % 360
                                hsv[1] = (radius / center).coerceIn(0f, 1f)
                                change.consume()
                                hsv = hsv.copyOf() // Trigger recomposition
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = size.width / 2
                        drawCircle(Brush.sweepGradient(listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)))
                        drawCircle(Brush.radialGradient(listOf(Color.White, Color.Transparent)))
                        
                        // Selector
                        val angle = hsv[0] * (kotlin.math.PI / 180)
                        val radius = hsv[1] * center
                        val selX = (center + radius * kotlin.math.cos(angle)).toFloat()
                        val selY = (center + radius * kotlin.math.sin(angle)).toFloat()
                        drawCircle(Color.Black, radius = 10f, center = androidx.compose.ui.geometry.Offset(selX, selY), style = Stroke(width = 4f))
                        drawCircle(Color.White, radius = 8f, center = androidx.compose.ui.geometry.Offset(selX, selY))
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Brightness Slider
                Text("Brightness", style = Typography.labelMedium, color = TextSecondary)
                Slider(
                    value = hsv[2],
                    onValueChange = { hsv[2] = it; hsv = hsv.copyOf() },
                    colors = SliderDefaults.colors(thumbColor = PrimaryTerracotta, activeTrackColor = PrimaryTerracotta)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Preview
                val pickedColor = Color.hsv(hsv[0], hsv[1], hsv[2])
                Surface(
                    modifier = Modifier.size(60.dp),
                    shape = CircleShape,
                    color = pickedColor,
                    border = androidx.compose.foundation.BorderStroke(2.dp, DividerColor)
                ) {}
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val pickedColor = Color.hsv(hsv[0], hsv[1], hsv[2])
                val hex = String.format("#%02X%02X%02X", (pickedColor.red * 255).toInt(), (pickedColor.green * 255).toInt(), (pickedColor.blue * 255).toInt())
                onColorSelected(hex)
            }) {
                Text("Select", fontWeight = FontWeight.Bold, color = PrimaryTerracotta)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
