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

// --- Entities ---

@Entity(tableName = "saved_translations")
data class SavedTranslation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientId: String,
    val originalText: String,
    val translatedText: String,
    val lang: String,
    val tone: String,
    val readingLevel: String,
    val predictedSentiment: String,
    val channel: String,
    val purpose: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_feedbacks")
data class CustomFeedback(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientId: String,
    val author: String,
    val channel: String,
    val lang: String,
    val sent: String, // "pos", "neu", "neg"
    val quote: String,
    val trans: String,
    val ago: String,
    val timestamp: Long = System.currentTimeMillis()
)

// --- DAOs ---

@Dao
interface SavedTranslationDao {
    @Query("SELECT * FROM saved_translations ORDER BY timestamp DESC")
    fun getAllSavedTranslations(): Flow<List<SavedTranslation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTranslation(translation: SavedTranslation)

    @Query("DELETE FROM saved_translations WHERE id = :id")
    suspend fun deleteTranslationById(id: Int)
}

@Dao
interface CustomFeedbackDao {
    @Query("SELECT * FROM custom_feedbacks WHERE clientId = :clientId ORDER BY timestamp DESC")
    fun getFeedbackForClient(clientId: String): Flow<List<CustomFeedback>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedback(feedback: CustomFeedback)

    @Query("DELETE FROM custom_feedbacks WHERE id = :id")
    suspend fun deleteFeedbackById(id: Int)
}

// --- App Database ---

@Database(entities = [SavedTranslation::class, CustomFeedback::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedTranslationDao(): SavedTranslationDao
    abstract fun customFeedbackDao(): CustomFeedbackDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "izwi_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// --- Repository Pattern ---

class IzwiRepository(private val db: AppDatabase) {
    val savedTranslations: Flow<List<SavedTranslation>> = db.savedTranslationDao().getAllSavedTranslations()

    fun getCustomFeedbackForClient(clientId: String): Flow<List<CustomFeedback>> =
        db.customFeedbackDao().getFeedbackForClient(clientId)

    suspend fun saveTranslation(translation: SavedTranslation) {
        db.savedTranslationDao().insertTranslation(translation)
    }

    suspend fun deleteTranslation(id: Int) {
        db.savedTranslationDao().deleteTranslationById(id)
    }

    suspend fun addCustomFeedback(feedback: CustomFeedback) {
        db.customFeedbackDao().insertFeedback(feedback)
    }

    suspend fun deleteFeedback(id: Int) {
        db.customFeedbackDao().deleteFeedbackById(id)
    }
}
