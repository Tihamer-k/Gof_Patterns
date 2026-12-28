package tkode.app;

import org.junit.jupiter.api.Test;
import tkode.app.domain.PatternDetailView.ExecutionResult;
import tkode.app.domain.PatternMetadata;
import tkode.app.service.PatternCatalogService;
import tkode.app.service.PatternExecutionService;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import tkode.app.domain.PatternDetailView.PublicQuizQuestion;
import tkode.app.service.QuizService;
import tkode.app.web.QuizController.QuizAnswer;

import static org.assertj.core.api.Assertions.assertThat;

class PatternExecutionServiceTest {

    private final PatternCatalogService catalogService = new PatternCatalogService();
    private final PatternExecutionService executionService = new PatternExecutionService();
    private final QuizService quizService = new QuizService();

    @Test
    void executesAllTwentyThreePatternsWithDefaultInputs() {
        List<PatternMetadata> patterns = catalogService.findAll(null, null);
        assertThat(patterns).hasSize(23);

        for (PatternMetadata pattern : patterns) {
            ExecutionResult result = executionService.execute(pattern, Map.of());
            assertThat(result.patternId()).isEqualTo(pattern.id());
            assertThat(result.steps()).isNotEmpty();
            assertThat(result.consoleOutput()).isNotBlank();
            assertThat(result.keyTakeaway()).isNotBlank();
        }
    }

    @Test
    void executesStrategyWithCustomOperands() {
        PatternMetadata strategy = catalogService.findMetadataById("strategy").orElseThrow();
        ExecutionResult result = executionService.execute(strategy, Map.of(
                "operation", "subtract",
                "operandA", 20,
                "operandB", 7
        ));
        assertThat(result.consoleOutput()).contains("Resta: 13");
    }

    @Test
    void executesDecoratorWithBothDecorators() {
        PatternMetadata decorator = catalogService.findMetadataById("decorator").orElseThrow();
        ExecutionResult result = executionService.execute(decorator, Map.of(
                "tuned", true,
                "amplified", true
        ));
        assertThat(result.consoleOutput())
                .contains("Playing basic instrument")
                .contains("Tuning the instrument")
                .contains("Amplifying the instrument");
    }

    @Test
    void verifiesAllTwentyThreePatternsAndQuizzesInEnglish() {
        List<PatternMetadata> esList = catalogService.findAll(null, null, Locale.forLanguageTag("es"));
        List<PatternMetadata> enList = catalogService.findAll(null, null, Locale.ENGLISH);
        assertThat(enList).hasSize(23);

        for (int i = 0; i < esList.size(); i++) {
            PatternMetadata es = esList.get(i);
            PatternMetadata en = enList.get(i);
            assertThat(en.id()).isEqualTo(es.id());
            assertThat(en.categoryLabel()).isNotEqualTo(es.categoryLabel());
            assertThat(en.difficulty()).isNotEqualTo(es.difficulty());
            assertThat(en.summary()).isNotBlank().isNotEqualTo(es.summary());
            assertThat(en.problem()).isNotBlank().isNotEqualTo(es.problem());
            assertThat(en.solution()).isNotBlank().isNotEqualTo(es.solution());
            assertThat(en.whenToUse()).hasSize(es.whenToUse().size());
            assertThat(en.pros()).hasSize(es.pros().size());
            assertThat(en.tradeoffs()).hasSize(es.tradeoffs().size());
            assertThat(en.participants()).hasSize(es.participants().size());
            assertThat(en.umlDiagram().relations()).hasSize(es.umlDiagram().relations().size());
            assertThat(en.umlDiagram().caption()).isNotBlank().isNotEqualTo(es.umlDiagram().caption());
            assertThat(en.parameters()).hasSize(es.parameters().size());

            ExecutionResult esRun = executionService.execute(es, Map.of(), Locale.forLanguageTag("es"));
            ExecutionResult enRun = executionService.execute(en, Map.of(), Locale.ENGLISH);
            assertThat(enRun.steps()).isNotEmpty();
            assertThat(enRun.keyTakeaway()).isNotBlank().isNotEqualTo(esRun.keyTakeaway());
        }

        List<PublicQuizQuestion> esQuizzes = quizService.getQuestions("all", null, 23, Locale.forLanguageTag("es"));
        List<PublicQuizQuestion> enQuizzes = quizService.getQuestions("all", null, 23, Locale.ENGLISH);
        assertThat(enQuizzes).hasSize(23);
        for (int i = 0; i < esQuizzes.size(); i++) {
            PublicQuizQuestion esQ = esQuizzes.get(i);
            PublicQuizQuestion enQ = enQuizzes.get(i);
            assertThat(enQ.id()).isEqualTo(esQ.id());
            assertThat(enQ.scenario()).isNotBlank().isNotEqualTo(esQ.scenario());
            assertThat(enQ.question()).isNotBlank().isNotEqualTo(esQ.question());
        }

        var esEval = quizService.evaluate(List.of(new QuizAnswer("q-singleton", 1)), Locale.forLanguageTag("es"));
        var enEval = quizService.evaluate(List.of(new QuizAnswer("q-singleton", 1)), Locale.ENGLISH);
        assertThat(enEval.score()).isEqualTo(esEval.score());
        assertThat(enEval.feedback().get(0).explanation())
                .isNotBlank()
                .isNotEqualTo(esEval.feedback().get(0).explanation());
    }
}
