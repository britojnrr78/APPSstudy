package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studyCycleDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "ciclo_estudos_local_db")

interface StudyCycleRepository {
  val snapshotFlow: Flow<StudyCycleSnapshot>
  suspend fun saveSnapshot(snapshot: StudyCycleSnapshot)
  fun exportToJson(snapshot: StudyCycleSnapshot): String
  fun parseImportedJson(rawJson: String): Result<StudyCycleSnapshot>
}

class LocalStudyCycleRepository(private val context: Context) : StudyCycleRepository {

  private val moshi: Moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
  private val adapter = moshi.adapter(StudyCycleSnapshot::class.java)
  private val prettyAdapter = adapter.indent("  ")
  private val storageKey = stringPreferencesKey("study_cycle_snapshot_json")

  override val snapshotFlow: Flow<StudyCycleSnapshot> =
    context.studyCycleDataStore.data.map { prefs ->
      val raw = prefs[storageKey]
      if (raw.isNullOrBlank()) {
        val initial = SampleStudyData.createInitialSnapshot()
        initial
      } else {
        runCatching { adapter.fromJson(raw) }.getOrNull()
          ?: StudyCycleSnapshot(subjects = emptyList(), activeSubjectId = null, isSampleData = false)
      }
    }

  override suspend fun saveSnapshot(snapshot: StudyCycleSnapshot) {
    val json = adapter.toJson(snapshot)
    context.studyCycleDataStore.edit { prefs -> prefs[storageKey] = json }
  }

  override fun exportToJson(snapshot: StudyCycleSnapshot): String {
    return prettyAdapter.toJson(snapshot)
  }

  override fun parseImportedJson(rawJson: String): Result<StudyCycleSnapshot> {
    return runCatching {
      val trimmed = rawJson.trim()
      require(trimmed.isNotEmpty()) { "O arquivo JSON está vazio." }
      val parsed = adapter.fromJson(trimmed) ?: error("Formato JSON inválido.")
      val sanitizedSubjects =
        parsed.subjects
          .filter { it.name.isNotBlank() }
          .map { subject ->
            subject.copy(
              id = subject.id.ifBlank { java.util.UUID.randomUUID().toString() },
              name = subject.name.trim(),
              reviewCount = subject.reviewCount.coerceAtLeast(0),
              topics =
                subject.topics
                  .filter { it.title.isNotBlank() }
                  .map { topic ->
                    topic.copy(
                      id = topic.id.ifBlank { java.util.UUID.randomUUID().toString() },
                      title = topic.title.trim(),
                    )
                  },
            )
          }
      val activeCycleIds = sanitizedSubjects.filter { !it.isInReviewArchive }.map { it.id }.toSet()
      val validActiveId =
        parsed.activeSubjectId?.takeIf { it in activeCycleIds } ?: activeCycleIds.firstOrNull()
      StudyCycleSnapshot(
        version = parsed.version,
        subjects = sanitizedSubjects,
        activeSubjectId = validActiveId,
        isSampleData = false,
      )
    }
  }
}
