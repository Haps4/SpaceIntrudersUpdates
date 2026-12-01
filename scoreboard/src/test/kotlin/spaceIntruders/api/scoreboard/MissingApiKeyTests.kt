package spaceIntruders.api.scoreboard

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post

@SpringBootTest(
    properties = [
        "scoreboard.api-key=",
        "spring.datasource.url=jdbc:sqlite:build/test-scoreboard.db",
    ],
)
@AutoConfigureMockMvc
class MissingApiKeyTests(@Autowired private val mockMvc: MockMvc) {

    @Test
    fun `POST ohne konfigurierten Server-Key liefert 500`() {
        mockMvc.post("/v1/newScore") {
            contentType = MediaType.APPLICATION_JSON
            header("X-API-Key", "irgendwas")
            content = """{"username":"tester","score":100}"""
        }.andExpect {
            status { isInternalServerError() }
            jsonPath("$.detail") { value("Service API key is empty") }
        }
    }
}
