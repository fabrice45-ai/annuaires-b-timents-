package fr.annuairebatiment

import fr.annuairebatiment.data.RgeQuery
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URLDecoder

class RgeQueryTest {
    @Test
    fun `un SIRET produit un filtre exact`() {
        val url = RgeQuery(siret = "39914497100112").toUrl("https://example.test/lines")
        val decoded = URLDecoder.decode(url, "UTF-8")

        assertTrue(decoded.startsWith("https://example.test/lines?"))
        assertTrue(decoded.contains("size=25"))
        assertTrue(decoded.contains("qs=siret:39914497100112"))
    }

    @Test
    fun `un SIREN et un département utilisent des préfixes`() {
        val url = RgeQuery(siret = "399144971", location = "73")
            .toUrl("https://example.test/lines")
        val decoded = URLDecoder.decode(url, "UTF-8")

        assertTrue(decoded.contains("siret:399144971*"))
        assertTrue(decoded.contains("code_postal:73*"))
        assertTrue(decoded.contains(" AND "))
    }

    @Test
    fun `un code postal exact et un texte sont encodés`() {
        val url = RgeQuery(text = "ABAC Ingénierie", location = "73000")
            .toUrl("https://example.test/lines")
        val decoded = URLDecoder.decode(url, "UTF-8")

        assertTrue(decoded.contains("q=ABAC Ingénierie"))
        assertTrue(decoded.contains("code_postal:73000"))
        assertTrue(!decoded.contains("code_postal:73000*"))
    }

    @Test
    fun `une page départementale est limitée à dix mille lignes`() {
        val url = RgeQuery(location = "73", pageSize = 10_000)
            .toUrl("https://example.test/lines")
        val decoded = URLDecoder.decode(url, "UTF-8")

        assertTrue(decoded.contains("size=10000"))
        assertTrue(decoded.contains("code_postal:73*"))
        assertThrows(IllegalArgumentException::class.java) {
            RgeQuery(location = "73", pageSize = 10_001).toUrl("https://example.test/lines")
        }
    }

    @Test
    fun `un import national accepte une requête sans filtre`() {
        val url = RgeQuery(includeAll = true, pageSize = 10_000)
            .toUrl("https://example.test/lines")

        assertTrue(url.contains("size=10000"))
        assertTrue(!url.contains("qs="))
        assertTrue(!url.contains("q="))
    }

    @Test
    fun `une recherche sans critère est refusée`() {
        assertThrows(IllegalArgumentException::class.java) {
            RgeQuery().toUrl("https://example.test/lines")
        }
    }

    @Test
    fun `les identifiants et localisations invalides sont refusés`() {
        assertThrows(IllegalArgumentException::class.java) {
            RgeQuery(siret = "123").toUrl("https://example.test/lines")
        }
        assertThrows(IllegalArgumentException::class.java) {
            RgeQuery(location = "7300").toUrl("https://example.test/lines")
        }
        assertThrows(IllegalArgumentException::class.java) {
            RgeQuery(location = "2A").toUrl("https://example.test/lines")
        }
    }
}
