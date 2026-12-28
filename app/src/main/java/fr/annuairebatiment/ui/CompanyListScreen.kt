package fr.annuairebatiment.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.annuairebatiment.data.CompanyWithDetails
import fr.annuairebatiment.model.InsuranceFilter
import fr.annuairebatiment.model.QualificationFilter
import fr.annuairebatiment.util.overallExpiryStatus

@Composable
fun CompanyListScreen(viewModel: AnnuaireViewModel) {
    WarmHomeTheme {
        CompanyListContent(viewModel)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompanyListContent(viewModel: AnnuaireViewModel) {
    val pageState by viewModel.companyPage.collectAsState()
    val companies = pageState.items
    val filter by viewModel.filters.collectAsState()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var query by rememberSaveable(filter.query) { mutableStateOf(filter.query) }
    var advancedVisible by rememberSaveable { mutableStateOf(false) }
    var helpVisible by rememberSaveable { mutableStateOf(false) }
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
    val csvMimeTypes = remember {
        arrayOf(
            "text/csv",
            "text/comma-separated-values",
            "application/csv",
            "text/plain",
            "application/vnd.ms-excel"
        )
    }
    val insuranceOptions = remember {
        listOf(
            InsuranceFilter.ALL to "Toutes",
            InsuranceFilter.VALID to "À jour",
            InsuranceFilter.EXPIRING_SOON to "Échéance proche",
            InsuranceFilter.EXPIRED to "Expirée",
            InsuranceFilter.UNKNOWN to "Non renseignée"
        )
    }
    val qualificationOptions = remember {
        listOf(
            QualificationFilter.ALL to "Tous",
            QualificationFilter.WITH to "Présent",
            QualificationFilter.VALID to "À jour",
            QualificationFilter.EXPIRING_SOON to "Échéance proche",
            QualificationFilter.EXPIRED to "Expiré"
        )
    }
    val submitSearch: () -> Unit = {
        viewModel.updateFilters(filter.copy(query = query))
        focusManager.clearFocus()
    }

    Scaffold(
        containerColor = WarmColors.Background,
        contentColor = WarmColors.Ink,
        floatingActionButton = {
            FloatingActionButton(
                onClick = viewModel::openCreate,
                modifier = Modifier.semantics {
                    contentDescription = "Ajouter une entreprise"
                },
                containerColor = WarmColors.Terracotta,
                contentColor = WarmColors.White
            ) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 20.dp,
                end = 16.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HomeIcon(
                        kind = HomeIconKind.HOUSE,
                        modifier = Modifier.size(46.dp),
                        tint = WarmColors.Terracotta
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Annuaire Bâtiment",
                        style = MaterialTheme.typography.headlineSmall,
                        color = WarmColors.Ink
                    )
                }
            }
            item {
                Column {
                    Text(
                        text = "Bonjour !",
                        style = MaterialTheme.typography.bodyLarge,
                        color = WarmColors.Muted
                    )
                    Text(
                        text = "Trouvez un professionnel\nde confiance",
                        style = MaterialTheme.typography.headlineLarge,
                        color = WarmColors.Ink
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Des informations simples pour préparer vos travaux en toute sérénité.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = WarmColors.Muted
                    )
                }
            }
            item {
                WarmCard {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nom, SIRET ou code postal") },
                        leadingIcon = {
                            HomeIcon(
                                kind = HomeIconKind.SEARCH,
                                modifier = Modifier.size(24.dp),
                                tint = WarmColors.Terracotta
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { submitSearch() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = WarmColors.Terracotta,
                            unfocusedBorderColor = WarmColors.Line,
                            focusedContainerColor = WarmColors.Paper,
                            unfocusedContainerColor = WarmColors.Paper,
                            focusedLabelColor = WarmColors.Terracotta,
                            unfocusedLabelColor = WarmColors.Muted,
                            cursorColor = WarmColors.Terracotta
                        )
                    )
                    TextButton(
                        onClick = { advancedVisible = !advancedVisible },
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(if (advancedVisible) "Masquer les filtres" else "Recherche avancée")
                    }
                    Button(
                        onClick = submitSearch,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WarmColors.Terracotta,
                            contentColor = WarmColors.White
                        )
                    ) {
                        Text("Rechercher", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
            if (advancedVisible) {
                item {
                    WarmCard {
                        Text(
                            text = "Filtres détaillés",
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmColors.Ink
                        )
                        Spacer(modifier = Modifier.height(12.dp))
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
                                label = "Label",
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
            }
            item {
                Text(
                    text = "Vos raccourcis",
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmColors.Ink
                )
            }
            item {
                Row(
                    modifier = Modifier.height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HomeShortcut(
                        kind = HomeIconKind.SEARCH,
                        title = "Annuaire public",
                        subtitle = "Rechercher en ligne",
                        onClick = viewModel::openPublicSearch,
                        modifier = Modifier.weight(1f)
                    )
                    HomeShortcut(
                        kind = HomeIconKind.SHIELD,
                        title = "Labels RGE",
                        subtitle = "Importer depuis l’ADEME",
                        onClick = viewModel::openRgeSearch,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HomeShortcut(
                        kind = HomeIconKind.FOLDER,
                        title = "Import CSV",
                        subtitle = "Ajouter un fichier",
                        onClick = { importLauncher.launch(csvMimeTypes) },
                        modifier = Modifier.weight(1f)
                    )
                    HomeShortcut(
                        kind = HomeIconKind.HELP,
                        title = "Aide",
                        subtitle = "Comprendre les labels",
                        onClick = { helpVisible = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Vos entreprises",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmColors.Ink
                    )
                    Text(
                        text = when {
                            pageState.loading -> "Chargement…"
                            pageState.page == 0 && !pageState.hasMore -> "${companies.size} résultat(s)"
                            else -> "${companies.size} affichée(s) · page ${pageState.page + 1}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmColors.Muted
                    )
                }
            }
            if (pageState.loading) {
                item {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
            if (!pageState.loading && companies.isEmpty()) {
                item {
                    EmptyHomeCard(onPublicSearch = viewModel::openPublicSearch)
                }
            }
            items(companies, key = { it.company.id }) { details ->
                CompanyCard(
                    details = details,
                    onClick = { viewModel.openDetail(details.company.id) }
                )
            }
            if (pageState.page > 0 || pageState.hasMore) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = viewModel::previousCompaniesPage,
                            enabled = !pageState.loading && pageState.page > 0
                        ) {
                            Text("Précédente")
                        }
                        Text(
                            text = "Page ${pageState.page + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmColors.Ink
                        )
                        Button(
                            onClick = viewModel::nextCompaniesPage,
                            enabled = !pageState.loading && pageState.hasMore,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarmColors.Terracotta,
                                contentColor = WarmColors.White
                            )
                        ) {
                            Text("Suivante")
                        }
                    }
                }
            }
        }
    }

    if (helpVisible) {
        AlertDialog(
            onDismissRequest = { helpVisible = false },
            title = { Text("Comprendre les labels") },
            text = {
                Column {
                    Text("RGE : un label pour certains travaux de rénovation énergétique. Il ne remplace pas une assurance.")
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Assurance décennale : vérifiez la date et le justificatif auprès de l’assureur.")
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("« À jour » indique seulement que la date n’est pas dépassée.")
                }
            },
            confirmButton = {
                TextButton(onClick = { helpVisible = false }) {
                    Text("Compris")
                }
            }
        )
    }
}

@Composable
private fun HomeShortcut(
    kind: HomeIconKind,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    WarmCard(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick)
    ) {
        HomeIcon(
            kind = kind,
            modifier = Modifier.size(40.dp),
            tint = WarmColors.Terracotta
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = WarmColors.Ink
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = WarmColors.Muted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EmptyHomeCard(onPublicSearch: () -> Unit) {
    WarmCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HomeIcon(
                kind = HomeIconKind.HOUSE,
                modifier = Modifier.size(64.dp),
                tint = WarmColors.Terracotta
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Aucune entreprise à afficher",
                style = MaterialTheme.typography.titleMedium,
                color = WarmColors.Ink,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Ajoutez une fiche avec le bouton + ou lancez une recherche en ligne.",
                style = MaterialTheme.typography.bodyMedium,
                color = WarmColors.Muted,
                textAlign = TextAlign.Center
            )
            TextButton(onClick = onPublicSearch) {
                Text("Rechercher en ligne")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompanyCard(details: CompanyWithDetails, onClick: () -> Unit) {
    val company = details.company
    val location = listOf(company.postalCode, company.city, company.department)
        .filter { it.isNotBlank() }
        .joinToString(" ")
    val qualificationStatus = overallExpiryStatus(
        details.qualifications.map { it.expiryEpochDay }
    )
    val rgeOnly = details.qualifications.isNotEmpty() && details.qualifications.all {
        it.organism.contains("RGE", ignoreCase = true)
    }
    val insuranceStatus = overallExpiryStatus(
        details.insurances.map { it.expiryEpochDay }
    )
    WarmCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CompanyAvatar(name = company.name)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = company.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmColors.Ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (location.isNotBlank()) {
                    Text(
                        text = location,
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmColors.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (company.activities.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = company.activities,
                style = MaterialTheme.typography.bodyMedium,
                color = WarmColors.Ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (details.qualifications.isNotEmpty()) {
                HomeStatusChip(
                    status = qualificationStatus,
                    label = homeQualificationLabel(qualificationStatus, rgeOnly)
                )
            }
            HomeStatusChip(
                status = insuranceStatus,
                label = homeInsuranceLabel(insuranceStatus)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${qualificationCountLabel(details.qualifications.size)} · " +
                    insuranceCountLabel(details.insurances.size),
                style = MaterialTheme.typography.labelMedium,
                color = WarmColors.Muted,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Voir la fiche →",
                style = MaterialTheme.typography.labelLarge,
                color = WarmColors.Terracotta
            )
        }
    }
}
