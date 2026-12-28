package fr.annuairebatiment.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class RgeApi(
    private val endpoint: String = DEFAULT_ENDPOINT,
    private val timeoutMillis: Int = 15_000
) : RgePageSource {
    override suspend fun search(query: RgeQuery?, nextUrl: String?): RgePage =
        withContext(Dispatchers.IO) {
            val requestUrl = nextUrl?.also {
                require(it.startsWith(NEXT_URL_PREFIX)) { "L'URL de pagination ADEME est invalide." }
            } ?: query?.toUrl(endpoint)
                ?: throw IllegalArgumentException("Une recherche ou une page suivante est requise.")
            val connection = URL(requestUrl).openConnection() as HttpURLConnection
            try {
                connection.requestMethod = "GET"
                connection.connectTimeout = timeoutMillis
                connection.readTimeout = timeoutMillis
                connection.setRequestProperty("Accept", "application/json")
                connection.setRequestProperty("User-Agent", "AnnuaireBatiment")
                val status = connection.responseCode
                val stream = if (status in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }
                val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (status !in 200..299) {
                    throw IllegalStateException("L'API ADEME a répondu HTTP $status.")
                }
                RgeJsonParser.parse(body)
            } finally {
                connection.disconnect()
            }
        }

    companion object {
        const val DEFAULT_ENDPOINT =
            "https://data.ademe.fr/data-fair/api/v1/datasets/liste-des-entreprises-rge-2/lines"
        private const val NEXT_URL_PREFIX =
            "https://data.ademe.fr/data-fair/api/v1/datasets/"
    }
}
