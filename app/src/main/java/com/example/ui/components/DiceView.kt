package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.PlayerColor

@Composable
fun TactileDiceButton(
    diceValue: Int,
    playerColor: PlayerColor,
    canRoll: Boolean,
    isRolling: Boolean,
    onRoll: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 68.dp,
) {
    val haptic = LocalHapticFeedback.current

    val idlePulseTransition = rememberInfiniteTransition(label = "dice_idle")
    val idleBreath by idlePulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dice_breath",
    )

    val scale by animateFloatAsState(
        targetValue = when {
            isRolling -> 1.15f
            canRoll -> idleBreath
            else -> 0.94f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "dice_scale",
    )

    val rotZ by animateFloatAsState(
        targetValue = if (isRolling) ((diceValue * 67f) % 44f) - 22f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "dice_rot_z",
    )
    val rotX by animateFloatAsState(
        targetValue = if (isRolling) ((diceValue * 53f) % 38f) - 19f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "dice_rot_x",
    )
    val rotY by animateFloatAsState(
        targetValue = if (isRolling) ((diceValue * 79f) % 38f) - 19f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "dice_rot_y",
    )

    val desc = stringResource(R.string.dice_content_desc, diceValue)
    val shape = RoundedCornerShape(18.dp)

    val diceTopColor by animateColorAsState(
        targetValue = androidx.compose.ui.graphics.lerp(playerColor.primaryColor, Color.White, 0.22f),
        animationSpec = tween(durationMillis = 240),
        label = "dice_top_color",
    )
    val diceMidColor by animateColorAsState(
        targetValue = playerColor.primaryColor,
        animationSpec = tween(durationMillis = 240),
        label = "dice_mid_color",
    )
    val diceBottomColor by animateColorAsState(
        targetValue = playerColor.borderColor,
        animationSpec = tween(durationMillis = 240),
        label = "dice_bottom_color",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(size)
            .graphicsLayer {
                cameraDistance = 12f * density
                scaleX = scale
                scaleY = scale
                rotationZ = rotZ
                rotationX = rotX
                rotationY = rotY
            }
            .shadow(
                elevation = if (canRoll) 8.dp else 3.dp,
                shape = shape,
                ambientColor = Color.Black,
                spotColor = Color.Black,
            )
            .metallicGoldBevelBorder(
                cornerRadius = 18.dp,
                borderWidth = if (canRoll) 2.75.dp else 2.dp,
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        diceTopColor,
                        diceMidColor,
                        diceBottomColor,
                    )
                )
            )
            .border(
                width = 0.75.dp,
                color = Color(0x66000000),
                shape = shape,
            )
            .testTag("roll_dice_button")
            .semantics {
                contentDescription = desc
            }
            .clickable(
                enabled = canRoll,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onRoll()
                },
            )
            .padding(11.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val pipR = w * 0.115f
            val low = 0.2f
            val mid = 0.5f
            val high = 0.8f

            val points = when (diceValue) {
                1 -> listOf(mid to mid)
                2 -> listOf(low to low, high to high)
                3 -> listOf(low to low, mid to mid, high to high)
                4 -> listOf(low to low, high to low, low to high, high to high)
                5 -> listOf(low to low, high to low, mid to mid, low to high, high to high)
                else -> listOf(
                    low to low, high to low,
                    low to mid, high to mid,
                    low to high, high to high,
                )
            }

            points.forEach { (fx, fy) ->
                val center = Offset(w * fx, h * fy)
                drawCircle(
                    color = Color.White,
                    radius = pipR,
                    center = center,
                )
                drawCircle(
                    color = Color.Black.copy(alpha = 0.65f),
                    radius = pipR,
                    center = center,
                    style = Stroke(width = pipR * 0.11f),
                )
            }
        }
    }
}
