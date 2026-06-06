package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        MenuItemEntity::class,
        ReservationEntity::class,
        ContactMessageEntity::class,
        UserReviewEntity::class,
        OrderEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class RotliDatabase : RoomDatabase() {
    abstract fun rotliDao(): RotliDao

    companion object {
        @Volatile
        private var INSTANCE: RotliDatabase? = null

        fun getDatabase(context: Context): RotliDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RotliDatabase::class.java,
                    "rotli_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
