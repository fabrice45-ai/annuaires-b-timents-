package fr.annuairebatiment

import android.content.Context
import android.util.Log
import fr.annuairebatiment.data.AnnuaireRepository
import fr.annuairebatiment.data.CompanyEntity
import fr.annuairebatiment.data.ImportedCompany
import fr.annuairebatiment.data.InsuranceEntity
import fr.annuairebatiment.data.QualificationEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

private const val PREFERENCES = "debug_public_data"
private const val SEED_KEY = "abac_opqibi_v1"
private const val TAG = "DebugDataSeeder"
private const val SIREN = "399144971"
private const val COMPANY_NAME = "ABAC INGENIERIE"
private const val EMAIL = "contact@abac-ingenierie.fr"
private const val OPQIBI_URL = "https://www.opqibi.com/fiche/3312"
private const val ADEME_URL =
    "https://data.ademe.fr/data-fair/api/v1/datasets/liste-des-entreprises-rge-2/lines?qs=siret%3A39914497100112&size=100"
private const val ABAC_URL = "https://abac-ingenierie.fr/societe/"
private const val INSURER = "L’AUXILIAIRE BTP"

internal class DebugDataSeeder(
    private val context: Context,
    private val repository: AnnuaireRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun seedIfNeeded() {
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        if (preferences.getBoolean(SEED_KEY, false)) return
        scope.launch {
            try {
                if (repository.observeCompanies().first().isEmpty()) {
                    repository.import(debugCompanies(LocalDate.now()))
                }
                preferences.edit().putBoolean(SEED_KEY, true).apply()
            } catch (error: Exception) {
                Log.e(TAG, "Initial public debug data import failed", error)
            }
        }
    }
}

internal fun debugCompanies(today: LocalDate): List<ImportedCompany> {
    val updatedAt = today.toEpochDay()
    val opqibiSource = "$OPQIBI_URL · validité affichée sous réserve des contrôles annuels"
    val headOfficeQualifications = listOf(
        qualification("1309", "Étude d'installations sanitaires et d'assainissement courantes", "2028-02-01", source = opqibiSource),
        qualification("1310", "Étude d'installations sanitaires et d'assainissement complexes", "2028-02-01", source = opqibiSource),
        qualification("1311", "Étude désenfumage mécanique", "2028-02-01", source = opqibiSource),
        qualification("1312", "Étude d'installations courantes de chauffage et de VMC", "2028-02-01", source = opqibiSource),
        qualification("1313", "Étude d'installations complexes de chauffage et de ventilation", "2028-02-01", source = opqibiSource),
        qualification("1314", "Étude d'installations frigorifiques et de climatisation courantes", "2028-02-01", source = opqibiSource),
        qualification("1315", "Étude d'installations frigorifiques et de climatisation complexes", "2028-02-01", source = opqibiSource),
        qualification("1320", "Maîtrise d'oeuvre de fluides courants", "2028-02-01", source = opqibiSource),
        qualification("1322", "Maîtrise d'oeuvre en génie climatique courant", "2028-02-01", source = opqibiSource),
        qualification("1323", "Maîtrise d'oeuvre en génie climatique complexe", "2028-02-01", source = opqibiSource),
        qualification("1405", "Étude d'installations électriques courantes", "2028-02-01", source = opqibiSource),
        qualification("1406", "Étude d'installations électriques complexes", "2028-02-01", source = opqibiSource),
        qualification("1408", "Étude d'éclairagisme intérieur complexe", "2028-02-01", source = opqibiSource),
        qualification("1411", "Étude de systèmes courants de Gestion Technique", "2028-02-01", source = opqibiSource),
        qualification("1413", "Étude de systèmes courants de sécurité incendie", "2028-02-01", source = opqibiSource),
        qualification("1416", "Étude de systèmes et réseaux courants d'informatique et de communication", "2028-02-01", source = opqibiSource),
        qualification("1417", "Étude de systèmes et réseaux complexes d'informatique, scéniques et de communication", "2028-02-01", source = opqibiSource),
        qualification("1419", "Maîtrise d'oeuvre en électricité courante", "2028-02-01", source = opqibiSource),
        qualification("1420", "Maîtrise d'oeuvre en électricité complexe", "2028-02-01", source = opqibiSource),
        qualification("1421", "Maîtrise d'oeuvre en courants faibles courants", "2028-02-01", source = opqibiSource),
        qualification("1422", "Maîtrise d'oeuvre en courants faibles complexes", "2028-02-01", source = opqibiSource)
    )
    val barberazQualifications = listOf(
        qualification(
            code = "1331",
            specialty = "Étude thermique réglementaire « maison individuelle » · qualification probatoire",
            expiry = "2027-02-01",
            organism = "RGE · OPQIBI",
            source = "$ADEME_URL · $OPQIBI_URL"
        ),
        qualification(
            code = "1332",
            specialty = "Étude thermique réglementaire « bâtiment collectif d’habitation et/ou tertiaire » · qualification probatoire",
            expiry = "2027-02-01",
            organism = "RGE · OPQIBI",
            source = "$ADEME_URL · $OPQIBI_URL"
        )
    )
    return listOf(
        ImportedCompany(
            company = company(
                siret = "39914497100021",
                phone = "04 74 02 72 92",
                address = "241 RUE VICTOR HUGO",
                postalCode = "69400",
                city = "VILLEFRANCHE-SUR-SAONE",
                department = "69",
                activities = "Siège social · Bureau d’ingénierie pluridisciplinaire · Génie climatique · Génie électrique · SSI · Structures · Études thermiques",
                source = "$OPQIBI_URL · $ABAC_URL",
                updatedAt = updatedAt
            ),
            qualifications = headOfficeQualifications,
            insurances = listOf(
                insurance("Assureur mentionné par OPQIBI ; nature des garanties, échéance et couverture à vérifier")
            )
        ),
        ImportedCompany(
            company = company(
                siret = "39914497100112",
                phone = "04 57 08 83 15",
                address = "53 RUE DE LA REPUBLIQUE",
                postalCode = "73000",
                city = "BARBERAZ",
                department = "73",
                activities = "Agence de Chambéry · Etudes énergétiques · Etude thermique reglementaire",
                source = "$ADEME_URL · $OPQIBI_URL · $ABAC_URL",
                updatedAt = updatedAt
            ),
            qualifications = barberazQualifications,
            insurances = listOf(
                insurance("Assureur mentionné pour l’entité qualifiée et ses agences éventuelles par OPQIBI ; couverture de cet établissement, garanties et échéance à vérifier")
            )
        )
    )
}

private fun company(
    siret: String,
    phone: String,
    address: String,
    postalCode: String,
    city: String,
    department: String,
    activities: String,
    source: String,
    updatedAt: Long
) = CompanyEntity(
    name = COMPANY_NAME,
    siren = SIREN,
    siret = siret,
    email = EMAIL,
    phone = phone,
    address = address,
    postalCode = postalCode,
    city = city,
    department = department,
    activities = activities,
    source = source,
    updatedAtEpochDay = updatedAt
)

private fun qualification(
    code: String,
    specialty: String,
    expiry: String,
    organism: String = "OPQIBI",
    source: String = OPQIBI_URL
) = QualificationEntity(
    companyId = 0,
    organism = organism,
    reference = "Certificat OPQIBI · $code",
    specialty = specialty,
    expiryEpochDay = LocalDate.parse(expiry).toEpochDay(),
    source = source
)

private fun insurance(guarantees: String) = InsuranceEntity(
    companyId = 0,
    insurer = INSURER,
    guarantees = guarantees,
    expiryEpochDay = null,
    source = "$OPQIBI_URL · assureur publié, garanties et échéance non précisées",
    documentAvailable = false
)
