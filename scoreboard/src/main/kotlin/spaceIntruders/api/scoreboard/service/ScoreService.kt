package spaceIntruders.api.scoreboard.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import spaceIntruders.api.scoreboard.repository.ScoreRepository
import spaceIntruders.api.scoreboard.service.model.RankedScore
import spaceIntruders.api.scoreboard.service.model.Score

@Service
class ScoreService(private val scoreRepository: ScoreRepository) {

    fun getTopScores(): List<RankedScore> {
        val top = scoreRepository.findTop10ByOrderByScoreDescIdAsc()
        var rank = 0L
        return top.mapIndexed { i, s ->
            if (i == 0 || s.score != top[i - 1].score) rank = i + 1L
            RankedScore(rank, s.username, s.score)
        }
    }

    fun searchByUsername(query: String): List<RankedScore> =
        scoreRepository.findTop20ByUsernameContainingIgnoreCaseOrderByScoreDescIdAsc(query)
            .map { RankedScore(scoreRepository.countByScoreGreaterThan(it.score) + 1, it.username, it.score) }

    @Transactional
    fun addScore(username: String, score: Int): Score {
        scoreRepository.upsert(username, score)
        return scoreRepository.findByUsername(username)
            ?: error("Score für '$username' nach dem Speichern nicht gefunden")
    }
}
