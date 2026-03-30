package ke.nucho.logosbible.data.remote

import ke.nucho.logosbible.data.remote.dto.*
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface BibleApiService {

    // ── Get all available Bible translations ──────────
    @GET("bibles")
    suspend fun getBibles(
        @Query("language") language: String? = null
    ): BiblesResponse

    // ── Get all books for a Bible ─────────────────────
    @GET("bibles/{bibleId}/books")
    suspend fun getBooks(
        @Path("bibleId") bibleId: String
    ): BooksResponse

    // ── Get chapters for a book ───────────────────────
    @GET("bibles/{bibleId}/books/{bookId}/chapters")
    suspend fun getChapters(
        @Path("bibleId") bibleId: String,
        @Path("bookId")  bookId: String
    ): ChaptersResponse

    // ── Get a chapter's content ───────────────────────
    @GET("bibles/{bibleId}/chapters/{chapterId}")
    suspend fun getChapter(
        @Path("bibleId")   bibleId: String,
        @Path("chapterId") chapterId: String,      // e.g. "JHN.3"
        @Query("content-type")          contentType: String  = "text",
        @Query("include-notes")         notes: Boolean       = false,
        @Query("include-titles")        titles: Boolean      = false,
        @Query("include-chapter-numbers") chapterNums: Boolean = false,
        @Query("include-verse-numbers") verseNumbers: Boolean = true,
        @Query("include-verse-spans")   verseSpans: Boolean  = false
    ): ChapterResponse

    // ── Search verses ─────────────────────────────────
    @GET("bibles/{bibleId}/search")
    suspend fun search(
        @Path("bibleId") bibleId: String,
        @Query("query")  query: String,
        @Query("limit")  limit: Int = 20,
        @Query("sort")   sort: String = "relevance"
    ): SearchResponse
}