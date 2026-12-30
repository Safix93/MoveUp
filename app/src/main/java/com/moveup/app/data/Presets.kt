package com.moveup.app.data

import com.moveup.app.i18n.tr

/** Type de matériel, affiché sous le nom de l'exercice. */
enum class Equipment(private val fr: String, private val en: String) {
    HAMMER("Hammer Strength (disques)", "Hammer Strength (plate-loaded)"),
    INSIGNIA("Life Fitness Insignia (machine guidée)", "Life Fitness Insignia (selectorized)"),
    CABLE("Poulie", "Cable"),
    SMITH("Smith machine", "Smith machine"),
    FREE("Haltères / barre", "Dumbbells / barbell"),
    BODY("Poids du corps", "Bodyweight");

    val label: String get() = tr(fr, en)
    val isMachine: Boolean get() = this == HAMMER || this == INSIGNIA || this == SMITH
}

/**
 * Exercices proposés, construits autour du matériel des salles On Air
 * (Hammer Strength à disques, Life Fitness Insignia, poulies, Smith machine) et des poids libres.
 * La clé est stockée en base : ne jamais la renommer. Ajouter un exercice ici suffit :
 * il est ajouté à la base à l'ouverture suivante.
 */
object Presets {
    data class Preset(val key: String, val fr: String, val en: String, val muscle: MuscleGroup, val equipment: Equipment)

    private fun p(key: String, fr: String, en: String, m: MuscleGroup, e: Equipment) = Preset(key, fr, en, m, e)

    val all: List<Preset> = listOf(
        // ---------- Pectoraux ----------
        p("hs_iso_bench", "Développé couché iso-latéral", "Iso-Lateral Bench Press", MuscleGroup.CHEST, Equipment.HAMMER),
        p("hs_iso_incline", "Développé incliné iso-latéral", "Iso-Lateral Incline Press", MuscleGroup.CHEST, Equipment.HAMMER),
        p("hs_iso_decline", "Développé décliné iso-latéral", "Iso-Lateral Decline Press", MuscleGroup.CHEST, Equipment.HAMMER),
        p("hs_wide_chest", "Développé large iso-latéral", "Iso-Lateral Wide Chest", MuscleGroup.CHEST, Equipment.HAMMER),
        p("chest_press", "Chest press", "Chest press", MuscleGroup.CHEST, Equipment.INSIGNIA),
        p("pec_deck", "Pec fly (butterfly)", "Pectoral fly", MuscleGroup.CHEST, Equipment.INSIGNIA),
        p("assist_dip", "Dips assistés", "Assisted dip", MuscleGroup.CHEST, Equipment.INSIGNIA),
        p("cable_fly", "Écarté à la poulie", "Cable fly", MuscleGroup.CHEST, Equipment.CABLE),
        p("cable_fly_low", "Écarté poulie basse (haut des pecs)", "Low-to-high cable fly", MuscleGroup.CHEST, Equipment.CABLE),
        p("bench_press", "Développé couché barre", "Barbell bench press", MuscleGroup.CHEST, Equipment.FREE),
        p("incline_press", "Développé incliné barre", "Incline barbell press", MuscleGroup.CHEST, Equipment.FREE),
        p("dumbbell_press", "Développé couché haltères", "Dumbbell bench press", MuscleGroup.CHEST, Equipment.FREE),
        p("dumbbell_pullover", "Pull-over haltère", "Dumbbell pullover", MuscleGroup.CHEST, Equipment.FREE),
        p("dips", "Dips", "Dips", MuscleGroup.CHEST, Equipment.BODY),

        // ---------- Dos ----------
        p("hs_front_pulldown", "Tirage vertical iso-latéral", "Iso-Lateral Front Lat Pulldown", MuscleGroup.BACK, Equipment.HAMMER),
        p("hs_wide_pulldown", "Tirage vertical large iso-latéral", "Iso-Lateral Wide Pulldown", MuscleGroup.BACK, Equipment.HAMMER),
        p("hs_iso_row", "Rowing iso-latéral", "Iso-Lateral Row", MuscleGroup.BACK, Equipment.HAMMER),
        p("hs_low_row", "Rowing bas iso-latéral", "Iso-Lateral Low Row", MuscleGroup.BACK, Equipment.HAMMER),
        p("hs_high_row", "Rowing haut iso-latéral", "Iso-Lateral High Row", MuscleGroup.BACK, Equipment.HAMMER),
        p("lat_pulldown", "Tirage vertical (machine)", "Pulldown machine", MuscleGroup.BACK, Equipment.INSIGNIA),
        p("insignia_row", "Rowing assis (machine)", "Seated row machine", MuscleGroup.BACK, Equipment.INSIGNIA),
        p("assist_chin", "Tractions assistées", "Assisted chin-up", MuscleGroup.BACK, Equipment.INSIGNIA),
        p("back_extension", "Extension lombaire (machine)", "Back extension machine", MuscleGroup.BACK, Equipment.INSIGNIA),
        p("seated_row", "Tirage horizontal à la poulie", "Seated cable row", MuscleGroup.BACK, Equipment.CABLE),
        p("straight_arm_pulldown", "Pull-over à la poulie (bras tendus)", "Straight-arm pulldown", MuscleGroup.BACK, Equipment.CABLE),
        p("smith_shrug", "Shrugs à la Smith machine", "Smith machine shrug", MuscleGroup.BACK, Equipment.SMITH),
        p("shrug", "Shrugs haltères", "Dumbbell shrug", MuscleGroup.BACK, Equipment.FREE),
        p("barbell_row", "Rowing barre", "Barbell row", MuscleGroup.BACK, Equipment.FREE),
        p("dumbbell_row", "Rowing haltère", "Dumbbell row", MuscleGroup.BACK, Equipment.FREE),
        p("deadlift", "Soulevé de terre", "Deadlift", MuscleGroup.BACK, Equipment.FREE),
        p("pull_up", "Tractions", "Pull-ups", MuscleGroup.BACK, Equipment.BODY),

        // ---------- Épaules ----------
        p("hs_iso_shoulder", "Développé épaules iso-latéral", "Iso-Lateral Shoulder Press", MuscleGroup.SHOULDERS, Equipment.HAMMER),
        p("shoulder_press_machine", "Développé épaules (machine)", "Shoulder press machine", MuscleGroup.SHOULDERS, Equipment.INSIGNIA),
        p("insignia_lateral_raise", "Élévations latérales (machine)", "Lateral raise machine", MuscleGroup.SHOULDERS, Equipment.INSIGNIA),
        p("rear_delt_fly", "Oiseau à la machine (arrière d'épaule)", "Rear delt machine", MuscleGroup.SHOULDERS, Equipment.INSIGNIA),
        p("cable_lateral_raise", "Élévation latérale à la poulie", "Cable lateral raise", MuscleGroup.SHOULDERS, Equipment.CABLE),
        p("face_pull", "Face pull", "Face pull", MuscleGroup.SHOULDERS, Equipment.CABLE),
        p("external_rotation", "Rotation externe à la poulie", "Cable external rotation", MuscleGroup.SHOULDERS, Equipment.CABLE),
        p("upright_row", "Rowing menton à la poulie", "Cable upright row", MuscleGroup.SHOULDERS, Equipment.CABLE),
        p("overhead_press", "Développé militaire", "Overhead press", MuscleGroup.SHOULDERS, Equipment.FREE),
        p("lateral_raise", "Élévations latérales haltères", "Dumbbell lateral raise", MuscleGroup.SHOULDERS, Equipment.FREE),
        p("front_raise", "Élévations frontales", "Front raises", MuscleGroup.SHOULDERS, Equipment.FREE),
        p("prone_y_raise", "Élévations en Y (buste penché)", "Prone Y raise", MuscleGroup.SHOULDERS, Equipment.FREE),

        // ---------- Bras ----------
        p("insignia_biceps_curl", "Curl biceps (machine)", "Biceps curl machine", MuscleGroup.ARMS, Equipment.INSIGNIA),
        p("insignia_triceps", "Extension triceps (machine)", "Triceps extension machine", MuscleGroup.ARMS, Equipment.INSIGNIA),
        p("hs_seated_dip", "Dips assis", "Seated dip", MuscleGroup.ARMS, Equipment.HAMMER),
        p("cable_curl", "Curl à la poulie", "Cable curl", MuscleGroup.ARMS, Equipment.CABLE),
        p("triceps_pushdown", "Extension triceps à la poulie", "Triceps pushdown", MuscleGroup.ARMS, Equipment.CABLE),
        p("overhead_triceps", "Extension triceps poulie au-dessus de la tête", "Overhead cable triceps extension", MuscleGroup.ARMS, Equipment.CABLE),
        p("dumbbell_curl", "Curl haltères", "Dumbbell curl", MuscleGroup.ARMS, Equipment.FREE),
        p("barbell_curl", "Curl barre", "Barbell curl", MuscleGroup.ARMS, Equipment.FREE),
        p("preacher_curl", "Curl pupitre", "Preacher curl", MuscleGroup.ARMS, Equipment.FREE),
        p("hammer_curl", "Curl marteau", "Hammer curl", MuscleGroup.ARMS, Equipment.FREE),
        p("skull_crusher", "Barre au front", "Skull crusher", MuscleGroup.ARMS, Equipment.FREE),
        p("close_grip_bench", "Développé couché prise serrée", "Close-grip bench press", MuscleGroup.ARMS, Equipment.FREE),
        p("wrist_curl", "Curl poignets", "Wrist curl", MuscleGroup.ARMS, Equipment.FREE),
        p("reverse_curl", "Curl inversé", "Reverse curl", MuscleGroup.ARMS, Equipment.FREE),

        // ---------- Jambes ----------
        p("hs_linear_leg_press", "Presse à cuisses linéaire", "Linear Leg Press", MuscleGroup.LEGS, Equipment.HAMMER),
        p("hs_hack_squat", "Hack squat", "Hack squat", MuscleGroup.LEGS, Equipment.HAMMER),
        p("hs_v_squat", "V-squat", "V-squat", MuscleGroup.LEGS, Equipment.HAMMER),
        p("hs_belt_squat", "Belt squat", "Belt squat", MuscleGroup.LEGS, Equipment.HAMMER),
        p("hs_iso_leg_extension", "Leg extension iso-latéral", "Iso-Lateral Leg Extension", MuscleGroup.LEGS, Equipment.HAMMER),
        p("hs_kneeling_leg_curl", "Leg curl à genoux iso-latéral", "Iso-Lateral Kneeling Leg Curl", MuscleGroup.LEGS, Equipment.HAMMER),
        p("hs_glute_drive", "Glute drive (hip thrust machine)", "Glute drive", MuscleGroup.LEGS, Equipment.HAMMER),
        p("seated_calf_raise", "Mollets assis (machine)", "Seated calf raise", MuscleGroup.LEGS, Equipment.HAMMER),
        p("abductor_machine", "Abducteurs (machine)", "Hip abduction machine", MuscleGroup.LEGS, Equipment.HAMMER),
        p("insignia_arc_leg_press", "Presse à cuisses Arc", "Arc leg press", MuscleGroup.LEGS, Equipment.INSIGNIA),
        p("leg_press", "Presse à cuisses (machine)", "Leg press machine", MuscleGroup.LEGS, Equipment.INSIGNIA),
        p("leg_extension", "Leg extension (machine)", "Leg extension machine", MuscleGroup.LEGS, Equipment.INSIGNIA),
        p("leg_curl", "Leg curl assis", "Seated leg curl", MuscleGroup.LEGS, Equipment.INSIGNIA),
        p("prone_leg_curl", "Leg curl allongé", "Prone leg curl", MuscleGroup.LEGS, Equipment.INSIGNIA),
        p("insignia_glute", "Fessiers (machine)", "Glute machine", MuscleGroup.LEGS, Equipment.INSIGNIA),
        p("adductor_machine", "Adducteurs (machine)", "Hip adduction machine", MuscleGroup.LEGS, Equipment.INSIGNIA),
        p("leg_press_calf", "Mollets à la presse", "Calf press on leg press", MuscleGroup.LEGS, Equipment.INSIGNIA),
        p("smith_squat", "Squat à la Smith machine", "Smith machine squat", MuscleGroup.LEGS, Equipment.SMITH),
        p("calf_raise", "Mollets debout (Smith machine)", "Standing calf raise (Smith)", MuscleGroup.LEGS, Equipment.SMITH),
        p("glute_kickback", "Kickback fessier à la poulie", "Cable glute kickback", MuscleGroup.LEGS, Equipment.CABLE),
        p("cable_hip_abduction", "Abduction de hanche à la poulie", "Cable hip abduction", MuscleGroup.LEGS, Equipment.CABLE),
        p("squat", "Squat barre", "Barbell squat", MuscleGroup.LEGS, Equipment.FREE),
        p("bulgarian_split_squat", "Squat bulgare", "Bulgarian split squat", MuscleGroup.LEGS, Equipment.FREE),
        p("lunges", "Fentes", "Lunges", MuscleGroup.LEGS, Equipment.FREE),
        p("romanian_deadlift", "Soulevé de terre jambes tendues", "Romanian deadlift", MuscleGroup.LEGS, Equipment.FREE),
        p("hip_thrust", "Hip thrust barre", "Barbell hip thrust", MuscleGroup.LEGS, Equipment.FREE),
        p("tibialis_raise", "Relevés de pointe de pied (tibias)", "Tibialis raise", MuscleGroup.LEGS, Equipment.BODY),

        // ---------- Abdos ----------
        p("insignia_abdominal", "Crunch (machine abdominale)", "Abdominal machine", MuscleGroup.CORE, Equipment.INSIGNIA),
        p("hs_ab_crunch", "Crunch abdominal Hammer Strength", "Hammer Strength ab crunch", MuscleGroup.CORE, Equipment.HAMMER),
        p("rotary_torso", "Rotation du buste (machine)", "Rotary torso", MuscleGroup.CORE, Equipment.INSIGNIA),
        p("cable_crunch", "Crunch à la poulie", "Cable crunch", MuscleGroup.CORE, Equipment.CABLE),
        p("cable_woodchop", "Bûcheron à la poulie", "Cable woodchop", MuscleGroup.CORE, Equipment.CABLE),
        p("knee_raise", "Relevés de genoux (chaise romaine)", "Captain's chair knee raise", MuscleGroup.CORE, Equipment.BODY),
        p("leg_raise", "Relevés de jambes suspendu", "Hanging leg raise", MuscleGroup.CORE, Equipment.BODY),
        p("crunch", "Crunch au sol", "Floor crunch", MuscleGroup.CORE, Equipment.BODY),
        p("russian_twist", "Rotations russes", "Russian twist", MuscleGroup.CORE, Equipment.BODY),
    )

    private val byKey = all.associateBy { it.key }

    fun get(key: String): Preset? = byKey[key]

    fun name(key: String): String? = byKey[key]?.let { tr(it.fr, it.en) }
}
