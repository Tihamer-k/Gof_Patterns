package tkode.app;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tkode.app.config.FirebaseTokenVerifier;
import tkode.app.domain.AuthenticatedUser;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @TestConfiguration
    static class StubAuthConfig {
        @Bean
        @Primary
        FirebaseTokenVerifier stubVerifier() {
            return token -> "valid-test-token".equals(token)
                    ? Optional.of(new AuthenticatedUser("uid-123", "dev@example.com", "Dev User", ""))
                    : Optional.empty();
        }
    }

    @Test
    void listsAllTwentyThreePatternsAndFiltersByCategory() throws Exception {
        mockMvc.perform(get("/api/v1/patterns"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(23)));

        mockMvc.perform(get("/api/v1/patterns").param("category", "CREATIONAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));
    }

    @Test
    void returnsRealJavaSourceFilesForPatternDetail() throws Exception {
        mockMvc.perform(get("/api/v1/patterns/decorator"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.metadata.id").value("decorator"))
                .andExpect(jsonPath("$.sourceFiles").isNotEmpty())
                .andExpect(jsonPath("$.sourceFiles[0].fileName").value("AmplifiedInstrument.java"));
    }

    @Test
    void returnsProblemDetailForUnknownPattern() throws Exception {
        mockMvc.perform(get("/api/v1/patterns/unknown-pattern"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Patrón no encontrado"));
    }

    @Test
    void executesPatternViaApiAndRejectsInvalidBody() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "inputs", Map.of("operation", "add", "operandA", 14, "operandB", 6)
        ));
        mockMvc.perform(post("/api/v1/patterns/strategy/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.consoleOutput").value(containsString("Suma: 20")));

        mockMvc.perform(post("/api/v1/patterns/strategy/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Error de validación"));
    }

    @Test
    void gradesQuizDeterministically() throws Exception {
        mockMvc.perform(get("/api/v1/quizzes").param("mode", "quick").param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));

        String submission = objectMapper.writeValueAsString(Map.of(
                "answers", List.of(
                        Map.of("questionId", "q-singleton", "selectedIndex", 1),
                        Map.of("questionId", "q-adapter", "selectedIndex", 0)
                )
        ));
        mockMvc.perform(post("/api/v1/quizzes/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submission))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").value(1))
                .andExpect(jsonPath("$.totalQuestions").value(2))
                .andExpect(jsonPath("$.percentage").value(50));
    }

    @Test
    void protectsMeEndpointWithFirebaseBearerToken() throws Exception {
        mockMvc.perform(get("/api/v1/me"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/me").header(HttpHeaders.AUTHORIZATION, "Bearer invalid"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/me").header(HttpHeaders.AUTHORIZATION, "Bearer valid-test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uid").value("uid-123"))
                .andExpect(jsonPath("$.email").value("dev@example.com"));
    }

    @Test
    void exposesHealthAndMetaEndpoints() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/api/v1/meta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patternCount").value(23));
    }

    @Test
    void supportsEnglishViaAcceptLanguageAndLangParam() throws Exception {
        mockMvc.perform(get("/api/v1/patterns/decorator").header(HttpHeaders.ACCEPT_LANGUAGE, "en-US,en;q=0.9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.metadata.categoryLabel").value("Structural"))
                .andExpect(jsonPath("$.metadata.difficulty").value("Intermediate"));

        mockMvc.perform(get("/api/v1/patterns/singleton").param("lang", "en"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.metadata.categoryLabel").value("Creational"))
                .andExpect(jsonPath("$.metadata.difficulty").value("Basic"));

        String execBody = objectMapper.writeValueAsString(Map.of(
                "inputs", Map.of("operation", "add", "operandA", 14, "operandB", 6)
        ));
        mockMvc.perform(post("/api/v1/patterns/strategy/execute")
                        .header(HttpHeaders.ACCEPT_LANGUAGE, "en")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(execBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keyTakeaway").value(containsString("Strategy lets you swap algorithms")));

        mockMvc.perform(get("/api/v1/quizzes").param("mode", "pattern").param("patternId", "singleton").param("limit", "1")
                        .header(HttpHeaders.ACCEPT_LANGUAGE, "en"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].question").value(containsString("single instance")));

        String submission = objectMapper.writeValueAsString(Map.of(
                "answers", List.of(Map.of("questionId", "q-singleton", "selectedIndex", 1))
        ));
        mockMvc.perform(post("/api/v1/quizzes/evaluate")
                        .header(HttpHeaders.ACCEPT_LANGUAGE, "en")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submission))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feedback[0].explanation").value(containsString("Singleton ensures")));

        mockMvc.perform(get("/api/v1/patterns/unknown-pattern").header(HttpHeaders.ACCEPT_LANGUAGE, "en"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Pattern not found"));

        mockMvc.perform(post("/api/v1/patterns/strategy/execute")
                        .header(HttpHeaders.ACCEPT_LANGUAGE, "en")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation error"));

        mockMvc.perform(get("/api/v1/me").header(HttpHeaders.ACCEPT_LANGUAGE, "en"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Authentication required"));

        mockMvc.perform(get("/api/v1/me")
                        .header(HttpHeaders.ACCEPT_LANGUAGE, "en")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"));
    }
}
