package com.altron.player.core.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.altron.player.core.model.Playlist
import com.altron.player.core.model.VideoItem

@Database(
    entities = [Playlist::class, VideoItem::class],
    version = 1,
    exportSchema = false
)
abstract class AltronDatabase : RoomDatabase() {

    abstract fun playlistDao(): PlaylistDao

    companion object {
        @Volatile
        private var INSTANCE: AltronDatabase? = null

        fun getDatabase(context: Context): AltronDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AltronDatabase::class.java,
                    "altron_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
