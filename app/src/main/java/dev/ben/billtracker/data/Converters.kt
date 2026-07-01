package dev.ben.billtracker.data

import androidx.room.TypeConverter
import java.time.LocalDate

/**
 * Stores [LocalDate] as an epoch-day Long (days since 1970-01-01). Epoch-day
 * ordering matches calendar ordering, so date comparisons work directly in SQL.
 */
class Converters {
    @TypeConverter
    fun fromEpochDay(value: Long?): LocalDate? = value?.let(LocalDate::ofEpochDay)

    @TypeConverter
    fun toEpochDay(date: LocalDate?): Long? = date?.toEpochDay()
}
