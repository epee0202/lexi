package com.epee0202.lexi.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AnswerHistoryEntity::class,
        QuestionMasteryEntity::class,
        VocabProgressEntity::class,
        StudyLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LexiDatabase : RoomDatabase() {
    abstract fun learningDao(): LearningDao
    abstract fun vocabDao(): VocabDao

    companion object {
        @Volatile
        private var instance: LexiDatabase? = null

        fun getInstance(context: Context): LexiDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LexiDatabase::class.java,
                    "lexi_learning.db"
                ).build().also { instance = it }
            }
        }
    }
}
