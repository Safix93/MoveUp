package com.moveup.app.data

import com.moveup.app.i18n.tr

/**
 * Exercices proposés. La clé est stockée en base : ne jamais la renommer.
 * Ajouter un exercice ici suffit : il est ajouté à la base à l'ouverture suivante.
 */
object Presets {
    data class Preset(val key: String, val fr: String, val en: String, val muscle: MuscleGroup)

    private fun p(key: String, fr: String, en: String, m: MuscleGroup) = Preset(key, fr, en, m)

    val all: List<Preset> = listOf(
        // ---------- Pectoraux ----------
        p("bench_press", "Développé couché", "Bench press", MuscleGroup.CHEST),
        p("incline_press", "Développé incliné", "Incline press", MuscleGroup.CHEST),
        p("decline_press", "Développé décliné", "Decline press", MuscleGroup.CHEST),
        p("dumbbell_press", "Développé couché haltères", "Dumbbell bench press", MuscleGroup.CHEST),
        p("pec_deck", "Écarté (butterfly)", "Chest fly", MuscleGroup.CHEST),
        p("cable_fly", "Écarté à la poulie", "Cable fly", MuscleGroup.CHEST),
        p("dumbbell_pullover", "Pull-over", "Pullover", MuscleGroup.CHEST),
        p("dips", "Dips", "Dips", MuscleGroup.CHEST),

        // ---------- Dos ----------
        p("lat_pulldown", "Tirage vertical", "Lat pulldown", MuscleGroup.BACK),
        p("pull_up", "Tractions", "Pull-ups", MuscleGroup.BACK),
        p("seated_row", "Tirage horizontal", "Seated row", MuscleGroup.BACK),
        p("barbell_row", "Rowing barre", "Barbell row", MuscleGroup.BACK),
        p("dumbbell_row", "Rowing haltère", "Dumbbell row", MuscleGroup.BACK),
        p("straight_arm_pulldown", "Pull-over bras tendus à la poulie", "Straight-arm pulldown", MuscleGroup.BACK),
        p("shrug", "Shrugs (haussements d'épaules)", "Shrugs", MuscleGroup.BACK),
        p("deadlift", "Soulevé de terre", "Deadlift", MuscleGroup.BACK),
        p("back_extension", "Extensions lombaires", "Back extension", MuscleGroup.BACK),

        // ---------- Épaules ----------
        p("overhead_press", "Développé militaire", "Overhead press", MuscleGroup.SHOULDERS),
        p("lateral_raise", "Élévations latérales", "Lateral raises", MuscleGroup.SHOULDERS),
        p("front_raise", "Élévations frontales", "Front raises", MuscleGroup.SHOULDERS),
        p("rear_delt_fly", "Oiseau (arrière d'épaule)", "Rear delt fly", MuscleGroup.SHOULDERS),
        p("face_pull", "Face pull", "Face pull", MuscleGroup.SHOULDERS),
        p("upright_row", "Rowing menton", "Upright row", MuscleGroup.SHOULDERS),
        p("external_rotation", "Rotation externe", "External rotation", MuscleGroup.SHOULDERS),
        p("prone_y_raise", "Élévations en Y (buste penché)", "Prone Y raise", MuscleGroup.SHOULDERS),

        // ---------- Bras ----------
        p("barbell_curl", "Curl barre", "Barbell curl", MuscleGroup.ARMS),
        p("dumbbell_curl", "Curl haltères", "Dumbbell curl", MuscleGroup.ARMS),
        p("hammer_curl", "Curl marteau", "Hammer curl", MuscleGroup.ARMS),
        p("preacher_curl", "Curl pupitre", "Preacher curl", MuscleGroup.ARMS),
        p("triceps_pushdown", "Extension triceps à la poulie", "Triceps pushdown", MuscleGroup.ARMS),
        p("overhead_triceps", "Extension triceps au-dessus de la tête", "Overhead triceps extension", MuscleGroup.ARMS),
        p("skull_crusher", "Barre au front", "Skull crusher", MuscleGroup.ARMS),
        p("close_grip_bench", "Développé couché prise serrée", "Close-grip bench press", MuscleGroup.ARMS),
        p("wrist_curl", "Curl poignets", "Wrist curl", MuscleGroup.ARMS),
        p("reverse_curl", "Curl inversé", "Reverse curl", MuscleGroup.ARMS),

        // ---------- Jambes ----------
        p("squat", "Squat", "Squat", MuscleGroup.LEGS),
        p("leg_press", "Presse à cuisses", "Leg press", MuscleGroup.LEGS),
        p("leg_extension", "Leg extension", "Leg extension", MuscleGroup.LEGS),
        p("lunges", "Fentes", "Lunges", MuscleGroup.LEGS),
        p("bulgarian_split_squat", "Squat bulgare", "Bulgarian split squat", MuscleGroup.LEGS),
        p("leg_curl", "Leg curl", "Leg curl", MuscleGroup.LEGS),
        p("romanian_deadlift", "Soulevé de terre jambes tendues", "Romanian deadlift", MuscleGroup.LEGS),
        p("hip_thrust", "Hip thrust", "Hip thrust", MuscleGroup.LEGS),
        p("glute_kickback", "Kickback fessier", "Glute kickback", MuscleGroup.LEGS),
        p("abductor_machine", "Abduction de hanche", "Hip abduction", MuscleGroup.LEGS),
        p("adductor_machine", "Adduction de hanche", "Hip adduction", MuscleGroup.LEGS),
        p("calf_raise", "Mollets debout", "Standing calf raise", MuscleGroup.LEGS),
        p("seated_calf_raise", "Mollets assis", "Seated calf raise", MuscleGroup.LEGS),
        p("tibialis_raise", "Relevés de pointe de pied (tibias)", "Tibialis raise", MuscleGroup.LEGS),

        // ---------- Abdos ----------
        p("crunch", "Crunch", "Crunch", MuscleGroup.CORE),
        p("leg_raise", "Relevés de jambes", "Leg raises", MuscleGroup.CORE),
        p("knee_raise", "Relevés de genoux", "Knee raises", MuscleGroup.CORE),
        p("russian_twist", "Rotations russes", "Russian twist", MuscleGroup.CORE),
    )

    /**
     * Anciens exercices (variantes de machines de la version 1.0.0) → exercice équivalent.
     * À l'ouverture, leurs séries et objectifs sont transférés puis l'ancien exercice est supprimé.
     */
    val aliases: Map<String, String> = mapOf(
        "hs_iso_bench" to "bench_press", "hs_wide_chest" to "bench_press", "chest_press" to "bench_press",
        "hs_iso_incline" to "incline_press", "hs_iso_decline" to "decline_press",
        "assist_dip" to "dips", "hs_seated_dip" to "dips", "cable_fly_low" to "cable_fly",
        "hs_front_pulldown" to "lat_pulldown", "hs_wide_pulldown" to "lat_pulldown", "assist_chin" to "pull_up",
        "hs_iso_row" to "seated_row", "hs_low_row" to "seated_row", "hs_high_row" to "seated_row", "insignia_row" to "seated_row",
        "smith_shrug" to "shrug",
        "hs_iso_shoulder" to "overhead_press", "shoulder_press_machine" to "overhead_press",
        "insignia_lateral_raise" to "lateral_raise", "cable_lateral_raise" to "lateral_raise",
        "insignia_biceps_curl" to "dumbbell_curl", "cable_curl" to "dumbbell_curl",
        "insignia_triceps" to "triceps_pushdown",
        "hs_linear_leg_press" to "leg_press", "insignia_arc_leg_press" to "leg_press",
        "hs_hack_squat" to "squat", "hs_v_squat" to "squat", "hs_belt_squat" to "squat", "smith_squat" to "squat",
        "hs_iso_leg_extension" to "leg_extension",
        "prone_leg_curl" to "leg_curl", "hs_kneeling_leg_curl" to "leg_curl",
        "hs_glute_drive" to "hip_thrust", "insignia_glute" to "glute_kickback", "cable_hip_abduction" to "abductor_machine",
        "leg_press_calf" to "calf_raise",
        "insignia_abdominal" to "crunch", "hs_ab_crunch" to "crunch", "cable_crunch" to "crunch",
        "rotary_torso" to "russian_twist", "cable_woodchop" to "russian_twist",
    )

    /**
     * Exercices polyarticulaires (plusieurs articulations, charges lourdes) : à faire en début de séance,
     * avant les exercices d'isolation.
     */
    val compound: Set<String> = setOf(
        "bench_press", "incline_press", "decline_press", "dumbbell_press", "dips",
        "lat_pulldown", "pull_up", "seated_row", "barbell_row", "dumbbell_row", "deadlift",
        "overhead_press", "close_grip_bench",
        "squat", "leg_press", "lunges", "bulgarian_split_squat", "romanian_deadlift", "hip_thrust",
    )

    fun isCompound(key: String?): Boolean = key != null && (key in compound || aliases[key] in compound)

    private val byKey = all.associateBy { it.key }

    fun get(key: String): Preset? = byKey[key] ?: aliases[key]?.let { byKey[it] }

    fun name(key: String): String? = get(key)?.let { tr(it.fr, it.en) }
}
