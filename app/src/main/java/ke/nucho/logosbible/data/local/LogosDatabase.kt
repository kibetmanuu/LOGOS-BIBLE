package ke.nucho.logosbible.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [BookmarkEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LogosDatabase : RoomDatabase() {

    abstract fun bookmarkDao(): BookmarkDao

    companion object {
        @Volatile
        private var INSTANCE: LogosDatabase? = null

        fun getInstance(context: Context): LogosDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    LogosDatabase::class.java,
                    "logos_bible.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}