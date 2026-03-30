package ke.nucho.logosbible.data.model

data class BibleBook(
    val id: String,
    val name: String,
    val nameLong: String,
    val abbreviation: String,
    val testament: Testament,
    val chapters: Int
)

enum class Testament { OLD, NEW }