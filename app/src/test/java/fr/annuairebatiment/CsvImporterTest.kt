package fr.annuairebatiment

import fr.annuairebatiment.data.CsvImporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

class CsvImporterTest {
    private val today = LocalDate.of(2026, 1, 1)
    private val columns = listOf(
        "name",
        "siren",
        "siret",
        "contact_name",
        "email",
        "phone",
        "address",
        "postal_code",
        "city",
        "department",
        "activities",
        "source",
        "last_verified",
        "qualification_organism",
        "qualification_reference",
        "qualification_specialty",
        "qualification_expiry",
        "qualification_source",
        "qualification_last_verified",
        "insurance_insurer",
        "insurance_contract",
        "insurance_guarantees",
        "insurance_expiry",
        "insurance_source",
        "insurance_last_verified",
        "insurance_document"
    )
    private val header = columns.joinToString(",")

    @Test
    fun `un CSV complet est importé avec les champs entre guillemets`() {
        val row = listOf(
            "\"Dupont, SARL\"",
            "123456789",
            "12345678900017",
            "Alice",
            "contact@example.fr",
            "0102030405",
            "\"1 rue \"\"des Artisans\"\"\"",
            "75001",
            "Paris",
            "75",
            "\"Couverture, zinguerie\"",
            "Test",
            "2026-01-01",
            "Qualibat",
            "QB-1",
            "Couverture",
            "2027-01-01",
            "Attestation",
            "2025-12-01",
            "\"Mutuelle \"\"Du Bâtiment\"\"\"",
            "CT-1",
            "Décennale",
            "2026-06-30",
            "Attestation",
            "2025-12-15",
            "oui"
        )
        val result = CsvImporter.parse(csv(row), today)

        assertEquals(1, result.size)
        val imported = result.first()
        assertEquals("Dupont, SARL", imported.company.name)
        assertEquals("1 rue \"des Artisans\"", imported.company.address)
        assertEquals("Couverture, zinguerie", imported.company.activities)
        assertEquals(1, imported.qualifications.size)
        assertEquals("Qualibat", imported.qualifications.first().organism)
        assertEquals(1, imported.insurances.size)
        assertEquals("Mutuelle \"Du Bâtiment\"", imported.insurances.first().insurer)
        assertTrue(imported.insurances.first().documentAvailable)
    }

    @Test
    fun `le point virgule est accepté comme séparateur`() {
        val row = minimalRow("Entreprise Test")
        val content = columns.joinToString(";") + "\n" + row.joinToString(";")
        val result = CsvImporter.parse(content, today)
        assertEquals("Entreprise Test", result.first().company.name)
    }

    @Test
    fun `une date invalide est refusée avec sa ligne`() {
        val row = minimalRow("Entreprise Test")
        row[columns.indexOf("last_verified")] = "01/01/2026"
        val error = assertThrows(IllegalArgumentException::class.java) {
            CsvImporter.parse(csv(row), today)
        }
        assertTrue(error.message.orEmpty().contains("Ligne 2"))
        assertTrue(error.message.orEmpty().contains("AAAA-MM-JJ"))
    }

    @Test
    fun `un SIRET dupliqué est refusé`() {
        val first = minimalRow("Première", "12345678900017")
        val second = minimalRow("Seconde", "12345678900017")
        val error = assertThrows(IllegalArgumentException::class.java) {
            CsvImporter.parse(csv(first, second), today)
        }
        assertTrue(error.message.orEmpty().contains("dupliqué"))
    }

    @Test
    fun `la colonne name est obligatoire`() {
        val error = assertThrows(IllegalArgumentException::class.java) {
            CsvImporter.parse("siren\n123456789", today)
        }
        assertTrue(error.message.orEmpty().contains("name"))
    }

    private fun minimalRow(name: String, siret: String = ""): MutableList<String> {
        val row = MutableList(columns.size) { "" }
        row[columns.indexOf("name")] = name
        row[columns.indexOf("siret")] = siret
        return row
    }

    private fun csv(vararg rows: List<String>): String =
        (listOf(header) + rows.map { it.joinToString(",") }).joinToString("\n")
}
