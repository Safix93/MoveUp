package com.moveup.app.data

import com.moveup.app.i18n.tr

/** Exercices proposés à l'installation. La clé est stockée en base : ne jamais la renommer. */
object Presets {
    data class Preset(val key: String, val fr: String, val en: String, val muscle: MuscleGroup)

    val all: List<Preset> = listOf(
        Preset("bench_press", "Développé couché", "Bench press", MuscleGroup.CHEST),
        Preset("incline_press", "Développé incliné", "Incline bench press", MuscleGroup.CHEST),
        Preset("dumbbell_press", "Développé couché haltères", "Dumbbell bench press", MuscleGroup.CHEST),
        Preset("chest_press", "Chest press (machine)", "Chest press machine", MuscleGroup.CHEST),
        Preset("pec_deck", "Pec deck (butterfly)", "Pec deck", MuscleGroup.CHEST),
        Preset("cable_fly", "Écarté à la poulie", "Cable fly", MuscleGroup.CHEST),
        Preset("dips", "Dips", "Dips", MuscleGroup.CHEST),

        Preset("pull_up", "Tractions", "Pull-ups", MuscleGroup.BACK),
        Preset("lat_pulldown", "Tirage vertical", "Lat pulldown", MuscleGroup.BACK),
        Preset("seated_row", "Tirage horizontal", "Seated cable row", MuscleGroup.BACK),
        Preset("barbell_row", "Rowing barre", "Barbell row", MuscleGroup.BACK),
        Preset("dumbbell_row", "Rowing haltère", "Dumbbell row", MuscleGroup.BACK),
        Preset("deadlift", "Soulevé de terre", "Deadlift", MuscleGroup.BACK),

        Preset("overhead_press", "Développé militaire", "Overhead press", MuscleGroup.SHOULDERS),
        Preset("shoulder_press_machine", "Presse épaules (machine)", "Shoulder press machine", MuscleGroup.SHOULDERS),
        Preset("lateral_raise", "Élévations latérales", "Lateral raises", MuscleGroup.SHOULDERS),
        Preset("rear_delt_fly", "Oiseau (arrière d'épaule)", "Rear delt fly", MuscleGroup.SHOULDERS),
        Preset("face_pull", "Face pull", "Face pull", MuscleGroup.SHOULDERS),

        Preset("barbell_curl", "Curl barre", "Barbell curl", MuscleGroup.ARMS),
        Preset("dumbbell_curl", "Curl haltères", "Dumbbell curl", MuscleGroup.ARMS),
        Preset("hammer_curl", "Curl marteau", "Hammer curl", MuscleGroup.ARMS),
        Preset("triceps_pushdown", "Extension triceps à la poulie", "Triceps pushdown", MuscleGroup.ARMS),
        Preset("skull_crusher", "Barre au front", "Skull crusher", MuscleGroup.ARMS),

        Preset("squat", "Squat", "Squat", MuscleGroup.LEGS),
        Preset("leg_press", "Presse à cuisses", "Leg press", MuscleGroup.LEGS),
        Preset("leg_extension", "Leg extension", "Leg extension", MuscleGroup.LEGS),
        Preset("leg_curl", "Leg curl", "Leg curl", MuscleGroup.LEGS),
        Preset("lunges", "Fentes", "Lunges", MuscleGroup.LEGS),
        Preset("romanian_deadlift", "Soulevé de terre jambes tendues", "Romanian deadlift", MuscleGroup.LEGS),
        Preset("hip_thrust", "Hip thrust", "Hip thrust", MuscleGroup.LEGS),
        Preset("calf_raise", "Mollets debout", "Standing calf raise", MuscleGroup.LEGS),

        Preset("crunch", "Crunch", "Crunch", MuscleGroup.CORE),
        Preset("cable_crunch", "Crunch à la poulie", "Cable crunch", MuscleGroup.CORE),
        Preset("leg_raise", "Relevés de jambes", "Hanging leg raise", MuscleGroup.CORE),
    )

    private val byKey = all.associateBy { it.key }

    fun name(key: String): String? = byKey[key]?.let { tr(it.fr, it.en) }
}
