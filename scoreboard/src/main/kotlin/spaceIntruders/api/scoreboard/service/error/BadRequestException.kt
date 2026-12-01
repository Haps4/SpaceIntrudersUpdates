package spaceIntruders.api.scoreboard.service.error

import org.springframework.http.HttpStatus

class BadRequestException(message: String) : ApiException(message, HttpStatus.BAD_REQUEST)
