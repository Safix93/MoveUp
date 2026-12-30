package com.moveup.app.data

import androidx.compose.ui.graphics.Color
import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.moveup.app.i18n.tr
import java.time.LocalDate

/** Groupes musculaires. `key` est stocké en base : ne jamais le renommer. */
enum class MuscleGroup(val key: String, val emoji: String, private val fr: String, private val en: String, val color: Color) {
    CHEST("chest", "🏋️", "Pectoraux", "Chest", Color(0xFFEA580C)),
    BACK("back", "🦾", "Dos", "Back", Color(0xFF2563EB)),
    SHOULDERS("shoulders", "🤸", "Épaules", "Shoulders", Color(0xFF8B5CF6)),
    ARMS("arms", "💪", "Bras", "Arms", Color(0xFFEC4899)),
    LEGS("legs", "🦵", "Jambes", "Legs", Color(0xFF16A34A)),
    CORE("core", "🧘", "Abdos", "Core", Color(0xFF06B6D4)),
    OTHER("other", "⚙️", "Autre", "Other", Color(0xFF78716C));

    val label: String get() = tr(fr, en)

    companion object {
        fun fromKey(key: String) = entries.firstOrNull { it.key == key } ?: OTHER
    }
}

/** Un exercice : prédéfini ([presetKey] non nul, nom traduit) ou créé par l'utilisateur. */
@Entity(tableName = "exercises", indices = [Index(value = ["preset_key"], unique = true)])
data class Exercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "preset_key") val presetKey: String? = null,
    val muscle: MuscleGroup,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
) {
    val isCustom: Boolean get() = presetKey == null

    /** Nom affiché, dans la langue de l'application pour les exercices prédéfinis. */
    val displayName: String get() = presetKey?.let { Presets.name(it) } ?: name

    /** Matériel (machine Hammer Strength, Life Fitness, poulie…) ; null pour un exercice personnalisé. */
    val equipment: Equipment? get() = presetKey?.let { Presets.get(it)?.equipment }
}

/** Une séance d'entraînement à une date donnée. */
@Entity(tableName = "workouts")
data class Workout(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: LocalDate,
    val note: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
)

/** Une série : [reps] répétitions à [weightKg] (0 = poids du corps). */
@Entity(
    tableName = "workout_sets",
    foreignKeys = [
        ForeignKey(entity = Workout::class, parentColumns = ["id"], childColumns = ["workout_id"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Exercise::class, parentColumns = ["id"], childColumns = ["exercise_id"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("workout_id"), Index("exercise_id")],
)
data class WorkoutSet(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "workout_id") val workoutId: Long,
    @ColumnInfo(name = "exercise_id") val exerciseId: Long,
    val position: Int,
    val reps: Int,
    @ColumnInfo(name = "weight_kg") val weightKg: Double,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
)

/** Une série accompagnée de la date de sa séance (pour les calculs de progression). */
data class SetRow(
    @Embedded val set: WorkoutSet,
    @ColumnInfo(name = "date") val date: LocalDate,
)

/** Type d'objectif. `key` est stocké en base. */
enum class GoalType(val key: String) {
    /** Atteindre une charge sur un exercice. */
    WEIGHT("weight"),
    /** Faire un nombre de séances par semaine. */
    FREQUENCY("frequency");

    companion object {
        fun fromKey(key: String) = entries.firstOrNull { it.key == key } ?: WEIGHT
    }
}

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: GoalType,
    @ColumnInfo(name = "exercise_id") val exerciseId: Long? = null,
    /** Charge visée (objectif WEIGHT). */
    @ColumnInfo(name = "target_kg") val targetKg: Double = 0.0,
    /** Meilleure charge au moment de la création (point de départ de la barre de progression). */
    @ColumnInfo(name = "start_kg") val startKg: Double = 0.0,
    /** Séances par semaine (objectif FREQUENCY). */
    @ColumnInfo(name = "per_week") val perWeek: Int = 0,
    val deadline: LocalDate? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
)
