package tkode.app.domain;

import java.util.List;
import java.util.Map;

public record PatternMetadata(
        String id,
        String name,
        PatternCategory category,
        String categoryLabel,
        String difficulty,
        String summary,
        String problem,
        String solution,
        List<String> whenToUse,
        List<String> pros,
        List<String> tradeoffs,
        List<String> realWorldUses,
        String packagePath,
        List<PatternParticipant> participants,
        UmlSpec umlDiagram,
        List<ParameterSpec> parameters,
        Map<String, Object> defaultInputs
) {
    public record PatternParticipant(String role, String className, String responsibility) {}

    public record UmlSpec(List<UmlNode> nodes, List<UmlRelation> relations, String caption) {}

    public record UmlNode(String id, String name, String stereotype, List<String> members) {}

    public record UmlRelation(String from, String to, String type, String label) {}

    public record ParameterSpec(
            String key,
            String label,
            String type,
            String hint,
            List<SelectOption> options,
            Double min,
            Double max,
            Object defaultValue
    ) {
        public record SelectOption(String value, String label) {}
    }
}
