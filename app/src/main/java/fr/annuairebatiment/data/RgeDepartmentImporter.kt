package fr.annuairebatiment.data

data class RgeDepartmentProgress(
    val processed: Int,
    val total: Int,
    val companiesAdded: Int,
    val qualificationsAdded: Int,
    val duplicates: Int
)

data class RgeDepartmentResult(
    val processed: Int,
    val companiesAdded: Int,
    val qualificationsAdded: Int,
    val duplicates: Int
)

interface RgePageSource {
    suspend fun search(query: RgeQuery? = null, nextUrl: String? = null): RgePage
}

interface RgeBatchImporter {
    suspend fun importRge(rows: List<RgeImportRow>): RgeImportResult
}

class RgeDepartmentImporter(
    private val source: RgePageSource,
    private val batchImporter: RgeBatchImporter
) {
    suspend fun firstPage(query: RgeQuery): RgePage = source.search(query = query)

    suspend fun import(
        firstPage: RgePage,
        onProgress: (RgeDepartmentProgress) -> Unit = {}
    ): RgeDepartmentResult {
        var page = firstPage
        var processed = 0
        var companiesAdded = 0
        var qualificationsAdded = 0
        var duplicates = 0
        while (true) {
            val result = batchImporter.importRge(page.results.map { it.toImportRow() })
            processed += page.results.size
            companiesAdded += result.companiesAdded
            qualificationsAdded += result.qualificationsAdded
            duplicates += result.duplicates
            onProgress(
                RgeDepartmentProgress(
                    processed = processed,
                    total = firstPage.total,
                    companiesAdded = companiesAdded,
                    qualificationsAdded = qualificationsAdded,
                    duplicates = duplicates
                )
            )
            val nextUrl = page.nextUrl ?: break
            page = source.search(nextUrl = nextUrl)
        }
        return RgeDepartmentResult(
            processed = processed,
            companiesAdded = companiesAdded,
            qualificationsAdded = qualificationsAdded,
            duplicates = duplicates
        )
    }
}
