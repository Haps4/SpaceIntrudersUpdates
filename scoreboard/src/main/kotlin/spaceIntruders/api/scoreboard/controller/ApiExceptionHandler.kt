package spaceIntruders.api.scoreboard.controller

import org.slf4j.LoggerFactory
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import spaceIntruders.api.scoreboard.service.error.ApiException

@RestControllerAdvice
class ApiExceptionHandler {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(ApiException::class)
    fun handleApiException(ex: ApiException): ResponseEntity<ProblemDetail> {
        if (ex.status.is5xxServerError) log.error(ex.message) else log.debug(ex.message)
        val problem = ProblemDetail.forStatusAndDetail(ex.status, ex.message ?: ex.status.reasonPhrase)
        return ResponseEntity.status(ex.status).body(problem)
    }
}
