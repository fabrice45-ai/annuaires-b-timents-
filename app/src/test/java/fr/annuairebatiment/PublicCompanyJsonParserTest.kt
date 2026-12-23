package fr.annuairebatiment

import fr.annuairebatiment.data.PublicCompanyJsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PublicCompanyJsonParserTest {
    @Test
    fun `une réponse minimale est convertie en entreprise locale`() {
        val page = PublicCompanyJsonParser.parse(
            """
            {
              "results": [
                {
                  "siren": "123456789",
                  "nom_complet": "Dupont Bâtiment",
                  "section_activite_principale": "F",
                  "activite_principale": "43.91B",
                  "siege": {
                    "siret": "12345678900017",
                    "adresse": "1 RUE TEST 75001 PARIS",
                    "code_postal": "75001",
                    "libelle_commune": "PARIS",
                    "departement": "75"
                  }
                }
              ],
              "total_results": 1,
              "page": 1,
              "total_pages": 1
            }
            """.trimIndent()
        )

        assertEquals(1, page.totalResults)
        assertEquals(1, page.results.size)
        val company = page.results.first()
        assertEquals("Dupont Bâtiment", company.name)
        assertEquals("12345678900017", company.siret)
        assertEquals("PARIS", company.city)
        assertEquals("43.91B", company.activityCode)
        assertEquals("Construction", company.activityLabel)

        val entity = company.toCompanyEntity(LocalDate.of(2026, 12, 23))
        assertEquals("43.91B · Construction", entity.activities)
        assertNull(entity.lastVerifiedEpochDay)
        assertTrue(entity.source.contains("2026-12-23"))
    }

    @Test
    fun `les champs absents et le nom de raison sociale sont gérés`() {
        val page = PublicCompanyJsonParser.parse(
            """
            {
              "results": [
                {
                  "siren": "987654321",
                  "nom_complet": null,
                  "nom_raison_sociale": "Entreprise Test",
                  "siege": null
                },
                {
                  "nom_complet": "Sans SIREN"
                }
              ],
              "total_results": 2,
              "page": 0,
              "total_pages": 0
            }
            """.trimIndent()
        )

        assertEquals(1, page.results.size)
        assertEquals("Entreprise Test", page.results.first().name)
        assertEquals("", page.results.first().siret)
        assertEquals(1, page.page)
        assertEquals(1, page.totalPages)
    }

    @Test
    fun `les messages erreur de l API sont lus`() {
        assertEquals(
            "Paramètre invalide",
            PublicCompanyJsonParser.errorMessage("{\"erreur\":\"Paramètre invalide\"}")
        )
        assertNull(PublicCompanyJsonParser.errorMessage("not-json"))
        assertNull(PublicCompanyJsonParser.errorMessage("{}"))
    }
}
