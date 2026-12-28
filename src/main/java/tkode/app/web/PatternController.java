package tkode.app.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tkode.app.config.LocaleSupport;
import tkode.app.domain.PatternCategory;
import tkode.app.domain.PatternDetailView;
import tkode.app.domain.PatternDetailView.ExecutionResult;
import tkode.app.domain.PatternMetadata;
import tkode.app.service.PatternCatalogService;
import tkode.app.service.PatternExecutionService;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/patterns")
public class PatternController {

    private final PatternCatalogService catalogService;
    private final PatternExecutionService executionService;

    public PatternController(PatternCatalogService catalogService, PatternExecutionService executionService) {
        this.catalogService = catalogService;
        this.executionService = executionService;
    }

    @GetMapping
    public List<PatternMetadata> listPatterns(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String lang,
            HttpServletRequest request
    ) {
        Locale locale = LocaleSupport.resolve(request, lang);
        PatternCategory parsedCategory = parseCategory(category, locale);
        return catalogService.findAll(parsedCategory, q, locale);
    }

    @GetMapping("/{id}")
    public PatternDetailView getPattern(
            @PathVariable String id,
            @RequestParam(required = false) String lang,
            HttpServletRequest request
    ) {
        Locale locale = LocaleSupport.resolve(request, lang);
        return catalogService.findDetailById(id, locale)
                .orElseThrow(() -> new PatternNotFoundException(id));
    }

    @PostMapping("/{id}/execute")
    public ExecutionResult executePattern(
            @PathVariable String id,
            @RequestParam(required = false) String lang,
            @Valid @RequestBody ExecutePatternRequest httpBody,
            HttpServletRequest request
    ) {
        Locale locale = LocaleSupport.resolve(request, lang);
        PatternMetadata metadata = catalogService.findMetadataById(id, locale)
                .orElseThrow(() -> new PatternNotFoundException(id));
        return executionService.execute(metadata, httpBody.inputs(), locale);
    }

    private PatternCategory parseCategory(String raw, Locale locale) {
        if (raw == null || raw.isBlank() || raw.equalsIgnoreCase("ALL")) {
            return null;
        }
        try {
            return PatternCategory.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(LocaleSupport.tr(
                    locale,
                    "Categoría inválida: " + raw + ". Usa CREATIONAL, STRUCTURAL o BEHAVIORAL.",
                    "Invalid category: " + raw + ". Use CREATIONAL, STRUCTURAL, or BEHAVIORAL."
            ));
        }
    }

    public record ExecutePatternRequest(
            @NotNull(message = "El objeto inputs es obligatorio.")
            @Size(max = 20, message = "No se permiten más de 20 parámetros de entrada.")
            Map<String, Object> inputs
    ) {}
}
