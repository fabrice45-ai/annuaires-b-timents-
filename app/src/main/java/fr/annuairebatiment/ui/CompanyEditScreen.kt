package fr.annuairebatiment.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.annuairebatiment.data.CompanyWithDetails
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyEditScreen(companyId: Long?, viewModel: AnnuaireViewModel) {
    val existingFlow = remember(companyId) {
        companyId?.let { viewModel.observeCompany(it) } ?: flowOf<CompanyWithDetails?>(null)
    }
    val existing by existingFlow.collectAsState(initial = null)
    var form by remember(companyId, existing?.company?.id) {
        mutableStateOf(CompanyForm.from(existing?.company))
    }
    var deleteConfirmationVisible by remember { mutableStateOf(false) }

    BackHandler(onBack = viewModel::showList)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (companyId == null) "Nouvelle entreprise" else "Modifier l'entreprise")
                },
                navigationIcon = {
                    TextButton(onClick = viewModel::showList) { Text("Annuler") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FormField(
                value = form.name,
                onValueChange = { form = form.copy(name = it) },
                label = "Nom de l'entreprise *"
            )
            FormField(
                value = form.siren,
                onValueChange = { form = form.copy(siren = it) },
                label = "SIREN (9 chiffres)"
            )
            FormField(
                value = form.siret,
                onValueChange = { form = form.copy(siret = it) },
                label = "SIRET (14 chiffres)"
            )
            FormField(
                value = form.contactName,
                onValueChange = { form = form.copy(contactName = it) },
                label = "Contact"
            )
            FormField(
                value = form.email,
                onValueChange = { form = form.copy(email = it) },
                label = "E-mail"
            )
            FormField(
                value = form.phone,
                onValueChange = { form = form.copy(phone = it) },
                label = "Téléphone"
            )
            FormField(
                value = form.address,
                onValueChange = { form = form.copy(address = it) },
                label = "Adresse"
            )
            FormField(
                value = form.postalCode,
                onValueChange = { form = form.copy(postalCode = it) },
                label = "Code postal"
            )
            FormField(
                value = form.city,
                onValueChange = { form = form.copy(city = it) },
                label = "Ville"
            )
            FormField(
                value = form.department,
                onValueChange = { form = form.copy(department = it) },
                label = "Département"
            )
            FormField(
                value = form.activities,
                onValueChange = { form = form.copy(activities = it) },
                label = "Activités et corps de métier",
                singleLine = false,
                minLines = 3
            )
            FormField(
                value = form.source,
                onValueChange = { form = form.copy(source = it) },
                label = "Source des informations"
            )
            FormField(
                value = form.lastVerified,
                onValueChange = { form = form.copy(lastVerified = it) },
                label = "Dernière vérification",
                placeholder = "AAAA-MM-JJ"
            )
            Button(
                onClick = { viewModel.saveCompany(form, companyId) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enregistrer")
            }
            if (existing != null) {
                TextButton(
                    onClick = { deleteConfirmationVisible = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Supprimer l'entreprise",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (deleteConfirmationVisible) {
        val company = existing?.company
        if (company != null) {
            ConfirmDialog(
                title = "Supprimer l'entreprise",
                text = "Supprimer ${company.name} avec toutes ses qualifications et assurances ?",
                onConfirm = {
                    viewModel.deleteCompany(company)
                    deleteConfirmationVisible = false
                },
                onDismiss = { deleteConfirmationVisible = false }
            )
        }
    }
}
