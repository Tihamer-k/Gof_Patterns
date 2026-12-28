package tkode.app.domain;

import tkode.app.config.LocaleSupport;

import java.util.Locale;

public enum PatternCategory {
    CREATIONAL(
            "Creacionales",
            "Creational",
            "Gestionan la creación de objetos desacoplando la instanciación del cliente.",
            "Manage object creation by decoupling instantiation from the client."
    ),
    STRUCTURAL(
            "Estructurales",
            "Structural",
            "Organizan clases y objetos en estructuras más grandes y flexibles.",
            "Organize classes and objects into larger, more flexible structures."
    ),
    BEHAVIORAL(
            "Comportamiento",
            "Behavioral",
            "Definen cómo colaboran los objetos y se reparten responsabilidades.",
            "Define how objects collaborate and distribute responsibilities."
    );

    private final String label;
    private final String labelEn;
    private final String description;
    private final String descriptionEn;

    PatternCategory(String label, String labelEn, String description, String descriptionEn) {
        this.label = label;
        this.labelEn = labelEn;
        this.description = description;
        this.descriptionEn = descriptionEn;
    }

    public String getLabel() {
        return label;
    }

    public String getLabel(Locale locale) {
        return LocaleSupport.isEnglish(locale) ? labelEn : label;
    }

    public String getDescription() {
        return description;
    }

    public String getDescription(Locale locale) {
        return LocaleSupport.isEnglish(locale) ? descriptionEn : description;
    }
}
