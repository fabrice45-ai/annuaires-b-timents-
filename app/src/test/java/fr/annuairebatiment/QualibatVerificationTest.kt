package fr.annuairebatiment

import fr.annuairebatiment.ui.QUALIBAT_DIRECTORY_URL
import fr.annuairebatiment.ui.QUALIBAT_VERIFY_LABEL
import fr.annuairebatiment.ui.qualibatVerificationInstructions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QualibatVerificationTest {
    @Test
    fun `le lien ouvre annuaire officiel Qualibat`() {
        assertEquals(
            "https://www.qualibat.com/annuaire-entreprises-qualifiees",
            QUALIBAT_DIRECTORY_URL
        )
    }

    @Test
    fun `le bouton demande une verification sur le site officiel`() {
        assertEquals(
            "Vérifier la situation actuelle sur le site Qualibat",
            QUALIBAT_VERIFY_LABEL
        )
    }

    @Test
    fun `les consignes adaptent la recherche au SIRET disponible`() {
        val withSiret = qualibatVerificationInstructions(hasSiret = true)
        assertTrue(withSiret.contains("ne sont pas importées"))
        assertTrue(withSiret.contains("Copiez le SIRET"))
        assertTrue(withSiret.contains("activités et la validité"))

        val withoutSiret = qualibatVerificationInstructions(hasSiret = false)
        assertTrue(withoutSiret.contains("ne sont pas importées"))
        assertTrue(withoutSiret.contains("par son nom"))
        assertFalse(withoutSiret.contains("Copiez le SIRET"))
    }
}
