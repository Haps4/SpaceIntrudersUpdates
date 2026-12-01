package spaceIntruders.api.scoreboard.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import spaceIntruders.api.scoreboard.service.model.Score

interface ScoreRepository : JpaRepository<Score, Int> {
    fun findTop10ByOrderByScoreDescIdAsc(): List<Score>

    fun findTop20ByUsernameContainingIgnoreCaseOrderByScoreDescIdAsc(username: String): List<Score>

    fun countByScoreGreaterThan(score: Int): Long

    fun findByUsername(username: String): Score?

    @Modifying
    @Query(
        value = """
            INSERT INTO score (username, score) VALUES (:username, :score)
            ON CONFLICT(username) DO UPDATE SET score = excluded.score
        """,
        nativeQuery = true,
    )
    fun upsert(@Param("username") username: String, @Param("score") score: Int)
}
