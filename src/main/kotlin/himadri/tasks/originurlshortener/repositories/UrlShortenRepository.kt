package himadri.tasks.originurlshortener.repositories

import himadri.tasks.originurlshortener.entities.UrlShorten
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository

@Repository
interface UrlShortenRepository : CrudRepository<UrlShorten, Long> {
    fun findByUrlShort(urlShort: String): UrlShorten?
}