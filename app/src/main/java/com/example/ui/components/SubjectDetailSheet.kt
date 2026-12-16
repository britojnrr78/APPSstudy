package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DateFormatterPtBr
import com.example.data.StudySubject
import com.example.data.StudyTopic
import com.example.ui.theme.DangerRed
import com.example.ui.theme.NeonAmber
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDetailSheet(
  subject: StudySubject,
  isStudyingNow: Boolean,
  onDismiss: () -> Unit,
  onAddTopic: (String) -> Unit,
  onToggleTopic: (String) -> Unit,
  onEditTopic: (topicId: String, newTitle: String) -> Unit,
  onDeleteTopic: (topicId: String) -> Unit,
  onEditSubject: (StudySubject) -> Unit,
  onDeleteSubject: (String) -> Unit,
  onCompleteSubjectAndSendToReview: (String) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val subjectColor = Color(subject.colorHex)
  var newTopicTitle by remember { mutableStateOf("") }
  var editingTopic by remember { mutableStateOf<StudyTopic?>(null) }
  var confirmCompleteDialog by remember { mutableStateOf(false) }
  var confirmDeleteSubjectDialog by remember { mutableStateOf(false) }

  val animatedProgress by
    animateFloatAsState(
      targetValue = subject.progressFraction,
      animationSpec = tween(durationMillis = 420),
      label = "topic_progress",
    )

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = ObsidianSurface,
    contentColor = TextPrimary,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp)
          .padding(bottom = 16.dp),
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
          Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(subjectColor))
          Column {
            if (isStudyingNow) {
              Text(
                text = "ESTUDANDO AGORA",
                style = MaterialTheme.typography.labelSmall,
                color = subjectColor,
              )
            }
            Text(
              text = subject.name,
              style = MaterialTheme.typography.headlineMedium,
              color = TextPrimary,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Row {
          IconButton(
            onClick = { onEditSubject(subject) },
            modifier = Modifier.testTag("edit_subject_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = "Editar matéria",
              tint = TextSecondary,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = { confirmDeleteSubjectDialog = true },
            modifier = Modifier.testTag("delete_subject_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Delete,
              contentDescription = "Excluir matéria",
              tint = DangerRed.copy(alpha = 0.85f),
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      // Progress Card
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurfaceHigh,
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text =
                "${subject.completedTopicsCount}/${subject.totalTopicsCount} tópicos concluídos — ${subject.progressPercent}%",
              style = MaterialTheme.typography.labelMedium,
              color = TextPrimary,
            )
            if (subject.isAllTopicsCompleted) {
              Surface(
                shape = RoundedCornerShape(50),
                color = NeonEmerald.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.6f)),
              ) {
                Text(
                  text = "100% FECHADO",
                  style = MaterialTheme.typography.labelSmall,
                  color = NeonEmerald,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
            }
          }
          LinearProgressIndicator(
            progress = { animatedProgress },
            color = if (subject.isAllTopicsCompleted) NeonEmerald else subjectColor,
            trackColor = ObsidianBg,
            strokeCap = StrokeCap.Round,
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)),
          )
        }
      }

      // Quick Add Topic Input
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = newTopicTitle,
          onValueChange = { newTopicTitle = it },
          placeholder = { Text("Novo tópico para estudar...") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
          keyboardActions =
            KeyboardActions(
              onDone = {
                if (newTopicTitle.isNotBlank()) {
                  onAddTopic(newTopicTitle)
                  newTopicTitle = ""
                }
              }
            ),
          modifier = Modifier.weight(1f).testTag("new_topic_input"),
        )
        Button(
          onClick = {
            if (newTopicTitle.isNotBlank()) {
              onAddTopic(newTopicTitle)
              newTopicTitle = ""
            }
          },
          enabled = newTopicTitle.isNotBlank(),
          shape = RoundedCornerShape(12.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = subjectColor,
              contentColor = ObsidianBg,
            ),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
          modifier = Modifier.testTag("add_topic_button"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Adicionar", style = MaterialTheme.typography.labelLarge)
        }
      }

      // Topics List
      if (subject.topics.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = ObsidianSurfaceHigh.copy(alpha = 0.5f),
          border = BorderStroke(1.dp, ObsidianBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "Nenhum tópico cadastrado ainda",
              style = MaterialTheme.typography.titleSmall,
              color = TextPrimary,
            )
            Text(
              text = "Adicione os assuntos acima para acompanhar seu progresso nesta matéria.",
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxWidth().heightIn(max = 310.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(items = subject.topics, key = { it.id }) { topic ->
            TopicItemRow(
              topic = topic,
              accentColor = subjectColor,
              onToggle = { onToggleTopic(topic.id) },
              onEdit = { editingTopic = topic },
              onDelete = { onDeleteTopic(topic.id) },
            )
          }
        }
      }

      HorizontalDivider(color = ObsidianBorder)

      // Complete Subject & Move to Question Review
      val highlightComplete = subject.isAllTopicsCompleted
      Button(
        onClick = { confirmCompleteDialog = true },
        shape = RoundedCornerShape(16.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = if (highlightComplete) NeonEmerald else ObsidianSurfaceElevated,
            contentColor = if (highlightComplete) ObsidianBg else TextPrimary,
          ),
        border =
          if (highlightComplete) null else BorderStroke(1.5.dp, NeonAmber.copy(alpha = 0.65f)),
        contentPadding = PaddingValues(vertical = 15.dp, horizontal = 16.dp),
        modifier = Modifier.fillMaxWidth().testTag("complete_subject_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.EmojiEvents,
          contentDescription = null,
          tint = if (highlightComplete) ObsidianBg else NeonAmber,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Concluir Matéria e Enviar para Revisão",
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        )
      }
    }
  }

  // Edit Topic Dialog
  val topicToEdit = editingTopic
  if (topicToEdit != null) {
    var updatedTitle by remember(topicToEdit.id) { mutableStateOf(topicToEdit.title) }
    AlertDialog(
      onDismissRequest = { editingTopic = null },
      containerColor = ObsidianSurface,
      title = { Text("Editar Tópico", color = TextPrimary) },
      text = {
        OutlinedTextField(
          value = updatedTitle,
          onValueChange = { updatedTitle = it },
          label = { Text("Título do tópico") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onEditTopic(topicToEdit.id, updatedTitle)
            editingTopic = null
          },
          enabled = updatedTitle.isNotBlank(),
        ) {
          Text("Salvar")
        }
      },
      dismissButton = {
        TextButton(onClick = { editingTopic = null }) { Text("Cancelar", color = TextSecondary) }
      },
    )
  }

  // Confirm Complete Subject Dialog
  if (confirmCompleteDialog) {
    AlertDialog(
      onDismissRequest = { confirmCompleteDialog = false },
      containerColor = ObsidianSurface,
      title = { Text("Enviar para Revisão por Questões?", color = TextPrimary) },
      text = {
        Text(
          text =
            "\"${subject.name}\" (${subject.completedTopicsCount}/${subject.totalTopicsCount} tópicos concluídos) sairá da roleta do Ciclo Atual e irá para a aba Revisão por Questões.",
          color = TextSecondary,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            confirmCompleteDialog = false
            onCompleteSubjectAndSendToReview(subject.id)
          },
          colors =
            ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = ObsidianBg),
          modifier = Modifier.testTag("confirm_complete_subject_button"),
        ) {
          Text("Concluir e Enviar")
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmCompleteDialog = false }) {
          Text("Continuar Estudando", color = TextSecondary)
        }
      },
    )
  }

  // Confirm Delete Subject Dialog
  if (confirmDeleteSubjectDialog) {
    AlertDialog(
      onDismissRequest = { confirmDeleteSubjectDialog = false },
      containerColor = ObsidianSurface,
      title = { Text("Excluir Matéria?", color = TextPrimary) },
      text = {
        Text(
          text = "Remover \"${subject.name}\" apagará todos os seus tópicos do ciclo.",
          color = TextSecondary,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            confirmDeleteSubjectDialog = false
            onDeleteSubject(subject.id)
          },
          colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
        ) {
          Text("Excluir")
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmDeleteSubjectDialog = false }) {
          Text("Cancelar", color = TextSecondary)
        }
      },
    )
  }
}

@Composable
private fun TopicItemRow(
  topic: StudyTopic,
  accentColor: Color,
  onToggle: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val rowBg by
    animateColorAsState(
      targetValue =
        if (topic.isCompleted) SuccessGreen.copy(alpha = 0.10f) else ObsidianSurfaceHigh,
      animationSpec = tween(250),
      label = "topic_bg",
    )
  val borderColor by
    animateColorAsState(
      targetValue =
        if (topic.isCompleted) SuccessGreen.copy(alpha = 0.45f) else ObsidianBorder,
      animationSpec = tween(250),
      label = "topic_border",
    )

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = rowBg,
    border = BorderStroke(1.dp, borderColor),
    modifier = Modifier.fillMaxWidth().animateContentSize(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = onToggle,
        modifier = Modifier.testTag("toggle_topic_${topic.id}"),
      ) {
        Icon(
          imageVector =
            if (topic.isCompleted) Icons.Rounded.CheckCircle
            else Icons.Rounded.RadioButtonUnchecked,
          contentDescription =
            if (topic.isCompleted) "Desmarcar tópico" else "Concluir tópico",
          tint = if (topic.isCompleted) SuccessGreen else accentColor,
          modifier = Modifier.size(24.dp),
        )
      }

      Column(modifier = Modifier.weight(1f).padding(vertical = 4.dp)) {
        Text(
          text = topic.title,
          style =
            MaterialTheme.typography.bodyLarge.copy(
              textDecoration =
                if (topic.isCompleted) TextDecoration.LineThrough else TextDecoration.None
            ),
          color = if (topic.isCompleted) TextSecondary else TextPrimary,
        )
        if (topic.isCompleted && topic.completedAtMillis != null) {
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "Concluído em ${DateFormatterPtBr.formatDateTime(topic.completedAtMillis)}",
            style = MaterialTheme.typography.labelSmall,
            color = SuccessGreen,
          )
        }
      }

      IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_topic_${topic.id}")) {
        Icon(
          imageVector = Icons.Rounded.Edit,
          contentDescription = "Editar tópico",
          tint = TextMuted,
          modifier = Modifier.size(18.dp),
        )
      }
      IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_topic_${topic.id}")) {
        Icon(
          imageVector = Icons.Rounded.Delete,
          contentDescription = "Excluir tópico",
          tint = TextMuted,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}
