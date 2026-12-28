package tkode.app.web;

public class PatternNotFoundException extends RuntimeException {
    private final String patternId;

    public PatternNotFoundException(String patternId) {
        super("No se encontró el patrón solicitado: " + patternId);
        this.patternId = patternId;
    }

    public String getPatternId() {
        return patternId;
    }
}
