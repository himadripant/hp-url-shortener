package himadri.tasks.originurlshortener

import org.apache.commons.validator.routines.UrlValidator
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import org.springframework.data.jpa.repository.config.EnableJpaAuditing

@SpringBootApplication
@EnableJpaAuditing
class HpUrlShortenerApplication {

        @Bean
        fun urlValidator(): UrlValidator = UrlValidator(arrayOf("http", "https"))
}

fun main(args: Array<String>) {
    runApplication<HpUrlShortenerApplication>(*args)
}
