package com.syncsphere.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.syncsphere.app.data.local.converter.Converters
import com.syncsphere.app.data.local.dao.InspectionRecordDao
import com.syncsphere.app.data.local.dao.SyncLogDao
import com.syncsphere.app.data.local.entity.InspectionRecordEntity
import com.syncsphere.app.data.local.entity.SyncLogEntity

@Database(
    entities = [InspectionRecordEntity::class, SyncLogEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SyncSphereDatabase : RoomDatabase() {

    abstract fun inspectionRecordDao(): InspectionRecordDao
    abstract fun syncLogDao(): SyncLogDao

    companion object {
        @Volatile
        private var INSTANCE: SyncSphereDatabase? = null

        fun getDatabase(context: Context): SyncSphereDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SyncSphereDatabase::class.java,
                    "syncsphere_database"
                )
                .fallbackToDestructiveMigration()
                .fallbackToDestructiveMigrationOnDowngrade()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
