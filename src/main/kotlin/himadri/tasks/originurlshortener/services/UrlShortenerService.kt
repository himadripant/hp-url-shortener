package himadri.tasks.originurlshortener.services

import himadri.tasks.originurlshortener.dtos.ShortenResponse
import himadri.tasks.originurlshortener.entities.UrlShorten
import himadri.tasks.originurlshortener.repositories.UrlShortenRepository
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UrlShortenerService(private val repository: UrlShortenRepository) {

    val log: Logger = LoggerFactory.getLogger(javaClass)

    companion object {
        private const val SHORT_URL_LENGTH = 7
        private val allowedChars = ('A'..'Z') + ('a'..'z') + ('0'..'9')
    }

    @Transactional
    fun createShortUrlEntry(longUrl: String, userId: String): ShortenResponse {
        val shortCode = generateShortCodeAndSaveWithRetry(longUrl, userId)
        log.info("Creating shortcode: $shortCode for user: $userId and longUrl: $longUrl")
        return ShortenResponse(shortCode.urlShort, shortCode.userId, shortCode.urlLong)
    }

    fun generateShortCodeAndSaveWithRetry(longUrl: String, userId: String, maxRetries: Int = 10): UrlShorten {
        repeat(maxRetries) { i ->
            val shortCode = generateShortCode()
            try {
                return repository.save(UrlShorten(urlShort = shortCode, urlLong = longUrl, userId = userId))
            } catch (e: DataIntegrityViolationException) {
                log.error("Error creating shortcode due to hitting the unique constraint on shortcode ${i + 1} times", e)
            }
        }
        throw IllegalStateException("Failed to generate unique code after $maxRetries attempts")
    }

    private fun generateShortCode() = (1..SHORT_URL_LENGTH)
        .map { allowedChars.random() }
        .joinToString("")

    fun getLongUrl(shortCode: String): String? {
        return repository.findByUrlShort(shortCode)?.urlLong
    }
}