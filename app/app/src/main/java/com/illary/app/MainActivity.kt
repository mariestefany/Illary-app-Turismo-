package com.illary.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.illary.app.prototipo.ui.navigation.IllariApp
import com.illary.app.prototipo.ui.theme.IllariTheme

// Sin @AndroidEntryPoint: la interfaz de demo no usa Hilt.
// Cuando conectes los ViewModels con hiltViewModel(), vuelve a ponerlo.
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            IllariTheme {
                IllariApp()
            }
        }
    }
}