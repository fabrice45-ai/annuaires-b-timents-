package fr.annuairebatiment.data

import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.time.LocalDate
import java.time.format.DateTimeParseException

private val rgeApostropheRegex = Regex("(?<=\\p{L})\\?(?=\\p{L})")
private val rgeQuotedTextRegex = Regex("\\?([\\p{L}][^?\\r\\n]*[\\p{L}])\\?")

fun normalizeRgeQualificationName(value: String): String {
    val apostrophesRestored = value.replace(rgeApostropheRegex, "'")
    return rgeQuotedTextRegex.replace(apostrophesRestored) { match ->
        "\"${match.groupValues[1]}\""
    }
}

fun QualificationEntity.displayRgeSpecialty(): String =
    if (organism.startsWith("RGE · ")) normalizeRgeQualificationName(specialty) else specialty

data class RgeQuery(
    val text: String = "",
    val siret: String = "",
    val location: String = ""
) {
    fun toUrl(endpoint: String): String {
        val normalizedSiret = siret.replace(" ", "")
        val normalizedLocation = location.replace(" ", "")
        require(text.isNotBlank() || normalizedSiret.isNotBlank() || normalizedLocation.isNotBlank()) {
            "Indiquez un nom, un SIREN/SIRET ou un code postal/département."
        }
        require(
            normalizedSiret.isEmpty() ||
                (normalizedSiret.length in listOf(9, 14) && normalizedSiret.all { it.isDigit() })
        ) {
            "Le SIREN doit contenir 9 chiffres et le SIRET 14 chiffres."
        }
        require(
            normalizedLocation.isEmpty() ||
                (normalizedLocation.length in listOf(2, 3, 5) && normalizedLocation.all { it.isDigit() })
        ) {
            "Utilisez un département de 2 ou 3 chiffres, ou un code postal de 5 chiffres."
        }

        val parameters = mutableListOf("size=25")
        if (text.isNotBlank()) parameters.add("q=${encode(text.trim())}")
        val clauses = mutableListOf<String>()
        if (normalizedSiret.isNotEmpty()) {
            val wildcard = if (normalizedSiret.length == 9) "*" else ""
            clauses.add("siret:$normalizedSiret$wildcard")
        }
        if (normalizedLocation.isNotEmpty()) {
            val wildcard = if (normalizedLocation.length < 5) "*" else ""
            clauses.add("code_postal:$normalizedLocation$wildcard")
        }
        if (clauses.isNotEmpty()) {
            parameters.add("qs=${encode(clauses.joinToString(" AND "))}")
        }
        return endpoint + "?" + parameters.joinToString("&")
    }

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")
}

data class RgeQualification(
    val id: String,
    val siret: String,
    val companyName: String,
    val address: String,
    val postalCode: String,
    val city: String,
    val department: String,
    val activity: String,
    val qualificationCode: String,
    val qualificationName: String,
    val sourceQualificationName: String = qualificationName,
    val certificateName: String,
    val organism: String,
    val domain: String,
    val startDate: String,
    val endDate: String,
    val qualificationUrl: String
) {
    val isQualificationNameRestored: Boolean
        get() = qualificationName != sourceQualificationName

    val hasUnresolvedQualificationName: Boolean
        get() = qualificationName.contains('?')

    fun toImportRow(importDate: LocalDate = LocalDate.now()): RgeImportRow {
        val company = CompanyEntity(
            name = companyName,
            siren = siret.take(9),
            siret = siret,
            address = address,
            postalCode = postalCode,
            city = city,
            department = department,
            activities = listOf(activity, domain)
                .filter { it.isNotBlank() }
                .distinct()
                .joinToString(" · "),
            source = "ADEME RGE · import $importDate",
            lastVerifiedEpochDay = null,
            updatedAtEpochDay = importDate.toEpochDay()
        )
        val sourceNote = when {
            hasUnresolvedQualificationName -> "libellé source à vérifier"
            isQualificationNameRestored -> "libellé nettoyé"
            else -> ""
        }
        val qualification = QualificationEntity(
            companyId = 0,
            organism = "RGE · ${organism.ifBlank { "Organisme non renseigné" }}",
            reference = listOf(certificateName, qualificationCode)
                .filter { it.isNotBlank() }
                .joinToString(" · "),
            specialty = qualificationName.ifBlank { domain },
            expiryEpochDay = parseRgeDate(endDate),
            source = listOf("ADEME RGE", sourceNote, qualificationUrl)
                .filter { it.isNotBlank() }
                .joinToString(" · "),
            lastVerifiedEpochDay = null
        )
        return RgeImportRow(company, qualification)
    }
}

data class RgeImportRow(
    val company: CompanyEntity,
    val qualification: QualificationEntity
)

data class RgePage(
    val results: List<RgeQualification>,
    val total: Int,
    val nextUrl: String?
)

object RgeJsonParser {
    fun parse(body: String): RgePage {
        val root = JSONObject(body)
        val jsonResults = root.optJSONArray("results") ?: JSONArray()
        val results = (0 until jsonResults.length()).mapNotNull { index ->
            val item = jsonResults.optJSONObject(index) ?: return@mapNotNull null
            val siret = item.text("siret")
            if (!siret.matches(Regex("\\d{14}"))) return@mapNotNull null
            val postalCode = item.text("code_postal")
            val id = item.text("_id")
                .ifBlank { item.text("_i") }
                .ifBlank { "$siret-${item.text("code_qualification")}-$index" }
            val sourceQualificationName = item.text("nom_qualification")
                .ifBlank { item.text("domaine") }
            RgeQualification(
                id = id,
                siret = siret,
                companyName = item.text("nom_entreprise").ifBlank { "Entreprise $siret" },
                address = item.text("adresse"),
                postalCode = postalCode,
                city = item.text("commune"),
                department = departmentFromPostalCode(postalCode),
                activity = item.text("meta_domaine"),
                qualificationCode = item.text("code_qualification"),
                qualificationName = normalizeRgeQualificationName(sourceQualificationName),
                sourceQualificationName = sourceQualificationName,
                certificateName = item.text("nom_certificat"),
                organism = item.text("organisme"),
                domain = item.text("domaine"),
                startDate = item.text("lien_date_debut"),
                endDate = item.text("lien_date_fin"),
                qualificationUrl = item.text("url_qualification")
            )
        }
        return RgePage(
            results = results,
            total = root.optInt("total"),
            nextUrl = root.text("next").takeIf { it.isNotBlank() }
        )
    }

    private fun JSONObject.text(key: String): String =
        if (has(key) && !isNull(key)) optString(key).trim() else ""
}

fun parseRgeDate(value: String): Long? {
    if (value.isBlank()) return null
    return try {
        LocalDate.parse(value.take(10)).toEpochDay()
    } catch (error: DateTimeParseException) {
        null
    }
}

fun departmentFromPostalCode(postalCode: String): String = when {
    postalCode.length == 5 && postalCode.startsWith("97") -> postalCode.take(3)
    postalCode.length == 5 -> postalCode.take(2)
    else -> ""
}

fun QualificationEntity.hasSameRgeIdentity(other: QualificationEntity): Boolean =
    organism == other.organism &&
        reference == other.reference &&
        normalizeRgeQualificationName(specialty) == normalizeRgeQualificationName(other.specialty) &&
        expiryEpochDay == other.expiryEpochDay
