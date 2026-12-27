package fr.annuairebatiment

import fr.annuairebatiment.data.RgeBatchImporter
import fr.annuairebatiment.data.RgeDepartmentImporter
import fr.annuairebatiment.data.RgeDepartmentProgress
import fr.annuairebatiment.data.RgeImportResult
import fr.annuairebatiment.data.RgeImportRow
import fr.annuairebatiment.data.RgePage
import fr.annuairebatiment.data.RgePageSource
import fr.annuairebatiment.data.RgeQualification
import fr.annuairebatiment.data.RgeQuery
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RgeDepartmentImporterTest {
    @Test
    fun `import parcourt les pages et accumule les résultats`() = runBlocking {
        val firstPage = page(
            ids = listOf("a", "b"),
            total = 3,
            nextUrl = "https://data.ademe.fr/data-fair/api/v1/datasets/test/lines?after=2"
        )
        val secondPage = page(ids = listOf("c"), total = 3)
        val source = FakeSource(listOf(secondPage))
        val batches = mutableListOf<Int>()
        val importer = RgeDepartmentImporter(
            source = source,
            batchImporter = FakeBatchImporter(batches) { rows ->
                RgeImportResult(
                    companiesAdded = rows.size,
                    qualificationsAdded = rows.size,
                    duplicates = 0
                )
            }
        )
        val progress = mutableListOf<RgeDepartmentProgress>()

        val result = importer.import(firstPage) { progress.add(it) }

        assertEquals(3, result.processed)
        assertEquals(3, result.companiesAdded)
        assertEquals(3, result.qualificationsAdded)
        assertEquals(0, result.duplicates)
        assertEquals(listOf(2, 1), batches)
        assertEquals(listOf(2, 3), progress.map { it.processed })
        assertEquals(listOf("https://data.ademe.fr/data-fair/api/v1/datasets/test/lines?after=2"), source.nextUrls)
    }

    @Test
    fun `import additionne les doublons de chaque page`() = runBlocking {
        val firstPage = page(ids = listOf("a"), total = 2, nextUrl = "https://data.ademe.fr/next")
        val secondPage = page(ids = listOf("b"), total = 2)
        val importer = RgeDepartmentImporter(
            source = FakeSource(listOf(secondPage)),
            batchImporter = FakeBatchImporter(mutableListOf()) {
                RgeImportResult(companiesAdded = 1, qualificationsAdded = 2, duplicates = 3)
            }
        )

        val result = importer.import(firstPage)

        assertEquals(2, result.processed)
        assertEquals(2, result.companiesAdded)
        assertEquals(4, result.qualificationsAdded)
        assertEquals(6, result.duplicates)
    }

    @Test
    fun `annulation arrête la page suivante`() {
        val firstPage = page(ids = listOf("a"), total = 2, nextUrl = "https://data.ademe.fr/next")
        val source = FakeSource(emptyList(), CancellationException("annulé"))
        val batches = mutableListOf<Int>()
        val importer = RgeDepartmentImporter(
            source = source,
            batchImporter = FakeBatchImporter(batches) {
                RgeImportResult(companiesAdded = 1, qualificationsAdded = 1, duplicates = 0)
            }
        )

        val error = org.junit.Assert.assertThrows(CancellationException::class.java) {
            runBlocking { importer.import(firstPage) }
        }

        assertEquals("annulé", error.message)
        assertEquals(listOf(1), batches)
        assertTrue(source.nextUrls.contains("https://data.ademe.fr/next"))
    }

    private fun page(ids: List<String>, total: Int, nextUrl: String? = null) = RgePage(
        results = ids.map { id ->
            RgeQualification(
                id = id,
                siret = "39914497100112",
                companyName = "ABAC INGENIERIE",
                address = "53 RUE DE LA REPUBLIQUE",
                postalCode = "73000",
                city = "BARBERAZ",
                department = "73",
                activity = "Etudes énergétiques",
                qualificationCode = "1331",
                qualificationName = "Etude thermique réglementaire",
                certificateName = "Certificat OPQIBI",
                organism = "opqibi",
                domain = "Etude thermique reglementaire",
                startDate = "2026-02-01",
                endDate = "2027-02-01",
                qualificationUrl = "https://www.opqibi.com/fiche/3312"
            )
        },
        total = total,
        nextUrl = nextUrl
    )

    private class FakeSource(
        private val pages: List<RgePage>,
        private val error: Exception? = null
    ) : RgePageSource {
        val nextUrls = mutableListOf<String>()

        override suspend fun search(query: RgeQuery?, nextUrl: String?): RgePage {
            if (nextUrl != null) nextUrls.add(nextUrl)
            error?.let { throw it }
            return pages.first()
        }
    }

    private class FakeBatchImporter(
        private val batches: MutableList<Int>,
        private val result: (List<RgeImportRow>) -> RgeImportResult
    ) : RgeBatchImporter {
        override suspend fun importRge(rows: List<RgeImportRow>): RgeImportResult {
            batches.add(rows.size)
            return result(rows)
        }
    }
}
