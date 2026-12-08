package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalLiquidGlassColors

@Composable
fun LiquidGlassBackground(
  modifier: Modifier = Modifier,
  pulseAccent: Color? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = LocalLiquidGlassColors.current
  val infiniteTransition = rememberInfiniteTransition(label = "liquid_aura")
  val drift1 by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "drift1",
    )
  val drift2 by
    infiniteTransition.animateFloat(
      initialValue = 1f,
      targetValue = 0f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 15000, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "drift2",
    )

  val orb1Color = pulseAccent?.copy(alpha = if (glass.isDark) 0.42f else 0.34f) ?: glass.orbPrimary
  val orb2Color = glass.orbSecondary
  val orb3Color = glass.orbTertiary

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          brush =
            Brush.verticalGradient(
              colors = listOf(glass.canvasTop, glass.canvasMid, glass.canvasBottom)
            )
        )
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      val center1 = Offset(w * (0.18f + 0.14f * drift1), h * (0.14f + 0.08f * drift2))
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                orb1Color.copy(alpha = if (glass.isDark) 0.38f else 0.42f),
                orb1Color.copy(alpha = 0f),
              ),
            center = center1,
            radius = w * 0.65f,
          ),
        center = center1,
        radius = w * 0.65f,
      )

      val center2 = Offset(w * (0.85f - 0.16f * drift2), h * (0.38f + 0.10f * drift1))
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                orb2Color.copy(alpha = if (glass.isDark) 0.30f else 0.34f),
                orb2Color.copy(alpha = 0f),
              ),
            center = center2,
            radius = w * 0.58f,
          ),
        center = center2,
        radius = w * 0.58f,
      )

      val center3 = Offset(w * (0.30f + 0.22f * drift2), h * (0.84f - 0.09f * drift1))
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                orb3Color.copy(alpha = if (glass.isDark) 0.28f else 0.30f),
                orb3Color.copy(alpha = 0f),
              ),
            center = center3,
            radius = w * 0.62f,
          ),
        center = center3,
        radius = w * 0.62f,
      )
    }

    content()
  }
}

@Composable
fun LiquidGlassCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(26.dp),
  accentColor: Color? = null,
  elevated: Boolean = false,
  contentPadding: PaddingValues = PaddingValues(18.dp),
  onClick: (() -> Unit)? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = LocalLiquidGlassColors.current
  val baseFill = if (elevated) glass.glassFillElevated else glass.glassFill
  val topTint =
    if (accentColor != null) {
      accentColor.copy(alpha = if (glass.isDark) 0.14f else 0.10f)
    } else {
      baseFill
    }

  val rimBrush =
    Brush.linearGradient(
      colors =
        listOf(
          glass.glassBorderHighlight,
          accentColor?.copy(alpha = 0.28f) ?: glass.glassBorderSubtle,
          glass.glassBorderHighlight.copy(alpha = 0.45f),
        )
    )

  val surfaceModifier =
    modifier
      .shadow(
        elevation = if (elevated) 14.dp else 6.dp,
        shape = shape,
        ambientColor = (accentColor ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.14f),
        spotColor = (accentColor ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.12f),
      )
      .clip(shape)
      .background(
        brush =
          Brush.verticalGradient(
            colors =
              listOf(
                baseFill.copy(alpha = (baseFill.alpha + 0.14f).coerceAtMost(0.95f)),
                topTint,
                baseFill,
              )
          )
      )
      .drawBehind {
        // Subtle specular top glass sheen
        drawLine(
          brush =
            Brush.horizontalGradient(
              colors =
                listOf(
                  Color.Transparent,
                  Color.White.copy(alpha = if (glass.isDark) 0.20f else 0.72f),
                  Color.Transparent,
                )
            ),
          start = Offset(size.width * 0.12f, 1.5f),
          end = Offset(size.width * 0.88f, 1.5f),
          strokeWidth = 2.5f,
        )
      }
      .border(width = 1.15.dp, brush = rimBrush, shape = shape)
      .let { m ->
        if (onClick != null) {
          m.clickable(role = Role.Button, onClick = onClick)
        } else {
          m
        }
      }
      .padding(contentPadding)

  Box(modifier = surfaceModifier, content = content)
}

@Composable
fun LiquidGlassChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  leadingContent: (@Composable () -> Unit)? = null,
) {
  val glass = LocalLiquidGlassColors.current
  val bgColor by
    animateColorAsState(
      targetValue =
        if (selected) accentColor.copy(alpha = if (glass.isDark) 0.34f else 0.22f)
        else glass.glassFill,
      animationSpec = spring(),
      label = "chip_bg",
    )
  val borderColor by
    animateColorAsState(
      targetValue = if (selected) accentColor.copy(alpha = 0.85f) else glass.glassBorderHighlight,
      animationSpec = spring(),
      label = "chip_border",
    )

  Surface(
    onClick = onClick,
    modifier = modifier.minimumInteractiveComponentSize(),
    shape = RoundedCornerShape(18.dp),
    color = bgColor,
    border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      if (leadingContent != null) {
        leadingContent()
        Spacer(modifier = Modifier.width(8.dp))
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color =
          if (selected) MaterialTheme.colorScheme.onSurface
          else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun LiquidGlassPrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  containerColor: Color = MaterialTheme.colorScheme.primary,
  height: Dp = 54.dp,
) {
  val shape = RoundedCornerShape(22.dp)
  Surface(
    onClick = onClick,
    modifier =
      modifier
        .height(height)
        .minimumInteractiveComponentSize()
        .shadow(
          elevation = 12.dp,
          shape = shape,
          ambientColor = containerColor.copy(alpha = 0.35f),
          spotColor = containerColor.copy(alpha = 0.30f),
        ),
    shape = shape,
    color = Color.Transparent,
    border =
      BorderStroke(
        width = 1.dp,
        brush =
          Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.15f))
          ),
      ),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            brush =
              Brush.linearGradient(
                colors = listOf(containerColor, containerColor.copy(alpha = 0.82f))
              )
          )
          .padding(horizontal = 20.dp),
      contentAlignment = Alignment.Center,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        if (icon != null) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
          text = text,
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

data class GlassNavDestination(
  val id: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

@Composable
fun LiquidGlassFloatingNavBar(
  destinations: List<GlassNavDestination>,
  selectedId: String,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalLiquidGlassColors.current
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 16.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    val shape = RoundedCornerShape(30.dp)
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .shadow(
            elevation = 18.dp,
            shape = shape,
            ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
            spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
          )
          .clip(shape)
          .background(glass.glassFillElevated.copy(alpha = if (glass.isDark) 0.84f else 0.86f))
          .border(
            width = 1.2.dp,
            brush =
              Brush.linearGradient(
                listOf(glass.glassBorderHighlight, glass.glassBorderSubtle, glass.glassBorderHighlight)
              ),
            shape = shape,
          )
          .padding(horizontal = 8.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      destinations.forEach { dest ->
        val selected = dest.id == selectedId
        val pillBg by
          animateColorAsState(
            targetValue =
              if (selected) MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.28f else 0.16f)
              else Color.Transparent,
            animationSpec = spring(),
            label = "nav_pill",
          )
        val contentColor by
          animateColorAsState(
            targetValue =
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
            animationSpec = spring(),
            label = "nav_tint",
          )

        Column(
          modifier =
            Modifier.weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(22.dp))
              .background(pillBg)
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = { onSelect(dest.id) },
              )
              .padding(vertical = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
            contentDescription = dest.label,
            tint = contentColor,
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.height(3.dp))
          Text(
            text = dest.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
fun GlassIconBadge(
  icon: ImageVector,
  contentDescription: String?,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  tint: Color = MaterialTheme.colorScheme.onSurface,
) {
  val glass = LocalLiquidGlassColors.current
  Surface(
    onClick = onClick,
    modifier = modifier.size(48.dp),
    shape = CircleShape,
    color = glass.glassFillElevated,
    border = BorderStroke(1.dp, glass.glassBorderHighlight),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = tint,
        modifier = Modifier.size(22.dp),
      )
    }
  }
}
