package fr.annuairebatiment

import fr.annuairebatiment.data.PublicCompanyQuery
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PublicCompanyQueryTest {
    @Test
    fun `la recherche construction utilise les paramètres minimaux`() {
        val url = PublicCompanyQuery().toUrl("https://example.test/search")

        assertTrue(url.startsWith("https://example.test/search?"))
        assertTrue(url.contains("section_activite_principale=F"))
        assertTrue(url.contains("etat_administratif=A"))
        assertTrue(url.contains("minimal=true"))
        assertTrue(url.contains("include=siege"))
        assertTrue(url.contains("per_page=25"))
        assertTrue(url.contains("page=1"))
    }

    @Test
    fun `les critères sont encodés et le département normalisé`() {
        val url = PublicCompanyQuery(
            text = "Dupont Bâtiment",
            department = "2a",
            constructionOnly = false,
            activeOnly = false,
            page = 2
        ).toUrl("https://example.test/search")

        assertTrue(url.contains("q=Dupont+B%C3%A2timent"))
        assertTrue(url.contains("departement=2A"))
        assertTrue(url.contains("page=2"))
        assertTrue(!url.contains("section_activite_principale"))
        assertTrue(!url.contains("etat_administratif"))
    }

    @Test
    fun `une recherche sans critère metier est refusée`() {
        assertThrows(IllegalArgumentException::class.java) {
            PublicCompanyQuery(
                constructionOnly = false,
                activeOnly = true
            ).toUrl("https://example.test/search")
        }
    }

    @Test
    fun `un département invalide est refusé`() {
        assertThrows(IllegalArgumentException::class.java) {
            PublicCompanyQuery(department = "Paris").toUrl("https://example.test/search")
        }
    }

    @Test
    fun `une page invalide est refusée`() {
        assertThrows(IllegalArgumentException::class.java) {
            PublicCompanyQuery(page = 0).toUrl("https://example.test/search")
        }
    }
}
