package tkode.app.domain;

public enum PatternCategory {
    CREATIONAL("Creacionales", "Gestionan la creación de objetos desacoplando la instanciación del cliente."),
    STRUCTURAL("Estructurales", "Organizan clases y objetos en estructuras más grandes y flexibles."),
    BEHAVIORAL("Comportamiento", "Definen cómo colaboran los objetos y se reparten responsabilidades.");

    private final String label;
    private final String description;

    PatternCategory(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }
}
