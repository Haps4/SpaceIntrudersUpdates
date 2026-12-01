package spaceIntruders.api.scoreboard.controller

import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import spaceIntruders.api.scoreboard.service.Auth
import spaceIntruders.api.scoreboard.service.model.RankedScore
import spaceIntruders.api.scoreboard.service.model.Score
import spaceIntruders.api.scoreboard.service.ScoreService
import spaceIntruders.api.scoreboard.service.error.BadRequestException

@RestController
class ScoreboardController(
    private val scoreService: ScoreService,
    private val auth: Auth,
) {

    @GetMapping("/v1/scores")
    fun getTopScores(): List<RankedScore> = scoreService.getTopScores()

    @GetMapping("/v1/scores/search")
    fun searchScores(@RequestParam username: String): List<RankedScore> {
        val query = username.trim()
        if (query.isEmpty() || query.length > 32) {
            throw BadRequestException("Suchbegriff muss 1–32 Zeichen lang sein")
        }
        return scoreService.searchByUsername(query)
    }

    @PostMapping("/v1/newScore")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "apiKey")
    fun addNewScore(
        @Parameter(hidden = true) @RequestHeader("X-API-Key", required = false) apiKey: String?,
        @RequestBody score: Score,
    ): Score {
        auth.compareApiKey(apiKey)
        val username = score.username.trim()
        if (username.isEmpty() || username.length > 32 || score.score < 0) {
            throw BadRequestException("Ungültiger Name oder Score")
        }
        return scoreService.addScore(username, score.score)
    }
}
