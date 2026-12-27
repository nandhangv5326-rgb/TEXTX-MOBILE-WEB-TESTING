package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandCyanSurface
import com.example.ui.theme.BrandDeepNavy
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandWhite

/**
 * Official TestPilot QA Brand Mark:
 * Cyan & Blue Paper-Plane with Shield and Checkmark on Dark Navy.
 */
@Composable
fun TestPilotLogo(
  modifier: Modifier = Modifier,
  size: Dp = 48.dp,
  showText: Boolean = false,
  isLoading: Boolean = false
) {
  val infiniteTransition = rememberInfiniteTransition(label = "logo_pulse")
  val rotation by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(2400, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "logo_rot"
  )

  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Box(
      modifier = Modifier.size(size + if (isLoading) 16.dp else 0.dp),
      contentAlignment = Alignment.Center
    ) {
      if (isLoading) {
        // Rotating cyan-blue glowing ring
        Canvas(modifier = Modifier.size(size + 14.dp)) {
          rotate(rotation) {
            drawArc(
              brush = Brush.sweepGradient(
                listOf(
                  BrandCyan.copy(alpha = 0.1f),
                  BrandCyan,
                  BrandBlue,
                  BrandCyan.copy(alpha = 0.1f)
                )
              ),
              startAngle = 0f,
              sweepAngle = 280f,
              useCenter = false,
              style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
          }
        }
      }

      // Rounded container with dark navy surface and electric cyan border
      Box(
        modifier = Modifier
          .size(size)
          .clip(RoundedCornerShape(size * 0.28f))
          .background(BrandDeepNavy)
          .border(
            width = 1.2.dp,
            brush = Brush.linearGradient(listOf(BrandCyan, BrandBlue)),
            shape = RoundedCornerShape(size * 0.28f)
          ),
        contentAlignment = Alignment.Center
      ) {
        // High fidelity vector drawing of the Paper Plane + Shield + Checkmark
        Canvas(modifier = Modifier.size(size * 0.72f)) {
          val w = this.size.width
          val h = this.size.height

          // 1. Quality Shield
          val shieldPath = Path().apply {
            moveTo(w * 0.28f, h * 0.42f)
            lineTo(w * 0.50f, h * 0.35f)
            lineTo(w * 0.50f, h * 0.85f)
            cubicTo(
              w * 0.44f, h * 0.84f,
              w * 0.26f, h * 0.70f,
              w * 0.26f, h * 0.48f
            )
            close()
          }
          drawPath(
            path = shieldPath,
            brush = Brush.verticalGradient(
              listOf(BrandBlue.copy(alpha = 0.85f), BrandCyan.copy(alpha = 0.4f))
            )
          )
          drawPath(
            path = shieldPath,
            color = BrandCyan,
            style = Stroke(width = (size * 0.045f).toPx(), cap = StrokeCap.Round)
          )

          // 2. Paper-Plane Wings (Electric Cyan to Blue gradient)
          // Main fuselage / center spine
          val mainWingPath = Path().apply {
            moveTo(w * 0.88f, h * 0.18f) // Tip pointing top-right
            lineTo(w * 0.14f, h * 0.52f) // Left corner
            lineTo(w * 0.46f, h * 0.58f) // Center fold
            close()
          }
          drawPath(
            path = mainWingPath,
            brush = Brush.linearGradient(
              colors = listOf(BrandCyan, BrandBlue),
              start = Offset(w * 0.14f, h * 0.52f),
              end = Offset(w * 0.88f, h * 0.18f)
            )
          )

          // Right upper wing fold
          val rightWingPath = Path().apply {
            moveTo(w * 0.88f, h * 0.18f)
            lineTo(w * 0.46f, h * 0.58f)
            lineTo(w * 0.62f, h * 0.82f) // Bottom fold
            close()
          }
          drawPath(
            path = rightWingPath,
            brush = Brush.linearGradient(
              colors = listOf(BrandCyan.copy(alpha = 0.9f), Color(0xFF1D4ED8)),
              start = Offset(w * 0.46f, h * 0.58f),
              end = Offset(w * 0.62f, h * 0.82f)
            )
          )

          // Wing crease line
          drawLine(
            color = BrandWhite.copy(alpha = 0.9f),
            start = Offset(w * 0.88f, h * 0.18f),
            end = Offset(w * 0.46f, h * 0.58f),
            strokeWidth = (size * 0.04f).toPx(),
            cap = StrokeCap.Round
          )

          // 3. Crisp Checkmark inside the Shield
          val checkPath = Path().apply {
            moveTo(w * 0.32f, h * 0.56f)
            lineTo(w * 0.40f, h * 0.66f)
            lineTo(w * 0.62f, h * 0.40f)
          }
          drawPath(
            path = checkPath,
            color = BrandWhite,
            style = Stroke(
              width = (size * 0.065f).toPx(),
              cap = StrokeCap.Round,
              join = StrokeJoin.Round
            )
          )
        }
      }
    }

    if (showText) {
      Spacer(modifier = Modifier.height(10.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "TESTPILOT",
          fontSize = if (size >= 64.dp) 22.sp else 16.sp,
          fontWeight = FontWeight.ExtraBold,
          fontFamily = FontFamily.SansSerif,
          color = BrandWhite,
          letterSpacing = 0.8.sp
        )
        Spacer(modifier = Modifier.width(6.dp))
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(BrandCyanSurface)
            .border(1.dp, BrandCyan.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
          Text(
            text = "QA",
            fontSize = if (size >= 64.dp) 13.sp else 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif,
            color = BrandCyan
          )
        }
      }
    }
  }
}

/** Backward compatibility alias for TextploitLogo */
@Composable
fun TextploitLogo(
  modifier: Modifier = Modifier,
  size: Dp = 48.dp,
  showText: Boolean = false,
  isLoading: Boolean = false
) {
  TestPilotLogo(
    modifier = modifier,
    size = size,
    showText = showText,
    isLoading = isLoading
  )
}
