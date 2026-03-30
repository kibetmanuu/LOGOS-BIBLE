package ke.nucho.logosbible.ui.state

import ke.nucho.logosbible.data.model.DefaultTranslations
import ke.nucho.logosbible.data.model.Translation

data class AppState(
    val selectedTranslation: Translation = DefaultTranslations.list.first(),
    val isDarkMode: Boolean = true,
    val fontSize: Float = 18f
)