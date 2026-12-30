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
        /**
         * Ajoute les exercices prédéfinis manquants à chaque ouverture : la première fois,
         * puis ceux ajoutés par une mise à jour de l'application (index unique sur preset_key).
         */
        private val seed = object : RoomDatabase.Callback() {
            override fun onOpen(db: SupportSQLiteDatabase) {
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
                // Anciens exercices de machines : séries et objectifs regroupés sur l'exercice équivalent
                Presets.aliases.forEach { (old, new) ->
                    val args = arrayOf<Any?>(new, old)
                    db.execSQL(
                        "UPDATE workout_sets SET exercise_id = (SELECT id FROM exercises WHERE preset_key = ?) " +
                            "WHERE exercise_id IN (SELECT id FROM exercises WHERE preset_key = ?)",
                        args,
                    )
                    db.execSQL(
                        "UPDATE goals SET exercise_id = (SELECT id FROM exercises WHERE preset_key = ?) " +
                            "WHERE exercise_id IN (SELECT id FROM exercises WHERE preset_key = ?)",
                        args,
                    )
                    db.execSQL("DELETE FROM exercises WHERE preset_key = ?", arrayOf<Any?>(old))
                }
            }
        }

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "moveup.db")
                .addCallback(seed)
                .build()
    }
}
