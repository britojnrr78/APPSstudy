package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StudySubject
import com.example.ui.theme.DangerRed
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.SubjectColorPalette
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.SessionSwitchPrompt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubjectEditorDialog(
  existingSubject: StudySubject? = null,
  onDismiss: () -> Unit,
  onSave: (name: String, colorHex: Long, initialTopics: List<String>) -> Unit,
) {
  var name by remember(existingSubject) { mutableStateOf(existingSubject?.name ?: "") }
  var selectedColorHex by
    remember(existingSubject) {
      mutableLongStateOf(existingSubject?.colorHex ?: SubjectColorPalette.first().hex)
    }
  var initialTopicsRaw by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ObsidianSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    title = {
      Text(
        text = if (existingSubject == null) "Nova Matéria no Ciclo" else "Editar Matéria",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Nome da matéria") },
          placeholder = { Text("Ex: Direito Administrativo") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("subject_name_input"),
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Cor de destaque",
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SubjectColorPalette.forEach { option ->
              val isSelected = selectedColorHex == option.hex
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { selectedColorHex = option.hex }
                    .testTag("color_option_${option.id}"),
                contentAlignment = Alignment.Center,
              ) {
                Box(
                  modifier =
                    Modifier.size(36.dp)
                      .clip(CircleShape)
                      .background(option.color)
                      .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.2f),
                        shape = CircleShape,
                      ),
                  contentAlignment = Alignment.Center,
                ) {
                  if (isSelected) {
                    Icon(
                      imageVector = Icons.Rounded.Check,
                      contentDescription = "${option.name} selecionada",
                      tint = ObsidianBg,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }
          }
        }

        if (existingSubject == null) {
          OutlinedTextField(
            value = initialTopicsRaw,
            onValueChange = { initialTopicsRaw = it },
            label = { Text("Tópicos iniciais (opcional)") },
            placeholder = { Text("Um por linha ou separados por vírgula") },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth().testTag("initial_topics_input"),
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val topics =
            initialTopicsRaw
              .split("\n", ",")
              .map { it.trim() }
              .filter { it.isNotEmpty() }
          onSave(name.trim(), selectedColorHex, topics)
        },
        enabled = name.isNotBlank(),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = Color(selectedColorHex),
            contentColor = ObsidianBg,
          ),
        modifier = Modifier.testTag("save_subject_button"),
      ) {
        Text(if (existingSubject == null) "Adicionar" else "Salvar")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) }
    },
  )
}

@Composable
fun SessionSwitchDialog(
  prompt: SessionSwitchPrompt,
  onDismiss: () -> Unit,
  onConfirmSwitch: (completedTopicIdsFromPrevious: Set<String>) -> Unit,
) {
  val fromColor = Color(prompt.fromSubject.colorHex)
  val toColor = Color(prompt.toSubject.colorHex)
  val pendingTopics =
    remember(prompt.fromSubject.id) { prompt.fromSubject.topics.filter { !it.isCompleted } }
  val selectedToComplete = remember(prompt.fromSubject.id) { mutableStateListOf<String>() }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ObsidianSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.SwapHoriz,
          contentDescription = null,
          tint = toColor,
        )
        Text("Trocar Matéria Ativa", style = MaterialTheme.typography.titleLarge)
      }
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Visual A -> B pill
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = ObsidianSurfaceHigh,
          border = BorderStroke(1.dp, ObsidianBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(fromColor))
            Text(
              text = prompt.fromSubject.name,
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = "para",
              tint = TextMuted,
              modifier = Modifier.size(16.dp),
            )
            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(toColor))
            Text(
              text = prompt.toSubject.name,
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
          }
        }

        Text(
          text =
            "Deseja encerrar a sessão de \"${prompt.fromSubject.name}\" e começar \"${prompt.toSubject.name}\"?",
          style = MaterialTheme.typography.bodyLarge,
          color = TextPrimary,
        )

        if (pendingTopics.isNotEmpty()) {
          Text(
            text = "Concluiu algum tópico antes de trocar?",
            style = MaterialTheme.typography.titleSmall,
            color = NeonCyan,
          )
          Column(
            modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            pendingTopics.forEach { topic ->
              val checked = topic.id in selectedToComplete
              Surface(
                shape = RoundedCornerShape(10.dp),
                color =
                  if (checked) NeonEmerald.copy(alpha = 0.14f) else ObsidianSurfaceHigh.copy(alpha = 0.6f),
                border =
                  BorderStroke(
                    1.dp,
                    if (checked) NeonEmerald.copy(alpha = 0.5f) else ObsidianBorder,
                  ),
                modifier =
                  Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable {
                    if (checked) selectedToComplete.remove(topic.id)
                    else selectedToComplete.add(topic.id)
                  },
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Checkbox(
                    checked = checked,
                    onCheckedChange = { isChecked ->
                      if (isChecked) {
                        if (!checked) selectedToComplete.add(topic.id)
                      } else {
                        selectedToComplete.remove(topic.id)
                      }
                    },
                    colors =
                      CheckboxDefaults.colors(
                        checkedColor = NeonEmerald,
                        checkmarkColor = ObsidianBg,
                      ),
                  )
                  Text(
                    text = topic.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }
          }
        } else if (prompt.fromSubject.topics.isNotEmpty()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = NeonEmerald,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "Todos os tópicos dessa matéria já estão concluídos!",
              style = MaterialTheme.typography.bodyMedium,
              color = NeonEmerald,
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirmSwitch(selectedToComplete.toSet()) },
        colors = ButtonDefaults.buttonColors(containerColor = toColor, contentColor = ObsidianBg),
        modifier = Modifier.testTag("confirm_switch_button"),
      ) {
        Text("Confirmar Troca")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) }
    },
  )
}

@Composable
fun BackupAndDataDialog(
  onDismiss: () -> Unit,
  onExportFile: () -> Unit,
  onImportFile: () -> Unit,
  onCopyJson: () -> Unit,
  onPasteJson: (String) -> Result<Int>,
  onClearData: () -> Unit,
) {
  var showPasteBox by remember { mutableStateOf(false) }
  var pastedJson by remember { mutableStateOf("") }
  var pasteError by remember { mutableStateOf<String?>(null) }
  var confirmClear by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ObsidianSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    title = { Text("Backup e Dados Locais", style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text =
            "Todos os seus estudos ficam salvos automaticamente no armazenamento local do dispositivo.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )

        OutlinedButton(
          onClick = onExportFile,
          modifier = Modifier.fillMaxWidth().testTag("export_json_file_button"),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, ObsidianBorder),
        ) {
          Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Exportar Backup (.json)")
        }

        OutlinedButton(
          onClick = onImportFile,
          modifier = Modifier.fillMaxWidth().testTag("import_json_file_button"),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, ObsidianBorder),
        ) {
          Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Importar Backup (.json)")
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          TextButton(onClick = onCopyJson, modifier = Modifier.weight(1f)) {
            Icon(
              Icons.Rounded.ContentCopy,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Copiar JSON")
          }
          TextButton(
            onClick = { showPasteBox = !showPasteBox },
            modifier = Modifier.weight(1f),
          ) {
            Text(if (showPasteBox) "Ocultar Colar" else "Colar JSON")
          }
        }

        if (showPasteBox) {
          OutlinedTextField(
            value = pastedJson,
            onValueChange = {
              pastedJson = it
              pasteError = null
            },
            label = { Text("Cole o conteúdo JSON aqui") },
            minLines = 3,
            maxLines = 5,
            isError = pasteError != null,
            modifier = Modifier.fillMaxWidth(),
          )
          if (pasteError != null) {
            Text(
              text = pasteError!!,
              style = MaterialTheme.typography.bodyMedium,
              color = DangerRed,
            )
          }
          Button(
            onClick = {
              val res = onPasteJson(pastedJson)
              res.onSuccess { onDismiss() }.onFailure { err ->
                pasteError = err.message ?: "JSON inválido."
              }
            },
            enabled = pastedJson.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text("Restaurar JSON Colado")
          }
        }

        HorizontalDivider(color = ObsidianBorder)

        if (!confirmClear) {
          TextButton(
            onClick = { confirmClear = true },
            colors = ButtonDefaults.textButtonColors(contentColor = DangerRed),
            modifier = Modifier.fillMaxWidth().testTag("clear_all_data_button"),
          ) {
            Icon(
              Icons.Rounded.DeleteSweep,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Limpar Dados de Exemplo / Zerar Tudo")
          }
        } else {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = DangerRed.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f)),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "Tem certeza? Isso removerá todas as matérias do ciclo e das revisões.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { confirmClear = false }, modifier = Modifier.weight(1f)) {
                  Text("Voltar", color = TextSecondary)
                }
                Button(
                  onClick = {
                    onClearData()
                    onDismiss()
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                  modifier = Modifier.weight(1f),
                ) {
                  Text("Confirmar")
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("Fechar", color = TextPrimary) }
    },
  )
}
