package com.moveup.app.domain

import com.moveup.app.data.Exercise
import com.moveup.app.data.MuscleGroup
import com.moveup.app.data.Workout
import com.moveup.app.i18n.tr
import com.moveup.app.util.formatShort
import com.moveup.app.util.formatWeight
import java.time.LocalDate

/** Zones dessinées sur la silhouette (une par muscle). */
enum class BodyRegion {
    CHEST_UPPER, CHEST, SERRATUS, FRONT_DELTS, SIDE_DELTS, TRICEPS, LATS, TERES_MAJOR, TRAPS, MID_TRAPS, RHOMBOIDS, ROTATOR_CUFF, REAR_DELTS, BICEPS, FOREARMS, LOWER_BACK, QUADS, HAMSTRINGS, GLUTES, GLUTE_MED, ADDUCTORS, HIP_FLEXORS, CALVES, SOLEUS, TIBIALIS, ABS, OBLIQUES,
}

/**
 * Muscle ciblé par le coach. `key` est stocké dans les préférences : ne jamais le renommer.
 * [group] : 0 = poussée, 1 = tirage, 2 = jambes, 3 = gainage (sert à répartir les séances).
 * [presets] : exercices, machines des salles On Air en premier.
 */
enum class TargetMuscle(
    val key: String,
    private val fr: String,
    private val en: String,
    /** « les pectoraux », pour les phrases du coach. */
    private val frThe: String,
    val front: Boolean,
    val region: BodyRegion,
    val big: Boolean,
    val group: Int,
    val presets: List<String>,
    /** Groupes des exercices personnalisés rattachés à ce muscle. */
    val fallback: Set<MuscleGroup>,
    /** Répétitions visées par série. */
    val reps: Int,
    /** Repos entre deux séries (secondes). */
    val restSec: Int,
) {
    CHEST_UPPER("chest_upper", "Pectoraux (haut)", "Upper chest", "le haut des pectoraux", true, BodyRegion.CHEST_UPPER, false, 0,
        listOf("hs_iso_incline", "cable_fly_low", "incline_press"),
        setOf(MuscleGroup.CHEST), 10, 90),
    CHEST("chest", "Pectoraux (milieu et bas)", "Mid & lower chest", "les pectoraux", true, BodyRegion.CHEST, true, 0,
        listOf("hs_iso_bench", "chest_press", "hs_wide_chest", "hs_iso_decline", "pec_deck", "assist_dip", "cable_fly", "bench_press", "dumbbell_press", "dips"),
        setOf(MuscleGroup.CHEST), 10, 120),
    SERRATUS("serratus", "Dentelé antérieur", "Serratus anterior", "le dentelé", true, BodyRegion.SERRATUS, false, 0,
        listOf("straight_arm_pulldown", "dumbbell_pullover"),
        emptySet(), 12, 60),
    FRONT_DELTS("front_delts", "Épaules (avant)", "Front delts", "l'avant des épaules", true, BodyRegion.FRONT_DELTS, false, 0,
        listOf("hs_iso_shoulder", "shoulder_press_machine", "overhead_press", "front_raise"),
        setOf(MuscleGroup.SHOULDERS), 10, 90),
    SIDE_DELTS("side_delts", "Épaules (côté)", "Side delts", "le côté des épaules", true, BodyRegion.SIDE_DELTS, false, 0,
        listOf("insignia_lateral_raise", "cable_lateral_raise", "lateral_raise", "upright_row"),
        setOf(MuscleGroup.SHOULDERS), 12, 75),
    TRICEPS("triceps", "Triceps", "Triceps", "les triceps", false, BodyRegion.TRICEPS, false, 0,
        listOf("insignia_triceps", "hs_seated_dip", "triceps_pushdown", "overhead_triceps", "close_grip_bench", "skull_crusher"),
        setOf(MuscleGroup.ARMS), 12, 75),
    LATS("lats", "Grand dorsal", "Lats", "le grand dorsal", false, BodyRegion.LATS, true, 1,
        listOf("hs_front_pulldown", "lat_pulldown", "assist_chin", "hs_low_row", "pull_up", "straight_arm_pulldown", "barbell_row", "dumbbell_row"),
        setOf(MuscleGroup.BACK), 10, 120),
    TERES_MAJOR("teres_major", "Grand rond", "Teres major", "le grand rond", false, BodyRegion.TERES_MAJOR, false, 1,
        listOf("hs_wide_pulldown", "hs_low_row", "dumbbell_row", "seated_row"),
        emptySet(), 12, 75),
    TRAPS("traps", "Trapèzes (supérieur)", "Upper traps", "le haut des trapèzes", false, BodyRegion.TRAPS, false, 1,
        listOf("smith_shrug", "shrug", "upright_row"),
        emptySet(), 12, 75),
    MID_TRAPS("mid_traps", "Trapèzes (moyen et inférieur)", "Middle & lower traps", "le milieu des trapèzes", false, BodyRegion.MID_TRAPS, false, 1,
        listOf("hs_high_row", "face_pull", "prone_y_raise"),
        emptySet(), 12, 75),
    RHOMBOIDS("rhomboids", "Rhomboïdes", "Rhomboids", "les rhomboïdes", false, BodyRegion.RHOMBOIDS, false, 1,
        listOf("hs_iso_row", "insignia_row", "seated_row", "barbell_row"),
        setOf(MuscleGroup.BACK), 12, 90),
    ROTATOR_CUFF("rotator_cuff", "Infra-épineux et petit rond", "Infraspinatus & teres minor", "l'infra-épineux et le petit rond", false, BodyRegion.ROTATOR_CUFF, false, 1,
        listOf("external_rotation", "face_pull"),
        emptySet(), 15, 60),
    REAR_DELTS("rear_delts", "Épaules (arrière)", "Rear delts", "l'arrière des épaules", false, BodyRegion.REAR_DELTS, false, 1,
        listOf("rear_delt_fly", "face_pull"),
        emptySet(), 15, 60),
    BICEPS("biceps", "Biceps", "Biceps", "les biceps", true, BodyRegion.BICEPS, false, 1,
        listOf("insignia_biceps_curl", "cable_curl", "dumbbell_curl", "barbell_curl", "preacher_curl", "hammer_curl"),
        setOf(MuscleGroup.ARMS), 12, 75),
    FOREARMS("forearms", "Avant-bras", "Forearms", "les avant-bras", true, BodyRegion.FOREARMS, false, 1,
        listOf("wrist_curl", "reverse_curl", "hammer_curl"),
        emptySet(), 15, 60),
    LOWER_BACK("lower_back", "Lombaires", "Lower back", "les lombaires", false, BodyRegion.LOWER_BACK, false, 1,
        listOf("back_extension", "deadlift", "romanian_deadlift"),
        emptySet(), 12, 90),
    QUADS("quads", "Quadriceps", "Quads", "les quadriceps", true, BodyRegion.QUADS, true, 2,
        listOf("hs_linear_leg_press", "hs_hack_squat", "insignia_arc_leg_press", "leg_press", "hs_v_squat", "hs_belt_squat", "leg_extension", "hs_iso_leg_extension", "smith_squat", "squat", "bulgarian_split_squat", "lunges"),
        setOf(MuscleGroup.LEGS), 10, 120),
    HAMSTRINGS("hamstrings", "Ischio-jambiers", "Hamstrings", "les ischio-jambiers", false, BodyRegion.HAMSTRINGS, false, 2,
        listOf("leg_curl", "prone_leg_curl", "hs_kneeling_leg_curl", "romanian_deadlift"),
        setOf(MuscleGroup.LEGS), 10, 90),
    GLUTES("glutes", "Grand fessier", "Gluteus maximus", "les fessiers", false, BodyRegion.GLUTES, false, 2,
        listOf("hs_glute_drive", "insignia_glute", "hip_thrust", "glute_kickback", "bulgarian_split_squat"),
        emptySet(), 10, 90),
    GLUTE_MED("glute_med", "Moyen fessier (abducteurs)", "Gluteus medius (abductors)", "le moyen fessier", false, BodyRegion.GLUTE_MED, false, 2,
        listOf("abductor_machine", "cable_hip_abduction"),
        emptySet(), 15, 60),
    ADDUCTORS("adductors", "Adducteurs", "Adductors", "les adducteurs", true, BodyRegion.ADDUCTORS, false, 2,
        listOf("adductor_machine"),
        emptySet(), 15, 60),
    HIP_FLEXORS("hip_flexors", "Fléchisseurs de hanche (psoas)", "Hip flexors", "les fléchisseurs de hanche", true, BodyRegion.HIP_FLEXORS, false, 2,
        listOf("knee_raise", "leg_raise"),
        emptySet(), 12, 60),
    CALVES("calves", "Mollets (jumeaux)", "Calves (gastrocnemius)", "les mollets", false, BodyRegion.CALVES, false, 2,
        listOf("calf_raise", "leg_press_calf"),
        emptySet(), 15, 60),
    SOLEUS("soleus", "Soléaire", "Soleus", "le soléaire", false, BodyRegion.SOLEUS, false, 2,
        listOf("seated_calf_raise"),
        emptySet(), 15, 60),
    TIBIALIS("tibialis", "Jambier antérieur (tibias)", "Tibialis anterior", "le jambier antérieur", true, BodyRegion.TIBIALIS, false, 2,
        listOf("tibialis_raise"),
        emptySet(), 20, 45),
    ABS("abs", "Abdos (grand droit)", "Abs (rectus abdominis)", "les abdos", true, BodyRegion.ABS, false, 3,
        listOf("insignia_abdominal", "hs_ab_crunch", "cable_crunch", "leg_raise", "crunch"),
        setOf(MuscleGroup.CORE), 15, 60),
    OBLIQUES("obliques", "Obliques", "Obliques", "les obliques", true, BodyRegion.OBLIQUES, false, 3,
        listOf("rotary_torso", "cable_woodchop", "russian_twist"),
        setOf(MuscleGroup.CORE), 15, 60);

    val label: String get() = tr(fr, en)
    val labelThe: String get() = tr(frThe, en.lowercase())

    companion object {
        fun fromKey(key: String) = entries.firstOrNull { it.key == key }

        fun of(region: BodyRegion): TargetMuscle = entries.first { it.region == region }

        /** "chest,back" → {CHEST, BACK} */
        fun parse(keys: String): Set<TargetMuscle> = keys.split(',').mapNotNull { fromKey(it.trim()) }.toSet()

        fun serialize(muscles: Set<TargetMuscle>): String = entries.filter { it in muscles }.joinToString(",") { it.key }

        /** Nom des familles de muscles (pour regrouper les cartes). */
        fun groupLabel(group: Int): String = when (group) {
            0 -> tr("Pectoraux, épaules et triceps", "Chest, shoulders and triceps")
            1 -> tr("Dos, biceps et avant-bras", "Back, biceps and forearms")
            2 -> tr("Jambes et fessiers", "Legs and glutes")
            else -> tr("Abdos", "Core")
        }
    }
}

/** Une séance type du programme : « Séance A : pectoraux, épaules, triceps ». */
data class CoachDay(val index: Int, val muscles: List<TargetMuscle>) {
    val letter: String get() = ('A' + index).toString()
    val title: String get() = tr("Séance $letter", "Workout $letter")
    val musclesText: String get() = muscles.joinToString(", ") { it.label }
}

enum class Advice { FIRST, INCREASE, KEEP, BODYWEIGHT }

/** Un exercice proposé par le coach, avec la charge conseillée. */
data class PlannedExercise(
    val muscle: TargetMuscle,
    val exercise: Exercise,
    val sets: Int,
    val reps: Int,
    /** null : première fois, l'utilisateur choisit sa charge. */
    val weightKg: Double?,
    val last: ExerciseSession?,
    val advice: Advice,
) {
    val restSec: Int get() = muscle.restSec

    /** "3 × 10 · 52,5 kg" */
    val targetText: String get() =
        "$sets × $reps" + when {
            weightKg == null -> ""
            weightKg > 0 -> " · ${formatWeight(weightKg)}"
            else -> tr(" · poids du corps", " · bodyweight")
        }

    /** Explication de la charge conseillée. */
    val adviceText: String get() {
        val l = last
        return when {
            advice == Advice.FIRST || l == null -> tr(
                "Première fois : choisis une charge que tu peux soulever $reps fois proprement.",
                "First time: pick a weight you can lift $reps times with good form.",
            )
            advice == Advice.INCREASE -> tr(
                "Le ${l.date.formatShort()} : ${l.summary}, tout réussi → on monte à ${formatWeight(weightKg ?: 0.0)} 💪",
                "On ${l.date.formatShort()}: ${l.summary}, all done → let's go up to ${formatWeight(weightKg ?: 0.0)} 💪",
            )
            advice == Advice.BODYWEIGHT -> tr(
                "Le ${l.date.formatShort()} : ${l.summary}. Vise $reps répétitions par série.",
                "On ${l.date.formatShort()}: ${l.summary}. Aim for $reps reps per set.",
            )
            else -> tr(
                "Le ${l.date.formatShort()} : ${l.summary}. On garde ${formatWeight(weightKg ?: 0.0)} et on vise $reps répétitions.",
                "On ${l.date.formatShort()}: ${l.summary}. Keep ${formatWeight(weightKg ?: 0.0)} and aim for $reps reps.",
            )
        }
    }
}

object Coach {
    /** Au-delà, la séance serait trop longue : les autres muscles passent à la séance suivante. */
    const val MAX_MUSCLES_PER_SESSION = 8

    /**
     * Répartit les muscles choisis sur [perWeek] séances : poussée (pectoraux, épaules, triceps),
     * tirage (dos, biceps) et jambes, en alternance ; les abdos vont sur les séances les plus légères.
     */
    fun plan(muscles: Set<TargetMuscle>, perWeek: Int): List<CoachDay> {
        if (muscles.isEmpty() || perWeek <= 0) return emptyList()
        val ordered = TargetMuscle.entries.filter { it in muscles }
        if (perWeek == 1) return listOf(CoachDay(0, ordered))

        val blocks = ordered.filter { it.group != 3 }.groupBy { it.group }.toSortedMap().values.toList()
        val core = ordered.filter { it.group == 3 }
        val days = List(perWeek) { mutableListOf<TargetMuscle>() }
        when {
            blocks.isEmpty() -> days.forEach { it += core }
            blocks.size <= perWeek -> days.forEachIndexed { d, day -> day += blocks[d % blocks.size] }
            else -> blocks.forEachIndexed { i, b -> days[i % perWeek] += b }
        }
        if (blocks.isNotEmpty() && core.isNotEmpty()) {
            // Gainage : 1 fois par semaine, 2 fois à partir de 4 séances
            val lightest = days.indices.sortedWith(compareBy({ days[it].size }, { it }))
            lightest.take(if (perWeek >= 4) 2 else 1).forEach { days[it] += core }
        }
        return days.mapIndexed { i, m -> CoachDay(i, TargetMuscle.entries.filter { it in m }) }
    }

    /** Combien de fois par semaine un muscle est travaillé dans le programme. */
    fun timesPerWeek(plan: List<CoachDay>, muscle: TargetMuscle): Int = plan.count { muscle in it.muscles }

    /** Muscles travaillés par un exercice. */
    fun musclesOf(exercise: Exercise): List<TargetMuscle> {
        val key = exercise.presetKey
        return if (key != null) TargetMuscle.entries.filter { key in it.presets }
        else TargetMuscle.entries.filter { exercise.muscle in it.fallback }
    }

    /** Dernière date où le muscle a été travaillé (hors séance [excludeWorkoutId]). */
    fun lastTrained(data: TrainingData, muscle: TargetMuscle, excludeWorkoutId: Long? = null): LocalDate? =
        data.rows.filter { it.set.workoutId != excludeWorkoutId }
            .filter { r -> data.exercisesById[r.set.exerciseId]?.let { muscle in musclesOf(it) } == true }
            .maxOfOrNull { it.date }

    /** Fréquence réelle sur les 4 dernières semaines (séances par semaine). */
    fun actualPerWeek(data: TrainingData, muscle: TargetMuscle, today: LocalDate = LocalDate.now()): Double {
        val since = today.minusDays(27)
        val workouts = data.rows
            .filter { !it.date.isBefore(since) && !it.date.isAfter(today) }
            .filter { r -> data.exercisesById[r.set.exerciseId]?.let { muscle in musclesOf(it) } == true }
            .map { it.set.workoutId }.distinct().size
        return workouts / 4.0
    }

    /**
     * Prochaine séance : celle dont les muscles se reposent depuis le plus longtemps
     * (on regarde le muscle de la séance travaillé le plus récemment).
     */
    fun nextDay(plan: List<CoachDay>, data: TrainingData, excludeWorkoutId: Long? = null): CoachDay? =
        plan.minWithOrNull(
            compareBy<CoachDay> { day -> day.muscles.mapNotNull { lastTrained(data, it, excludeWorkoutId) }.maxOrNull() ?: LocalDate.MIN }
                .thenBy { it.index }
        )

    /** Exercices de la séance, dans l'ordre, avec la charge conseillée (historique hors séance en cours). */
    fun session(day: CoachDay, data: TrainingData, current: Workout? = null): List<PlannedExercise> {
        val rows = data.rows.filter { it.set.workoutId != current?.id }
        val muscles = if (day.muscles.size <= MAX_MUSCLES_PER_SESSION) day.muscles else {
            // Trop de muscles pour une séance : on garde ceux qui se reposent depuis le plus longtemps
            val keep = day.muscles.sortedBy { lastTrained(data, it, current?.id) ?: LocalDate.MIN }.take(MAX_MUSCLES_PER_SESSION).toSet()
            day.muscles.filter { it in keep }
        }
        val doneCount = rows.groupBy { it.set.exerciseId }.mapValues { (_, v) -> v.map { it.set.workoutId }.distinct().size }
        val used = mutableSetOf<Long>()
        val extra = if (muscles.size <= 2) 1 else 0
        // Beaucoup de muscles dans la séance : un seul exercice par muscle pour rester raisonnable
        val many = muscles.size >= 6
        return muscles.flatMap { muscle ->
            val n = if (many) 1 else (if (muscle.big) 2 else 1) + extra
            val candidates = data.exercises
                .filter { it.id !in used && muscle in musclesOf(it) }
                .sortedWith(
                    compareByDescending<Exercise> { doneCount[it.id] ?: 0 }
                        .thenBy { e -> muscle.presets.indexOf(e.presetKey).let { if (it < 0) 99 else it } }
                        .thenBy { it.id }
                )
                .take(n)
            used += candidates.map { it.id }
            candidates.map { e ->
                val history = Training.history(e.id, rows)
                suggest(muscle, e, history.lastOrNull())
            }
        }
    }

    /** Surcharge progressive : +2,5 kg (ou +1 kg sous 20 kg) si toutes les séries ont été réussies. */
    fun suggest(muscle: TargetMuscle, exercise: Exercise, last: ExerciseSession?): PlannedExercise {
        val reps = muscle.reps
        if (last == null) return PlannedExercise(muscle, exercise, 3, reps, null, null, Advice.FIRST)
        val top = last.bestWeight
        if (top <= 0) {
            val target = maxOf(reps, last.sets.maxOf { it.reps } + 1)
            return PlannedExercise(muscle, exercise, 3, target, 0.0, last, Advice.BODYWEIGHT)
        }
        val topSets = last.sets.filter { it.weightKg == top }
        return if (topSets.all { it.reps >= reps }) {
            PlannedExercise(muscle, exercise, 3, reps, top + increment(top), last, Advice.INCREASE)
        } else {
            PlannedExercise(muscle, exercise, 3, reps, top, last, Advice.KEEP)
        }
    }

    fun increment(weightKg: Double): Double = if (weightKg >= 20) 2.5 else 1.0

    /** Phrase du coach avant chaque exercice. */
    fun intro(index: Int, total: Int, p: PlannedExercise): String = when {
        index == 0 -> tr(
            "On commence par ${p.muscle.labelThe} : ${p.exercise.displayName.lowercase()}.",
            "Let's start with ${p.muscle.labelThe}: ${p.exercise.displayName.lowercase()}.",
        )
        index == total - 1 -> tr(
            "Dernier exercice, ${p.muscle.labelThe} : ${p.exercise.displayName.lowercase()}. On finit fort !",
            "Last exercise, ${p.muscle.labelThe}: ${p.exercise.displayName.lowercase()}. Finish strong!",
        )
        else -> tr(
            "Ensuite, ${p.muscle.labelThe} : ${p.exercise.displayName.lowercase()}.",
            "Next, ${p.muscle.labelThe}: ${p.exercise.displayName.lowercase()}.",
        )
    }
}
