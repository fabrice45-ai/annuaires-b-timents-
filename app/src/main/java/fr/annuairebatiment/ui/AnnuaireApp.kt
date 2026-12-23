package fr.annuairebatiment.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

@Composable
fun AnnuaireApp(viewModel: AnnuaireViewModel) {
    val screen by viewModel.screen.collectAsState()
    val message by viewModel.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        val currentMessage = message
        if (currentMessage != null) {
            viewModel.consumeMessage()
            snackbarHostState.showSnackbar(currentMessage)
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (val currentScreen = screen) {
                Screen.List -> CompanyListScreen(viewModel)
                Screen.PublicSearch -> PublicSearchScreen(viewModel)
                Screen.RgeSearch -> RgeSearchScreen(viewModel)
                is Screen.Detail -> CompanyDetailScreen(
                    companyId = currentScreen.companyId,
                    viewModel = viewModel
                )
                is Screen.Edit -> CompanyEditScreen(
                    companyId = currentScreen.companyId,
                    viewModel = viewModel
                )
            }
        }
    }
}
