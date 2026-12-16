package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudySubject
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun StudyCycleRoulette(
  subjects: List<StudySubject>,
  activeSubjectId: String?,
  onSliceClick: (StudySubject) -> Unit,
  onOpenActiveTopics: (StudySubject) -> Unit,
  onAddFirstSubject: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val activeIndex = subjects.indexOfFirst { it.id == activeSubjectId }.let { if (it >= 0) it else 0 }
  val activeSubject = subjects.getOrNull(activeIndex)

  val rotationAnim = remember { Animatable(-90f) }

  LaunchedEffect(activeIndex, subjects.size) {
    if (subjects.isNotEmpty()) {
      val sliceSweep = 360f / subjects.size
      val target = -90f - (activeIndex * sliceSweep)
      val current = rotationAnim.value
      val shortestDelta = ((target - current + 540f) % 360f) - 180f
      rotationAnim.animateTo(
        targetValue = current + shortestDelta,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 210f),
      )
    }
  }

  val infiniteTransition = rememberInfiniteTransition(label = "roulette_pulse")
  val pulseAlpha by
    infiniteTransition.animateFloat(
      initialValue = 0.35f,
      targetValue = 0.95f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1300, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse_alpha",
    )

  val activeColor by
    animateColorAsState(
      targetValue = activeSubject?.let { Color(it.colorHex) } ?: NeonCyan,
      animationSpec = tween(350),
      label = "active_color",
    )

  BoxWithConstraints(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
    val wheelSize = minOf(maxWidth, 360.dp).coerceAtLeast(250.dp)
    val wheelSizePx = with(LocalDensity.current) { wheelSize.toPx() }
    val ringThicknessPx = wheelSizePx * 0.21f
    val ringRadiusPx = (wheelSizePx / 2f) - (ringThicknessPx / 2f) - with(LocalDensity.current) { 14.dp.toPx() }
    val hubSize = wheelSize * 0.50f

    Box(
      modifier = Modifier.size(wheelSize).testTag("study_cycle_roulette"),
      contentAlignment = Alignment.Center,
    ) {
      if (subjects.isEmpty()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val center = Offset(size.width / 2f, size.height / 2f)
          drawCircle(
            color = ObsidianBorder.copy(alpha = 0.65f),
            radius = ringRadiusPx,
            center = center,
            style = Stroke(width = ringThicknessPx * 0.75f),
          )
        }
        Surface(
          shape = CircleShape,
          color = ObsidianSurfaceHigh,
          border = BorderStroke(1.5.dp, ObsidianBorder),
          modifier = Modifier.size(hubSize),
        ) {
          Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = NeonCyan,
              modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Ciclo vazio",
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
              onClick = onAddFirstSubject,
              shape = RoundedCornerShape(50),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
              modifier = Modifier.testTag("empty_roulette_add_button"),
            ) {
              Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Matéria", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      } else {
        val sliceSweep = 360f / subjects.size

        // Roulette ring & slice tap detection
        Canvas(
          modifier =
            Modifier.fillMaxSize().pointerInput(subjects) {
              detectTapGestures { offset ->
                val centerX = size.width / 2f
                val centerY = size.height / 2f
                val dx = offset.x - centerX
                val dy = offset.y - centerY
                val dist = hypot(dx, dy)
                val innerBound = ringRadiusPx - ringThicknessPx * 0.65f
                val outerBound = ringRadiusPx + ringThicknessPx * 0.75f
                if (dist in innerBound..outerBound) {
                  val rawAngle = (atan2(dy, dx) * 180f / PI.toFloat())
                  val normalized =
                    ((rawAngle - rotationAnim.value + sliceSweep / 2f) % 360f + 360f) % 360f
                  val tappedIdx = (normalized / sliceSweep).toInt().coerceIn(0, subjects.lastIndex)
                  onSliceClick(subjects[tappedIdx])
                }
              }
            }
        ) {
          val center = Offset(size.width / 2f, size.height / 2f)
          val topLeft = Offset(center.x - ringRadiusPx, center.y - ringRadiusPx)
          val arcSize = Size(ringRadiusPx * 2f, ringRadiusPx * 2f)

          // Ambient radial glow behind active top focus
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(activeColor.copy(alpha = 0.22f * pulseAlpha), Color.Transparent),
                center = Offset(center.x, center.y - ringRadiusPx * 0.6f),
                radius = ringRadiusPx * 0.9f,
              ),
            radius = size.minDimension / 2f,
            center = center,
          )

          // Outer subtle track
          drawCircle(
            color = ObsidianSurface,
            radius = ringRadiusPx,
            center = center,
            style = Stroke(width = ringThicknessPx + 10f),
          )

          val gap = if (subjects.size > 1) 4.5f else 0f

          subjects.forEachIndexed { index, subject ->
            val sliceColor = Color(subject.colorHex)
            val isSelected = subject.id == activeSubject?.id
            val centerAngle = index * sliceSweep + rotationAnim.value
            val startAngle = centerAngle - (sliceSweep / 2f) + (gap / 2f)
            val sweep = (sliceSweep - gap).coerceAtLeast(1f)

            // Glow halo for active slice
            if (isSelected) {
              drawArc(
                color = sliceColor.copy(alpha = 0.42f * pulseAlpha),
                startAngle = startAngle - 1.2f,
                sweepAngle = sweep + 2.4f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = ringThicknessPx + 16f, cap = StrokeCap.Butt),
              )
            }

            // Base darkened slice track
            drawArc(
              color = sliceColor.copy(alpha = if (isSelected) 0.95f else 0.45f),
              startAngle = startAngle,
              sweepAngle = sweep,
              useCenter = false,
              topLeft = topLeft,
              size = arcSize,
              style = Stroke(width = ringThicknessPx, cap = StrokeCap.Butt),
            )

            // Progress fill arc on outer edge of the slice
            val progress = subject.progressFraction
            if (progress > 0f) {
              val progressRadius = ringRadiusPx + ringThicknessPx * 0.36f
              drawArc(
                color = Color.White.copy(alpha = if (isSelected) 0.95f else 0.7f),
                startAngle = startAngle + 1f,
                sweepAngle = ((sweep - 2f) * progress).coerceAtLeast(2f),
                useCenter = false,
                topLeft = Offset(center.x - progressRadius, center.y - progressRadius),
                size = Size(progressRadius * 2f, progressRadius * 2f),
                style = Stroke(width = 6f, cap = StrokeCap.Round),
              )
            }
          }

          // Top 12 o'clock focus pointer triangle
          val pointerTipY = center.y - ringRadiusPx - ringThicknessPx * 0.45f
          val pointerBaseY = pointerTipY - 18f
          val pointerPath =
            Path().apply {
              moveTo(center.x, pointerTipY + 10f)
              lineTo(center.x - 13f, pointerBaseY)
              lineTo(center.x + 13f, pointerBaseY)
              close()
            }
          drawPath(path = pointerPath, color = activeColor)
        }

        // Upright floating node chips along each slice midpoint
        subjects.forEachIndexed { index, subject ->
          val angleDeg = index * sliceSweep + rotationAnim.value
          val angleRad = angleDeg * (PI / 180.0)
          val dx = (ringRadiusPx * cos(angleRad)).roundToInt()
          val dy = (ringRadiusPx * sin(angleRad)).roundToInt()
          val isSelected = subject.id == activeSubject?.id
          val shortLabel =
            subject.name.trim().split(" ").firstOrNull()?.take(8) ?: subject.name.take(8)

          Surface(
            shape = RoundedCornerShape(50),
            color =
              if (isSelected) ObsidianBg.copy(alpha = 0.90f)
              else ObsidianSurface.copy(alpha = 0.85f),
            border =
              BorderStroke(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) Color.White else Color(subject.colorHex).copy(alpha = 0.7f),
              ),
            modifier =
              Modifier.offset { IntOffset(dx, dy) }
                .clip(RoundedCornerShape(50))
                .clickable { onSliceClick(subject) },
          ) {
            Text(
              text = if (subjects.size <= 6) shortLabel else "${index + 1}",
              style = MaterialTheme.typography.labelSmall,
              color = TextPrimary,
              maxLines = 1,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            )
          }
        }

        // Center Hub: "ESTUDANDO AGORA"
        Surface(
          shape = CircleShape,
          color = ObsidianSurfaceElevated,
          border = BorderStroke(2.5.dp, activeColor.copy(alpha = 0.45f + 0.5f * pulseAlpha)),
          shadowElevation = 12.dp,
          modifier = Modifier.size(hubSize),
        ) {
          Column(
            modifier =
              Modifier.fillMaxSize()
                .background(
                  Brush.radialGradient(
                    colors = listOf(activeColor.copy(alpha = 0.16f), ObsidianSurface)
                  )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Surface(
              shape = RoundedCornerShape(50),
              color = activeColor.copy(alpha = 0.18f),
              border = BorderStroke(1.dp, activeColor.copy(alpha = 0.65f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(6.dp)
                      .clip(CircleShape)
                      .background(activeColor.copy(alpha = pulseAlpha))
                )
                Text(
                  text = "ESTUDANDO AGORA",
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                  color = activeColor,
                  maxLines = 1,
                )
              }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (activeSubject != null) {
              Text(
                text = activeSubject.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )

              Spacer(modifier = Modifier.height(3.dp))

              Text(
                text =
                  "${activeSubject.completedTopicsCount}/${activeSubject.totalTopicsCount} tópicos • ${activeSubject.progressPercent}%",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                maxLines = 1,
              )

              Spacer(modifier = Modifier.height(8.dp))

              Button(
                onClick = { onOpenActiveTopics(activeSubject) },
                shape = RoundedCornerShape(50),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = activeColor,
                    contentColor = ObsidianBg,
                  ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("hub_open_topics_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.MenuBook,
                  contentDescription = null,
                  modifier = Modifier.size(15.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text = "Abrir Tópicos",
                  style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                  maxLines = 1,
                )
              }
            } else {
              Text(
                text = "Selecione uma fatia",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      }
    }
  }
}
