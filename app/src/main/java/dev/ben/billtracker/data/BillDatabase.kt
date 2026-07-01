package dev.ben.billtracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [Bill::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class BillDatabase : RoomDatabase() {

    abstract fun billDao(): BillDao

    companion object {
        @Volatile private var INSTANCE: BillDatabase? = null

        /** Process-wide singleton; safe to call from anywhere. */
        fun getInstance(context: Context): BillDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BillDatabase::class.java,
                    "bill_tracker.db"
                ).build().also { INSTANCE = it }
            }
    }
}
