package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StudySubject
import com.example.ui.components.StudyCycleRoulette
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CurrentCycleScreen(
  subjects: List<StudySubject>,
  activeSubject: StudySubject?,
  isSampleData: Boolean,
  onSliceOrSubjectClick: (StudySubject) -> Unit,
  onOpenSubjectTopics: (StudySubject) -> Unit,
  onAddSubjectClick: () -> Unit,
  onClearSampleData: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWideScreen = maxWidth >= 720.dp

    if (isWideScreen) {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
      ) {
        Column(
          modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          StudyCycleRoulette(
            subjects = subjects,
            activeSubjectId = activeSubject?.id,
            onSliceClick = onSliceOrSubjectClick,
            onOpenActiveTopics = onOpenSubjectTopics,
            onAddFirstSubject = onAddSubjectClick,
          )
          AddSubjectButton(onClick = onAddSubjectClick, modifier = Modifier.widthIn(max = 320.dp))
        }

        Column(
          modifier = Modifier.weight(1.05f).verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          if (isSampleData && subjects.isNotEmpty()) {
            SampleDataBanner(onClearSampleData = onClearSampleData)
          }
          if (activeSubject != null) {
            ActiveSubjectSpotlightCard(
              subject = activeSubject,
              onOpenTopics = { onOpenSubjectTopics(activeSubject) },
            )
          }
          SubjectQuickListSection(
            subjects = subjects,
            activeSubjectId = activeSubject?.id,
            onSubjectClick = onSliceOrSubjectClick,
            onAddSubjectClick = onAddSubjectClick,
          )
        }
      }
    } else {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        if (isSampleData && subjects.isNotEmpty()) {
          SampleDataBanner(
            onClearSampleData = onClearSampleData,
            modifier = Modifier.widthIn(max = 600.dp),
          )
        }

        StudyCycleRoulette(
          subjects = subjects,
          activeSubjectId = activeSubject?.id,
          onSliceClick = onSliceOrSubjectClick,
          onOpenActiveTopics = onOpenSubjectTopics,
          onAddFirstSubject = onAddSubjectClick,
          modifier = Modifier.widthIn(max = 600.dp),
        )

        AddSubjectButton(
          onClick = onAddSubjectClick,
          modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
        )

        if (activeSubject != null) {
          ActiveSubjectSpotlightCard(
            subject = activeSubject,
            onOpenTopics = { onOpenSubjectTopics(activeSubject) },
            modifier = Modifier.widthIn(max = 600.dp),
          )
        }

        SubjectQuickListSection(
          subjects = subjects,
          activeSubjectId = activeSubject?.id,
          onSubjectClick = onSliceOrSubjectClick,
          onAddSubjectClick = onAddSubjectClick,
          modifier = Modifier.widthIn(max = 600.dp),
        )

        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun SampleDataBanner(
  onClearSampleData: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = NeonCyan.copy(alpha = 0.09f),
    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f),
      ) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = null,
          tint = NeonCyan,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "Ciclo inicial de exemplo carregado",
          style = MaterialTheme.typography.bodyMedium,
          color = TextPrimary,
        )
      }
      TextButton(
        onClick = onClearSampleData,
        modifier = Modifier.testTag("clear_sample_banner_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.DeleteSweep,
          contentDescription = null,
          tint = NeonCyan,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text("Limpar Exemplo", color = NeonCyan, style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}

@Composable
private fun AddSubjectButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  OutlinedButton(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.5.dp, NeonCyan.copy(alpha = 0.65f)),
    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
    contentPadding = PaddingValues(vertical = 13.dp, horizontal = 18.dp),
    modifier = modifier.testTag("new_subject_button"),
  ) {
    Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(19.dp))
    Spacer(modifier = Modifier.width(6.dp))
    Text(text = "+ Nova Matéria", style = MaterialTheme.typography.labelLarge)
  }
}

@Composable
private fun ActiveSubjectSpotlightCard(
  subject: StudySubject,
  onOpenTopics: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accentColor = Color(subject.colorHex)
  val animatedProgress by
    animateFloatAsState(
      targetValue = subject.progressFraction,
      animationSpec = tween(420),
      label = "spotlight_progress",
    )
  val nextPendingTopic = subject.topics.firstOrNull { !it.isCompleted }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = ObsidianSurfaceHigh,
    border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.55f)),
    modifier = modifier.fillMaxWidth().testTag("active_subject_spotlight_card"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(accentColor))
          Text(
            text = subject.name,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = accentColor.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
        ) {
          Text(
            text = "${subject.progressPercent}%",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = accentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      LinearProgressIndicator(
        progress = { animatedProgress },
        color = if (subject.isAllTopicsCompleted) NeonEmerald else accentColor,
        trackColor = ObsidianBg,
        strokeCap = StrokeCap.Round,
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
          Text(
            text = "${subject.completedTopicsCount}/${subject.totalTopicsCount} tópicos concluídos",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
          )
          if (nextPendingTopic != null) {
            Text(
              text = "Próximo: ${nextPendingTopic.title}",
              style = MaterialTheme.typography.bodyMedium,
              color = TextMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          } else if (subject.isAllTopicsCompleted) {
            Text(
              text = "Todos os tópicos concluídos! Pronto para revisão.",
              style = MaterialTheme.typography.bodyMedium,
              color = NeonEmerald,
            )
          }
        }

        Button(
          onClick = onOpenTopics,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = ObsidianBg),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
          modifier = Modifier.testTag("spotlight_open_topics_button"),
        ) {
          Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Abrir Tópicos", style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
private fun SubjectQuickListSection(
  subjects: List<StudySubject>,
  activeSubjectId: String?,
  onSubjectClick: (StudySubject) -> Unit,
  onAddSubjectClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Matérias do Ciclo (${subjects.size})",
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
      )
      Text(
        text = "Toque para focar ou abrir",
        style = MaterialTheme.typography.bodyMedium,
        color = TextMuted,
      )
    }

    if (subjects.isEmpty()) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "Seu ciclo está pronto para começar",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          Text(
            text = "Cadastre suas matérias para girar a roleta e organizar seus tópicos.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Button(onClick = onAddSubjectClick) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Cadastrar Matéria")
          }
        }
      }
    } else {
      subjects.forEach { subject ->
        val isActive = subject.id == activeSubjectId
        val color = Color(subject.colorHex)
        val borderColor by
          animateColorAsState(
            targetValue = if (isActive) color else ObsidianBorder,
            animationSpec = tween(250),
            label = "quick_list_border",
          )

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = if (isActive) ObsidianSurfaceElevated else ObsidianSurface,
          border = BorderStroke(if (isActive) 1.5.dp else 1.dp, borderColor),
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .clickable { onSubjectClick(subject) }
              .testTag("cycle_subject_item_${subject.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(color))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = subject.name,
                  style = MaterialTheme.typography.titleSmall,
                  color = TextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f, fill = false),
                )
                if (isActive) {
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = color.copy(alpha = 0.2f),
                  ) {
                    Text(
                      text = "ESTUDANDO",
                      style = MaterialTheme.typography.labelSmall,
                      color = color,
                      modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                  }
                }
              }
              Text(
                text =
                  "${subject.completedTopicsCount}/${subject.totalTopicsCount} tópicos • ${subject.progressPercent}%",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
              )
            }

            Icon(
              imageVector =
                if (subject.isAllTopicsCompleted) Icons.Rounded.CheckCircle
                else Icons.Rounded.PlayArrow,
              contentDescription = if (isActive) "Abrir tópicos" else "Selecionar matéria",
              tint = if (subject.isAllTopicsCompleted) NeonEmerald else color,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }
    }
  }
}
