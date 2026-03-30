package ke.nucho.logosbible.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey
    val verseId: String,          // e.g. "JHN.3.16"
    val reference: String,        // e.g. "John 3:16"
    val text: String,
    val translationId: String,
    val translationName: String,
    val bookName: String,
    val chapter: Int,
    val verseNumber: Int,
    val timestamp: Long = System.currentTimeMillis()
)