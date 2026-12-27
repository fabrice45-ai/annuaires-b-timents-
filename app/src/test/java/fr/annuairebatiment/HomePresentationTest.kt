package fr.annuairebatiment

import fr.annuairebatiment.ui.companyInitials
import fr.annuairebatiment.ui.homeInsuranceLabel
import fr.annuairebatiment.ui.homeQualificationLabel
import fr.annuairebatiment.ui.insuranceCountLabel
import fr.annuairebatiment.ui.qualificationCountLabel
import fr.annuairebatiment.util.ExpiryStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class HomePresentationTest {
    @Test
    fun `les initiales sont courtes et lisibles`() {
        assertEquals("AI", companyInitials("ABAC INGENIERIE"))
        assertEquals("AB", companyInitials("ABAC"))
        assertEquals("ET", companyInitials("entreprise test"))
        assertEquals("PL", companyInitials("Plomberie"))
        assertEquals("?", companyInitials(" "))
    }

    @Test
    fun `les statuts assurance utilisent un langage simple`() {
        assertEquals("Assurance à jour", homeInsuranceLabel(ExpiryStatus.VALID))
        assertEquals("Assurance : bientôt", homeInsuranceLabel(ExpiryStatus.EXPIRING_SOON))
        assertEquals("Assurance expirée", homeInsuranceLabel(ExpiryStatus.EXPIRED))
        assertEquals("Assurance à voir", homeInsuranceLabel(ExpiryStatus.UNKNOWN))
    }

    @Test
    fun `les statuts RGE restent explicites`() {
        assertEquals("RGE à jour", homeQualificationLabel(ExpiryStatus.VALID))
        assertEquals("RGE : bientôt", homeQualificationLabel(ExpiryStatus.EXPIRING_SOON))
        assertEquals("RGE expiré", homeQualificationLabel(ExpiryStatus.EXPIRED))
        assertEquals("RGE à vérifier", homeQualificationLabel(ExpiryStatus.UNKNOWN))
    }

    @Test
    fun `les compteurs accordent les libellés`() {
        assertEquals("Aucun label RGE", qualificationCountLabel(0))
        assertEquals("1 label RGE", qualificationCountLabel(1))
        assertEquals("2 labels RGE", qualificationCountLabel(2))
        assertEquals("0 assurance", insuranceCountLabel(0))
        assertEquals("1 assurance", insuranceCountLabel(1))
        assertEquals("2 assurances", insuranceCountLabel(2))
    }
}
