package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.FoundItemDao
import com.example.data.dao.GrippedItemDao
import com.example.data.FoundItem
import com.example.data.model.GrippedItem

@Database(entities = [GrippedItem::class, FoundItem::class], version = 5, exportSchema = false)
abstract class ThriftDatabase : RoomDatabase() {
    abstract fun grippedItemDao(): GrippedItemDao
    abstract fun foundItemDao(): FoundItemDao

    companion object {
        @Volatile
        private var INSTANCE: ThriftDatabase? = null

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE found_items ADD COLUMN aiDescription TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        fun getDatabase(context: Context): ThriftDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ThriftDatabase::class.java,
                    "thrift_grip_db"
                )
                    .addMigrations(MIGRATION_4_5)
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
