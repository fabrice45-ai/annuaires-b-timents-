package fr.annuairebatiment

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import fr.annuairebatiment.ui.AnnuaireApp
import fr.annuairebatiment.ui.AnnuaireTheme
import fr.annuairebatiment.ui.AnnuaireViewModel

class MainActivity : ComponentActivity() {
    private val annuaireViewModel by viewModels<AnnuaireViewModel> {
        AnnuaireViewModel.factory((application as AnnuaireApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AnnuaireTheme {
                AnnuaireApp(annuaireViewModel)
            }
        }
    }
}
