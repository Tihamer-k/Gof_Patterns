package tkode.app.web;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import tkode.app.config.LocaleSupport;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(PatternNotFoundException.class)
    public ProblemDetail handleNotFound(PatternNotFoundException ex, HttpServletRequest request) {
        Locale locale = LocaleSupport.resolve(request, request.getParameter("lang"));
        String detail = LocaleSupport.tr(
                locale,
                "No se encontró el patrón solicitado: " + ex.getPatternId(),
                "Pattern not found: " + ex.getPatternId()
        );
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, detail);
        problem.setTitle(LocaleSupport.tr(locale, "Patrón no encontrado", "Pattern not found"));
        problem.setType(URI.create("https://gof-patterns.dev/errors/pattern-not-found"));
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleBadArgument(IllegalArgumentException ex, HttpServletRequest request) {
        Locale locale = LocaleSupport.resolve(request, request.getParameter("lang"));
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle(LocaleSupport.tr(locale, "Solicitud inválida", "Invalid request"));
        problem.setType(URI.create("https://gof-patterns.dev/errors/bad-request"));
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Locale locale = LocaleSupport.resolve(request, request.getParameter("lang"));
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                LocaleSupport.tr(
                        locale,
                        "Uno o más campos de la solicitud no son válidos.",
                        "One or more request fields are invalid."
                )
        );
        problem.setTitle(LocaleSupport.tr(locale, "Error de validación", "Validation error"));
        problem.setType(URI.create("https://gof-patterns.dev/errors/validation-error"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errors", fieldErrors);
        return problem;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex, HttpServletRequest request) {
        Locale locale = LocaleSupport.resolve(request, request.getParameter("lang"));
        log.error("Unexpected error handling {}", request.getRequestURI(), ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                LocaleSupport.tr(
                        locale,
                        "Ocurrió un error inesperado al procesar la solicitud.",
                        "An unexpected error occurred while processing the request."
                )
        );
        problem.setTitle(LocaleSupport.tr(locale, "Error interno", "Internal error"));
        problem.setType(URI.create("https://gof-patterns.dev/errors/internal-error"));
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }
}
