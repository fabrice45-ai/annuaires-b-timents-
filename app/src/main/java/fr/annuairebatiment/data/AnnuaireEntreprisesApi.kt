package fr.annuairebatiment.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class AnnuaireEntreprisesApi(
    private val endpoint: String = DEFAULT_ENDPOINT,
    private val timeoutMillis: Int = 15_000
) {
    suspend fun search(query: PublicCompanyQuery): PublicCompanyPage = withContext(Dispatchers.IO) {
        val connection = URL(query.toUrl(endpoint)).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = timeoutMillis
            connection.readTimeout = timeoutMillis
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "AnnuaireBatiment/0.2")
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) {
                val detail = PublicCompanyJsonParser.errorMessage(body)
                throw IllegalStateException(
                    if (detail.isNullOrBlank()) {
                        "L'API a répondu HTTP $status."
                    } else {
                        "L'API a répondu HTTP $status : $detail"
                    }
                )
            }
            PublicCompanyJsonParser.parse(body)
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        const val DEFAULT_ENDPOINT = "https://recherche-entreprises.api.gouv.fr/search"
    }
}
