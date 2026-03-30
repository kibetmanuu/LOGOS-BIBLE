package ke.nucho.logosbible.data.model

data class Chapter(
    val id: String,
    val number: Int,
    val bookId: String,
    val verses: List<Verse> = emptyList()
)