package com.example

import com.example.data.SampleStudyData
import com.example.data.StudyCycleRepository
import com.example.data.StudyCycleSnapshot
import com.example.viewmodel.MainTab
import com.example.viewmodel.StudyCycleViewModel
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeStudyCycleRepository(
  initial: StudyCycleSnapshot = SampleStudyData.createInitialSnapshot(1_000_000L)
) : StudyCycleRepository {
  private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
  private val adapter = moshi.adapter(StudyCycleSnapshot::class.java)
  private val state = MutableStateFlow(initial)

  override val snapshotFlow: Flow<StudyCycleSnapshot> = state

  override suspend fun saveSnapshot(snapshot: StudyCycleSnapshot) {
    state.value = snapshot
  }

  override fun exportToJson(snapshot: StudyCycleSnapshot): String = adapter.toJson(snapshot)

  override fun parseImportedJson(rawJson: String): Result<StudyCycleSnapshot> = runCatching {
    adapter.fromJson(rawJson) ?: error("Invalid JSON")
  }
}

@OptIn(ExperimentalCoroutinesApi::class)
class StudyCycleViewModelTest {
  private val testDispatcher = StandardTestDispatcher()

  @Before
  fun setup() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun initialLaunchSeedsFourActiveSubjectsAndActiveFirstSubject() = runTest {
    val vm = StudyCycleViewModel(FakeStudyCycleRepository())
    advanceUntilIdle()

    val state = vm.uiState.value
    assertFalse(state.isLoading)
    assertEquals(4, state.activeCycleSubjects.size)
    assertEquals(0, state.reviewArchiveSubjects.size)
    assertTrue(state.snapshot.isSampleData)
    assertEquals("sample-constitucional", state.activeStudyingSubject?.id)
  }

  @Test
  fun switchingSubjectPromptsTransitionAndCompletesCheckedTopics() = runTest {
    val vm = StudyCycleViewModel(FakeStudyCycleRepository())
    advanceUntilIdle()

    // Click second subject while first is active
    vm.onSubjectClickedFromCycle("sample-rlm")
    val prompt = vm.uiState.value.pendingSessionSwitch
    assertNotNull(prompt)
    assertEquals("sample-constitucional", prompt?.fromSubject?.id)
    assertEquals("sample-rlm", prompt?.toSubject?.id)

    // Confirm switch while checking off pending topic t-const-3
    vm.confirmSessionSwitch(setOf("t-const-3"))
    advanceUntilIdle()

    val state = vm.uiState.value
    assertNull(state.pendingSessionSwitch)
    assertEquals("sample-rlm", state.activeStudyingSubject?.id)
    val firstSubject = state.activeCycleSubjects.first { it.id == "sample-constitucional" }
    val topic3 = firstSubject.topics.first { it.id == "t-const-3" }
    assertTrue(topic3.isCompleted)
    assertNotNull(topic3.completedAtMillis)
  }

  @Test
  fun completingSubjectMovesItToReviewArchiveAndSupportsReturn() = runTest {
    val vm = StudyCycleViewModel(FakeStudyCycleRepository())
    advanceUntilIdle()

    vm.completeSubjectAndSendToReview("sample-constitucional")
    advanceUntilIdle()

    var state = vm.uiState.value
    assertEquals(3, state.activeCycleSubjects.size)
    assertEquals(1, state.reviewArchiveSubjects.size)
    assertEquals("sample-rlm", state.activeStudyingSubject?.id)
    assertEquals("Direito Constitucional", state.celebrationEvent?.subjectName)

    vm.dismissCelebration(goToReviewTab = true)
    assertEquals(MainTab.QUESTION_REVIEW, vm.uiState.value.selectedTab)

    vm.incrementReviewCount("sample-constitucional")
    vm.incrementReviewCount("sample-constitucional")
    advanceUntilIdle()
    assertEquals(2, vm.uiState.value.reviewArchiveSubjects.first().reviewCount)

    vm.returnSubjectToCycle("sample-constitucional", resetTopics = true)
    advanceUntilIdle()
    state = vm.uiState.value
    assertEquals(4, state.activeCycleSubjects.size)
    assertEquals(0, state.reviewArchiveSubjects.size)
    assertEquals(MainTab.CURRENT_CYCLE, state.selectedTab)
    val returned = state.activeCycleSubjects.first { it.id == "sample-constitucional" }
    assertEquals(0, returned.completedTopicsCount)
  }

  @Test
  fun backupExportAndImportRoundTripPreservesSubjectsAndReviews() = runTest {
    val vm = StudyCycleViewModel(FakeStudyCycleRepository())
    advanceUntilIdle()

    vm.addSubject("Direito Penal", 0xFFF43F5E, listOf("Tipicidade", "Ilicitude"))
    vm.completeSubjectAndSendToReview("sample-portugues")
    vm.incrementReviewCount("sample-portugues")
    advanceUntilIdle()

    val exported = vm.exportBackupJson()
    vm.clearSampleData()
    advanceUntilIdle()
    assertEquals(0, vm.uiState.value.snapshot.subjects.size)

    val importResult = vm.importBackupJson(exported)
    advanceUntilIdle()
    assertTrue(importResult.isSuccess)
    assertEquals(5, importResult.getOrNull())
    assertEquals(4, vm.uiState.value.activeCycleSubjects.size)
    assertEquals(1, vm.uiState.value.reviewArchiveSubjects.size)
    assertEquals(1, vm.uiState.value.reviewArchiveSubjects.first().reviewCount)
  }
}
