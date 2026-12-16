package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.StudyCycleRepository
import com.example.data.StudyCycleSnapshot
import com.example.data.StudySubject
import com.example.data.StudyTopic
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab {
  CURRENT_CYCLE,
  QUESTION_REVIEW,
}

data class SessionSwitchPrompt(
  val fromSubject: StudySubject,
  val toSubject: StudySubject,
)

data class CelebrationEvent(
  val subjectName: String,
  val colorHex: Long,
  val completedTopics: Int,
  val totalTopics: Int,
)

data class StudyCycleUiState(
  val isLoading: Boolean = true,
  val selectedTab: MainTab = MainTab.CURRENT_CYCLE,
  val snapshot: StudyCycleSnapshot = StudyCycleSnapshot(),
  val openSubjectDetailId: String? = null,
  val pendingSessionSwitch: SessionSwitchPrompt? = null,
  val celebrationEvent: CelebrationEvent? = null,
  val feedbackMessage: String? = null,
) {
  val activeCycleSubjects: List<StudySubject>
    get() = snapshot.subjects.filter { !it.isInReviewArchive }

  val reviewArchiveSubjects: List<StudySubject>
    get() =
      snapshot.subjects
        .filter { it.isInReviewArchive }
        .sortedByDescending { it.completedAtMillis ?: 0L }

  val activeStudyingSubject: StudySubject?
    get() = activeCycleSubjects.firstOrNull { it.id == snapshot.activeSubjectId }

  val detailSubject: StudySubject?
    get() = snapshot.subjects.firstOrNull { it.id == openSubjectDetailId }

  val totalCompletedTopicsInCycle: Int
    get() = activeCycleSubjects.sumOf { it.completedTopicsCount }

  val totalTopicsInCycle: Int
    get() = activeCycleSubjects.sumOf { it.totalTopicsCount }

  val totalReviewsDone: Int
    get() = reviewArchiveSubjects.sumOf { it.reviewCount }
}

class StudyCycleViewModel(private val repository: StudyCycleRepository) : ViewModel() {

  private val _uiState = MutableStateFlow(StudyCycleUiState())
  val uiState: StateFlow<StudyCycleUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      val initialSnapshot = repository.snapshotFlow.first()
      // Ensure initial seeded data is persisted on very first launch
      repository.saveSnapshot(initialSnapshot)
      _uiState.update { it.copy(isLoading = false, snapshot = initialSnapshot) }

      repository.snapshotFlow.collect { latest ->
        _uiState.update { state -> state.copy(isLoading = false, snapshot = latest) }
      }
    }
  }

  fun selectTab(tab: MainTab) {
    _uiState.update { it.copy(selectedTab = tab) }
  }

  fun consumeFeedbackMessage() {
    _uiState.update { it.copy(feedbackMessage = null) }
  }

  fun addSubject(name: String, colorHex: Long, initialTopicTitles: List<String> = emptyList()) {
    val cleanName = name.trim()
    if (cleanName.isEmpty()) return

    val topics =
      initialTopicTitles
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { StudyTopic(title = it) }

    val newSubject =
      StudySubject(
        id = UUID.randomUUID().toString(),
        name = cleanName,
        colorHex = colorHex,
        topics = topics,
        isInReviewArchive = false,
      )

    mutateSnapshot { current ->
      val updatedList = current.subjects + newSubject
      val nextActiveId =
        current.activeSubjectId?.takeIf { id ->
          updatedList.any { !it.isInReviewArchive && it.id == id }
        } ?: newSubject.id
      current.copy(
        subjects = updatedList,
        activeSubjectId = nextActiveId,
        isSampleData = false,
      )
    }
    _uiState.update { it.copy(feedbackMessage = "\"$cleanName\" adicionada ao ciclo!") }
  }

  fun updateSubject(subjectId: String, newName: String, newColorHex: Long) {
    val cleanName = newName.trim()
    if (cleanName.isEmpty()) return
    mutateSnapshot { current ->
      current.copy(
        subjects =
          current.subjects.map { subject ->
            if (subject.id == subjectId) {
              subject.copy(name = cleanName, colorHex = newColorHex)
            } else {
              subject
            }
          },
        isSampleData = false,
      )
    }
  }

  fun deleteSubject(subjectId: String) {
    mutateSnapshot { current ->
      val remaining = current.subjects.filterNot { it.id == subjectId }
      val remainingActive = remaining.filter { !it.isInReviewArchive }
      val nextActiveId =
        if (current.activeSubjectId == subjectId) {
          remainingActive.firstOrNull()?.id
        } else {
          current.activeSubjectId
        }
      current.copy(subjects = remaining, activeSubjectId = nextActiveId, isSampleData = false)
    }
    _uiState.update {
      it.copy(
        openSubjectDetailId =
          if (it.openSubjectDetailId == subjectId) null else it.openSubjectDetailId,
        pendingSessionSwitch = null,
        feedbackMessage = "Matéria removida.",
      )
    }
  }

  fun onSubjectClickedFromCycle(targetSubjectId: String) {
    val state = _uiState.value
    val target = state.activeCycleSubjects.firstOrNull { it.id == targetSubjectId } ?: return
    val currentActive = state.activeStudyingSubject

    when {
      currentActive == null -> {
        mutateSnapshot { it.copy(activeSubjectId = target.id) }
      }
      currentActive.id == target.id -> {
        _uiState.update { it.copy(openSubjectDetailId = target.id) }
      }
      else -> {
        _uiState.update {
          it.copy(
            pendingSessionSwitch =
              SessionSwitchPrompt(fromSubject = currentActive, toSubject = target)
          )
        }
      }
    }
  }

  fun confirmSessionSwitch(completedTopicIdsFromPrevious: Set<String>) {
    val prompt = _uiState.value.pendingSessionSwitch ?: return
    val now = System.currentTimeMillis()

    mutateSnapshot { current ->
      val updatedSubjects =
        if (completedTopicIdsFromPrevious.isEmpty()) {
          current.subjects
        } else {
          current.subjects.map { subject ->
            if (subject.id == prompt.fromSubject.id) {
              subject.copy(
                topics =
                  subject.topics.map { topic ->
                    if (topic.id in completedTopicIdsFromPrevious && !topic.isCompleted) {
                      topic.copy(isCompleted = true, completedAtMillis = now)
                    } else {
                      topic
                    }
                  }
              )
            } else {
              subject
            }
          }
        }
      current.copy(
        subjects = updatedSubjects,
        activeSubjectId = prompt.toSubject.id,
        isSampleData = false,
      )
    }

    _uiState.update {
      it.copy(
        pendingSessionSwitch = null,
        feedbackMessage = "Estudando agora: ${prompt.toSubject.name}",
      )
    }
  }

  fun cancelSessionSwitch() {
    _uiState.update { it.copy(pendingSessionSwitch = null) }
  }

  fun openSubjectDetail(subjectId: String) {
    _uiState.update { it.copy(openSubjectDetailId = subjectId) }
  }

  fun closeSubjectDetail() {
    _uiState.update { it.copy(openSubjectDetailId = null) }
  }

  fun addTopic(subjectId: String, title: String) {
    val cleanTitle = title.trim()
    if (cleanTitle.isEmpty()) return

    val newTopic = StudyTopic(id = UUID.randomUUID().toString(), title = cleanTitle)
    mutateSnapshot { current ->
      current.copy(
        subjects =
          current.subjects.map { subject ->
            if (subject.id == subjectId) {
              subject.copy(topics = subject.topics + newTopic)
            } else {
              subject
            }
          },
        isSampleData = false,
      )
    }
  }

  fun toggleTopicCompleted(subjectId: String, topicId: String) {
    val now = System.currentTimeMillis()
    mutateSnapshot { current ->
      current.copy(
        subjects =
          current.subjects.map { subject ->
            if (subject.id == subjectId) {
              subject.copy(
                topics =
                  subject.topics.map { topic ->
                    if (topic.id == topicId) {
                      val nextCompleted = !topic.isCompleted
                      topic.copy(
                        isCompleted = nextCompleted,
                        completedAtMillis = if (nextCompleted) now else null,
                      )
                    } else {
                      topic
                    }
                  }
              )
            } else {
              subject
            }
          },
        isSampleData = false,
      )
    }
  }

  fun editTopic(subjectId: String, topicId: String, newTitle: String) {
    val cleanTitle = newTitle.trim()
    if (cleanTitle.isEmpty()) return
    mutateSnapshot { current ->
      current.copy(
        subjects =
          current.subjects.map { subject ->
            if (subject.id == subjectId) {
              subject.copy(
                topics =
                  subject.topics.map { topic ->
                    if (topic.id == topicId) topic.copy(title = cleanTitle) else topic
                  }
              )
            } else {
              subject
            }
          },
        isSampleData = false,
      )
    }
  }

  fun deleteTopic(subjectId: String, topicId: String) {
    mutateSnapshot { current ->
      current.copy(
        subjects =
          current.subjects.map { subject ->
            if (subject.id == subjectId) {
              subject.copy(topics = subject.topics.filterNot { it.id == topicId })
            } else {
              subject
            }
          },
        isSampleData = false,
      )
    }
  }

  fun completeSubjectAndSendToReview(subjectId: String) {
    val subject = _uiState.value.snapshot.subjects.firstOrNull { it.id == subjectId } ?: return
    val now = System.currentTimeMillis()

    mutateSnapshot { current ->
      val updated =
        current.subjects.map { item ->
          if (item.id == subjectId) {
            item.copy(isInReviewArchive = true, completedAtMillis = now)
          } else {
            item
          }
        }
      val nextActiveId =
        if (current.activeSubjectId == subjectId) {
          updated.firstOrNull { !it.isInReviewArchive }?.id
        } else {
          current.activeSubjectId
        }
      current.copy(subjects = updated, activeSubjectId = nextActiveId, isSampleData = false)
    }

    _uiState.update {
      it.copy(
        openSubjectDetailId = null,
        celebrationEvent =
          CelebrationEvent(
            subjectName = subject.name,
            colorHex = subject.colorHex,
            completedTopics = subject.completedTopicsCount,
            totalTopics = subject.totalTopicsCount,
          ),
      )
    }
  }

  fun dismissCelebration(goToReviewTab: Boolean = false) {
    _uiState.update {
      it.copy(
        celebrationEvent = null,
        selectedTab = if (goToReviewTab) MainTab.QUESTION_REVIEW else it.selectedTab,
      )
    }
  }

  fun incrementReviewCount(subjectId: String) {
    mutateSnapshot { current ->
      current.copy(
        subjects =
          current.subjects.map { subject ->
            if (subject.id == subjectId) {
              subject.copy(reviewCount = subject.reviewCount + 1)
            } else {
              subject
            }
          },
        isSampleData = false,
      )
    }
  }

  fun decrementReviewCount(subjectId: String) {
    mutateSnapshot { current ->
      current.copy(
        subjects =
          current.subjects.map { subject ->
            if (subject.id == subjectId && subject.reviewCount > 0) {
              subject.copy(reviewCount = subject.reviewCount - 1)
            } else {
              subject
            }
          },
        isSampleData = false,
      )
    }
  }

  fun returnSubjectToCycle(subjectId: String, resetTopics: Boolean) {
    val subject = _uiState.value.snapshot.subjects.firstOrNull { it.id == subjectId } ?: return
    mutateSnapshot { current ->
      val updated =
        current.subjects.map { item ->
          if (item.id == subjectId) {
            item.copy(
              isInReviewArchive = false,
              completedAtMillis = null,
              topics =
                if (resetTopics) {
                  item.topics.map { it.copy(isCompleted = false, completedAtMillis = null) }
                } else {
                  item.topics
                },
            )
          } else {
            item
          }
        }
      val nextActiveId =
        current.activeSubjectId?.takeIf { id ->
          updated.any { !it.isInReviewArchive && it.id == id }
        } ?: subjectId
      current.copy(subjects = updated, activeSubjectId = nextActiveId, isSampleData = false)
    }
    _uiState.update {
      it.copy(
        selectedTab = MainTab.CURRENT_CYCLE,
        feedbackMessage = "\"${subject.name}\" retornou para o Ciclo Atual!",
      )
    }
  }

  fun clearSampleData() {
    mutateSnapshot {
      StudyCycleSnapshot(version = 1, subjects = emptyList(), activeSubjectId = null, isSampleData = false)
    }
    _uiState.update {
      it.copy(
        openSubjectDetailId = null,
        pendingSessionSwitch = null,
        feedbackMessage = "Dados de exemplo removidos. Crie sua primeira matéria!",
      )
    }
  }

  fun exportBackupJson(): String {
    return repository.exportToJson(_uiState.value.snapshot)
  }

  fun importBackupJson(rawJson: String): Result<Int> {
    val parsedResult = repository.parseImportedJson(rawJson)
    return parsedResult.map { imported ->
      _uiState.update {
        it.copy(
          snapshot = imported,
          openSubjectDetailId = null,
          pendingSessionSwitch = null,
          feedbackMessage = "Backup importado com ${imported.subjects.size} matéria(s)!",
        )
      }
      viewModelScope.launch { repository.saveSnapshot(imported) }
      imported.subjects.size
    }
  }

  private fun mutateSnapshot(transform: (StudyCycleSnapshot) -> StudyCycleSnapshot) {
    val nextSnapshot = transform(_uiState.value.snapshot)
    _uiState.update { it.copy(snapshot = nextSnapshot) }
    viewModelScope.launch { repository.saveSnapshot(nextSnapshot) }
  }
}

class StudyCycleViewModelFactory(private val repository: StudyCycleRepository) :
  ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    if (modelClass.isAssignableFrom(StudyCycleViewModel::class.java)) {
      return StudyCycleViewModel(repository) as T
    }
    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
  }
}
