package himadri.tasks.originurlshortener.controllers

import himadri.tasks.originurlshortener.dtos.ShortenRequest
import himadri.tasks.originurlshortener.dtos.ShortenResponse
import himadri.tasks.originurlshortener.entities.UrlShorten
import himadri.tasks.originurlshortener.services.UrlShortenerService
import org.apache.commons.validator.routines.UrlValidator
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException


@RestController
class UrlShortenerController(
    private val urlShortenerService: UrlShortenerService,
    private val urlValidator: UrlValidator
) {

    val logger: Logger = LoggerFactory.getLogger(javaClass)

    @PostMapping
    fun createShortUrl(@RequestBody request: ShortenRequest): ResponseEntity<ShortenResponse> {
        validatingRequest(longUrl = request.urlLong, userId = request.userId)
        val result = urlShortenerService.createShortUrlEntry(request.urlLong, request.userId)
        logger.info("Created shortcode: $result for request: $request")
        return ResponseEntity.status(HttpStatus.CREATED).body(result)
    }

    @GetMapping("/{shortCode}")
    fun redirect(@PathVariable shortCode: String): ResponseEntity<Void> {
        val longUrl = urlShortenerService.getLongUrl(shortCode)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.status(HttpStatus.FOUND)
            .header("Location", longUrl)
            .build()
    }

    private fun validatingRequest(longUrl: String, userId: String) {
        require(longUrl.length < UrlShorten.LONG_URL_MAX_LENGTH) {
            "URL $longUrl cannot be longer than ${UrlShorten.LONG_URL_MAX_LENGTH}"
        }
        require(urlValidator.isValid(longUrl)) { "URL $longUrl is invalid" }

        require(userId.isNotBlank()) { "User ID $userId is invalid" }
        require(userId.length < UrlShorten.USER_ID_MAX_LENGTH) {
            "User ID $userId cannot be longer than ${UrlShorten.USER_ID_MAX_LENGTH}"
        }

        logger.info("Long URL $longUrl and User ID $userId are valid")
    }
}