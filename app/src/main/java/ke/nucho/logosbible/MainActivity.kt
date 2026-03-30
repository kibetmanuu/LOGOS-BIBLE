package ke.nucho.logosbible

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import ke.nucho.logosbible.data.local.LogosDatabase
import ke.nucho.logosbible.data.model.DefaultTranslations
import ke.nucho.logosbible.data.model.Translation
import ke.nucho.logosbible.repository.BibleRepository
import ke.nucho.logosbible.ui.navigation.LogosNavHost
import ke.nucho.logosbible.ui.theme.LogosBibleTheme
import ke.nucho.logosbible.ui.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db         = LogosDatabase.getInstance(applicationContext)
        val repository = BibleRepository(db.bookmarkDao())
        val factory    = ViewModelFactory(repository)

        setContent {
            var isDarkMode           by remember { mutableStateOf(true) }
            var selectedTranslation  by remember {
                mutableStateOf<Translation>(DefaultTranslations.list.first())
            }
            // ✅ Font size state — shared across all screens
            var fontSize by remember { mutableFloatStateOf(18f) }

            LogosBibleTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color    = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    LogosNavHost(
                        navController       = navController,
                        factory             = factory,
                        selectedTranslation = selectedTranslation,
                        onTranslationChange = { selectedTranslation = it },
                        isDarkMode          = isDarkMode,
                        onToggleDarkMode    = { isDarkMode = !isDarkMode },
                        fontSize            = fontSize,
                        onFontSizeChange    = { fontSize = it }
                    )
                }
            }
        }
    }
}