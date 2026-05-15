package himadri.tasks.originurlshortener.controllers

import himadri.tasks.originurlshortener.dtos.ErrorResponse
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageConversionException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@ControllerAdvice
class UrlShortenerExceptionHandler {

    private val logger: Logger = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(IllegalArgumentException::class, HttpMessageConversionException::class)
    fun handle(exception: RuntimeException) : ResponseEntity<ErrorResponse> {
        return ResponseEntity.badRequest()
            .contentType(MediaType.APPLICATION_JSON)
            .body(ErrorResponse(if (exception is IllegalArgumentException)
                exception.message!! else "Illegal request"))
    }

}