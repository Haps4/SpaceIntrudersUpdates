package spaceIntruders.api.scoreboard

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import spaceIntruders.api.scoreboard.repository.ScoreRepository

@SpringBootTest(
    properties = [
        "scoreboard.api-key=test-key",
        "spring.datasource.url=jdbc:sqlite:build/test-scoreboard.db",
    ],
)
@AutoConfigureMockMvc
class ScoreboardApplicationTests(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val scoreRepository: ScoreRepository,
) {

    private val body = """{"username":"tester","score":100}"""

    @Test
    fun `POST ohne API-Key wird abgelehnt`() {
        mockMvc.post("/v1/newScore") {
            contentType = MediaType.APPLICATION_JSON
            content = body
        }.andExpect {
            status { isUnauthorized() }
            jsonPath("$.detail") { value("Missing api key") }
        }
    }

    @Test
    fun `POST mit falschem API-Key wird abgelehnt`() {
        mockMvc.post("/v1/newScore") {
            contentType = MediaType.APPLICATION_JSON
            header("X-API-Key", "falsch")
            content = body
        }.andExpect {
            status { isUnauthorized() }
            jsonPath("$.status") { value(401) }
            jsonPath("$.detail") { value("Provided api key is not valid") }
        }
    }

    @Test
    fun `POST mit richtigem API-Key speichert den Score`() {
        mockMvc.post("/v1/newScore") {
            contentType = MediaType.APPLICATION_JSON
            header("X-API-Key", "test-key")
            content = body
        }.andExpect { status { isCreated() } }
    }

    @Test
    fun `POST ueberschreibt den Score eines bestehenden Users`() {
        val name = "overwrite-tester"
        for ((score, expected) in listOf(500 to 500, 900 to 900, 200 to 200)) {
            mockMvc.post("/v1/newScore") {
                contentType = MediaType.APPLICATION_JSON
                header("X-API-Key", "test-key")
                content = """{"username":"$name","score":$score}"""
            }.andExpect {
                status { isCreated() }
                jsonPath("$.score") { value(expected) }
            }
        }
        val rows = scoreRepository.findAll().filter { it.username == name }
        assertEquals(1, rows.size)
        assertEquals(200, rows.single().score)
    }

    @Test
    fun `POST mit ungueltigem Score liefert 400`() {
        mockMvc.post("/v1/newScore") {
            contentType = MediaType.APPLICATION_JSON
            header("X-API-Key", "test-key")
            content = """{"username":"tester","score":-1}"""
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.detail") { value("Ungültiger Name oder Score") }
        }
    }

    @Test
    fun `GET braucht keinen API-Key`() {
        mockMvc.get("/v1/scores").andExpect { status { isOk() } }
    }
}
