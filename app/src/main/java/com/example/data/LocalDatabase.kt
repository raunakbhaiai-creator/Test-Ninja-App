package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "exam_drafts")
data class ExamDraftEntity(
    @PrimaryKey val testId: String,
    val answersJson: String,
    val markedJson: String,
    val visitedJson: String,
    val currentIndex: Int,
    val remainingSeconds: Long,
    val savedAtMillis: Long
)

@Entity(tableName = "attempt_history")
data class AttemptHistoryEntity(
    @PrimaryKey val id: String,
    val testId: String,
    val testTitle: String,
    val studentUid: String,
    val studentName: String,
    val totalQuestions: Int,
    val attemptedCount: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val unattemptedCount: Int,
    val negativeMarksTotal: Double,
    val obtainedMarks: Double,
    val totalMarks: Double,
    val percentage: Double,
    val payloadJson: String,
    val submittedAtMillis: Long
)

@Dao
interface TestNinjaDao {
    @Query("SELECT * FROM exam_drafts WHERE testId = :testId LIMIT 1")
    suspend fun getDraft(testId: String): ExamDraftEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDraft(draft: ExamDraftEntity)

    @Query("DELETE FROM exam_drafts WHERE testId = :testId")
    suspend fun deleteDraft(testId: String)

    @Query("SELECT * FROM attempt_history ORDER BY submittedAtMillis DESC")
    fun observeAttempts(): Flow<List<AttemptHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAttempt(attempt: AttemptHistoryEntity)
}

@Database(
    entities = [ExamDraftEntity::class, AttemptHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TestNinjaDatabase : RoomDatabase() {
    abstract fun dao(): TestNinjaDao

    companion object {
        @Volatile
        private var INSTANCE: TestNinjaDatabase? = null

        fun getInstance(context: Context): TestNinjaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TestNinjaDatabase::class.java,
                    "test_ninja_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
