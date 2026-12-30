package com.moveup.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Exercise::class, Workout::class, WorkoutSet::class, Goal::class], version = 1, exportSchema = true)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun trainingDao(): TrainingDao

    companion object {
        /** Ajoute les exercices prédéfinis à la première ouverture. */
        private val seed = object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                val now = System.currentTimeMillis()
                Presets.all.forEach { p ->
                    val values = ContentValues().apply {
                        put("name", p.fr)
                        put("preset_key", p.key)
                        put("muscle", p.muscle.key)
                        put("created_at", now)
                    }
                    db.insert("exercises", SQLiteDatabase.CONFLICT_IGNORE, values)
                }
            }
        }

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "moveup.db")
                .addCallback(seed)
                .build()
    }
}
