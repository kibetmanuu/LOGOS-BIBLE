package ke.nucho.logosbible.data.remote.dto

import com.google.gson.annotations.SerializedName

// ── Bibles list ───────────────────────────────────────
data class BiblesResponse(
    @SerializedName("data") val data: List<BibleDto>
)

data class BibleDto(
    @SerializedName("id")           val id: String,
    @SerializedName("name")         val name: String,
    @SerializedName("nameLocal")    val nameLocal: String = "",
    @SerializedName("abbreviation") val abbreviation: String = "",
    @SerializedName("language")     val language: LanguageDto = LanguageDto(),
    @SerializedName("description")  val description: String = ""
)

data class LanguageDto(
    @SerializedName("id")        val id: String = "",
    @SerializedName("name")      val name: String = "",
    @SerializedName("nameLocal") val nameLocal: String = ""
)

// ── Books list ────────────────────────────────────────
data class BooksResponse(
    @SerializedName("data") val data: List<BookDto>
)

data class BookDto(
    @SerializedName("id")           val id: String,
    @SerializedName("name")         val name: String,
    @SerializedName("nameLong")     val nameLong: String = "",
    @SerializedName("abbreviation") val abbreviation: String = ""
)

// ── Chapters list ─────────────────────────────────────
data class ChaptersResponse(
    @SerializedName("data") val data: List<ChapterSummaryDto>
)

data class ChapterSummaryDto(
    @SerializedName("id")        val id: String,      // e.g. "JHN.3"
    @SerializedName("bookId")    val bookId: String,
    @SerializedName("number")    val number: String,  // "1", "2", etc.
    @SerializedName("reference") val reference: String = ""
)

// ── Chapter content ───────────────────────────────────
data class ChapterResponse(
    @SerializedName("data") val data: ChapterDto
)

data class ChapterDto(
    @SerializedName("id")        val id: String,
    @SerializedName("bookId")    val bookId: String = "",
    @SerializedName("number")    val number: String = "",
    @SerializedName("reference") val reference: String = "",
    @SerializedName("content")   val content: String = "",
    @SerializedName("copyright") val copyright: String = ""
)

// ── Search results ────────────────────────────────────
data class SearchResponse(
    @SerializedName("data") val data: SearchResultDto
)

data class SearchResultDto(
    @SerializedName("query")       val query: String = "",
    @SerializedName("total")       val total: Int = 0,
    @SerializedName("verses")      val verses: List<SearchVerseDto> = emptyList(),
    @SerializedName("passages")    val passages: List<SearchVerseDto> = emptyList()
)

data class SearchVerseDto(
    @SerializedName("id")        val id: String,
    @SerializedName("reference") val reference: String,
    @SerializedName("text")      val text: String = ""
)