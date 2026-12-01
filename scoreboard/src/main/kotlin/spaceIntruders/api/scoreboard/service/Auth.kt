package spaceIntruders.api.scoreboard.service

import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import spaceIntruders.api.scoreboard.config.ApiKeyProperties
import spaceIntruders.api.scoreboard.service.error.ApiException
import spaceIntruders.api.scoreboard.service.error.UnauthorizedException
import java.security.MessageDigest

@Service
class Auth(private val apiConfig: ApiKeyProperties) {

    fun compareApiKey(clientKey: String?) {
        if (apiConfig.apiKey.isEmpty())
            throw ApiException("Service API key is empty", HttpStatus.INTERNAL_SERVER_ERROR)

        if (clientKey.isNullOrEmpty())
            throw UnauthorizedException("Missing api key")

        if (!MessageDigest.isEqual(apiConfig.apiKey.toByteArray(), clientKey.toByteArray()))
            throw UnauthorizedException("Provided api key is not valid")
    }
}
