package fr.annuairebatiment.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.annuairebatiment.data.PublicCompany

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicSearchScreen(viewModel: AnnuaireViewModel) {
    val state by viewModel.publicSearch.collectAsState()
    val busy = state.loading || state.importing

    BackHandler(onBack = viewModel::showList)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Annuaire des Entreprises") },
                navigationIcon = {
                    TextButton(onClick = viewModel::showList) { Text("Retour") }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Recherchez des entreprises publiques, puis cochez uniquement celles à importer. Les doublons SIREN ou SIRET seront ignorés sans modifier les fiches existantes.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            item {
                Text(
                    text = "Les critères saisis sont transmis à l'API publique Recherche d'entreprises. Aucune fiche locale n'est envoyée.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                FormField(
                    value = state.text,
                    onValueChange = viewModel::updatePublicSearchText,
                    label = "Nom, SIREN, SIRET ou adresse",
                    enabled = !busy
                )
            }
            item {
                FormField(
                    value = state.department,
                    onValueChange = viewModel::updatePublicSearchDepartment,
                    label = "Département (ex. 75, 2A, 971)",
                    enabled = !busy
                )
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = state.constructionOnly,
                        onCheckedChange = viewModel::updatePublicConstructionOnly,
                        enabled = !busy
                    )
                    Text("Limiter à la section Construction (F)")
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = state.activeOnly,
                        onCheckedChange = viewModel::updatePublicActiveOnly,
                        enabled = !busy
                    )
                    Text("Uniquement les entreprises actives")
                }
            }
            item {
                Button(
                    onClick = { viewModel.searchPublicCompanies() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !busy
                ) {
                    Text(if (state.loading) "Recherche…" else "Rechercher")
                }
            }
            if (state.loading || state.importing) {
                item {
                    Column {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text(
                            text = if (state.importing) "Import en cours…" else "Recherche en cours…",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
            if (state.searched && !state.loading) {
                item {
                    Text(
                        text = "${state.totalResults} résultat(s) · page ${state.page}/${state.totalPages}",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            if (state.searched && !state.loading && state.results.isEmpty()) {
                item { Text("Aucun résultat ne correspond à ces critères.") }
            }
            items(state.results, key = { it.siren }) { company ->
                PublicCompanyCard(
                    company = company,
                    selected = company.siren in state.selectedSirens,
                    enabled = !busy,
                    onToggle = { viewModel.togglePublicCompany(company.siren) }
                )
            }
            if (state.results.isNotEmpty()) {
                item {
                    Button(
                        onClick = viewModel::importSelectedPublicCompanies,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !busy && state.selectedSirens.isNotEmpty()
                    ) {
                        Text(
                            if (state.importing) {
                                "Import…"
                            } else {
                                "Importer la sélection (${state.selectedSirens.size})"
                            }
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = viewModel::previousPublicPage,
                            enabled = !busy && state.page > 1
                        ) {
                            Text("Précédente")
                        }
                        Text("Page ${state.page}")
                        OutlinedButton(
                            onClick = viewModel::nextPublicPage,
                            enabled = !busy && state.page < state.totalPages
                        ) {
                            Text("Suivante")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PublicCompanyCard(
    company: PublicCompany,
    selected: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onToggle)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = selected,
                onCheckedChange = { onToggle() },
                enabled = enabled
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = company.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                InfoRow("SIREN", company.siren)
                InfoRow("SIRET du siège", company.siret)
                InfoRow(
                    "Localisation",
                    listOf(company.postalCode, company.city, company.department)
                        .filter { it.isNotBlank() }
                        .joinToString(" ")
                )
                InfoRow(
                    "Activité",
                    listOf(company.activityCode, company.activityLabel)
                        .filter { it.isNotBlank() }
                        .joinToString(" · ")
                )
                InfoRow("Adresse du siège", company.address)
            }
        }
    }
}
