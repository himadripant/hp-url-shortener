package himadri.tasks.originurlshortener.entities

import jakarta.persistence.*
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.LocalDateTime

@Entity
@Table(name = "url_shorten")
@EntityListeners(AuditingEntityListener::class)
class UrlShorten(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "url_short", length = SHORT_URL_MAX_LENGTH, nullable = false, unique = true)
    val urlShort: String,

    @Column(name = "url_long", length = LONG_URL_MAX_LENGTH, nullable = false)
    val urlLong: String,

    @Column(name = "user_id", length = USER_ID_MAX_LENGTH, nullable = false)
    val userId: String,

    @CreatedDate
    @Column(name = "creation_datetime", nullable = false, updatable = false)
    var creationDatetime: LocalDateTime? = null,

    @Column(name = "is_active", nullable = false)
    val isActive: Boolean = true
) {
    companion object {
        const val SHORT_URL_MAX_LENGTH = 7
        const val LONG_URL_MAX_LENGTH = 256
        const val USER_ID_MAX_LENGTH = 64
    }

    override fun toString(): String = """
        id: $id, urlShort: $urlShort, urlLong: $urlLong, 
        userId: $userId, creationDatetime: $creationDatetime, isActive: $isActive
    """.trimIndent()
}