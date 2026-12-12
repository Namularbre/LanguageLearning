package com.sazerat.languagelearning.core.data.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.sazerat.languagelearning.core.domain.model.Rating
import com.sazerat.languagelearning.core.domain.model.WordStatus

// Tables of the learner's progress (spec §9.8), and since M2 the language packs downloaded from the
// server (`downloaded_pack`). Enums are stored by name (Room does it).

/** Status of a word for the learner. Lemma ids already contain the language ("ro:casă"). */
@Entity(tableName = "word_status", indices = [Index("languageCode")])
data class WordStatusEntity(
    @PrimaryKey val lemmaId: String,
    val languageCode: String,
    val status: WordStatus,
    val updatedAt: Long,
)

/** A review card and its FSRS schedule: one per lemma. */
@Entity(tableName = "review_card", indices = [Index("languageCode")])
data class ReviewCardEntity(
    @PrimaryKey val lemmaId: String,
    val languageCode: String,
    val textId: String,
    val sentenceIndex: Int,
    val tokenIndex: Int,
    /** Both `null` until the first review. */
    val stability: Double?,
    val difficulty: Double?,
    val due: Long,
    val reps: Int,
    val lapses: Int,
    val lastReview: Long?,
    val createdAt: Long,
)

/** Append-only: one row per answer. */
@Entity(tableName = "review_log", indices = [Index("languageCode")])
data class ReviewLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val lemmaId: String,
    val languageCode: String,
    val rating: Rating,
    val reviewedAt: Long,
)

/** Append-only: one row per text finished. */
@Entity(tableName = "reading_log", indices = [Index("languageCode")])
data class ReadingLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val textId: String,
    val languageCode: String,
    val minutes: Int,
    val finishedAt: Long,
)

/**
 * A language pack downloaded from the server (M2), one row per language. The pack is stored as its
 * JSON text, exactly as downloaded: [com.sazerat.languagelearning.core.data.pack.ContentPackParser]
 * reads it when the app needs it. Simpler than one table per kind of content, and the pack is
 * always replaced as a whole.
 */
@Entity(tableName = "downloaded_pack")
data class DownloadedPackEntity(
    /** e.g. "ro-RO". */
    @PrimaryKey val languageCode: String,
    /** Version of the content (`version` in the JSON): a newer server version replaces this row. */
    val version: Int,
    val json: String,
)
