package spaceIntruders.api.scoreboard.repository

import org.springframework.data.jpa.repository.JpaRepository
import spaceIntruders.api.scoreboard.service.model.Score

interface ScoreRepository : JpaRepository<Score, Int> {
    fun findTop10ByOrderByScoreDescIdAsc(): List<Score>

    fun findTop20ByUsernameContainingIgnoreCaseOrderByScoreDescIdAsc(username: String): List<Score>

    fun countByScoreGreaterThan(score: Int): Long
}
