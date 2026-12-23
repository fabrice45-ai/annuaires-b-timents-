package fr.annuairebatiment

import fr.annuairebatiment.data.RgeJsonParser
import fr.annuairebatiment.data.departmentFromPostalCode
import fr.annuairebatiment.data.hasSameRgeIdentity
import fr.annuairebatiment.data.parseRgeDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RgeJsonParserTest {
    @Test
    fun `une qualification ADEME est convertie en fiche locale`() {
        val page = RgeJsonParser.parse(
            """
            {
              "total": 1,
              "next": "https://data.ademe.fr/data-fair/api/v1/datasets/test/lines?after=2",
              "results": [
                {
                  "_id": "rge-1",
                  "siret": "39914497100112",
                  "nom_entreprise": "ABAC INGENIERIE",
                  "adresse": "53 RUE DE LA REPUBLIQUE",
                  "code_postal": "73000",
                  "commune": "BARBERAZ",
                  "meta_domaine": "Etudes énergétiques",
                  "domaine": "Etude thermique reglementaire",
                  "code_qualification": "1332",
                  "nom_qualification": "Etude thermique réglementaire",
                  "nom_certificat": "Certificat OPQIBI",
                  "organisme": "opqibi",
                  "lien_date_debut": "2026-02-01",
                  "lien_date_fin": "2027-02-01",
                  "url_qualification": "http://opqibi.com/fiche/3312"
                }
              ]
            }
            """.trimIndent()
        )

        assertEquals(1, page.total)
        assertEquals(1, page.results.size)
        assertEquals("https://data.ademe.fr/data-fair/api/v1/datasets/test/lines?after=2", page.nextUrl)
        val qualification = page.results.first()
        assertEquals("ABAC INGENIERIE", qualification.companyName)
        assertEquals("73", qualification.department)

        val row = qualification.toImportRow(LocalDate.of(2026, 12, 23))
        assertEquals("399144971", row.company.siren)
        assertEquals("39914497100112", row.company.siret)
        assertEquals("RGE · opqibi", row.qualification.organism)
        assertEquals("Certificat OPQIBI · 1332", row.qualification.reference)
        assertEquals(parseRgeDate("2027-02-01"), row.qualification.expiryEpochDay)
        assertNull(row.company.lastVerifiedEpochDay)
        assertNull(row.qualification.lastVerifiedEpochDay)
        assertTrue(row.qualification.source.contains("http://opqibi.com/fiche/3312"))
    }

    @Test
    fun `un nom absent produit un libellé temporaire`() {
        val page = RgeJsonParser.parse(
            """
            {
              "total": 1,
              "results": [
                {
                  "siret": "12345678900017",
                  "nom_entreprise": null,
                  "code_postal": "97350"
                }
              ]
            }
            """.trimIndent()
        )

        assertEquals("Entreprise 12345678900017", page.results.first().companyName)
        assertEquals("973", page.results.first().department)
        assertNull(page.nextUrl)
    }

    @Test
    fun `la détection de doublon ignore la source mais pas un renouvellement`() {
        val page = RgeJsonParser.parse(
            """
            {
              "results": [
                {
                  "siret": "39914497100112",
                  "nom_entreprise": "ABAC INGENIERIE",
                  "code_qualification": "1332",
                  "nom_qualification": "Etude thermique",
                  "nom_certificat": "Certificat OPQIBI",
                  "organisme": "opqibi",
                  "lien_date_fin": "2027-02-01"
                }
              ]
            }
            """.trimIndent()
        )
        val qualification = page.results.first().toImportRow().qualification

        assertTrue(qualification.hasSameRgeIdentity(qualification.copy(source = "Autre source")))
        assertFalse(
            qualification.hasSameRgeIdentity(
                qualification.copy(expiryEpochDay = parseRgeDate("2028-02-01"))
            )
        )
    }

    @Test
    fun `les dates et départements sont normalisés`() {
        assertEquals("75", departmentFromPostalCode("75001"))
        assertEquals("973", departmentFromPostalCode("97350"))
        assertEquals("", departmentFromPostalCode(""))
        assertNull(parseRgeDate("date invalide"))
        assertNull(parseRgeDate(""))
    }
}
