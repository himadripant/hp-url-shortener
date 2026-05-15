package himadri.tasks.originurlshortener.dtos

data class ShortenRequest(
    val urlLong: String,
    val userId: String
)