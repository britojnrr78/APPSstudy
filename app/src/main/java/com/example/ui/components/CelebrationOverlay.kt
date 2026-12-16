package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.CelebrationEvent
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
  val angleRad: Float,
  val speedFactor: Float,
  val color: Color,
  val sizeDp: Float,
  val spinSpeed: Float,
)

@Composable
fun CelebrationOverlay(
  event: CelebrationEvent?,
  onGoToReview: () -> Unit,
  onContinueCycle: () -> Unit,
) {
  AnimatedVisibility(
    visible = event != null,
    enter = fadeIn(tween(220)) + scaleIn(spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)),
    exit = fadeOut(tween(180)),
  ) {
    if (event != null) {
      val subjectColor = Color(event.colorHex)
      val progress = remember(event) { Animatable(0f) }
      val particles = remember(event) {
        val palette = listOf(subjectColor, NeonEmerald, NeonAmber, NeonCyan, NeonRose, NeonViolet)
        val rng = Random(event.subjectName.hashCode())
        List(44) {
          ConfettiParticle(
            angleRad = (rng.nextFloat() * 360f) * (Math.PI.toFloat() / 180f),
            speedFactor = 0.35f + rng.nextFloat() * 0.95f,
            color = palette[it % palette.size],
            sizeDp = 6f + rng.nextFloat() * 7f,
            spinSpeed = (rng.nextFloat() - 0.5f) * 360f,
          )
        }
      }

      LaunchedEffect(event) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 1500, easing = LinearEasing))
      }

      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(ObsidianBg.copy(alpha = 0.82f))
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            )
            .testTag("celebration_overlay"),
        contentAlignment = Alignment.Center,
      ) {
        // Confetti Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
          val origin = Offset(size.width / 2f, size.height * 0.42f)
          val maxRadius = size.minDimension * 0.65f
          val t = progress.value
          val alpha = (1f - (t * 0.85f)).coerceIn(0f, 1f)

          particles.forEach { p ->
            val dist = maxRadius * p.speedFactor * t
            val gravity = 160f * t * t
            val px = origin.x + cos(p.angleRad) * dist
            val py = origin.y + sin(p.angleRad) * dist + gravity
            rotate(degrees = p.spinSpeed * t, pivot = Offset(px, py)) {
              drawRect(
                color = p.color.copy(alpha = alpha),
                topLeft = Offset(px - p.sizeDp, py - p.sizeDp / 2f),
                size = Size(p.sizeDp * 2f, p.sizeDp),
              )
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(26.dp),
          color = ObsidianSurface,
          border = BorderStroke(2.dp, subjectColor.copy(alpha = 0.85f)),
          shadowElevation = 18.dp,
          modifier = Modifier.padding(24.dp).widthIn(max = 420.dp).fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(72.dp)
                  .clip(CircleShape)
                  .background(subjectColor.copy(alpha = 0.18f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = "Conquista",
                tint = NeonAmber,
                modifier = Modifier.size(40.dp),
              )
            }

            Surface(
              shape = RoundedCornerShape(50),
              color = NeonEmerald.copy(alpha = 0.16f),
              border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.55f)),
            ) {
              Text(
                text = "MATÉRIA CONCLUÍDA NO CICLO!",
                style = MaterialTheme.typography.labelSmall,
                color = NeonEmerald,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
              )
            }

            Text(
              text = event.subjectName,
              style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
              color = TextPrimary,
              textAlign = TextAlign.Center,
            )

            Text(
              text =
                "Você concluiu ${event.completedTopics} de ${event.totalTopics} tópicos e desbloqueou esta matéria na aba Revisão por Questões.",
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
              textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = onGoToReview,
                shape = RoundedCornerShape(14.dp),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = NeonEmerald,
                    contentColor = ObsidianBg,
                  ),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier.fillMaxWidth().testTag("celebration_go_review_button"),
              ) {
                Text("Ir para Revisão por Questões", style = MaterialTheme.typography.labelLarge)
              }

              OutlinedButton(
                onClick = onContinueCycle,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ObsidianBorder),
                contentPadding = PaddingValues(vertical = 13.dp),
                modifier = Modifier.fillMaxWidth().testTag("celebration_continue_button"),
              ) {
                Text(
                  text = "Continuar no Ciclo",
                  style = MaterialTheme.typography.labelLarge,
                  color = TextPrimary,
                )
              }
            }
          }
        }
      }
    }
  }
}
