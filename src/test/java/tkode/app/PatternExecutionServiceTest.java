package tkode.app;

import org.junit.jupiter.api.Test;
import tkode.app.domain.PatternDetailView.ExecutionResult;
import tkode.app.domain.PatternMetadata;
import tkode.app.service.PatternCatalogService;
import tkode.app.service.PatternExecutionService;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class PatternExecutionServiceTest {

    private final PatternCatalogService catalogService = new PatternCatalogService();
    private final PatternExecutionService executionService = new PatternExecutionService();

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
}
