package com.example.data

import com.squareup.moshi.JsonClass
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@JsonClass(generateAdapter = true)
data class StudyTopic(
  val id: String = UUID.randomUUID().toString(),
  val title: String,
  val isCompleted: Boolean = false,
  val completedAtMillis: Long? = null,
)

@JsonClass(generateAdapter = true)
data class StudySubject(
  val id: String = UUID.randomUUID().toString(),
  val name: String,
  val colorHex: Long,
  val topics: List<StudyTopic> = emptyList(),
  val isInReviewArchive: Boolean = false,
  val completedAtMillis: Long? = null,
  val reviewCount: Int = 0,
) {
  val completedTopicsCount: Int
    get() = topics.count { it.isCompleted }

  val totalTopicsCount: Int
    get() = topics.size

  val progressFraction: Float
    get() = if (topics.isEmpty()) 0f else completedTopicsCount.toFloat() / topics.size.toFloat()

  val progressPercent: Int
    get() = (progressFraction * 100f).toInt().coerceIn(0, 100)

  val isAllTopicsCompleted: Boolean
    get() = topics.isNotEmpty() && completedTopicsCount == topics.size
}

@JsonClass(generateAdapter = true)
data class StudyCycleSnapshot(
  val version: Int = 1,
  val subjects: List<StudySubject> = emptyList(),
  val activeSubjectId: String? = null,
  val isSampleData: Boolean = false,
)

object DateFormatterPtBr {
  private val brLocale = Locale.forLanguageTag("pt-BR")

  fun formatDateTime(millis: Long): String {
    val fmt = SimpleDateFormat("dd/MM 'às' HH:mm", brLocale)
    return fmt.format(Date(millis))
  }

  fun formatDate(millis: Long): String {
    val fmt = SimpleDateFormat("dd/MM/yyyy", brLocale)
    return fmt.format(Date(millis))
  }
}

object SampleStudyData {
  fun createInitialSnapshot(nowMillis: Long = System.currentTimeMillis()): StudyCycleSnapshot {
    val s1Id = "sample-constitucional"
    val s2Id = "sample-rlm"
    val s3Id = "sample-portugues"
    val s4Id = "sample-informatica"

    val subjects =
      listOf(
        StudySubject(
          id = s1Id,
          name = "Direito Constitucional",
          colorHex = 0xFF06B6D4,
          topics =
            listOf(
              StudyTopic(
                id = "t-const-1",
                title = "Princípios Fundamentais (Arts. 1º a 4º)",
                isCompleted = true,
                completedAtMillis = nowMillis - 86_400_000L * 2,
              ),
              StudyTopic(
                id = "t-const-2",
                title = "Direitos e Garantias Individuais (Art. 5º)",
                isCompleted = true,
                completedAtMillis = nowMillis - 43_200_000L,
              ),
              StudyTopic(
                id = "t-const-3",
                title = "Organização do Estado e Competências",
                isCompleted = false,
              ),
              StudyTopic(
                id = "t-const-4",
                title = "Poder Executivo e Legislativo",
                isCompleted = false,
              ),
            ),
        ),
        StudySubject(
          id = s2Id,
          name = "Raciocínio Lógico",
          colorHex = 0xFF10B981,
          topics =
            listOf(
              StudyTopic(
                id = "t-rlm-1",
                title = "Tabela-Verdade e Equivalências Lógicas",
                isCompleted = true,
                completedAtMillis = nowMillis - 60_000_000L,
              ),
              StudyTopic(
                id = "t-rlm-2",
                title = "Diagramas Lógicos e Quantificadores",
                isCompleted = false,
              ),
              StudyTopic(
                id = "t-rlm-3",
                title = "Análise Combinatória e Probabilidade",
                isCompleted = false,
              ),
            ),
        ),
        StudySubject(
          id = s3Id,
          name = "Português",
          colorHex = 0xFFF59E0B,
          topics =
            listOf(
              StudyTopic(
                id = "t-port-1",
                title = "Interpretação e Tipologia Textual",
                isCompleted = true,
                completedAtMillis = nowMillis - 120_000_000L,
              ),
              StudyTopic(
                id = "t-port-2",
                title = "Crase, Regência Verbal e Nominal",
                isCompleted = true,
                completedAtMillis = nowMillis - 72_000_000L,
              ),
              StudyTopic(
                id = "t-port-3",
                title = "Concordância e Pontuação",
                isCompleted = true,
                completedAtMillis = nowMillis - 18_000_000L,
              ),
              StudyTopic(
                id = "t-port-4",
                title = "Orações Subordinadas e Coordenadas",
                isCompleted = false,
              ),
            ),
        ),
        StudySubject(
          id = s4Id,
          name = "Informática",
          colorHex = 0xFF8B5CF6,
          topics =
            listOf(
              StudyTopic(
                id = "t-info-1",
                title = "Redes de Computadores e Protocolos",
                isCompleted = false,
              ),
              StudyTopic(
                id = "t-info-2",
                title = "Segurança da Informação e Criptografia",
                isCompleted = false,
              ),
              StudyTopic(
                id = "t-info-3",
                title = "Bancos de Dados Relacionais e SQL",
                isCompleted = false,
              ),
            ),
        ),
      )

    return StudyCycleSnapshot(
      version = 1,
      subjects = subjects,
      activeSubjectId = s1Id,
      isSampleData = true,
    )
  }
}
