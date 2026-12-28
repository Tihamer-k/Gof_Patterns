package tkode.app.domain;

import java.util.List;
import java.util.Map;

public record PatternDetailView(
        PatternMetadata metadata,
        String markdownDoc,
        List<SourceFileView> sourceFiles
) {
    public record SourceFileView(String fileName, String relativePath, String content) {}

    public record ExecutionStep(int step, String actor, String action, String detail) {}

    public record ExecutionResult(
            String patternId,
            String patternName,
            PatternCategory category,
            Map<String, Object> inputs,
            List<ExecutionStep> steps,
            String consoleOutput,
            String keyTakeaway,
            long durationMs
    ) {}

    public record QuizQuestion(
            String id,
            String patternId,
            String patternName,
            PatternCategory category,
            String scenario,
            String question,
            List<String> options,
            int correctIndex,
            String explanation
    ) {}

    public record PublicQuizQuestion(
            String id,
            String patternId,
            String patternName,
            PatternCategory category,
            String scenario,
            String question,
            List<String> options
    ) {
        public static PublicQuizQuestion from(QuizQuestion q) {
            return new PublicQuizQuestion(
                    q.id(),
                    q.patternId(),
                    q.patternName(),
                    q.category(),
                    q.scenario(),
                    q.question(),
                    q.options()
            );
        }
    }

    public record QuizFeedback(
            String questionId,
            String patternId,
            String patternName,
            int selectedIndex,
            int correctIndex,
            boolean correct,
            String explanation
    ) {}

    public record QuizEvaluation(
            int score,
            int totalQuestions,
            int percentage,
            List<QuizFeedback> feedback
    ) {}
}
