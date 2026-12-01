package spaceIntruders.api.scoreboard.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "scoreboard")
data class ApiKeyProperties(
    val apiKey: String = "",
)
