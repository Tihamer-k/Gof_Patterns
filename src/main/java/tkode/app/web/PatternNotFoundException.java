package tkode.app.web;

public class PatternNotFoundException extends RuntimeException {
    public PatternNotFoundException(String patternId) {
        super("No se encontró el patrón solicitado: " + patternId);
    }
}
