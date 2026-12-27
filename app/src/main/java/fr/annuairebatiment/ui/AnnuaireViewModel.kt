package fr.annuairebatiment.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import fr.annuairebatiment.data.AnnuaireEntreprisesApi
import fr.annuairebatiment.data.AnnuaireRepository
import fr.annuairebatiment.data.CompanyEntity
import fr.annuairebatiment.data.CompanyWithDetails
import fr.annuairebatiment.data.CsvImporter
import fr.annuairebatiment.data.InsuranceEntity
import fr.annuairebatiment.data.PublicCompany
import fr.annuairebatiment.data.PublicCompanyQuery
import fr.annuairebatiment.data.RgeApi
import fr.annuairebatiment.data.RgeDepartmentImporter
import fr.annuairebatiment.data.RgeDepartmentResult
import fr.annuairebatiment.data.RgePage
import fr.annuairebatiment.data.RgeQualification
import fr.annuairebatiment.data.RgeQuery
import fr.annuairebatiment.data.QualificationEntity
import fr.annuairebatiment.model.CompanyFilter
import fr.annuairebatiment.util.isValidIsoDate
import fr.annuairebatiment.util.parseIsoDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed interface Screen {
    data object List : Screen
    data object PublicSearch : Screen
    data object RgeSearch : Screen
    data class Detail(val companyId: Long) : Screen
    data class Edit(val companyId: Long?) : Screen
}

data class PublicSearchState(
    val text: String = "",
    val department: String = "",
    val constructionOnly: Boolean = true,
    val activeOnly: Boolean = true,
    val loading: Boolean = false,
    val importing: Boolean = false,
    val searched: Boolean = false,
    val results: List<PublicCompany> = emptyList(),
    val selectedSirens: Set<String> = emptySet(),
    val page: Int = 1,
    val totalPages: Int = 1,
    val totalResults: Int = 0
)

data class RgeSearchState(
    val text: String = "",
    val siret: String = "",
    val location: String = "",
    val loading: Boolean = false,
    val importing: Boolean = false,
    val searched: Boolean = false,
    val results: List<RgeQualification> = emptyList(),
    val selectedIds: Set<String> = emptySet(),
    val total: Int = 0,
    val nextUrl: String? = null,
    val page: Int = 1
)

data class RgeDepartmentState(
    val location: String = "",
    val loading: Boolean = false,
    val importing: Boolean = false,
    val pendingTotal: Int? = null,
    val processed: Int = 0,
    val total: Int = 0,
    val result: RgeDepartmentResult? = null
)

data class CompanyPageState(
    val items: List<CompanyWithDetails> = emptyList(),
    val page: Int = 0,
    val hasMore: Boolean = false,
    val loading: Boolean = true
)

internal fun companyPageState(
    items: List<CompanyWithDetails>,
    page: Int,
    pageSize: Int
): CompanyPageState {
    require(pageSize > 0) { "La taille de page doit être positive." }
    return CompanyPageState(
        items = items.take(pageSize),
        page = page,
        hasMore = items.size > pageSize,
        loading = false
    )
}

class AnnuaireViewModel(
    private val repository: AnnuaireRepository,
    private val publicApi: AnnuaireEntreprisesApi,
    private val rgeApi: RgeApi
) : ViewModel() {
    private val sirenRegex = Regex("\\d{9}")
    private val siretRegex = Regex("\\d{14}")
    private val mutableFilters = MutableStateFlow(CompanyFilter())
    private val mutableScreen = MutableStateFlow<Screen>(Screen.List)
    private val mutableMessage = MutableStateFlow<String?>(null)
    private val mutablePublicSearch = MutableStateFlow(PublicSearchState())
    private val mutableRgeSearch = MutableStateFlow(RgeSearchState())
    private val mutableRgeDepartment = MutableStateFlow(RgeDepartmentState())
    private val departmentImporter = RgeDepartmentImporter(rgeApi, repository)
    private var pendingDepartmentPage: RgePage? = null
    private var departmentJob: Job? = null

    val filters: StateFlow<CompanyFilter> = mutableFilters.asStateFlow()
    val screen: StateFlow<Screen> = mutableScreen.asStateFlow()
    val message: StateFlow<String?> = mutableMessage.asStateFlow()
    val publicSearch: StateFlow<PublicSearchState> = mutablePublicSearch.asStateFlow()
    val rgeSearch: StateFlow<RgeSearchState> = mutableRgeSearch.asStateFlow()
    val rgeDepartment: StateFlow<RgeDepartmentState> = mutableRgeDepartment.asStateFlow()
    private val mutableCompanyPageRequest = MutableStateFlow(0)
    val companyPage: StateFlow<CompanyPageState> = combine(
        mutableCompanyPageRequest,
        mutableFilters
    ) { page, filter -> page to filter }
        .flatMapLatest { (page, filter) ->
            repository.observeCompaniesPage(filter, page, COMPANY_PAGE_SIZE)
                .map { items -> companyPageState(items, page, COMPANY_PAGE_SIZE) }
                .onStart { emit(CompanyPageState(page = page, loading = true)) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CompanyPageState()
        )

    fun updateFilters(filter: CompanyFilter) {
        mutableFilters.value = filter
        mutableCompanyPageRequest.value = 0
    }

    fun nextCompaniesPage() {
        val state = companyPage.value
        if (!state.loading && state.hasMore) {
            mutableCompanyPageRequest.update { it + 1 }
        }
    }

    fun previousCompaniesPage() {
        val state = companyPage.value
        if (!state.loading && state.page > 0) {
            mutableCompanyPageRequest.update { it - 1 }
        }
    }

    fun showList() {
        mutableScreen.value = Screen.List
    }

    fun openPublicSearch() {
        mutableScreen.value = Screen.PublicSearch
    }

    fun openRgeSearch() {
        mutableScreen.value = Screen.RgeSearch
    }

    fun openDetail(companyId: Long) {
        mutableScreen.value = Screen.Detail(companyId)
    }

    fun openCreate() {
        mutableScreen.value = Screen.Edit(null)
    }

    fun openEdit(companyId: Long) {
        mutableScreen.value = Screen.Edit(companyId)
    }

    fun observeCompany(companyId: Long): Flow<CompanyWithDetails?> =
        repository.observeCompany(companyId)

    fun showMessage(message: String) {
        mutableMessage.value = message
    }

    fun consumeMessage() {
        mutableMessage.value = null
    }

    fun saveCompany(form: CompanyForm, existingId: Long?) {
        val error = validateCompany(form)
        if (error != null) {
            mutableMessage.value = error
            return
        }
        viewModelScope.launch {
            try {
                val siret = form.siret.replace(" ", "")
                if (repository.siretExists(siret, existingId ?: 0L)) {
                    mutableMessage.value = "Une entreprise avec ce SIRET existe déjà."
                    return@launch
                }
                val company = CompanyEntity(
                    id = existingId ?: 0L,
                    name = form.name.trim(),
                    siren = form.siren.replace(" ", ""),
                    siret = siret,
                    contactName = form.contactName.trim(),
                    email = form.email.trim(),
                    phone = form.phone.trim(),
                    address = form.address.trim(),
                    postalCode = form.postalCode.trim(),
                    city = form.city.trim(),
                    department = form.department.trim(),
                    activities = form.activities.trim(),
                    source = form.source.trim(),
                    lastVerifiedEpochDay = parseIsoDate(form.lastVerified)?.toEpochDay(),
                    updatedAtEpochDay = LocalDate.now().toEpochDay()
                )
                repository.saveCompany(company)
                mutableMessage.value = if (existingId == null) {
                    "Entreprise ajoutée."
                } else {
                    "Entreprise mise à jour."
                }
                mutableScreen.value = Screen.List
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                reportError("Enregistrement impossible", error)
            }
        }
    }

    fun deleteCompany(company: CompanyEntity) {
        viewModelScope.launch {
            try {
                repository.deleteCompany(company)
                mutableMessage.value = "Entreprise supprimée."
                mutableScreen.value = Screen.List
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                reportError("Suppression impossible", error)
            }
        }
    }

    fun saveQualification(companyId: Long, form: QualificationForm, existingId: Long?) {
        val error = when {
            form.organism.isBlank() -> "L'organisme de qualification est obligatoire."
            !isValidIsoDate(form.expiry) -> "La date d'expiration de la qualification est invalide."
            !isValidIsoDate(form.lastVerified) -> "La date de vérification de la qualification est invalide."
            else -> null
        }
        if (error != null) {
            mutableMessage.value = error
            return
        }
        viewModelScope.launch {
            try {
                repository.saveQualification(
                    QualificationEntity(
                        id = existingId ?: 0L,
                        companyId = companyId,
                        organism = form.organism.trim(),
                        reference = form.reference.trim(),
                        specialty = form.specialty.trim(),
                        expiryEpochDay = parseIsoDate(form.expiry)?.toEpochDay(),
                        source = form.source.trim(),
                        lastVerifiedEpochDay = parseIsoDate(form.lastVerified)?.toEpochDay()
                    )
                )
                mutableMessage.value = "Qualification enregistrée."
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                reportError("Enregistrement impossible", error)
            }
        }
    }

    fun deleteQualification(qualification: QualificationEntity) {
        viewModelScope.launch {
            try {
                repository.deleteQualification(qualification)
                mutableMessage.value = "Qualification supprimée."
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                reportError("Suppression impossible", error)
            }
        }
    }

    fun saveInsurance(companyId: Long, form: InsuranceForm, existingId: Long?) {
        val error = when {
            form.insurer.isBlank() -> "L'assureur est obligatoire."
            !isValidIsoDate(form.expiry) -> "La date d'expiration de l'assurance est invalide."
            !isValidIsoDate(form.lastVerified) -> "La date de vérification de l'assurance est invalide."
            else -> null
        }
        if (error != null) {
            mutableMessage.value = error
            return
        }
        viewModelScope.launch {
            try {
                repository.saveInsurance(
                    InsuranceEntity(
                        id = existingId ?: 0L,
                        companyId = companyId,
                        insurer = form.insurer.trim(),
                        contractReference = form.contractReference.trim(),
                        guarantees = form.guarantees.trim(),
                        expiryEpochDay = parseIsoDate(form.expiry)?.toEpochDay(),
                        source = form.source.trim(),
                        lastVerifiedEpochDay = parseIsoDate(form.lastVerified)?.toEpochDay(),
                        documentAvailable = form.documentAvailable
                    )
                )
                mutableMessage.value = "Assurance enregistrée."
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                reportError("Enregistrement impossible", error)
            }
        }
    }

    fun deleteInsurance(insurance: InsuranceEntity) {
        viewModelScope.launch {
            try {
                repository.deleteInsurance(insurance)
                mutableMessage.value = "Assurance supprimée."
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                reportError("Suppression impossible", error)
            }
        }
    }

    fun importCsv(content: String) {
        viewModelScope.launch {
            try {
                val rows = CsvImporter.parse(content)
                repository.import(rows)
                mutableMessage.value = if (rows.size > 1) {
                    "${rows.size} entreprises importées."
                } else {
                    "${rows.size} entreprise importée."
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: IllegalArgumentException) {
                mutableMessage.value = error.message ?: "Le fichier CSV est invalide."
            } catch (error: Exception) {
                reportError("Import impossible", error)
            }
        }
    }

    fun updatePublicSearchText(text: String) {
        mutablePublicSearch.update { it.copy(text = text) }
    }

    fun updatePublicSearchDepartment(department: String) {
        mutablePublicSearch.update { it.copy(department = department) }
    }

    fun updatePublicConstructionOnly(constructionOnly: Boolean) {
        mutablePublicSearch.update { it.copy(constructionOnly = constructionOnly) }
    }

    fun updatePublicActiveOnly(activeOnly: Boolean) {
        mutablePublicSearch.update { it.copy(activeOnly = activeOnly) }
    }

    fun searchPublicCompanies(page: Int = 1) {
        val current = mutablePublicSearch.value
        if (current.loading || current.importing) return
        val query = PublicCompanyQuery(
            text = current.text,
            department = current.department,
            constructionOnly = current.constructionOnly,
            activeOnly = current.activeOnly,
            page = page
        )
        try {
            query.toUrl(AnnuaireEntreprisesApi.DEFAULT_ENDPOINT)
        } catch (error: IllegalArgumentException) {
            mutableMessage.value = error.message ?: "Les critères de recherche sont invalides."
            return
        }
        mutablePublicSearch.value = current.copy(loading = true, searched = true, page = page)
        viewModelScope.launch {
            try {
                val result = publicApi.search(query)
                mutablePublicSearch.update {
                    it.copy(
                        loading = false,
                        searched = true,
                        results = result.results,
                        selectedSirens = emptySet(),
                        page = result.page,
                        totalPages = result.totalPages,
                        totalResults = result.totalResults
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutablePublicSearch.update { it.copy(loading = false) }
                reportError("Recherche impossible", error)
            }
        }
    }

    fun togglePublicCompany(siren: String) {
        mutablePublicSearch.update { state ->
            val selected = state.selectedSirens.toMutableSet()
            if (!selected.add(siren)) selected.remove(siren)
            state.copy(selectedSirens = selected)
        }
    }

    fun previousPublicPage() {
        val state = mutablePublicSearch.value
        if (state.page > 1) searchPublicCompanies(state.page - 1)
    }

    fun nextPublicPage() {
        val state = mutablePublicSearch.value
        if (state.page < state.totalPages) searchPublicCompanies(state.page + 1)
    }

    fun importSelectedPublicCompanies() {
        val state = mutablePublicSearch.value
        if (state.loading || state.importing) return
        val selected = state.results.filter { it.siren in state.selectedSirens }
        if (selected.isEmpty()) {
            mutableMessage.value = "Sélectionnez au moins une entreprise à importer."
            return
        }
        mutablePublicSearch.update { it.copy(importing = true) }
        viewModelScope.launch {
            try {
                val result = repository.importPublicCompanies(
                    selected.map { it.toCompanyEntity() }
                )
                mutablePublicSearch.update {
                    it.copy(importing = false, selectedSirens = emptySet())
                }
                val addedLabel = if (result.added > 1) {
                    "entreprises ajoutées"
                } else {
                    "entreprise ajoutée"
                }
                val duplicateLabel = if (result.duplicates > 1) {
                    "doublons ignorés"
                } else {
                    "doublon ignoré"
                }
                mutableMessage.value =
                    "${result.added} $addedLabel · ${result.duplicates} $duplicateLabel."
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutablePublicSearch.update { it.copy(importing = false) }
                reportError("Import impossible", error)
            }
        }
    }

    fun updateRgeDepartmentLocation(location: String) {
        departmentJob?.cancel()
        departmentJob = null
        pendingDepartmentPage = null
        mutableRgeDepartment.update {
            it.copy(
                location = location,
                loading = false,
                importing = false,
                pendingTotal = null,
                processed = 0,
                total = 0,
                result = null
            )
        }
    }

    fun prepareRgeDepartmentImport() {
        val state = mutableRgeDepartment.value
        if (state.loading || state.importing) return
        prepareRgeImport(RgeQuery(location = state.location, pageSize = 10_000))
    }

    fun prepareRgeNationalImport() {
        val state = mutableRgeDepartment.value
        if (state.loading || state.importing) return
        mutableRgeDepartment.update { it.copy(location = "France entière") }
        prepareRgeImport(RgeQuery(includeAll = true, pageSize = 10_000))
    }

    private fun prepareRgeImport(query: RgeQuery) {
        val state = mutableRgeDepartment.value
        if (state.loading || state.importing) return
        try {
            query.toUrl(RgeApi.DEFAULT_ENDPOINT)
        } catch (error: IllegalArgumentException) {
            mutableMessage.value = error.message ?: "Le département ou le code postal est invalide."
            return
        }
        departmentJob?.cancel()
        pendingDepartmentPage = null
        mutableRgeDepartment.update {
            it.copy(loading = true, pendingTotal = null, processed = 0, total = 0, result = null)
        }
        departmentJob = viewModelScope.launch {
            try {
                val page = departmentImporter.firstPage(query)
                if (page.total == 0) {
                    pendingDepartmentPage = null
                    mutableRgeDepartment.update { it.copy(loading = false, pendingTotal = null) }
                    mutableMessage.value = "Aucune qualification RGE ne correspond à cette zone."
                } else {
                    pendingDepartmentPage = page
                    mutableRgeDepartment.update {
                        it.copy(loading = false, pendingTotal = page.total, total = page.total)
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                pendingDepartmentPage = null
                mutableRgeDepartment.update { it.copy(loading = false, pendingTotal = null) }
                reportError("Comptage RGE impossible", error)
            }
        }
    }

    fun confirmRgeDepartmentImport() {
        val firstPage = pendingDepartmentPage ?: return
        val state = mutableRgeDepartment.value
        if (state.loading || state.importing) return
        mutableRgeDepartment.update {
            it.copy(importing = true, processed = 0, total = firstPage.total, result = null)
        }
        departmentJob = viewModelScope.launch {
            try {
                val result = departmentImporter.import(firstPage) { progress ->
                    mutableRgeDepartment.update {
                        it.copy(processed = progress.processed, total = progress.total)
                    }
                }
                pendingDepartmentPage = null
                mutableRgeDepartment.update {
                    it.copy(importing = false, processed = result.processed, result = result)
                }
                val importLabel = if (mutableRgeDepartment.value.location == "France entière") {
                    "national"
                } else {
                    "départemental"
                }
                mutableMessage.value =
                    "Import $importLabel terminé : ${result.companiesAdded} entreprise(s) créée(s) · " +
                        "${result.qualificationsAdded} qualification(s) ajoutée(s) · " +
                        "${result.duplicates} doublon(s) ignoré(s)."
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                pendingDepartmentPage = null
                mutableRgeDepartment.update { it.copy(importing = false, pendingTotal = null) }
                reportError("Import RGE impossible", error)
            }
        }
    }

    fun cancelRgeDepartmentImport() {
        val wasActive = departmentJob?.isActive == true
        departmentJob?.cancel()
        departmentJob = null
        pendingDepartmentPage = null
        mutableRgeDepartment.update {
            it.copy(loading = false, importing = false, pendingTotal = null)
        }
        if (wasActive) {
            mutableMessage.value = "Import RGE annulé."
        }
    }

    fun closeRgeSearch() {
        cancelRgeDepartmentImport()
        showList()
    }

    fun updateRgeText(text: String) {
        mutableRgeSearch.update { it.copy(text = text) }
    }

    fun updateRgeSiret(siret: String) {
        mutableRgeSearch.update { it.copy(siret = siret) }
    }

    fun updateRgeLocation(location: String) {
        mutableRgeSearch.update { it.copy(location = location) }
    }

    fun searchRge() {
        val state = mutableRgeSearch.value
        if (state.loading || state.importing) return
        val query = RgeQuery(
            text = state.text,
            siret = state.siret,
            location = state.location
        )
        try {
            query.toUrl(RgeApi.DEFAULT_ENDPOINT)
        } catch (error: IllegalArgumentException) {
            mutableMessage.value = error.message ?: "Les critères de recherche sont invalides."
            return
        }
        mutableRgeSearch.update { it.copy(loading = true, searched = true, page = 1) }
        viewModelScope.launch {
            try {
                val result = rgeApi.search(query)
                mutableRgeSearch.update {
                    it.copy(
                        loading = false,
                        searched = true,
                        results = result.results,
                        selectedIds = emptySet(),
                        total = result.total,
                        nextUrl = result.nextUrl,
                        page = 1
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableRgeSearch.update { it.copy(loading = false) }
                reportError("Recherche RGE impossible", error)
            }
        }
    }

    fun loadNextRgePage() {
        val state = mutableRgeSearch.value
        val nextUrl = state.nextUrl ?: return
        if (state.loading || state.importing) return
        val nextPage = state.page + 1
        mutableRgeSearch.update { it.copy(loading = true) }
        viewModelScope.launch {
            try {
                val result = rgeApi.search(nextUrl = nextUrl)
                mutableRgeSearch.update {
                    it.copy(
                        loading = false,
                        results = result.results,
                        selectedIds = emptySet(),
                        total = result.total,
                        nextUrl = result.nextUrl,
                        page = nextPage
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableRgeSearch.update { it.copy(loading = false) }
                reportError("Chargement RGE impossible", error)
            }
        }
    }

    fun toggleRgeQualification(id: String) {
        mutableRgeSearch.update { state ->
            val selected = state.selectedIds.toMutableSet()
            if (!selected.add(id)) selected.remove(id)
            state.copy(selectedIds = selected)
        }
    }

    fun importSelectedRge() {
        val state = mutableRgeSearch.value
        if (state.loading || state.importing) return
        val selected = state.results.filter { it.id in state.selectedIds }
        if (selected.isEmpty()) {
            mutableMessage.value = "Sélectionnez au moins une qualification à importer."
            return
        }
        mutableRgeSearch.update { it.copy(importing = true) }
        viewModelScope.launch {
            try {
                val result = repository.importRge(selected.map { it.toImportRow() })
                mutableRgeSearch.update {
                    it.copy(importing = false, selectedIds = emptySet())
                }
                mutableMessage.value =
                    "${result.companiesAdded} entreprise(s) créée(s) · " +
                        "${result.qualificationsAdded} qualification(s) ajoutée(s) · " +
                        "${result.duplicates} doublon(s) ignoré(s)."
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableRgeSearch.update { it.copy(importing = false) }
                reportError("Import RGE impossible", error)
            }
        }
    }

    private fun validateCompany(form: CompanyForm): String? = when {
        form.name.isBlank() -> "Le nom de l'entreprise est obligatoire."
        form.siren.replace(" ", "").let { it.isNotEmpty() && !sirenRegex.matches(it) } ->
            "Le SIREN doit contenir 9 chiffres."
        form.siret.replace(" ", "").let { it.isNotEmpty() && !siretRegex.matches(it) } ->
            "Le SIRET doit contenir 14 chiffres."
        !isValidIsoDate(form.lastVerified) -> "La date de vérification est invalide. Format : AAAA-MM-JJ."
        else -> null
    }

    private fun reportError(prefix: String, error: Exception) {
        val detail = error.message?.takeIf { it.isNotBlank() }
        mutableMessage.value = if (detail == null) prefix else "$prefix : $detail"
    }

    companion object {
        private const val COMPANY_PAGE_SIZE = 100

        fun factory(
            repository: AnnuaireRepository,
            publicApi: AnnuaireEntreprisesApi,
            rgeApi: RgeApi
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(AnnuaireViewModel::class.java)) {
                    return AnnuaireViewModel(repository, publicApi, rgeApi) as T
                }
                throw IllegalArgumentException("ViewModel inconnu : ${modelClass.name}")
            }
        }
    }
}
