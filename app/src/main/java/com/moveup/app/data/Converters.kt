package com.moveup.app.data

import androidx.room.TypeConverter
import java.time.LocalDate

class Converters {
    @TypeConverter fun dateToLong(d: LocalDate?): Long? = d?.toEpochDay()
    @TypeConverter fun longToDate(v: Long?): LocalDate? = v?.let { LocalDate.ofEpochDay(it) }
    @TypeConverter fun muscleToString(m: MuscleGroup): String = m.key
    @TypeConverter fun stringToMuscle(s: String): MuscleGroup = MuscleGroup.fromKey(s)
    @TypeConverter fun goalTypeToString(t: GoalType): String = t.key
    @TypeConverter fun stringToGoalType(s: String): GoalType = GoalType.fromKey(s)
}
