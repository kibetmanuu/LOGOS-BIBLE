package ke.nucho.logosbible.data.model

data class Translation(
    val id: String,
    val name: String,
    val abbreviation: String,
    val language: String,
    val description: String = ""
)

object DefaultTranslations {
    val list = listOf(

        // ── English ──────────────────────────────────────────────────────────
        Translation("de4e12af7f28f599-02", "King James Version",              "KJV",  "English"),
        Translation("01b29f4b342acc35-01", "World English Bible",             "WEB",  "English"),
        Translation("06125adad2d5898a-01", "American Standard Version",       "ASV",  "English"),
        Translation("55212e3cf5d04d49-01", "Berean Study Bible",              "BSB",  "English"),
        Translation("9879dbb7cfe39e4d-01", "Young's Literal Translation",     "YLT",  "English"),
        Translation("e2651c7d8abe9a28-01", "Darby Translation",               "DARBY","English"),
        Translation("7142879509583d59-01", "Webster's Bible",                 "WBT",  "English"),
        Translation("f72b840c855f362c-02", "New Heart English Bible",         "NHEB", "English"),

        // ── Español (Spanish) ────────────────────────────────────────────────
        Translation("c315fa9f71d4af3a-01", "Reina Valera 1909",              "RV09", "Español"),
        Translation("592420522e16049f-01", "Reina Valera 1960",              "RV60", "Español"),
        Translation("b8f2b8a7f8c4e2d1-01", "Nueva Biblia Latinoamericana",   "NBL",  "Español"),

        // ── Français (French) ────────────────────────────────────────────────
        Translation("b32b9d1b64b4ef29-01", "Louis Segond 1910",              "LSG",  "Français"),
        Translation("a7c2e1f0b3d4e5f6-01", "Ostervald 1886",                 "OST",  "Français"),

        // ── Deutsch (German) ─────────────────────────────────────────────────
        Translation("d36e0b8a6d5b4c33-01", "Luther Bibel 1912",              "LUT",  "Deutsch"),
        Translation("c2a1b3d4e5f6a7b8-01", "Elberfelder Bibel 1905",         "ELB",  "Deutsch"),

        // ── Português (Portuguese) ───────────────────────────────────────────
        Translation("a1b2c3d4e5f6a7b8-01", "João Ferreira de Almeida",       "JFA",  "Português"),
        Translation("b2c3d4e5f6a7b8c9-01", "Almeida Revisada Imprensa Bíblica","ARIB","Português"),

        // ── Kiswahili ────────────────────────────────────────────────────────
        Translation("c3d4e5f6a7b8c9d0-01", "Swahili Union Version",          "SUV",  "Kiswahili"),

        // ── Italiano (Italian) ───────────────────────────────────────────────
        Translation("d4e5f6a7b8c9d0e1-01", "Giovanni Diodati 1649",          "DIV",  "Italiano"),

        // ── Nederlands (Dutch) ───────────────────────────────────────────────
        Translation("e5f6a7b8c9d0e1f2-01", "Staten Vertaling",               "STV",  "Nederlands"),

        // ── Русский (Russian) ────────────────────────────────────────────────
        Translation("f6a7b8c9d0e1f2a3-01", "Synodal Translation",            "RUSV", "Русский"),

        // ── 中文 (Chinese) ───────────────────────────────────────────────────
        Translation("a7b8c9d0e1f2a3b4-01", "Chinese Union Version",          "CUV",  "中文"),

        // ── 한국어 (Korean) ──────────────────────────────────────────────────
        Translation("b8c9d0e1f2a3b4c5-01", "Korean Revised Version",         "KRV",  "한국어"),

        // ── Română (Romanian) ────────────────────────────────────────────────
        Translation("c9d0e1f2a3b4c5d6-01", "Cornilescu 1924",                "COR",  "Română"),
    )

    // Helper: group by language for UI display
    fun groupedByLanguage(): Map<String, List<Translation>> =
        list.groupBy { it.language }

    // Helper: filter by language
    fun forLanguage(language: String): List<Translation> =
        list.filter { it.language == language }

    // Helper: find by abbreviation
    fun findByAbbreviation(abbr: String): Translation? =
        list.find { it.abbreviation.equals(abbr, ignoreCase = true) }
}