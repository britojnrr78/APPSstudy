package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DateFormatterPtBr
import com.example.data.StudySubject
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun QuestionReviewScreen(
  completedSubjects: List<StudySubject>,
  totalReviews: Int,
  onIncrementReview: (String) -> Unit,
  onDecrementReview: (String) -> Unit,
  onReturnSubjectToCycle: (subjectId: String, resetTopics: Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  var subjectPendingReturn by remember { mutableStateOf<StudySubject?>(null) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    if (completedSubjects.isEmpty()) {
      Column(
        modifier =
          Modifier.widthIn(max = 520.dp).fillMaxSize().padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Surface(
          shape = CircleShape,
          color = ObsidianSurfaceHigh,
          border = BorderStroke(1.5.dp, ObsidianBorder),
          modifier = Modifier.size(84.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Quiz,
              contentDescription = null,
              tint = NeonAmber,
              modifier = Modifier.size(40.dp),
            )
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = "Acervo de Revisão vazio",
          style = MaterialTheme.typography.headlineMedium,
          color = TextPrimary,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text =
            "Quando você concluir uma matéria na aba Ciclo Atual, ela virá para cá para você contabilizar suas sessões de revisão por questões.",
          style = MaterialTheme.typography.bodyLarge,
          color = TextSecondary,
          textAlign = TextAlign.Center,
        )
      }
    } else {
      LazyColumn(
        modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = ObsidianSurfaceHigh,
            border = BorderStroke(1.dp, ObsidianBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.EmojiEvents,
                  contentDescription = null,
                  tint = NeonAmber,
                  modifier = Modifier.size(22.dp),
                )
                Text(
                  text = "${completedSubjects.size} matéria(s) no acervo",
                  style = MaterialTheme.typography.titleSmall,
                  color = TextPrimary,
                )
              }
              Surface(
                shape = RoundedCornerShape(50),
                color = NeonEmerald.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f)),
              ) {
                Text(
                  text = "$totalReviews revisões",
                  style = MaterialTheme.typography.labelMedium,
                  color = NeonEmerald,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }
          }
        }

        items(items = completedSubjects, key = { it.id }) { subject ->
          ReviewSubjectCard(
            subject = subject,
            onIncrementReview = { onIncrementReview(subject.id) },
            onDecrementReview = { onDecrementReview(subject.id) },
            onReturnToCycleClick = { subjectPendingReturn = subject },
          )
        }
      }
    }
  }

  val pending = subjectPendingReturn
  if (pending != null) {
    var resetTopics by remember(pending.id) { mutableStateOf(true) }
    AlertDialog(
      onDismissRequest = { subjectPendingReturn = null },
      containerColor = ObsidianSurface,
      title = { Text("Retornar ao Ciclo Atual?", color = TextPrimary) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "\"${pending.name}\" voltará para a roleta do Ciclo Atual.",
            color = TextSecondary,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { resetTopics = !resetTopics }
                .padding(vertical = 4.dp),
          ) {
            Checkbox(checked = resetTopics, onCheckedChange = { resetTopics = it })
            Text(
              text = "Zerar tópicos para reestudar do início",
              style = MaterialTheme.typography.bodyMedium,
              color = TextPrimary,
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onReturnSubjectToCycle(pending.id, resetTopics)
            subjectPendingReturn = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = ObsidianBg),
          modifier = Modifier.testTag("confirm_return_to_cycle_button"),
        ) {
          Text("Retornar ao Ciclo")
        }
      },
      dismissButton = {
        TextButton(onClick = { subjectPendingReturn = null }) {
          Text("Cancelar", color = TextSecondary)
        }
      },
    )
  }
}

@Composable
private fun ReviewSubjectCard(
  subject: StudySubject,
  onIncrementReview: () -> Unit,
  onDecrementReview: () -> Unit,
  onReturnToCycleClick: () -> Unit,
) {
  val accentColor = Color(subject.colorHex)
  var expandedTopics by remember(subject.id) { mutableStateOf(false) }
  val badgeScale = remember { Animatable(1f) }
  val scope = rememberCoroutineScope()

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = ObsidianSurface,
    border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.5f)),
    modifier = Modifier.fillMaxWidth().testTag("review_card_${subject.id}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(accentColor))
          Column {
            Text(
              text = subject.name,
              style = MaterialTheme.typography.titleLarge,
              color = TextPrimary,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            if (subject.completedAtMillis != null) {
              Text(
                text = "Concluída em ${DateFormatterPtBr.formatDate(subject.completedAtMillis)}",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
              )
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = accentColor.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
          modifier = Modifier.scale(badgeScale.value),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = "${subject.reviewCount}",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = accentColor,
            )
            Text(
              text = if (subject.reviewCount == 1) "revisão" else "revisões",
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
            )
          }
        }
      }

      // Review counter actions
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = {
            onIncrementReview()
            scope.launch {
              badgeScale.snapTo(1.22f)
              badgeScale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 350f))
            }
          },
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = ObsidianBg),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
          modifier = Modifier.weight(1f).testTag("increment_review_${subject.id}"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("+ Registrar Revisão", style = MaterialTheme.typography.labelLarge)
        }

        if (subject.reviewCount > 0) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = ObsidianSurfaceElevated,
            border = BorderStroke(1.dp, ObsidianBorder),
          ) {
            IconButton(
              onClick = onDecrementReview,
              modifier = Modifier.testTag("decrement_review_${subject.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = "Diminuir revisão",
                tint = TextSecondary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      // Collapsible topics
      if (subject.topics.isNotEmpty()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = ObsidianSurfaceHigh,
          border = BorderStroke(1.dp, ObsidianBorder),
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable { expandedTopics = !expandedTopics }
              .testTag("toggle_review_topics_${subject.id}"),
        ) {
          Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "Tópicos estudados (${subject.topics.size})",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
              )
              Icon(
                imageVector =
                  if (expandedTopics) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expandedTopics) "Recolher tópicos" else "Expandir tópicos",
                tint = TextSecondary,
                modifier = Modifier.size(20.dp),
              )
            }

            AnimatedVisibility(visible = expandedTopics) {
              Column(
                modifier = Modifier.padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                HorizontalDivider(color = ObsidianBorder)
                Spacer(modifier = Modifier.height(2.dp))
                subject.topics.forEach { topic ->
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(
                      imageVector =
                        if (topic.isCompleted) Icons.Rounded.CheckCircle
                        else Icons.Rounded.RadioButtonUnchecked,
                      contentDescription = null,
                      tint = if (topic.isCompleted) SuccessGreen else TextMuted,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = topic.title,
                      style = MaterialTheme.typography.bodyMedium,
                      color = if (topic.isCompleted) TextPrimary else TextSecondary,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Return to cycle button
      OutlinedButton(
        onClick = onReturnToCycleClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ObsidianBorder),
        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 14.dp),
        modifier = Modifier.fillMaxWidth().testTag("return_to_cycle_${subject.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Replay,
          contentDescription = null,
          tint = TextSecondary,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Retornar ao Ciclo Atual",
          style = MaterialTheme.typography.labelLarge,
          color = TextSecondary,
        )
      }
    }
  }
}
