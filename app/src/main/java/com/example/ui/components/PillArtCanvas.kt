package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.PillPattern
import com.example.data.PillShape
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LiquidGlassPillGraphic(
  shape: PillShape,
  pattern: PillPattern,
  primaryColor: Color,
  secondaryColor: Color,
  modifier: Modifier = Modifier,
  size: Dp = 54.dp,
  contentDescription: String? = null,
) {
  val semanticMod =
    if (contentDescription != null) {
      modifier.size(size).semantics { this.contentDescription = contentDescription }
    } else {
      modifier.size(size)
    }

  Canvas(modifier = semanticMod) {
    val w = this.size.width
    val h = this.size.height

    // Soft ambient glass shadow underneath
    drawOval(
      brush =
        Brush.radialGradient(
          colors = listOf(primaryColor.copy(alpha = 0.28f), Color.Transparent),
          center = Offset(w * 0.5f, h * 0.88f),
          radius = w * 0.42f,
        ),
      topLeft = Offset(w * 0.12f, h * 0.78f),
      size = Size(w * 0.76f, h * 0.2f),
    )

    val pillPath = buildPillPath(shape, w, h)

    // Rotate capsule/oval/softgel gently by -28 degrees for an organic 3D liquid glass angle
    val tiltAngle =
      when (shape) {
        PillShape.CAPSULE, PillShape.OVAL, PillShape.SOFTGEL -> -26f
        else -> 0f
      }

    rotate(degrees = tiltAngle, pivot = Offset(w / 2f, h / 2f)) {
      clipPath(pillPath) {
        // Base liquid glass fill gradient
        drawRect(
          brush =
            Brush.linearGradient(
              colors =
                listOf(
                  primaryColor.copy(alpha = 0.96f),
                  primaryColor.copy(alpha = 0.78f),
                  secondaryColor.copy(alpha = 0.88f),
                ),
              start = Offset(0f, 0f),
              end = Offset(w, h),
            )
        )

        // Pattern overlay
        when (pattern) {
          PillPattern.TWO_TONE -> {
            drawRect(
              brush =
                Brush.linearGradient(
                  colors =
                    listOf(
                      secondaryColor.copy(alpha = 0.98f),
                      Color.White.copy(alpha = 0.75f),
                    ),
                  start = Offset(0f, h * 0.5f),
                  end = Offset(w, h),
                ),
              topLeft = Offset(0f, h * 0.50f),
              size = Size(w, h * 0.55f),
            )
            // Seam highlight
            drawLine(
              color = Color.White.copy(alpha = 0.7f),
              start = Offset(0f, h * 0.50f),
              end = Offset(w, h * 0.50f),
              strokeWidth = w * 0.03f,
            )
          }
          PillPattern.SPLIT_SCORE -> {
            drawLine(
              color = Color.Black.copy(alpha = 0.20f),
              start = Offset(w * 0.15f, h * 0.50f),
              end = Offset(w * 0.85f, h * 0.50f),
              strokeWidth = w * 0.055f,
              cap = StrokeCap.Round,
            )
            drawLine(
              color = Color.White.copy(alpha = 0.65f),
              start = Offset(w * 0.15f, h * 0.535f),
              end = Offset(w * 0.85f, h * 0.535f),
              strokeWidth = w * 0.028f,
              cap = StrokeCap.Round,
            )
          }
          PillPattern.SPECKLED -> {
            val dots =
              listOf(
                Offset(0.35f, 0.34f),
                Offset(0.60f, 0.29f),
                Offset(0.45f, 0.52f),
                Offset(0.66f, 0.48f),
                Offset(0.36f, 0.65f),
                Offset(0.55f, 0.69f),
                Offset(0.48f, 0.40f),
              )
            dots.forEachIndexed { idx, p ->
              drawCircle(
                color =
                  if (idx % 2 == 0) Color.White.copy(alpha = 0.68f)
                  else secondaryColor.copy(alpha = 0.9f),
                radius = w * if (idx % 2 == 0) 0.035f else 0.025f,
                center = Offset(w * p.x, h * p.y),
              )
            }
          }
          PillPattern.GLOSSY -> {
            // Pure crystalline core refraction
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
                  center = Offset(w * 0.46f, h * 0.46f),
                  radius = w * 0.34f,
                ),
              radius = w * 0.34f,
              center = Offset(w * 0.46f, h * 0.46f),
            )
          }
        }

        // Top-left liquid glass specular gleam
        drawOval(
          brush =
            Brush.verticalGradient(
              colors = listOf(Color.White.copy(alpha = 0.84f), Color.White.copy(alpha = 0.05f))
            ),
          topLeft = Offset(w * 0.26f, h * 0.14f),
          size = Size(w * 0.34f, h * 0.20f),
        )

        // Secondary edge bounce reflection
        drawOval(
          brush =
            Brush.verticalGradient(
              colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.45f))
            ),
          topLeft = Offset(w * 0.32f, h * 0.70f),
          size = Size(w * 0.36f, h * 0.14f),
        )
      }

      // Crisp glass rim stroke around the silhouette
      drawPath(
        path = pillPath,
        brush =
          Brush.linearGradient(
            colors =
              listOf(
                Color.White.copy(alpha = 0.92f),
                primaryColor.copy(alpha = 0.40f),
                Color.White.copy(alpha = 0.62f),
              )
          ),
        style = Stroke(width = w * 0.036f),
      )
    }
  }
}

private fun DrawScope.buildPillPath(shape: PillShape, w: Float, h: Float): Path {
  return Path().apply {
    when (shape) {
      PillShape.CAPSULE -> {
        val left = w * 0.28f
        val top = h * 0.12f
        val rectW = w * 0.44f
        val rectH = h * 0.76f
        addRoundRect(
          RoundRect(
            rect = Rect(left, top, left + rectW, top + rectH),
            cornerRadius = CornerRadius(rectW / 2f, rectW / 2f),
          )
        )
      }
      PillShape.ROUND -> {
        val r = w * 0.34f
        addOval(Rect(w / 2f - r, h / 2f - r, w / 2f + r, h / 2f + r))
      }
      PillShape.OVAL -> {
        val left = w * 0.23f
        val top = h * 0.17f
        val rectW = w * 0.54f
        val rectH = h * 0.66f
        addOval(Rect(left, top, left + rectW, top + rectH))
      }
      PillShape.SOFTGEL -> {
        val left = w * 0.26f
        val top = h * 0.20f
        val rectW = w * 0.48f
        val rectH = h * 0.60f
        addRoundRect(
          RoundRect(
            rect = Rect(left, top, left + rectW, top + rectH),
            cornerRadius = CornerRadius(rectW * 0.48f, rectH * 0.45f),
          )
        )
      }
      PillShape.DIAMOND -> {
        moveTo(w * 0.50f, h * 0.14f)
        lineTo(w * 0.84f, h * 0.50f)
        lineTo(w * 0.50f, h * 0.86f)
        lineTo(w * 0.16f, h * 0.50f)
        close()
      }
      PillShape.HEXAGON -> {
        val cx = w / 2f
        val cy = h / 2f
        val r = w * 0.36f
        for (i in 0 until 6) {
          val angle = (PI / 3.0 * i) - PI / 2.0
          val x = cx + (r * cos(angle)).toFloat()
          val y = cy + (r * sin(angle)).toFloat()
          if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
      }
      PillShape.HEART -> {
        moveTo(w * 0.50f, h * 0.80f)
        cubicTo(w * 0.14f, h * 0.58f, w * 0.14f, h * 0.24f, w * 0.34f, h * 0.22f)
        cubicTo(w * 0.44f, h * 0.21f, w * 0.50f, h * 0.30f, w * 0.50f, h * 0.35f)
        cubicTo(w * 0.50f, h * 0.30f, w * 0.56f, h * 0.21f, w * 0.66f, h * 0.22f)
        cubicTo(w * 0.86f, h * 0.24f, w * 0.86f, h * 0.58f, w * 0.50f, h * 0.80f)
        close()
      }
      PillShape.DROP -> {
        moveTo(w * 0.50f, h * 0.14f)
        cubicTo(w * 0.68f, h * 0.38f, w * 0.80f, h * 0.52f, w * 0.78f, h * 0.66f)
        cubicTo(w * 0.76f, h * 0.80f, w * 0.64f, h * 0.86f, w * 0.50f, h * 0.86f)
        cubicTo(w * 0.36f, h * 0.86f, w * 0.24f, h * 0.80f, w * 0.22f, h * 0.66f)
        cubicTo(w * 0.20f, h * 0.52f, w * 0.32f, h * 0.38f, w * 0.50f, h * 0.14f)
        close()
      }
    }
  }
}
