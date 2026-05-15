package himadri.tasks.originurlshortener

import himadri.tasks.originurlshortener.dtos.ErrorResponse
import himadri.tasks.originurlshortener.dtos.ShortenRequest
import himadri.tasks.originurlshortener.dtos.ShortenResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.test.web.servlet.client.expectBody
import java.util.regex.Pattern

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class HpUrlShortenerApplicationTests(
    @Autowired private val restTestClient: RestTestClient
) {
    @Test
    fun `should return 400 bad request for FTP scheme in request`() {
        arrayOf("ftp", "ssh", "sftp", "smtp", "mailto", "tel", "file").forEach { scheme ->
            restTestClient.post().uri("/")
                .body(ShortenRequest(urlLong = "${scheme}://invalid.com", userId = "developer"))
                .exchange()
                .expectStatus().isBadRequest
                .expectBody<ErrorResponse>()
                .value { error ->
                    assertThat(error).isNotNull
                    assertThat(error!!.message).matches("URL .+ is invalid")
                }
        }
    }

    @Test
    fun `should return 400 bad request for invalid URL in request`() {
        restTestClient.post().uri("/")
            .body(ShortenRequest(urlLong = "http/;invalid.com", userId = "developer"))
            .exchange()
            .expectStatus().isBadRequest
            .expectBody<ErrorResponse>()
            .value { error ->
                assertThat(error).isNotNull
                assertThat(error!!.message).matches("URL .+ is invalid")
            }
    }

    @Test
    fun `should return 400 bad request for very long URL in request`() {
        restTestClient.post().uri("/")
            .body(ShortenRequest(urlLong = "http//www.invalid-1111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111.com",
                userId = "developer"))
            .exchange()
            .expectStatus().isBadRequest
            .expectBody<ErrorResponse>()
            .value { error ->
                assertThat(error).isNotNull
                assertThat(error!!.message).matches("URL .+ cannot be longer than 256")
            }
    }

    @Test
    fun `should return 400 bad request for invalid user id in request`() {
        restTestClient.post().uri("/")
            .body(ShortenRequest(urlLong = "http://valid.com", userId = ""))
            .exchange()
            .expectStatus().isBadRequest
            .expectBody<ErrorResponse>()
            .value { error ->
                assertThat(error).isNotNull
                assertThat(error!!.message).matches("User ID .* is invalid")
            }
    }

    @Test
    fun `should return 400 bad request for very long user id in request`() {
        restTestClient.post().uri("/")
            .body(ShortenRequest(urlLong = "http://valid.com", userId = "invalidUser111111111111111111111111111111111111111111111111111111111111"))
            .exchange()
            .expectStatus().isBadRequest
            .expectBody<ErrorResponse>()
            .value { error ->
                assertThat(error).isNotNull
                assertThat(error!!.message).matches("User ID .* cannot be longer than 64")
            }
    }

    @Test
    fun `should return successfully for valid request`() {
        val validSchemes = arrayOf("http", "https")
        val shortCodePattern = Pattern.compile("^[a-zA-Z0-9]{7}$")
        (1..100).forEach { index ->
            val request = ShortenRequest(
                urlLong = "${if ((index % 2) == 0) validSchemes[0] else validSchemes[1]}://valid.com",
                userId = "validUser-${index}",
            )
            restTestClient.post().uri("/")
                .body(request)
                .exchangeSuccessfully()
                .expectStatus().is2xxSuccessful
                .expectBody<ShortenResponse>()
                .value { shortened ->
                    assertThat(shortened).isNotNull
                    assertThat(shortened!!.userId).isEqualTo(request.userId)
                    assertThat(shortened.urlLong).isEqualTo(request.urlLong)
                    assertThat(shortened.shortCode).matches(shortCodePattern)
                    validateShortCode(shortCode = shortened.shortCode, longUrl = shortened.urlLong)
                }
        }
    }

    /**
     * Retrieving the generated short URL codes and asserting the redirection to full URL
     */
    private fun validateShortCode(shortCode: String, longUrl: String) {
        restTestClient.get().uri("/${shortCode}")
        .exchange()
        .expectStatus().is3xxRedirection
        .expectHeader().value("Location") { location -> assertThat(location).isEqualTo(longUrl) }
    }

}
