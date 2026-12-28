package fr.annuairebatiment

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DebugDataSeederTest {
    private val today = LocalDate.of(2026, 12, 27)
    private val rows = debugCompanies(today)

    @Test
    fun `les deux établissements publics ABAC sont présents`() {
        assertEquals(
            setOf("39914497100021", "39914497100112"),
            rows.map { it.company.siret }.toSet()
        )
        assertTrue(rows.all { it.company.name == "ABAC INGENIERIE" })
        assertTrue(rows.all { it.company.siren == "399144971" })
        assertTrue(rows.all { it.company.updatedAtEpochDay == today.toEpochDay() })
    }

    @Test
    fun `le siège contient vingt et une qualifications OPQIBI et un assureur à vérifier`() {
        val headOffice = rows.first { it.company.siret == "39914497100021" }
        assertEquals(21, headOffice.qualifications.size)
        assertEquals(21, headOffice.qualifications.map { it.reference }.distinct().size)
        assertTrue(headOffice.qualifications.all { it.organism == "OPQIBI" })
        assertTrue(
            headOffice.qualifications.all {
                it.expiryEpochDay == LocalDate.of(2028, 2, 1).toEpochDay()
            }
        )
        val insurance = headOffice.insurances.single()
        assertEquals("L’AUXILIAIRE BTP", insurance.insurer)
        assertNull(insurance.expiryEpochDay)
        assertTrue(insurance.guarantees.contains("à vérifier"))
        assertFalse(insurance.documentAvailable)
    }

    @Test
    fun `Barberaz contient les deux RGE probatoires sourcés`() {
        val barberaz = rows.first { it.company.siret == "39914497100112" }
        assertEquals(
            setOf("Certificat OPQIBI · 1331", "Certificat OPQIBI · 1332"),
            barberaz.qualifications.map { it.reference }.toSet()
        )
        assertTrue(barberaz.qualifications.all { it.organism == "RGE · OPQIBI" })
        assertTrue(barberaz.qualifications.all { it.specialty.contains("probatoire") })
        assertTrue(
            barberaz.qualifications.all {
                it.expiryEpochDay == LocalDate.of(2027, 2, 1).toEpochDay()
            }
        )
        assertTrue(barberaz.qualifications.all { it.source.contains("data.ademe.fr") })
        assertTrue(barberaz.qualifications.all { it.source.contains("opqibi.com/fiche/3312") })
        assertTrue(barberaz.insurances.single().guarantees.contains("couverture de cet établissement"))
    }

    @Test
    fun `aucune vérification manuelle ou échéance assurance est inventée`() {
        assertTrue(rows.all { it.company.lastVerifiedEpochDay == null })
        assertTrue(rows.flatMap { it.qualifications }.all { it.lastVerifiedEpochDay == null })
        assertTrue(rows.flatMap { it.insurances }.all { it.lastVerifiedEpochDay == null })
        assertTrue(rows.flatMap { it.insurances }.all { it.expiryEpochDay == null })
    }
}
