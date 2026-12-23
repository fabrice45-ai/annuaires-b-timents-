package fr.annuairebatiment.data

import java.time.LocalDate
import java.time.format.DateTimeParseException

object CsvImporter {
    private val sirenRegex = Regex("\\d{9}")
    private val siretRegex = Regex("\\d{14}")

    fun parse(content: String, today: LocalDate = LocalDate.now()): List<ImportedCompany> {
        val sanitized = content.removePrefix("\uFEFF")
        if (sanitized.isBlank()) throw IllegalArgumentException("Le fichier CSV est vide.")

        val firstLine = sanitized.lineSequence().first()
        val delimiter = if (firstLine.count { it == ';' } > firstLine.count { it == ',' }) ';' else ','
        val records = readRecords(sanitized, delimiter)
        if (records.isEmpty()) throw IllegalArgumentException("Le fichier CSV est vide.")
        if (records.size == 1) throw IllegalArgumentException("Le fichier ne contient aucune entreprise.")

        val header = records.first().map { it.trim().lowercase() }
        if ("name" !in header) throw IllegalArgumentException("La colonne obligatoire 'name' est absente.")
        val indexes = header.mapIndexedNotNull { index, name ->
            if (name.isEmpty()) null else name to index
        }.toMap()

        fun value(row: List<String>, key: String): String {
            val index = indexes[key] ?: return ""
            return row.getOrNull(index)?.trim().orEmpty()
        }

        fun date(row: List<String>, key: String, line: Int): Long? {
            val raw = value(row, key)
            if (raw.isEmpty()) return null
            return try {
                LocalDate.parse(raw).toEpochDay()
            } catch (error: DateTimeParseException) {
                throw IllegalArgumentException(
                    "Ligne $line : date invalide pour '$key'. Format attendu : AAAA-MM-JJ.",
                    error
                )
            }
        }

        val seenSirets = mutableSetOf<String>()
        return records.drop(1).mapIndexed { index, row ->
            val line = index + 2
            val name = value(row, "name")
            if (name.isBlank()) throw IllegalArgumentException("Ligne $line : le nom est obligatoire.")

            val siren = value(row, "siren").replace(" ", "")
            val siret = value(row, "siret").replace(" ", "")
            if (siren.isNotEmpty() && !sirenRegex.matches(siren)) {
                throw IllegalArgumentException("Ligne $line : le SIREN doit contenir 9 chiffres.")
            }
            if (siret.isNotEmpty() && !siretRegex.matches(siret)) {
                throw IllegalArgumentException("Ligne $line : le SIRET doit contenir 14 chiffres.")
            }
            if (siret.isNotEmpty() && !seenSirets.add(siret)) {
                throw IllegalArgumentException("Ligne $line : le SIRET $siret est dupliqué dans le fichier.")
            }

            val company = CompanyEntity(
                name = name,
                siren = siren,
                siret = siret,
                contactName = value(row, "contact_name"),
                email = value(row, "email"),
                phone = value(row, "phone"),
                address = value(row, "address"),
                postalCode = value(row, "postal_code"),
                city = value(row, "city"),
                department = value(row, "department"),
                activities = value(row, "activities"),
                source = value(row, "source"),
                lastVerifiedEpochDay = date(row, "last_verified", line),
                updatedAtEpochDay = today.toEpochDay()
            )

            val qualificationOrganism = value(row, "qualification_organism")
            val qualificationReference = value(row, "qualification_reference")
            val qualificationSpecialty = value(row, "qualification_specialty")
            val qualificationExpiry = date(row, "qualification_expiry", line)
            val qualificationSource = value(row, "qualification_source")
            val qualificationVerified = date(row, "qualification_last_verified", line)
            val hasQualification = listOf(
                qualificationOrganism,
                qualificationReference,
                qualificationSpecialty,
                qualificationSource
            ).any { it.isNotBlank() } || qualificationExpiry != null || qualificationVerified != null
            if (hasQualification && qualificationOrganism.isBlank()) {
                throw IllegalArgumentException("Ligne $line : l'organisme de qualification est obligatoire.")
            }
            val qualifications = if (hasQualification) {
                listOf(
                    QualificationEntity(
                        companyId = 0,
                        organism = qualificationOrganism,
                        reference = qualificationReference,
                        specialty = qualificationSpecialty,
                        expiryEpochDay = qualificationExpiry,
                        source = qualificationSource,
                        lastVerifiedEpochDay = qualificationVerified
                    )
                )
            } else {
                emptyList()
            }

            val insurer = value(row, "insurance_insurer")
            val contractReference = value(row, "insurance_contract")
            val guarantees = value(row, "insurance_guarantees")
            val insuranceExpiry = date(row, "insurance_expiry", line)
            val insuranceSource = value(row, "insurance_source")
            val insuranceVerified = date(row, "insurance_last_verified", line)
            val documentAvailable = value(row, "insurance_document").let {
                it.equals("oui", true) || it.equals("true", true) || it == "1"
            }
            val hasInsurance = listOf(
                insurer,
                contractReference,
                guarantees,
                insuranceSource,
                value(row, "insurance_document")
            ).any { it.isNotBlank() } || insuranceExpiry != null || insuranceVerified != null
            if (hasInsurance && insurer.isBlank()) {
                throw IllegalArgumentException("Ligne $line : l'assureur est obligatoire.")
            }
            val insurances = if (hasInsurance) {
                listOf(
                    InsuranceEntity(
                        companyId = 0,
                        insurer = insurer,
                        contractReference = contractReference,
                        guarantees = guarantees,
                        expiryEpochDay = insuranceExpiry,
                        source = insuranceSource,
                        lastVerifiedEpochDay = insuranceVerified,
                        documentAvailable = documentAvailable
                    )
                )
            } else {
                emptyList()
            }

            ImportedCompany(company, qualifications, insurances)
        }
    }

    private fun readRecords(content: String, delimiter: Char): List<List<String>> {
        val records = mutableListOf<List<String>>()
        var record = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var index = 0

        while (index < content.length) {
            val character = content[index]
            when {
                inQuotes && character == '"' && content.getOrNull(index + 1) == '"' -> {
                    field.append('"')
                    index++
                }
                character == '"' -> inQuotes = !inQuotes
                !inQuotes && character == delimiter -> {
                    record.add(field.toString())
                    field.clear()
                }
                !inQuotes && (character == '\n' || character == '\r') -> {
                    record.add(field.toString())
                    field.clear()
                    if (record.any { it.isNotBlank() }) records.add(record)
                    record = mutableListOf()
                    if (character == '\r' && content.getOrNull(index + 1) == '\n') index++
                }
                else -> field.append(character)
            }
            index++
        }

        if (inQuotes) throw IllegalArgumentException("Le fichier CSV contient un champ entre guillemets non fermé.")
        if (field.isNotEmpty() || record.isNotEmpty()) {
            record.add(field.toString())
            if (record.any { it.isNotBlank() }) records.add(record)
        }
        return records
    }
}
