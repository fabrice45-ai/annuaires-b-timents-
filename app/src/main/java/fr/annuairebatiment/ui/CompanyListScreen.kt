package fr.annuairebatiment.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.annuairebatiment.data.CompanyWithDetails
import fr.annuairebatiment.model.InsuranceFilter
import fr.annuairebatiment.model.QualificationFilter
import fr.annuairebatiment.util.overallExpiryStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyListScreen(viewModel: AnnuaireViewModel) {
    val companies by viewModel.companies.collectAsState()
    val filter by viewModel.filters.collectAsState()
    val context = LocalContext.current
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val content = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader()
                    ?.use { it.readText() }
                if (content == null) {
                    viewModel.showMessage("Impossible de lire le fichier sélectionné.")
                } else {
                    viewModel.importCsv(content)
                }
            } catch (error: Exception) {
                viewModel.showMessage("Lecture du fichier impossible : ${error.message}")
            }
        }
    }
    val insuranceOptions = remember {
        listOf(
            InsuranceFilter.ALL to "Toutes",
            InsuranceFilter.VALID to "Valide",
            InsuranceFilter.EXPIRING_SOON to "Expire bientôt",
            InsuranceFilter.EXPIRED to "Expirée",
            InsuranceFilter.UNKNOWN to "Non renseignée"
        )
    }
    val qualificationOptions = remember {
        listOf(
            QualificationFilter.ALL to "Toutes",
            QualificationFilter.WITH to "Présente",
            QualificationFilter.VALID to "Valide",
            QualificationFilter.EXPIRING_SOON to "Expire bientôt",
            QualificationFilter.EXPIRED to "Expirée"
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Annuaire Bâtiment") },
                actions = {
                    TextButton(
                        onClick = {
                            importLauncher.launch(
                                arrayOf(
                                    "text/csv",
                                    "text/comma-separated-values",
                                    "application/csv",
                                    "text/plain",
                                    "application/vnd.ms-excel"
                                )
                            )
                        }
                    ) {
                        Text("Importer CSV")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::openCreate) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedButton(
                    onClick = viewModel::openPublicSearch,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Rechercher dans l'Annuaire des Entreprises")
                }
            }
            item {
                OutlinedButton(
                    onClick = viewModel::openRgeSearch,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Importer des qualifications RGE (ADEME)")
                }
            }
            item {
                Column {
                    FormField(
                        value = filter.query,
                        onValueChange = { viewModel.updateFilters(filter.copy(query = it)) },
                        label = "Rechercher (nom, SIRET, ville, activité)"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        FormField(
                            value = filter.department,
                            onValueChange = {
                                viewModel.updateFilters(filter.copy(department = it))
                            },
                            label = "Département",
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        FormField(
                            value = filter.activity,
                            onValueChange = {
                                viewModel.updateFilters(filter.copy(activity = it))
                            },
                            label = "Activité",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        FilterDropdown(
                            label = "Assurance",
                            selectedLabel = insuranceOptions.first {
                                it.first == filter.insurance
                            }.second,
                            options = insuranceOptions,
                            onSelected = {
                                viewModel.updateFilters(filter.copy(insurance = it))
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        FilterDropdown(
                            label = "Qualification",
                            selectedLabel = qualificationOptions.first {
                                it.first == filter.qualification
                            }.second,
                            options = qualificationOptions,
                            onSelected = {
                                viewModel.updateFilters(filter.copy(qualification = it))
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            item {
                Text(
                    text = "${companies.size} résultat(s)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (companies.isEmpty()) {
                item {
                    Text(
                        text = "Aucune entreprise à afficher. Ajoutez une fiche avec le bouton + ou importez un fichier CSV.",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            }
            items(companies, key = { it.company.id }) { details ->
                CompanyCard(
                    details = details,
                    onClick = { viewModel.openDetail(details.company.id) }
                )
            }
        }
    }
}

@Composable
private fun CompanyCard(details: CompanyWithDetails, onClick: () -> Unit) {
    val company = details.company
    val location = listOf(company.postalCode, company.city, company.department)
        .filter { it.isNotBlank() }
        .joinToString(" ")
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = company.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatusChip(
                    status = overallExpiryStatus(details.insurances.map { it.expiryEpochDay }),
                    unknownLabel = "Assurance inconnue",
                    validLabel = "Assurance valide",
                    expiringLabel = "Assurance : échéance proche",
                    expiredLabel = "Assurance expirée"
                )
            }
            InfoRow("Localisation", location)
            InfoRow("Activités", company.activities)
            InfoRow("SIRET", company.siret)
            Text(
                text = "${details.qualifications.size} qualification(s) · ${details.insurances.size} assurance(s)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
