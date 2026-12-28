package tkode.app.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tkode.app.config.LocaleSupport;
import tkode.app.domain.PatternDetailView.PublicQuizQuestion;
import tkode.app.domain.PatternDetailView.QuizEvaluation;
import tkode.app.service.QuizService;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/v1/quizzes")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping
    public List<PublicQuizQuestion> getQuiz(
            @RequestParam(defaultValue = "quick") String mode,
            @RequestParam(required = false) String patternId,
            @RequestParam(defaultValue = "5") @Min(1) @Max(23) int limit,
            @RequestParam(required = false) String lang,
            HttpServletRequest request
    ) {
        Locale locale = LocaleSupport.resolve(request, lang);
        return quizService.getQuestions(mode, patternId, Math.clamp(limit, 1, 23), locale);
    }

    @PostMapping("/evaluate")
    public QuizEvaluation evaluateQuiz(
            @RequestParam(required = false) String lang,
            @Valid @RequestBody QuizSubmissionRequest httpBody,
            HttpServletRequest request
    ) {
        Locale locale = LocaleSupport.resolve(request, lang);
        return quizService.evaluate(httpBody.answers(), locale);
    }

    public record QuizAnswer(
            @NotBlank(message = "El identificador de pregunta es obligatorio.")
            String questionId,
            @Min(value = 0, message = "El índice de respuesta debe ser >= 0.")
            @Max(value = 3, message = "El índice de respuesta debe ser <= 3.")
            int selectedIndex
    ) {}

    public record QuizSubmissionRequest(
            @NotEmpty(message = "Debes enviar al menos una respuesta.")
            @Size(max = 25, message = "Demasiadas respuestas en un solo intento.")
            List<@Valid QuizAnswer> answers
    ) {}
}
