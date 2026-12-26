package fr.annuairebatiment

import fr.annuairebatiment.data.QualificationEntity
import fr.annuairebatiment.data.RgeImportResult
import fr.annuairebatiment.data.RgeJsonParser
import fr.annuairebatiment.data.displayRgeSpecialty
import fr.annuairebatiment.data.hasSameRgeIdentity
import fr.annuairebatiment.data.normalizeRgeQualificationName
import fr.annuairebatiment.data.parseRgeDate
import fr.annuairebatiment.data.toUserMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RgeTextNormalizationTest {
    @Test
    fun `les libellés OPQIBI altérés sont restaurés`() {
        val page = RgeJsonParser.parse(
            """
            {
              "results": [
                {
                  "siret": "39914497100112",
                  "code_qualification": "1332",
                  "nom_qualification": "Etude thermique réglementaire ?bâtiment collectif d?habitation et/ou tertiaire?",
                  "nom_certificat": "Certificat OPQIBI",
                  "organisme": "opqibi",
                  "url_qualification": "http://opqibi.com/fiche/3312"
                },
                {
                  "siret": "39914497100112",
                  "code_qualification": "1331",
                  "nom_qualification": "Etude thermique réglementaire ?maison individuelle?",
                  "nom_certificat": "Certificat OPQIBI",
                  "organisme": "opqibi",
                  "url_qualification": "http://opqibi.com/fiche/3312"
                }
              ]
            }
            """.trimIndent()
        )

        val collective = page.results[0]
        val individual = page.results[1]
        assertEquals(
            "Etude thermique réglementaire \"bâtiment collectif d'habitation et/ou tertiaire\"",
            collective.qualificationName
        )
        assertEquals(
            "Etude thermique réglementaire \"maison individuelle\"",
            individual.qualificationName
        )
        assertEquals(
            "Etude thermique réglementaire ?bâtiment collectif d?habitation et/ou tertiaire?",
            collective.sourceQualificationName
        )
        assertTrue(collective.isQualificationNameRestored)
        assertFalse(collective.hasUnresolvedQualificationName)
        assertTrue(collective.toImportRow().qualification.source.contains("libellé nettoyé"))
    }

    @Test
    fun `un point d'interrogation non apparié reste signalé`() {
        val page = RgeJsonParser.parse(
            """
            {
              "results": [
                {
                  "siret": "39914497100112",
                  "nom_qualification": "Etude thermique ?"
                }
              ]
            }
            """.trimIndent()
        )

        val qualification = page.results.first()
        assertEquals("Etude thermique ?", qualification.qualificationName)
        assertFalse(qualification.isQualificationNameRestored)
        assertTrue(qualification.hasUnresolvedQualificationName)
        assertTrue(qualification.toImportRow().qualification.source.contains("libellé source à vérifier"))
        assertEquals("Etude thermique", normalizeRgeQualificationName("Etude thermique"))
    }

    @Test
    fun `un ancien libellé brut et sa version nettoyée restent le même RGE`() {
        val raw = qualification(
            "Etude thermique réglementaire ?bâtiment collectif d?habitation et/ou tertiaire?"
        )
        val cleaned = qualification(
            "Etude thermique réglementaire \"bâtiment collectif d'habitation et/ou tertiaire\""
        )

        assertTrue(raw.hasSameRgeIdentity(cleaned))
        assertEquals(cleaned.specialty, raw.displayRgeSpecialty())
        assertEquals(
            raw.specialty,
            raw.copy(organism = "Autre organisme").displayRgeSpecialty()
        )
    }

    @Test
    fun `le message d'import distingue ajouts et doublons`() {
        assertEquals(
            "0 entreprise(s) créée(s) · 0 qualification(s) ajoutée(s) · 1 doublon(s) ignoré(s).",
            RgeImportResult(0, 0, 1).toUserMessage()
        )
        assertEquals(
            "1 entreprise(s) créée(s) · 2 qualification(s) ajoutée(s) · 0 doublon(s) ignoré(s).",
            RgeImportResult(1, 2, 0).toUserMessage()
        )
    }

    private fun qualification(specialty: String) = QualificationEntity(
        companyId = 1,
        organism = "RGE · opqibi",
        reference = "Certificat OPQIBI · 1332",
        specialty = specialty,
        expiryEpochDay = parseRgeDate("2027-02-01"),
        source = "ADEME RGE",
        lastVerifiedEpochDay = null
    )
}
