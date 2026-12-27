package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyberGoldDark
import com.example.ui.theme.CyberGoldLight
import com.example.ui.theme.CyberGoldPrimary
import com.example.ui.theme.CyberNeonPink
import com.example.ui.theme.CyberNeonPinkLight
import com.example.ui.theme.CyberViolet
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CyberTestingSymbol(
  modifier: Modifier = Modifier,
  size: Dp = 220.dp
) {
  val infiniteTransition = rememberInfiniteTransition(label = "cyber_symbol_anim")

  // Continuous outer ring rotation (gold)
  val outerRotation by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 10000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "outerRotation"
  )

  // Counter-rotating inner hexagon/circuit (pink)
  val innerRotation by infiniteTransition.animateFloat(
    initialValue = 360f,
    targetValue = 0f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 8000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "innerRotation"
  )

  // Pulsing radar glow expansion
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 0.85f,
    targetValue = 1.15f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulseScale"
  )

  // Vertical laser scan line position
  val scanPosition by infiniteTransition.animateFloat(
    initialValue = 0.2f,
    targetValue = 0.8f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2200, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "scanPosition"
  )

  Box(
    modifier = modifier.size(size),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.size(size)) {
      val canvasWidth = this.size.width
      val canvasHeight = this.size.height
      val center = Offset(canvasWidth / 2f, canvasHeight / 2f)
      val radius = (canvasWidth.coerceAtMost(canvasHeight) / 2f) * 0.9f

      // 1. Ambient Background Glow Aura (Gold & Pink Radial)
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            CyberGoldLight.copy(alpha = 0.22f),
            CyberNeonPink.copy(alpha = 0.16f),
            Color.Transparent
          ),
          center = center,
          radius = radius * pulseScale
        ),
        radius = radius * pulseScale,
        center = center
      )

      // 2. Outer Concentric Cyber Tick Ring (Rotating Gold)
      rotate(degrees = outerRotation, pivot = center) {
        drawCircle(
          color = CyberGoldPrimary.copy(alpha = 0.35f),
          radius = radius * 0.95f,
          center = center,
          style = Stroke(width = 2.dp.toPx())
        )

        // 12 Orbital Tech Ticks
        for (i in 0 until 12) {
          val angle = Math.toRadians((i * 30).toDouble())
          val startX = (center.x + (radius * 0.88f) * cos(angle)).toFloat()
          val startY = (center.y + (radius * 0.88f) * sin(angle)).toFloat()
          val endX = (center.x + (radius * 0.98f) * cos(angle)).toFloat()
          val endY = (center.y + (radius * 0.98f) * sin(angle)).toFloat()

          drawLine(
            color = if (i % 3 == 0) CyberGoldLight else CyberGoldPrimary.copy(alpha = 0.6f),
            start = Offset(startX, startY),
            end = Offset(endX, endY),
            strokeWidth = if (i % 3 == 0) 3.5.dp.toPx() else 1.8.dp.toPx(),
            cap = StrokeCap.Round
          )
        }
      }

      // 3. Counter-rotating Hexagonal Reticle (Neon Pink & Violet)
      rotate(degrees = innerRotation, pivot = center) {
        val hexPath = Path()
        val hexRadius = radius * 0.72f
        for (i in 0 until 6) {
          val angle = Math.toRadians((i * 60).toDouble())
          val x = (center.x + hexRadius * cos(angle)).toFloat()
          val y = (center.y + hexRadius * sin(angle)).toFloat()
          if (i == 0) hexPath.moveTo(x, y) else hexPath.lineTo(x, y)
        }
        hexPath.close()

        drawPath(
          path = hexPath,
          color = CyberNeonPink.copy(alpha = 0.55f),
          style = Stroke(width = 2.5.dp.toPx())
        )

        // Node circles on vertices
        for (i in 0 until 6) {
          val angle = Math.toRadians((i * 60).toDouble())
          val x = (center.x + hexRadius * cos(angle)).toFloat()
          val y = (center.y + hexRadius * sin(angle)).toFloat()
          drawCircle(
            color = CyberNeonPinkLight,
            radius = 4.dp.toPx(),
            center = Offset(x, y)
          )
          drawCircle(
            color = Color.White,
            radius = 2.dp.toPx(),
            center = Offset(x, y)
          )
        }
      }

      // 4. Central Shield with Checkmark & Bug Silhouette
      val shieldWidth = radius * 0.75f
      val shieldHeight = radius * 0.95f
      val shieldTop = center.y - shieldHeight * 0.45f
      val shieldBottom = center.y + shieldHeight * 0.55f
      val shieldLeft = center.x - shieldWidth / 2f
      val shieldRight = center.x + shieldWidth / 2f

      val shieldPath = Path().apply {
        moveTo(center.x, shieldTop)
        cubicTo(
          shieldRight * 0.95f, shieldTop,
          shieldRight, shieldTop + shieldHeight * 0.25f,
          shieldRight, center.y + shieldHeight * 0.05f
        )
        cubicTo(
          shieldRight, center.y + shieldHeight * 0.35f,
          center.x + shieldWidth * 0.2f, shieldBottom * 0.95f,
          center.x, shieldBottom
        )
        cubicTo(
          center.x - shieldWidth * 0.2f, shieldBottom * 0.95f,
          shieldLeft, center.y + shieldHeight * 0.35f,
          shieldLeft, center.y + shieldHeight * 0.05f
        )
        cubicTo(
          shieldLeft, shieldTop + shieldHeight * 0.25f,
          shieldLeft * 1.05f, shieldTop,
          center.x, shieldTop
        )
        close()
      }

      // Shield fill (Dark Obsidian with Gold rim)
      drawPath(
        path = shieldPath,
        brush = Brush.verticalGradient(
          colors = listOf(
            Color(0xFF16192E).copy(alpha = 0.9f),
            Color(0xFF090A12).copy(alpha = 0.95f)
          ),
          startY = shieldTop,
          endY = shieldBottom
        )
      )

      // Shield Gold Border
      drawPath(
        path = shieldPath,
        brush = Brush.verticalGradient(
          colors = listOf(CyberGoldLight, CyberGoldPrimary, CyberGoldDark)
        ),
        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
      )

      // 5. Stylized Central QA Bug Being Intercepted (Neon Pink)
      val bugCenterY = center.y - 6.dp.toPx()
      // Bug head & body
      drawCircle(
        color = CyberNeonPink.copy(alpha = 0.85f),
        radius = 8.dp.toPx(),
        center = Offset(center.x, bugCenterY - 10.dp.toPx())
      )
      drawOval(
        color = CyberNeonPink.copy(alpha = 0.75f),
        topLeft = Offset(center.x - 12.dp.toPx(), bugCenterY - 2.dp.toPx()),
        size = androidx.compose.ui.geometry.Size(24.dp.toPx(), 28.dp.toPx())
      )

      // Bug antennae
      drawLine(
        color = CyberNeonPinkLight,
        start = Offset(center.x - 4.dp.toPx(), bugCenterY - 14.dp.toPx()),
        end = Offset(center.x - 14.dp.toPx(), bugCenterY - 24.dp.toPx()),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round
      )
      drawLine(
        color = CyberNeonPinkLight,
        start = Offset(center.x + 4.dp.toPx(), bugCenterY - 14.dp.toPx()),
        end = Offset(center.x + 14.dp.toPx(), bugCenterY - 24.dp.toPx()),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round
      )

      // Bug legs (3 pairs)
      for (sign in listOf(-1, 1)) {
        drawLine(
          color = CyberNeonPink.copy(alpha = 0.7f),
          start = Offset(center.x + sign * 10.dp.toPx(), bugCenterY + 4.dp.toPx()),
          end = Offset(center.x + sign * 22.dp.toPx(), bugCenterY - 2.dp.toPx()),
          strokeWidth = 2.dp.toPx(),
          cap = StrokeCap.Round
        )
        drawLine(
          color = CyberNeonPink.copy(alpha = 0.7f),
          start = Offset(center.x + sign * 12.dp.toPx(), bugCenterY + 12.dp.toPx()),
          end = Offset(center.x + sign * 24.dp.toPx(), bugCenterY + 12.dp.toPx()),
          strokeWidth = 2.dp.toPx(),
          cap = StrokeCap.Round
        )
        drawLine(
          color = CyberNeonPink.copy(alpha = 0.7f),
          start = Offset(center.x + sign * 10.dp.toPx(), bugCenterY + 20.dp.toPx()),
          end = Offset(center.x + sign * 22.dp.toPx(), bugCenterY + 26.dp.toPx()),
          strokeWidth = 2.dp.toPx(),
          cap = StrokeCap.Round
        )
      }

      // 6. Glowing Gold QA Checkmark Overlaid (Validating & Neutralizing Bug)
      val checkPath = Path().apply {
        moveTo(center.x - 22.dp.toPx(), center.y + 4.dp.toPx())
        lineTo(center.x - 4.dp.toPx(), center.y + 22.dp.toPx())
        lineTo(center.x + 26.dp.toPx(), center.y - 14.dp.toPx())
      }

      // Checkmark glow halo
      drawPath(
        path = checkPath,
        color = CyberGoldLight.copy(alpha = 0.45f),
        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
      )

      // Solid bright checkmark
      drawPath(
        path = checkPath,
        brush = Brush.linearGradient(
          colors = listOf(Color.White, CyberGoldLight, CyberGoldPrimary)
        ),
        style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round)
      )

      // 7. Scanning Laser Beam Line
      val laserY = center.y - radius * 0.5f + (radius * scanPosition)
      drawLine(
        brush = Brush.horizontalGradient(
          colors = listOf(
            Color.Transparent,
            CyberNeonPinkLight.copy(alpha = 0.8f),
            CyberGoldLight,
            CyberNeonPinkLight.copy(alpha = 0.8f),
            Color.Transparent
          ),
          startX = center.x - radius * 0.65f,
          endX = center.x + radius * 0.65f
        ),
        start = Offset(center.x - radius * 0.65f, laserY),
        end = Offset(center.x + radius * 0.65f, laserY),
        strokeWidth = 2.5.dp.toPx()
      )
    }
  }
}
