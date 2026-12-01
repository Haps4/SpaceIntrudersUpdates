package spaceIntruders.api.scoreboard.service.model

data class RankedScore(
    val rank: Long,
    val username: String,
    val score: Int,
)