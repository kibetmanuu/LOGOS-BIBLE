package ke.nucho.logosbible.repository

import ke.nucho.logosbible.data.local.BookmarkDao
import ke.nucho.logosbible.data.local.BookmarkEntity
import ke.nucho.logosbible.data.remote.RetrofitClient
import ke.nucho.logosbible.data.remote.dto.*
import kotlinx.coroutines.flow.Flow

class BibleRepository(private val bookmarkDao: BookmarkDao) {

    private val api = RetrofitClient.apiService

    // ── Translations ──────────────────────────────────
    suspend fun getTranslations(): Result<List<BibleDto>> {
        return try {
            Result.success(api.getBibles().data)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Books ─────────────────────────────────────────
    suspend fun getBooks(bibleId: String): Result<List<BookDto>> {
        return try {
            Result.success(api.getBooks(bibleId).data)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Chapter ───────────────────────────────────────
    suspend fun getChapter(
        bibleId: String,
        chapterId: String
    ): Result<ChapterDto> {
        return try {
            Result.success(api.getChapter(bibleId, chapterId).data)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Search ────────────────────────────────────────
    suspend fun search(
        bibleId: String,
        query: String
    ): Result<List<SearchVerseDto>> {
        return try {
            Result.success(api.search(bibleId, query).data.verses)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Bookmarks ─────────────────────────────────────
    fun getAllBookmarks(): Flow<List<BookmarkEntity>> =
        bookmarkDao.getAllBookmarks()

    fun isBookmarked(verseId: String): Flow<Boolean> =
        bookmarkDao.isBookmarked(verseId)

    suspend fun addBookmark(bookmark: BookmarkEntity) =
        bookmarkDao.insertBookmark(bookmark)

    suspend fun removeBookmark(verseId: String) =
        bookmarkDao.deleteBookmarkById(verseId)
}