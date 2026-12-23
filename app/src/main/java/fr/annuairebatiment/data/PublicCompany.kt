package fr.annuairebatiment.data

import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.time.LocalDate

data class PublicCompanyQuery(
    val text: String = "",
    val department: String = "",
    val constructionOnly: Boolean = true,
    val activeOnly: Boolean = true,
    val page: Int = 1
) {
    fun toUrl(endpoint: String): String {
        require(page >= 1) { "Le numéro de page doit être supérieur ou égal à 1." }
        require(text.isNotBlank() || department.isNotBlank() || constructionOnly) {
            "Indiquez un nom, un département ou activez le filtre Construction."
        }
        val department = department.trim().uppercase()
        require(department.isEmpty() || departmentRegex.matches(department)) {
            "Le département est invalide. Exemples : 75, 2A, 971."
        }
        val parameters = mutableListOf<String>()
        if (text.isNotBlank()) parameters.add("q=${encode(text.trim())}")
        if (department.isNotEmpty()) parameters.add("departement=${encode(department)}")
        if (constructionOnly) parameters.add("section_activite_principale=F")
        if (activeOnly) parameters.add("etat_administratif=A")
        parameters.add("minimal=true")
        parameters.add("include=siege")
        parameters.add("per_page=25")
        parameters.add("page=$page")
        return endpoint + "?" + parameters.joinToString("&")
    }

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

    companion object {
        private val departmentRegex = Regex("(\\d{2,3}|2[A-B])")
    }
}

data class PublicCompany(
    val siren: String,
    val siret: String,
    val name: String,
    val address: String,
    val postalCode: String,
    val city: String,
    val department: String,
    val activityCode: String,
    val activityLabel: String
) {
    fun toCompanyEntity(importDate: LocalDate = LocalDate.now()): CompanyEntity = CompanyEntity(
        name = name,
        siren = siren,
        siret = siret,
        address = address,
        postalCode = postalCode,
        city = city,
        department = department,
        activities = listOf(activityCode, activityLabel)
            .filter { it.isNotBlank() }
            .joinToString(" · "),
        source = "API Recherche d'entreprises · import $importDate",
        lastVerifiedEpochDay = null,
        updatedAtEpochDay = importDate.toEpochDay()
    )
}

data class PublicCompanyPage(
    val results: List<PublicCompany>,
    val totalResults: Int,
    val page: Int,
    val totalPages: Int
)

object PublicCompanyJsonParser {
    fun parse(body: String): PublicCompanyPage {
        val root = JSONObject(body)
        val jsonResults = root.optJSONArray("results") ?: JSONArray()
        val results = (0 until jsonResults.length()).mapNotNull { index ->
            val item = jsonResults.optJSONObject(index) ?: return@mapNotNull null
            val siege = item.optJSONObject("siege")
            val name = item.text("nom_complet").ifBlank {
                item.text("nom_raison_sociale").ifBlank { item.text("sigle") }
            }
            val siren = item.text("siren")
            if (name.isBlank() || siren.isBlank()) return@mapNotNull null
            val section = item.text("section_activite_principale")
            PublicCompany(
                siren = siren,
                siret = siege?.text("siret").orEmpty(),
                name = name,
                address = siege?.text("adresse").orEmpty(),
                postalCode = siege?.text("code_postal").orEmpty(),
                city = siege?.text("libelle_commune").orEmpty(),
                department = siege?.text("departement").orEmpty(),
                activityCode = item.text("activite_principale").ifBlank {
                    siege?.text("activite_principale").orEmpty()
                },
                activityLabel = if (section == "F") "Construction" else ""
            )
        }
        return PublicCompanyPage(
            results = results,
            totalResults = root.optInt("total_results"),
            page = root.optInt("page").coerceAtLeast(1),
            totalPages = root.optInt("total_pages").coerceAtLeast(1)
        )
    }

    fun errorMessage(body: String): String? = try {
        val message = JSONObject(body).text("erreur")
        if (message.isBlank()) null else message
    } catch (error: Exception) {
        null
    }

    private fun JSONObject.text(key: String): String =
        if (has(key) && !isNull(key)) optString(key).trim() else ""
}
