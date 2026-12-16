package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.StudySubject
import com.example.ui.components.BackupAndDataDialog
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.SessionSwitchDialog
import com.example.ui.components.SubjectDetailSheet
import com.example.ui.components.SubjectEditorDialog
import com.example.ui.screens.CurrentCycleScreen
import com.example.ui.screens.QuestionReviewScreen
import com.example.ui.theme.NeonAmber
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
import com.example.viewmodel.MainTab
import com.example.viewmodel.StudyCycleViewModel
import kotlinx.coroutines.launch

@Composable
fun CicloEstudosApp(viewModel: StudyCycleViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val context = LocalContext.current

  var showAddSubjectDialog by remember { mutableStateOf(false) }
  var subjectBeingEdited by remember { mutableStateOf<StudySubject?>(null) }
  var showBackupDialog by remember { mutableStateOf(false) }

  // SAF Export JSON launcher
  val exportLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
      if (uri != null) {
        runCatching {
          val json = viewModel.exportBackupJson()
          context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(json.toByteArray(Charsets.UTF_8))
          }
        }.onSuccess {
          scope.launch { snackbarHostState.showSnackbar("Backup exportado com sucesso!") }
        }.onFailure {
          scope.launch { snackbarHostState.showSnackbar("Erro ao exportar backup.") }
        }
      }
    }

  // SAF Import JSON launcher
  val importLauncher =
    rememberLauncherForActivityResult(contract = ActivityResultContracts.OpenDocument()) { uri: Uri? ->
      if (uri != null) {
        val readResult = runCatching {
          context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
            it.readText()
          } ?: ""
        }
        readResult
          .onSuccess { raw ->
            viewModel
              .importBackupJson(raw)
              .onSuccess { showBackupDialog = false }
              .onFailure { err ->
                scope.launch {
                  snackbarHostState.showSnackbar(err.message ?: "Arquivo JSON inválido.")
                }
              }
          }
          .onFailure {
            scope.launch { snackbarHostState.showSnackbar("Não foi possível ler o arquivo.") }
          }
      }
    }

  LaunchedEffect(uiState.feedbackMessage) {
    val msg = uiState.feedbackMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.consumeFeedbackMessage()
    }
  }

  // BackHandler for secondary tab navigation
  BackHandler(enabled = uiState.selectedTab == MainTab.QUESTION_REVIEW) {
    viewModel.selectTab(MainTab.CURRENT_CYCLE)
  }

  Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
    Scaffold(
      containerColor = ObsidianBg,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        Column(
          modifier = Modifier.fillMaxWidth().background(ObsidianBg).padding(horizontal = 16.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          // Brand Header
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = NeonCyan.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f)),
                modifier = Modifier.size(40.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.DonutLarge,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(22.dp),
                  )
                }
              }
              Column {
                Text(
                  text = "Ciclo de Estudos",
                  style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                  color = TextPrimary,
                )
                Text(
                  text =
                    "${uiState.totalCompletedTopicsInCycle}/${uiState.totalTopicsInCycle} tópicos • ${uiState.totalReviewsDone} revisões",
                  style = MaterialTheme.typography.labelMedium,
                  color = TextSecondary,
                )
              }
            }

            IconButton(
              onClick = { showBackupDialog = true },
              modifier = Modifier.testTag("backup_menu_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Backup,
                contentDescription = "Backup e dados locais",
                tint = TextSecondary,
                modifier = Modifier.size(22.dp),
              )
            }
          }

          // Top 2 Primary Tabs
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = ObsidianSurface,
            border = BorderStroke(1.dp, ObsidianBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(4.dp),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              TopTabButton(
                label = "Ciclo Atual",
                count = uiState.activeCycleSubjects.size,
                icon = Icons.Rounded.DonutLarge,
                selected = uiState.selectedTab == MainTab.CURRENT_CYCLE,
                accentColor = NeonCyan,
                onClick = { viewModel.selectTab(MainTab.CURRENT_CYCLE) },
                modifier = Modifier.weight(1f).testTag("tab_current_cycle"),
              )
              TopTabButton(
                label = "Revisão por Questões",
                count = uiState.reviewArchiveSubjects.size,
                icon = Icons.Rounded.Quiz,
                selected = uiState.selectedTab == MainTab.QUESTION_REVIEW,
                accentColor = NeonEmerald,
                onClick = { viewModel.selectTab(MainTab.QUESTION_REVIEW) },
                modifier = Modifier.weight(1f).testTag("tab_question_review"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      if (uiState.isLoading) {
        Box(
          modifier = Modifier.fillMaxSize().padding(innerPadding),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator(color = NeonCyan)
        }
      } else {
        Crossfade(
          targetState = uiState.selectedTab,
          animationSpec = tween(220),
          modifier = Modifier.fillMaxSize().padding(innerPadding),
          label = "main_tab_crossfade",
        ) { tab ->
          when (tab) {
            MainTab.CURRENT_CYCLE ->
              CurrentCycleScreen(
                subjects = uiState.activeCycleSubjects,
                activeSubject = uiState.activeStudyingSubject,
                isSampleData = uiState.snapshot.isSampleData,
                onSliceOrSubjectClick = { viewModel.onSubjectClickedFromCycle(it.id) },
                onOpenSubjectTopics = { viewModel.openSubjectDetail(it.id) },
                onAddSubjectClick = { showAddSubjectDialog = true },
                onClearSampleData = { viewModel.clearSampleData() },
              )

            MainTab.QUESTION_REVIEW ->
              QuestionReviewScreen(
                completedSubjects = uiState.reviewArchiveSubjects,
                totalReviews = uiState.totalReviewsDone,
                onIncrementReview = { viewModel.incrementReviewCount(it) },
                onDecrementReview = { viewModel.decrementReviewCount(it) },
                onReturnSubjectToCycle = { subjectId, resetTopics ->
                  viewModel.returnSubjectToCycle(subjectId, resetTopics)
                },
              )
          }
        }
      }
    }

    // Subject Topics Detail Bottom Sheet
    val detailSubject = uiState.detailSubject
    if (detailSubject != null) {
      SubjectDetailSheet(
        subject = detailSubject,
        isStudyingNow = detailSubject.id == uiState.snapshot.activeSubjectId,
        onDismiss = { viewModel.closeSubjectDetail() },
        onAddTopic = { viewModel.addTopic(detailSubject.id, it) },
        onToggleTopic = { viewModel.toggleTopicCompleted(detailSubject.id, it) },
        onEditTopic = { topicId, newTitle ->
          viewModel.editTopic(detailSubject.id, topicId, newTitle)
        },
        onDeleteTopic = { topicId -> viewModel.deleteTopic(detailSubject.id, topicId) },
        onEditSubject = { subjectBeingEdited = it },
        onDeleteSubject = { viewModel.deleteSubject(it) },
        onCompleteSubjectAndSendToReview = { viewModel.completeSubjectAndSendToReview(it) },
      )
    }

    // Session Switch Confirmation Modal
    val pendingSwitch = uiState.pendingSessionSwitch
    if (pendingSwitch != null) {
      SessionSwitchDialog(
        prompt = pendingSwitch,
        onDismiss = { viewModel.cancelSessionSwitch() },
        onConfirmSwitch = { completedIds -> viewModel.confirmSessionSwitch(completedIds) },
      )
    }

    // Add New Subject Dialog
    if (showAddSubjectDialog) {
      SubjectEditorDialog(
        existingSubject = null,
        onDismiss = { showAddSubjectDialog = false },
        onSave = { name, colorHex, initialTopics ->
          viewModel.addSubject(name, colorHex, initialTopics)
          showAddSubjectDialog = false
        },
      )
    }

    // Edit Subject Dialog
    val editingSubject = subjectBeingEdited
    if (editingSubject != null) {
      SubjectEditorDialog(
        existingSubject = editingSubject,
        onDismiss = { subjectBeingEdited = null },
        onSave = { name, colorHex, _ ->
          viewModel.updateSubject(editingSubject.id, name, colorHex)
          subjectBeingEdited = null
        },
      )
    }

    // Backup & Local Data Dialog
    if (showBackupDialog) {
      BackupAndDataDialog(
        onDismiss = { showBackupDialog = false },
        onExportFile = { exportLauncher.launch("ciclo-estudos-backup.json") },
        onImportFile = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
        onCopyJson = {
          val json = viewModel.exportBackupJson()
          val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
          clipboard.setPrimaryClip(ClipData.newPlainText("Ciclo de Estudos JSON", json))
          scope.launch {
            snackbarHostState.showSnackbar("JSON copiado para a área de transferência!")
          }
        },
        onPasteJson = { raw -> viewModel.importBackupJson(raw) },
        onClearData = { viewModel.clearSampleData() },
      )
    }

    // Achievement Celebration Overlay
    CelebrationOverlay(
      event = uiState.celebrationEvent,
      onGoToReview = { viewModel.dismissCelebration(goToReviewTab = true) },
      onContinueCycle = { viewModel.dismissCelebration(goToReviewTab = false) },
    )
  }
}

@Composable
private fun TopTabButton(
  label: String,
  count: Int,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  accentColor: androidx.compose.ui.graphics.Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = if (selected) ObsidianSurfaceElevated else ObsidianSurface,
    border = if (selected) BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)) else null,
    modifier = modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) accentColor else TextMuted,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) TextPrimary else TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.width(5.dp))
      Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) accentColor.copy(alpha = 0.2f) else ObsidianSurfaceHigh,
      ) {
        Text(
          text = "$count",
          style = MaterialTheme.typography.labelSmall,
          color = if (selected) accentColor else TextMuted,
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
      }
    }
  }
}
