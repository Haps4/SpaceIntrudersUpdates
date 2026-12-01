package spaceIntruders.api.scoreboard.service.error

import org.springframework.http.HttpStatus

class UnauthorizedException(
    message: String = "Unauthorized"
) : ApiException(message, HttpStatus.UNAUTHORIZED)