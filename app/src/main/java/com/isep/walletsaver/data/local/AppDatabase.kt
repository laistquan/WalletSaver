package com.isep.walletsaver.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.isep.walletsaver.data.local.dao.CommentDao
import com.isep.walletsaver.data.local.dao.DraftDao
import com.isep.walletsaver.data.local.dao.PostDao
import com.isep.walletsaver.data.local.dao.SyncQueueDao
import com.isep.walletsaver.data.local.dao.UserDao
import com.isep.walletsaver.data.local.entity.CommentEntity
import com.isep.walletsaver.data.local.entity.DraftEntity
import com.isep.walletsaver.data.local.entity.PendingSyncActionEntity
import com.isep.walletsaver.data.local.entity.PurchasePostEntity
import com.isep.walletsaver.data.local.entity.SyncStatus
import com.isep.walletsaver.data.local.entity.UserEntity
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class RoomConverters {
    @TypeConverter
    fun fromStringList(value: List<String>): String = Json.encodeToString(value)

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isBlank()) emptyList() else Json.decodeFromString(value)

    @TypeConverter
    fun fromSyncStatus(status: SyncStatus): String = status.name

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus = SyncStatus.valueOf(value)
}

@Database(
    entities = [
        UserEntity::class,
        PurchasePostEntity::class,
        CommentEntity::class,
        DraftEntity::class,
        PendingSyncActionEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun postDao(): PostDao
    abstract fun commentDao(): CommentDao
    abstract fun draftDao(): DraftDao
    abstract fun syncQueueDao(): SyncQueueDao
}
