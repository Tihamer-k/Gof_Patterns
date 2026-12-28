package tkode.app.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Service;
import tkode.app.config.LocaleSupport;
import tkode.app.domain.PatternCategory;
import tkode.app.domain.PatternDetailView;
import tkode.app.domain.PatternDetailView.SourceFileView;
import tkode.app.domain.PatternMetadata;
import tkode.app.domain.PatternMetadata.ParameterSpec;
import tkode.app.domain.PatternMetadata.ParameterSpec.SelectOption;
import tkode.app.domain.PatternMetadata.PatternParticipant;
import tkode.app.domain.PatternMetadata.UmlNode;
import tkode.app.domain.PatternMetadata.UmlRelation;
import tkode.app.domain.PatternMetadata.UmlSpec;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import static tkode.app.domain.PatternCategory.BEHAVIORAL;
import static tkode.app.domain.PatternCategory.CREATIONAL;
import static tkode.app.domain.PatternCategory.STRUCTURAL;

@Service
public class PatternCatalogService {

    private final List<PatternMetadata> catalogEs;
    private final Map<String, PatternMetadata> byIdEs;
    private final List<PatternMetadata> catalogEn;
    private final Map<String, PatternMetadata> byIdEn;
    private final ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();

    public PatternCatalogService() {
        this.catalogEs = List.copyOf(buildCatalog());
        Map<String, PatternMetadata> indexEs = new LinkedHashMap<>();
        for (PatternMetadata item : catalogEs) {
            indexEs.put(item.id(), item);
        }
        this.byIdEs = Map.copyOf(indexEs);

        this.catalogEn = List.copyOf(buildEnglishCatalog(this.catalogEs));
        Map<String, PatternMetadata> indexEn = new LinkedHashMap<>();
        for (PatternMetadata item : catalogEn) {
            indexEn.put(item.id(), item);
        }
        this.byIdEn = Map.copyOf(indexEn);
    }

    public int count() {
        return catalogEs.size();
    }

    public List<PatternMetadata> findAll(PatternCategory category, String query) {
        return findAll(category, query, LocaleSupport.DEFAULT_LOCALE);
    }

    public List<PatternMetadata> findAll(PatternCategory category, String query, Locale locale) {
        List<PatternMetadata> activeCatalog = LocaleSupport.isEnglish(locale) ? catalogEn : catalogEs;
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return activeCatalog.stream()
                .filter(p -> category == null || p.category() == category)
                .filter(p -> needle.isEmpty()
                        || p.name().toLowerCase(Locale.ROOT).contains(needle)
                        || p.summary().toLowerCase(Locale.ROOT).contains(needle)
                        || p.categoryLabel().toLowerCase(Locale.ROOT).contains(needle)
                        || p.realWorldUses().stream().anyMatch(u -> u.toLowerCase(Locale.ROOT).contains(needle)))
                .toList();
    }

    public Optional<PatternMetadata> findMetadataById(String id) {
        return findMetadataById(id, LocaleSupport.DEFAULT_LOCALE);
    }

    public Optional<PatternMetadata> findMetadataById(String id, Locale locale) {
        if (id == null) {
            return Optional.empty();
        }
        Map<String, PatternMetadata> activeIndex = LocaleSupport.isEnglish(locale) ? byIdEn : byIdEs;
        return Optional.ofNullable(activeIndex.get(id.trim().toLowerCase(Locale.ROOT)));
    }

    public Optional<PatternDetailView> findDetailById(String id) {
        return findDetailById(id, LocaleSupport.DEFAULT_LOCALE);
    }

    public Optional<PatternDetailView> findDetailById(String id, Locale locale) {
        return findMetadataById(id, locale).map(meta -> new PatternDetailView(
                meta,
                loadMarkdownDoc(meta.packagePath()),
                loadJavaSources(meta.packagePath())
        ));
    }

    private String loadMarkdownDoc(String packagePath) {
        String location = "classpath*:gof-sources/tkode/patterns/" + packagePath + "/*.md";
        try {
            Resource[] resources = resolver.getResources(location);
            if (resources.length == 0) {
                return "";
            }
            return resources[0].getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudo leer la documentación de " + packagePath, ex);
        }
    }

    private List<SourceFileView> loadJavaSources(String packagePath) {
        String location = "classpath*:gof-sources/tkode/patterns/" + packagePath + "/**/*.java";
        try {
            Resource[] resources = resolver.getResources(location);
            List<SourceFileView> files = new ArrayList<>();
            for (Resource resource : resources) {
                String fileName = resource.getFilename() != null ? resource.getFilename() : "Source.java";
                String uri = resource.getURI().toString();
                String marker = "tkode/patterns/" + packagePath + "/";
                int idx = uri.indexOf(marker);
                String relative = idx >= 0 ? uri.substring(idx + marker.length()) : fileName;
                files.add(new SourceFileView(fileName, relative, resource.getContentAsString(StandardCharsets.UTF_8)));
            }
            files.sort(Comparator.comparing(SourceFileView::relativePath));
            return files;
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudieron leer las clases fuente de " + packagePath, ex);
        }
    }

    private List<PatternMetadata> buildCatalog() {
        return List.of(
                // === CREATIONAL (5) ===
                new PatternMetadata(
                        "singleton", "Singleton", CREATIONAL, CREATIONAL.getLabel(), "Básico",
                        "Garantiza una única instancia de una clase y ofrece un punto global de acceso.",
                        "Cuando múltiples módulos necesitan compartir un mismo recurso o registro, crear varias instancias provoca estado inconsistente.",
                        "Oculta el constructor y expone un método estático getInstance() que devuelve siempre la misma referencia.",
                        List.of("Gestores de configuración o cachés compartidos", "Registro global de recursos o métricas", "Pools de conexiones administrados"),
                        List.of("Garantiza instancia única controlada", "Acceso sencillo desde cualquier punto", "Inicialización bajo demanda (lazy)"),
                        List.of("Dificulta pruebas unitarias por estado global", "En concurrencia requiere sincronización adecuada"),
                        List.of("InstrumentManager en este proyecto", "Runtime.getRuntime() en Java", "Beans singleton en Spring"),
                        "creational/singleton",
                        List.of(new PatternParticipant("Singleton", "InstrumentManager", "Conserva y entrega la única instancia y la lista de instrumentos.")),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("manager", "InstrumentManager", "class", List.of("- instance: InstrumentManager", "- instruments: List<String>", "+ getInstance(): InstrumentManager")),
                                        new UmlNode("client", "Singleton", "client", List.of("+ example()"))
                                ),
                                List.of(new UmlRelation("client", "manager", "uses", "usa")),
                                "InstrumentManager centraliza la única instancia accesible mediante getInstance()."
                        ),
                        List.of(
                                textParam("firstInstrument", "Primer instrumento", "Ejemplo: Guitar"),
                                textParam("secondInstrument", "Segundo instrumento", "Ejemplo: Violin"),
                                boolParam("removeAfterAdd", "Eliminar el segundo desde la primera referencia", "Demuestra que ambas referencias apuntan a la misma lista.")
                        ),
                        mapOf("firstInstrument", "Guitar", "secondInstrument", "Violin", "removeAfterAdd", true)
                ),
                new PatternMetadata(
                        "factory-method", "Factory Method", CREATIONAL, CREATIONAL.getLabel(), "Básico",
                        "Define una interfaz para crear objetos, delegando en las subclases qué clase concreta instanciar.",
                        "Acoplar el cliente con `new Guitar()` o `new Piano()` impide extender el sistema con nuevos productos sin modificar código existente.",
                        "Declara un método fábrica abstracto en una clase base; cada subclase decide qué implementación concreta construir.",
                        List.of("Cuando el tipo exacto se conoce en tiempo de ejecución", "Al diseñar frameworks extensibles por subclases"),
                        List.of("Cumple principio Abierto/Cerrado", "Desacopla creación de uso"),
                        List.of("Introduce más jerarquías de clases por cada producto nuevo"),
                        List.of("InstrumentFactory en este repo", "Calendar.getInstance()", "DriverManager / JDBC"),
                        "creational/factory_method",
                        List.of(
                                new PatternParticipant("Creator", "InstrumentFactory", "Declara createInstrument() y usa el producto en playInstrument()."),
                                new PatternParticipant("ConcreteCreator", "GuitarFactory / PianoFactory", "Instancian el instrumento concreto."),
                                new PatternParticipant("Product", "Instrument", "Interfaz común play().")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("creator", "InstrumentFactory", "abstract", List.of("+ createInstrument(): Instrument", "+ playInstrument()")),
                                        new UmlNode("guitarF", "GuitarFactory", "class", List.of("+ createInstrument()")),
                                        new UmlNode("pianoF", "PianoFactory", "class", List.of("+ createInstrument()")),
                                        new UmlNode("prod", "Instrument", "interface", List.of("+ play()"))
                                ),
                                List.of(
                                        new UmlRelation("guitarF", "creator", "extends", "extiende"),
                                        new UmlRelation("pianoF", "creator", "extends", "extiende"),
                                        new UmlRelation("creator", "prod", "creates", "crea")
                                ),
                                "Las subclases fábrica deciden qué implementación de Instrument instanciar."
                        ),
                        List.of(
                                selectParam("instrumentType", "Fábrica a ejecutar", "Elige qué fábrica concreta usar.", List.of(
                                        new SelectOption("both", "Ambas (GuitarFactory y PianoFactory)"),
                                        new SelectOption("guitar", "Solo GuitarFactory"),
                                        new SelectOption("piano", "Solo PianoFactory")
                                ))
                        ),
                        mapOf("instrumentType", "both")
                ),
                new PatternMetadata(
                        "abstract-factory", "Abstract Factory", CREATIONAL, CREATIONAL.getLabel(), "Intermedio",
                        "Crea familias completas de objetos relacionados sin especificar sus clases concretas.",
                        "Cuando el sistema soporta varias variantes (acústica vs eléctrica), mezclar objetos de distintas familias rompe la consistencia.",
                        "Expone una interfaz de fábrica con un método por cada producto de la familia.",
                        List.of("Familias coherentes de componentes UI o hardware", "Cambiar de estilo o proveedor entero en un solo punto"),
                        List.of("Garantiza compatibilidad entre productos", "Aísla las clases concretas"),
                        List.of("Agregar un nuevo tipo de producto obliga a modificar todas las fábricas"),
                        List.of("AcousticInstrumentFactory / ElectricInstrumentFactory", "Temas claro/oscuro en GUIs"),
                        "creational/abstract_factory",
                        List.of(
                                new PatternParticipant("AbstractFactory", "InstrumentFactory", "Declara createGuitar() y createPiano()."),
                                new PatternParticipant("ConcreteFactory", "Acoustic / ElectricInstrumentFactory", "Crean pares consistentes de instrumentos."),
                                new PatternParticipant("Products", "Guitar / Piano", "Interfaces de cada familia.")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("af", "InstrumentFactory", "interface", List.of("+ createGuitar(): Guitar", "+ createPiano(): Piano")),
                                        new UmlNode("ac", "AcousticFactory", "class", List.of("AcousticGuitar", "GrandPiano")),
                                        new UmlNode("el", "ElectricFactory", "class", List.of("ElectricGuitar", "DigitalPiano"))
                                ),
                                List.of(
                                        new UmlRelation("ac", "af", "implements", "implementa"),
                                        new UmlRelation("el", "af", "implements", "implementa")
                                ),
                                "Cada fábrica concreta garantiza un kit coherente de instrumentos."
                        ),
                        List.of(
                                selectParam("family", "Familia de instrumentos", "Cambia toda la familia de una sola vez.", List.of(
                                        new SelectOption("acoustic", "Acústica (AcousticGuitar + GrandPiano)"),
                                        new SelectOption("electric", "Eléctrica (ElectricGuitar + DigitalPiano)")
                                ))
                        ),
                        mapOf("family", "acoustic")
                ),
                new PatternMetadata(
                        "builder", "Builder", CREATIONAL, CREATIONAL.getLabel(), "Básico",
                        "Construye objetos complejos paso a paso mediante una interfaz fluida.",
                        "Constructores con muchos parámetros opcionales se vuelven confusos y propensos a errores de orden.",
                        "Separa la construcción en un objeto Builder con setters encadenables y un método build() final.",
                        List.of("Objetos con múltiples configuraciones opcionales", "DTOs o modelos legibles en pruebas"),
                        List.of("Código cliente muy legible", "Permite distintas representaciones"),
                        List.of("Requiere escribir una clase auxiliar adicional"),
                        List.of("InstrumentBuilder en este repo", "StringBuilder", "HttpRequest.newBuilder()"),
                        "creational/builder",
                        List.of(
                                new PatternParticipant("Builder", "InstrumentBuilder", "Acumula atributos con métodos fluidos y ejecuta build()."),
                                new PatternParticipant("Product", "Instrument", "Objeto resultante con name, type, color y price.")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("b", "InstrumentBuilder", "class", List.of("+ setName()", "+ setType()", "+ setColor()", "+ setPrice()", "+ build(): Instrument")),
                                        new UmlNode("p", "Instrument", "class", List.of("- name, type, color, price", "+ play()"))
                                ),
                                List.of(new UmlRelation("b", "p", "creates", "construye")),
                                "InstrumentBuilder separa la configuración paso a paso de la instancia final."
                        ),
                        List.of(
                                textParam("name", "Nombre del instrumento", "Ejemplo: Guitarra Clásica"),
                                textParam("type", "Tipo", "Acoustic, Electric, Grand..."),
                                textParam("color", "Color", "Ejemplo: Sunburst"),
                                numberParam("price", "Precio (USD)", "Valor numérico positivo.", 0, 100000000)
                        ),
                        mapOf("name", "Guitarra Clásica", "type", "Acoustic", "color", "Sunburst", "price", 1200000)
                ),
                new PatternMetadata(
                        "prototype", "Prototype", CREATIONAL, CREATIONAL.getLabel(), "Básico",
                        "Crea nuevos objetos clonando una instancia existente en lugar de construirlos desde cero.",
                        "Cuando la inicialización inicial es costosa o depende de configuraciones complejas, repetirla penaliza rendimiento y acopla clases.",
                        "Expone clone() sobre la clase prototipo para producir copias independientes.",
                        List.of("Duplicar plantillas configuradas", "Evitar subclases solo para variar valores iniciales"),
                        List.of("Clona rápido sin acoplarse a clases concretas", "Reduce código repetitivo"),
                        List.of("La clonación profunda (deep copy) requiere cuidado con referencias mutables"),
                        List.of("Instrument.clone() en este repo", "Plantillas de documentos o personajes en juegos"),
                        "creational/prototype",
                        List.of(
                                new PatternParticipant("Prototype", "Instrument", "Implementa Cloneable y expone clone()."),
                                new PatternParticipant("ConcretePrototype", "Guitar / Piano", "Plantillas listas para duplicarse.")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("proto", "Instrument", "abstract", List.of("# name, type", "+ clone(): Object", "+ play()")),
                                        new UmlNode("g", "Guitar", "class", List.of("+ play()")),
                                        new UmlNode("p", "Piano", "class", List.of("+ play()"))
                                ),
                                List.of(
                                        new UmlRelation("g", "proto", "extends", "extiende"),
                                        new UmlRelation("p", "proto", "extends", "extiende")
                                ),
                                "Nuevas instancias nacen clonando un prototipo existente."
                        ),
                        List.of(
                                selectParam("prototype", "Prototipo base", "Selecciona la plantilla a clonar.", List.of(
                                        new SelectOption("guitar", "Guitar (Acoustic)"),
                                        new SelectOption("piano", "Piano (Grand)")
                                )),
                                numberParam("copies", "Cantidad de clones", "Entre 1 y 5 copias independientes.", 1, 5)
                        ),
                        mapOf("prototype", "guitar", "copies", 2)
                ),

                // === STRUCTURAL (7) ===
                new PatternMetadata(
                        "adapter", "Adapter", STRUCTURAL, STRUCTURAL.getLabel(), "Básico",
                        "Convierte la interfaz de una clase en otra que los clientes esperan.",
                        "Integrar librerías o clases heredadas con nombres de métodos incompatibles rompe el contrato del cliente.",
                        "Envuelve la clase incompatible en un adaptador que implementa la interfaz esperada y delega las llamadas.",
                        List.of("Integrar SDKs de terceros", "Migrar sistemas legacy gradualmente"),
                        List.of("No modifica el código legado ni el cliente", "Facilita reutilización"),
                        List.of("Aumenta ligeramente el número de clases intermedias"),
                        List.of("ElectricGuitarAdapter en este repo", "Arrays.asList()", "Drivers de lectura/escritura"),
                        "structural/adapter",
                        List.of(
                                new PatternParticipant("Target", "Instrument", "Interfaz esperada por el cliente (play())."),
                                new PatternParticipant("Adaptee", "ElectricGuitar", "Clase incompatible con playElectric()."),
                                new PatternParticipant("Adapter", "ElectricGuitarAdapter", "Traduce play() hacia playElectric().")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("t", "Instrument", "interface", List.of("+ play()")),
                                        new UmlNode("a", "ElectricGuitarAdapter", "class", List.of("- electricGuitar", "+ play()")),
                                        new UmlNode("ad", "ElectricGuitar", "class", List.of("+ playElectric()"))
                                ),
                                List.of(
                                        new UmlRelation("a", "t", "implements", "implementa"),
                                        new UmlRelation("a", "ad", "uses", "delega a")
                                ),
                                "ElectricGuitarAdapter hace compatible ElectricGuitar con la interfaz Instrument."
                        ),
                        List.of(
                                boolParam("useAdapter", "Usar ElectricGuitarAdapter", "Compara invocar a través del adaptador frente a no tenerlo.")
                        ),
                        mapOf("useAdapter", true)
                ),
                new PatternMetadata(
                        "bridge", "Bridge", STRUCTURAL, STRUCTURAL.getLabel(), "Intermedio",
                        "Desacopla una abstracción de su implementación para que ambas evolucionen independientemente.",
                        "Combinar dos dimensiones mediante herencia (tipo de instrumento x tecnología de sonido) provoca una explosión de subclases.",
                        "Extrae la implementación en una interfaz propia e inyéctala por composición en la abstracción.",
                        List.of("Sistemas con múltiples variantes ortogonales", "Cambiar implementación en tiempo de ejecución"),
                        List.of("Evita jerarquías combinatorias", "Respeta principio Abierto/Cerrado"),
                        List.of("Mayor abstracción inicial si el problema solo tiene una variante"),
                        List.of("Instrument + InstrumentImpl en este repo", "JDBC API vs drivers"),
                        "structural/bridge",
                        List.of(
                                new PatternParticipant("Abstraction", "Instrument", "Mantiene referencia a InstrumentImpl."),
                                new PatternParticipant("RefinedAbstraction", "Guitar / Piano", "Extienden la abstracción."),
                                new PatternParticipant("Implementor", "InstrumentImpl", "AcousticImpl y ElectricImpl definen el sonido.")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("abs", "Instrument", "abstract", List.of("# impl: InstrumentImpl", "+ play()")),
                                        new UmlNode("impl", "InstrumentImpl", "interface", List.of("+ play()")),
                                        new UmlNode("ac", "AcousticImpl", "class", List.of("+ play()")),
                                        new UmlNode("el", "ElectricImpl", "class", List.of("+ play()"))
                                ),
                                List.of(
                                        new UmlRelation("abs", "impl", "uses", "compone"),
                                        new UmlRelation("ac", "impl", "implements", "implementa"),
                                        new UmlRelation("el", "impl", "implements", "implementa")
                                ),
                                "Cualquier abstracción puede combinarse libremente con cualquier implementador."
                        ),
                        List.of(
                                selectParam("abstraction", "Abstracción (instrumento)", "Eje 1: jerarquía de instrumento.", List.of(
                                        new SelectOption("guitar", "Guitar"),
                                        new SelectOption("piano", "Piano")
                                )),
                                selectParam("implementation", "Implementación (sonido)", "Eje 2: tecnología de sonido.", List.of(
                                        new SelectOption("acoustic", "AcousticImpl"),
                                        new SelectOption("electric", "ElectricImpl")
                                ))
                        ),
                        mapOf("abstraction", "guitar", "implementation", "acoustic")
                ),
                new PatternMetadata(
                        "composite", "Composite", STRUCTURAL, STRUCTURAL.getLabel(), "Intermedio",
                        "Compone objetos en árboles para tratar elementos individuales y compuestos de manera uniforme.",
                        "Si el cliente debe distinguir entre hojas y grupos mediante condicionales, el código se vuelve frágil al anidar estructuras.",
                        "Define una interfaz común InstrumentComponent implementada tanto por hojas como por grupos.",
                        List.of("Sistemas de archivos y menús", "Árboles de UI o agrupaciones jerárquicas"),
                        List.of("Simplifica el código cliente", "Permite recursión natural"),
                        List.of("Puede dificultar restringir qué tipos se añaden a un grupo"),
                        List.of("InstrumentGroup / InstrumentLeaf", "DOM HTML", "Componentes Swing/React"),
                        "structural/composite",
                        List.of(
                                new PatternParticipant("Component", "InstrumentComponent", "Declara play() para hojas y grupos."),
                                new PatternParticipant("Leaf", "InstrumentLeaf", "Ejecuta play() sobre un solo instrumento."),
                                new PatternParticipant("Composite", "InstrumentGroup", "Delega play() a sus hijos.")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("c", "InstrumentComponent", "interface", List.of("+ play()")),
                                        new UmlNode("l", "InstrumentLeaf", "class", List.of("- name: String", "+ play()")),
                                        new UmlNode("g", "InstrumentGroup", "class", List.of("- instruments: List", "+ addInstrument()", "+ play()"))
                                ),
                                List.of(
                                        new UmlRelation("l", "c", "implements", "implementa"),
                                        new UmlRelation("g", "c", "implements", "implementa"),
                                        new UmlRelation("g", "c", "uses", "contiene *")
                                ),
                                "InstrumentGroup contiene hojas y otros grupos bajo el mismo contrato."
                        ),
                        List.of(
                                boolParam("includeGuitar", "Incluir Guitar (hoja)", "Agrega guitarra al grupo raíz."),
                                boolParam("includePiano", "Incluir Piano (hoja)", "Agrega piano al grupo raíz."),
                                boolParam("includeSubgroup", "Incluir subgrupo de cuerdas (Violin + Cello)", "Demuestra composición recursiva.")
                        ),
                        mapOf("includeGuitar", true, "includePiano", true, "includeSubgroup", true)
                ),
                new PatternMetadata(
                        "decorator", "Decorator", STRUCTURAL, STRUCTURAL.getLabel(), "Intermedio",
                        "Añade responsabilidades adicionales a un objeto de manera dinámica como alternativa flexible a la herencia.",
                        "Crear subclases para cada combinación de extras (afinado, amplificado, afinado+amplificado) escala mal.",
                        "Envuelve el componente original dentro de decoradores que comparten la misma interfaz y extienden su comportamiento.",
                        List.of("Pipes de lectura/compresión/cifrado", "Capas opcionales sobre servicios o UI"),
                        List.of("Composición flexible en tiempo de ejecución", "Evita explosión de subclases"),
                        List.of("Muchas capas anidadas pueden complicar depuración"),
                        List.of("TunedInstrument y AmplifiedInstrument", "java.io.BufferedInputStream"),
                        "structural/decorator",
                        List.of(
                                new PatternParticipant("Component", "Instrument", "Interfaz común."),
                                new PatternParticipant("ConcreteComponent", "BasicInstrument", "Comportamiento base."),
                                new PatternParticipant("Decorator", "InstrumentDecorator", "Base que envuelve un Instrument.")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("i", "Instrument", "interface", List.of("+ play()")),
                                        new UmlNode("b", "BasicInstrument", "class", List.of("+ play()")),
                                        new UmlNode("d", "InstrumentDecorator", "abstract", List.of("# instrument: Instrument", "+ play()")),
                                        new UmlNode("t", "TunedInstrument", "class", List.of("+ tune()")),
                                        new UmlNode("a", "AmplifiedInstrument", "class", List.of("+ amplify()"))
                                ),
                                List.of(
                                        new UmlRelation("b", "i", "implements", "implementa"),
                                        new UmlRelation("d", "i", "implements", "implementa"),
                                        new UmlRelation("t", "d", "extends", "extiende"),
                                        new UmlRelation("a", "d", "extends", "extiende")
                                ),
                                "Los decoradores envuelven un Instrument y apilan responsabilidades dinámicamente."
                        ),
                        List.of(
                                boolParam("tuned", "Aplicar TunedInstrument (afinación)", "Añade el decorador de afinación."),
                                boolParam("amplified", "Aplicar AmplifiedInstrument (amplificación)", "Añade el decorador de amplificación.")
                        ),
                        mapOf("tuned", true, "amplified", true)
                ),
                new PatternMetadata(
                        "facade", "Facade", STRUCTURAL, STRUCTURAL.getLabel(), "Básico",
                        "Proporciona una interfaz unificada y simple para un conjunto de subsistemas complejos.",
                        "Obligar a cada cliente a conocer y coordinar amplificador, efectos y guitarra en un orden exacto genera acoplamiento.",
                        "Introduce una clase fachada con métodos de alto nivel que encapsulan la orquestación interna.",
                        List.of("Simplificar SDKs o subsistemas heredados", "Definir puntos de entrada claros por capa"),
                        List.of("Reduce acoplamiento cliente-subsistema", "Mejora legibilidad"),
                        List.of("Riesgo de convertirse en una clase dios si acumula demasiada lógica"),
                        List.of("InstrumentFacade en este repo", "Servicios de aplicación / Gateways"),
                        "structural/facade",
                        List.of(
                                new PatternParticipant("Facade", "InstrumentFacade", "Expone playInstrument() y stopInstrument()."),
                                new PatternParticipant("Subsystems", "Guitar / Amplifier / Effects", "Ejecutan la lógica de bajo nivel.")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("f", "InstrumentFacade", "class", List.of("+ playInstrument()", "+ stopInstrument()")),
                                        new UmlNode("amp", "Amplifier", "class", List.of("+ on()", "+ setVolume()", "+ off()")),
                                        new UmlNode("fx", "Effects", "class", List.of("+ enable()", "+ disable()")),
                                        new UmlNode("g", "Guitar", "class", List.of("+ on()", "+ play()", "+ off()"))
                                ),
                                List.of(
                                        new UmlRelation("f", "amp", "uses", "controla"),
                                        new UmlRelation("f", "fx", "uses", "controla"),
                                        new UmlRelation("f", "g", "uses", "controla")
                                ),
                                "InstrumentFacade simplifica el uso coordinado de tres subsistemas."
                        ),
                        List.of(
                                selectParam("action", "Operación en la fachada", "Ejecuta el encendido, apagado o ciclo completo.", List.of(
                                        new SelectOption("both", "Ciclo completo (encender y detener)"),
                                        new SelectOption("play", "Solo playInstrument()"),
                                        new SelectOption("stop", "Solo stopInstrument()")
                                ))
                        ),
                        mapOf("action", "both")
                ),
                new PatternMetadata(
                        "flyweight", "Flyweight", STRUCTURAL, STRUCTURAL.getLabel(), "Avanzado",
                        "Comparte eficientemente objetos livianos para reducir el consumo de memoria.",
                        "Crear miles de objetos casi idénticos satura la memoria RAM con estado repetido.",
                        "Separa estado intrínseco (compartido en una fábrica/caché) del estado extrínseco (pasado en cada llamada).",
                        List.of("Renderizado de partículas o glifos", "Miles de objetos con configuraciones repetidas"),
                        List.of("Ahorro considerable de memoria"),
                        List.of("Complejidad adicional para separar estado interno y externo"),
                        List.of("InstrumentFactory en este repo", "Integer.valueOf() / String Pool"),
                        "structural/flyweight",
                        List.of(
                                new PatternParticipant("FlyweightFactory", "InstrumentFactory", "Almacena caché de guitarras por tipo."),
                                new PatternParticipant("Flyweight", "Guitar", "Mantiene el tipo (intrínseco) y recibe la nota (extrínseco).")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("ff", "InstrumentFactory", "class", List.of("- instruments: Map", "+ getInstrument(type)")),
                                        new UmlNode("i", "Instrument", "interface", List.of("+ play(note)")),
                                        new UmlNode("g", "Guitar", "class", List.of("- type: String", "+ play(note)"))
                                ),
                                List.of(
                                        new UmlRelation("ff", "i", "creates", "cachea"),
                                        new UmlRelation("g", "i", "implements", "implementa")
                                ),
                                "Solicitar el mismo tipo devuelve exactamente la misma referencia en caché."
                        ),
                        List.of(
                                selectParam("guitarType", "Tipo de guitarra compartida", "Clave del caché interno.", List.of(
                                        new SelectOption("Acoustic", "Acoustic"),
                                        new SelectOption("Electric", "Electric")
                                )),
                                textParam("note1", "Primera nota", "Ejemplo: C"),
                                textParam("note2", "Segunda nota", "Ejemplo: G")
                        ),
                        mapOf("guitarType", "Acoustic", "note1", "C", "note2", "G")
                ),
                new PatternMetadata(
                        "proxy", "Proxy", STRUCTURAL, STRUCTURAL.getLabel(), "Intermedio",
                        "Proporciona un sustituto o representante de otro objeto para controlar el acceso a él.",
                        "Instanciar objetos costosos desde el arranque o exponerlos sin control de acceso/registro degrada rendimiento y seguridad.",
                        "Implementa la misma interfaz del objeto real y añade lazy loading, caché, seguridad o logging antes/después de delegar.",
                        List.of("Carga perezosa (virtual proxy)", "Control de permisos o auditoría", "Proxies remotos / caché"),
                        List.of("Control transparente para el cliente", "Optimiza ciclo de vida del objeto real"),
                        List.of("Introduce una capa indirecta adicional"),
                        List.of("InstrumentProxy en este repo", "@Transactional / @Cacheable en Spring AOP"),
                        "structural/proxy",
                        List.of(
                                new PatternParticipant("Subject", "Instrument", "Interfaz compartida por proxy y objeto real."),
                                new PatternParticipant("Proxy", "InstrumentProxy", "Crea la guitarra real solo en la primera llamada y prepara/limpia."),
                                new PatternParticipant("RealSubject", "Guitar", "Objeto real cuyo acceso se controla.")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("s", "Instrument", "interface", List.of("+ play()")),
                                        new UmlNode("p", "InstrumentProxy", "class", List.of("- guitar: Guitar", "+ play()")),
                                        new UmlNode("r", "Guitar", "class", List.of("+ play()"))
                                ),
                                List.of(
                                        new UmlRelation("p", "s", "implements", "implementa"),
                                        new UmlRelation("r", "s", "implements", "implementa"),
                                        new UmlRelation("p", "r", "uses", "controla")
                                ),
                                "InstrumentProxy retrasa la creación de Guitar y agrega preparación y limpieza."
                        ),
                        List.of(
                                numberParam("calls", "Número de invocaciones a play()", "Observa cómo la creación ocurre solo una vez.", 1, 4)
                        ),
                        mapOf("calls", 2)
                ),

                // === BEHAVIORAL (11) ===
                new PatternMetadata(
                        "chain-of-responsibility", "Chain of Responsibility", BEHAVIORAL, BEHAVIORAL.getLabel(), "Intermedio",
                        "Evita acoplar remitente y receptor dando a varios objetos la oportunidad de procesar la solicitud en cadena.",
                        "Un bloque gigante if/else centraliza todas las reglas y se vuelve difícil de mantener al crecer los casos.",
                        "Enlaza manejadores mediante un campo successor; cada uno decide si procesa la solicitud o la reenvía.",
                        List.of("Pipelines de filtros HTTP o seguridad", "Escalamiento de soporte o validaciones"),
                        List.of("Fácil reordenar o añadir eslabones", "Responsabilidad única por handler"),
                        List.of("Una petición puede llegar al final sin ser procesada"),
                        List.of("InstrumentHandler en este repo", "Servlet FilterChain", "Spring Security FilterChain"),
                        "behavioral/chain_of_responsibility",
                        List.of(
                                new PatternParticipant("Handler", "InstrumentHandler", "Mantiene referencia al successor."),
                                new PatternParticipant("ConcreteHandlers", "Guitar / Drums / PianoHandler", "Resuelven su instrumento o delegan.")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("h", "InstrumentHandler", "abstract", List.of("# successor", "+ setSuccessor()", "+ play(instrument)")),
                                        new UmlNode("g", "GuitarHandler", "class", List.of("guitar")),
                                        new UmlNode("d", "DrumsHandler", "class", List.of("drums")),
                                        new UmlNode("p", "PianoHandler", "class", List.of("piano"))
                                ),
                                List.of(
                                        new UmlRelation("g", "h", "extends", "extiende"),
                                        new UmlRelation("d", "h", "extends", "extiende"),
                                        new UmlRelation("p", "h", "extends", "extiende")
                                ),
                                "La petición avanza por GuitarHandler → DrumsHandler → PianoHandler."
                        ),
                        List.of(
                                selectParam("instrument", "Instrumento solicitado", "Prueba también un valor no soportado como violín.", List.of(
                                        new SelectOption("guitar", "guitar (primer eslabón)"),
                                        new SelectOption("drums", "drums (segundo eslabón)"),
                                        new SelectOption("piano", "piano (tercer eslabón)"),
                                        new SelectOption("violin", "violin (sin manejador)")
                                ))
                        ),
                        mapOf("instrument", "piano")
                ),
                new PatternMetadata(
                        "command", "Command", BEHAVIORAL, BEHAVIORAL.getLabel(), "Intermedio",
                        "Encapsula una solicitud como un objeto para parametrizar, encolar o revertir operaciones.",
                        "Acoplar botones o invocadores directamente a la lógica del receptor dificulta reutilizar y registrar acciones.",
                        "Representa cada acción con una interfaz execute() que invoca internamente al receptor.",
                        List.of("Colas de tareas y trabajos diferidos", "Acciones deshacer/rehacer", "Macros y menús"),
                        List.of("Desacopla invocador y receptor", "Fácil composición de comandos"),
                        List.of("Aumenta el número de clases pequeñas"),
                        List.of("GuitarCommand + Musician en este repo", "Runnable en Java"),
                        "behavioral/command",
                        List.of(
                                new PatternParticipant("Invoker", "Musician", "Dispara command.execute()."),
                                new PatternParticipant("Command", "InstrumentCommand / GuitarCommand", "Encapsula la orden."),
                                new PatternParticipant("Receiver", "Guitar", "Ejecuta la acción real.")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("inv", "Musician", "class", List.of("- command", "+ playInstrument()")),
                                        new UmlNode("cmd", "InstrumentCommand", "interface", List.of("+ execute()")),
                                        new UmlNode("gcmd", "GuitarCommand", "class", List.of("- guitar: Guitar", "+ execute()")),
                                        new UmlNode("rec", "Guitar", "class", List.of("+ play()"))
                                ),
                                List.of(
                                        new UmlRelation("inv", "cmd", "uses", "invoca"),
                                        new UmlRelation("gcmd", "cmd", "implements", "implementa"),
                                        new UmlRelation("gcmd", "rec", "uses", "ejecuta")
                                ),
                                "Musician ejecuta órdenes sin conocer los detalles internos de Guitar."
                        ),
                        List.of(
                                numberParam("repeat", "Veces a ejecutar el comando", "Entre 1 y 4 invocaciones.", 1, 4)
                        ),
                        mapOf("repeat", 2)
                ),
                new PatternMetadata(
                        "interpreter", "Interpreter", BEHAVIORAL, BEHAVIORAL.getLabel(), "Avanzado",
                        "Define la representación gramatical de un lenguaje pequeño y un intérprete para evaluar sentencias.",
                        "Parsear y evaluar reglas o fórmulas cambiantes con condicionales sueltos resulta rígido y propenso a bugs.",
                        "Modela cada símbolo o regla como una clase que implementa interpret(context).",
                        List.of("Evaluación de fórmulas o filtros sencillos", "DSLs pequeños de negocio"),
                        List.of("Fácil añadir nuevas expresiones", "Estructura sintáctica explícita"),
                        List.of("No es adecuado para gramáticas complejas (usar parsers)"),
                        List.of("AddExpression / VariableExpression", "SpEL / Regex"),
                        "behavioral/interpreter",
                        List.of(
                                new PatternParticipant("Context", "InstrumentContext", "Guarda variables y sus valores."),
                                new PatternParticipant("Expression", "InstrumentExpression", "Declara interpret(context)."),
                                new PatternParticipant("Nodes", "VariableExpression / AddExpression", "Evalúan hojas y sumas.")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("expr", "InstrumentExpression", "interface", List.of("+ interpret(ctx): double")),
                                        new UmlNode("var", "VariableExpression", "class", List.of("- variable: String")),
                                        new UmlNode("add", "AddExpression", "class", List.of("- left, right")),
                                        new UmlNode("ctx", "InstrumentContext", "class", List.of("- variables: Map"))
                                ),
                                List.of(
                                        new UmlRelation("var", "expr", "implements", "implementa"),
                                        new UmlRelation("add", "expr", "implements", "implementa"),
                                        new UmlRelation("expr", "ctx", "uses", "lee")
                                ),
                                "Las expresiones se componen en un árbol y se evalúan contra el contexto."
                        ),
                        List.of(
                                numberParam("guitarPrice", "Variable price_guitar", "Precio en USD.", 0, 50000000),
                                numberParam("ampPrice", "Variable price_amplifier", "Precio en USD.", 0, 50000000)
                        ),
                        mapOf("guitarPrice", 2357500.22, "ampPrice", 582300.50)
                ),
                new PatternMetadata(
                        "iterator", "Iterator", BEHAVIORAL, BEHAVIORAL.getLabel(), "Básico",
                        "Recorre secuencialmente una colección sin exponer su representación interna.",
                        "Si el cliente accede directamente por índice a un ArrayList, cambiar luego la estructura rompe todo el código consumidor.",
                        "Encapsula la posición actual y el acceso en un objeto iterador con hasNext() y next().",
                        List.of("Múltiples estrategias de recorrido", "Ocultar estructuras internas complejas"),
                        List.of("Desacopla algoritmo de recorrido y colección", "Soporta varios iteradores simultáneos"),
                        List.of("Overhead innecesario si un bucle simple basta"),
                        List.of("InstrumentListIterator en este repo", "java.util.Iterator"),
                        "behavioral/iterator",
                        List.of(
                                new PatternParticipant("Aggregate", "InstrumentCollection / InstrumentList", "Crea el iterador."),
                                new PatternParticipant("Iterator", "InstrumentIterator / InstrumentListIterator", "Gestiona el recorrido secuencial.")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("col", "InstrumentCollection", "interface", List.of("+ createIterator()")),
                                        new UmlNode("list", "InstrumentList", "class", List.of("- instruments: List")),
                                        new UmlNode("it", "InstrumentIterator", "interface", List.of("+ hasNext()", "+ next()"))
                                ),
                                List.of(
                                        new UmlRelation("list", "col", "implements", "implementa"),
                                        new UmlRelation("list", "it", "creates", "crea")
                                ),
                                "El cliente recorre los elementos con hasNext()/next() sin tocar la lista interna."
                        ),
                        List.of(
                                textParam("extraInstrument", "Instrumento adicional", "Se agregará al final de la colección.")
                        ),
                        mapOf("extraInstrument", "Saxophone")
                ),
                new PatternMetadata(
                        "mediator", "Mediator", BEHAVIORAL, BEHAVIORAL.getLabel(), "Intermedio",
                        "Encapsula cómo interactúan un conjunto de objetos evitando referencias directas entre ellos.",
                        "Cuando muchos componentes se comunican todos contra todos, aparecen dependencias circulares difíciles de mantener.",
                        "Introduce un objeto mediador que recibe mensajes de cada colega y decide a quién notificar.",
                        List.of("Salas de chat y coordinación de eventos", "Paneles de UI donde varios controles se afectan"),
                        List.of("Centraliza la comunicación", "Reduce acoplamiento muchos-a-muchos"),
                        List.of("El mediador puede crecer demasiado si concentra lógica de negocio"),
                        List.of("MusicBand en este repo", "Controladores de diálogo UI"),
                        "behavioral/mediator",
                        List.of(
                                new PatternParticipant("Mediator", "InstrumentMediator / MusicBand", "Coordina mensajes y ejecución."),
                                new PatternParticipant("Colleagues", "GuitarPlayer / PianoPlayer", "Envían y reciben mensajes vía mediador.")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("m", "InstrumentMediator", "interface", List.of("+ sendMessage()")),
                                        new UmlNode("b", "MusicBand", "class", List.of("- players: List", "+ playMusic()")),
                                        new UmlNode("p", "InstrumentPlayer", "abstract", List.of("# mediator", "+ receiveMessage()"))
                                ),
                                List.of(
                                        new UmlRelation("b", "m", "implements", "implementa"),
                                        new UmlRelation("p", "m", "uses", "habla vía")
                                ),
                                "Los músicos colaboran a través de MusicBand sin referenciarse directamente."
                        ),
                        List.of(
                                selectParam("sender", "Quién envía el aviso", "El otro músico recibirá el mensaje.", List.of(
                                        new SelectOption("guitar", "GuitarPlayer → PianoPlayer"),
                                        new SelectOption("piano", "PianoPlayer → GuitarPlayer")
                                )),
                                textParam("message", "Mensaje", "Texto coordinado por MusicBand.")
                        ),
                        mapOf("sender", "guitar", "message", "¡Empecemos el ensayo!")
                ),
                new PatternMetadata(
                        "memento", "Memento", BEHAVIORAL, BEHAVIORAL.getLabel(), "Intermedio",
                        "Captura y restaura el estado interno de un objeto sin violar su encapsulamiento.",
                        "Implementar funciones de deshacer accediendo directamente a campos internos rompe el encapsulamiento.",
                        "Originator genera un objeto Memento inmutable y Caretaker lo guarda para restaurarlo cuando se necesite.",
                        List.of("Historial de deshacer / rehacer", "Checkpoints de formularios o partidas"),
                        List.of("Preserva el encapsulamiento", "Simplifica restauración de estado"),
                        List.of("Guardar muchas instantáneas consume memoria"),
                        List.of("Originator + Caretaker en este repo", "Snapshots de editores"),
                        "behavioral/memento",
                        List.of(
                                new PatternParticipant("Originator", "Originator", "Crea y restaura instantáneas."),
                                new PatternParticipant("Memento", "Memento", "Guarda una copia del estado."),
                                new PatternParticipant("Caretaker", "Caretaker", "Conserva el Memento sin inspeccionarlo.")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("o", "Originator", "class", List.of("- state", "+ saveStateToMemento()", "+ restoreStateFromMemento()")),
                                        new UmlNode("m", "Memento", "class", List.of("- state", "+ getState()")),
                                        new UmlNode("c", "Caretaker", "class", List.of("- memento", "+ saveMemento()"))
                                ),
                                List.of(
                                        new UmlRelation("o", "m", "creates", "genera"),
                                        new UmlRelation("c", "m", "uses", "custodia")
                                ),
                                "Caretaker resguarda la instantánea creada por Originator."
                        ),
                        List.of(
                                textParam("initialState", "Estado inicial (checkpoint)", "Se guardará en el Memento."),
                                textParam("modifiedState", "Estado modificado", "Cambio posterior al checkpoint."),
                                boolParam("restore", "Restaurar el checkpoint guardado", "Desmarca para comparar el resultado sin deshacer.")
                        ),
                        mapOf("initialState", "Versión 1 - Acordes en Do", "modifiedState", "Versión 2 - Cambio experimental", "restore", true)
                ),
                new PatternMetadata(
                        "observer", "Observer", BEHAVIORAL, BEHAVIORAL.getLabel(), "Básico",
                        "Define una dependencia uno-a-muchos para notificar automáticamente a los suscriptores cuando cambia el estado.",
                        "Consultar periódicamente (polling) o acoplar explícitamente cada consumidor al productor escala mal.",
                        "Subject mantiene una lista de Observers e invoca update() ante cada cambio.",
                        List.of("Eventos reactivos y notificaciones", "Sincronización entre vistas de datos"),
                        List.of("Suscripción dinámica en ejecución", "Bajo acoplamiento emisor-receptor"),
                        List.of("El orden de notificación no está garantizado y conviene limpiar suscriptores"),
                        List.of("Subject / Observers en este repo", "ApplicationEventPublisher en Spring", "onAuthStateChanged"),
                        "behavioral/observer",
                        List.of(
                                new PatternParticipant("Subject", "Subject", "Gestiona suscriptores y dispara notificaciones."),
                                new PatternParticipant("Observer", "Observers", "Interfaz update(message)."),
                                new PatternParticipant("ConcreteObservers", "ConcreteObserversA / B", "Reaccionan a los mensajes.")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("s", "Subject", "class", List.of("- observers: List", "+ addObservers()", "+ notifyObservers()")),
                                        new UmlNode("o", "Observers", "interface", List.of("+ update(message)")),
                                        new UmlNode("oa", "ObserverA", "class", List.of("+ update()")),
                                        new UmlNode("ob", "ObserverB", "class", List.of("+ update()"))
                                ),
                                List.of(
                                        new UmlRelation("s", "o", "uses", "notifica *"),
                                        new UmlRelation("oa", "o", "implements", "implementa"),
                                        new UmlRelation("ob", "o", "implements", "implementa")
                                ),
                                "Al cambiar el mensaje en Subject, todos los observadores suscritos reciben update()."
                        ),
                        List.of(
                                textParam("firstMessage", "Primer mensaje publicado", "Notificado a A y B."),
                                textParam("secondMessage", "Segundo mensaje publicado", "Notificado según suscripción activa."),
                                boolParam("unsubscribeB", "Dar de baja al Observador B antes del 2do mensaje", "Muestra la desuscripción dinámica.")
                        ),
                        mapOf("firstMessage", "Nuevo ensayo programado", "secondMessage", "Cambio de repertorio", "unsubscribeB", true)
                ),
                new PatternMetadata(
                        "state", "State", BEHAVIORAL, BEHAVIORAL.getLabel(), "Intermedio",
                        "Permite que un objeto cambie su comportamiento cuando cambia su estado interno.",
                        "Las máquinas de estado implementadas con múltiples switch/if se vuelven frágiles al agregar nuevas transiciones.",
                        "Encapsula cada estado en su propia clase e inyecta el estado activo dentro del contexto.",
                        List.of("Flujos de pedidos, reproductores y máquinas de estado", "Transiciones explícitas y testeables"),
                        List.of("Cada estado tiene responsabilidad clara", "Elimina condicionales complejos"),
                        List.of("Puede resultar excesivo cuando solo existen dos estados triviales"),
                        List.of("ContextState + ConcreteStateA/B", "Ciclos de vida de tickets"),
                        "behavioral/state",
                        List.of(
                                new PatternParticipant("Context", "ContextState", "Delega doAction() en el estado activo."),
                                new PatternParticipant("State", "State", "Interfaz común doAction(context)."),
                                new PatternParticipant("ConcreteStates", "ConcreteStateA / B", "Ejecutan acción y alternan estado.")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("c", "ContextState", "class", List.of("- state: State", "+ setContextState()", "+ doAction()")),
                                        new UmlNode("s", "State", "interface", List.of("+ doAction(context)")),
                                        new UmlNode("a", "ConcreteStateA", "class", List.of("→ StateB")),
                                        new UmlNode("b", "ConcreteStateB", "class", List.of("→ StateA"))
                                ),
                                List.of(
                                        new UmlRelation("c", "s", "uses", "delega"),
                                        new UmlRelation("a", "s", "implements", "implementa"),
                                        new UmlRelation("b", "s", "implements", "implementa")
                                ),
                                "Cada llamada a doAction() ejecuta la lógica del estado actual y transiciona al siguiente."
                        ),
                        List.of(
                                numberParam("transitions", "Número de llamadas a doAction()", "Observa la alternancia entre ConcreteStateA y B.", 1, 6)
                        ),
                        mapOf("transitions", 3)
                ),
                new PatternMetadata(
                        "strategy", "Strategy", BEHAVIORAL, BEHAVIORAL.getLabel(), "Básico",
                        "Encapsula una familia de algoritmos y los hace intercambiables en tiempo de ejecución.",
                        "Llenar un método de cálculo con ramas condicionales dificulta probar y añadir nuevas variantes.",
                        "Define una interfaz Strategy y permite que Context delegue la ejecución a la estrategia seleccionada.",
                        List.of("Métodos de pago, envío, compresión o descuentos", "Reglas de negocio intercambiables"),
                        List.of("Cambia algoritmos en caliente", "Excelente extensibilidad y testabilidad"),
                        List.of("El cliente debe conocer las estrategias disponibles para elegir"),
                        List.of("Context + ConcreteStrategyAdd/Subtract", "Comparator en Java"),
                        "behavioral/strategy",
                        List.of(
                                new PatternParticipant("Context", "Context", "Mantiene la estrategia activa y ejecuta executeStrategy()."),
                                new PatternParticipant("Strategy", "Strategy", "Contrato común para todos los algoritmos."),
                                new PatternParticipant("ConcreteStrategies", "Add / Subtract", "Algoritmos intercambiables.")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("c", "Context", "class", List.of("- strategy: Strategy", "+ setStrategy()", "+ executeStrategy(a, b)")),
                                        new UmlNode("s", "Strategy", "interface", List.of("+ executeStrategy(a, b)")),
                                        new UmlNode("add", "ConcreteStrategyAdd", "class", List.of("num1 + num2")),
                                        new UmlNode("sub", "ConcreteStrategySubtract", "class", List.of("num1 - num2"))
                                ),
                                List.of(
                                        new UmlRelation("c", "s", "uses", "delega"),
                                        new UmlRelation("add", "s", "implements", "implementa"),
                                        new UmlRelation("sub", "s", "implements", "implementa")
                                ),
                                "Context cambia dinámicamente entre ConcreteStrategyAdd y ConcreteStrategySubtract."
                        ),
                        List.of(
                                selectParam("operation", "Estrategia activa", "Selecciona el algoritmo a inyectar.", List.of(
                                        new SelectOption("add", "ConcreteStrategyAdd (Suma)"),
                                        new SelectOption("subtract", "ConcreteStrategySubtract (Resta)")
                                )),
                                numberParam("operandA", "Primer número", "Valor entero entre -10000 y 10000.", -10000, 10000),
                                numberParam("operandB", "Segundo número", "Valor entero entre -10000 y 10000.", -10000, 10000)
                        ),
                        mapOf("operation", "add", "operandA", 8, "operandB", 3)
                ),
                new PatternMetadata(
                        "template-method", "Template Method", BEHAVIORAL, BEHAVIORAL.getLabel(), "Básico",
                        "Define el esqueleto de un algoritmo delegando pasos variables y ganchos opcionales a subclases.",
                        "Duplicar la secuencia completa en múltiples clases hace difícil garantizar que todas sigan los mismos pasos.",
                        "Declara templateMethod() en la clase abstracta invocando pasos fijos, abstractos y un método hook().",
                        List.of("Exportadores de reportes con formato variable", "Pipelines de procesamiento con etapas fijas"),
                        List.of("Reutiliza el flujo común", "Evita duplicación"),
                        List.of("Usa herencia, por lo que es menos flexible que Strategy"),
                        List.of("AbstractClass.templateMethod()", "HttpServlet.service()", "Callbacks en Spring JdbcTemplate"),
                        "behavioral/template_method",
                        List.of(
                                new PatternParticipant("AbstractClass", "AbstractClass", "Fija el orden en templateMethod()."),
                                new PatternParticipant("ConcreteClasses", "ConcreteClassA / B", "Implementan specificOperation() y opcionalmente hook().")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("abs", "AbstractClass", "abstract", List.of("+ templateMethod()", "- commonOperation()", "# specificOperation()", "# hook()")),
                                        new UmlNode("ca", "ConcreteClassA", "class", List.of("redefine hook()")),
                                        new UmlNode("cb", "ConcreteClassB", "class", List.of("usa hook por defecto"))
                                ),
                                List.of(
                                        new UmlRelation("ca", "abs", "extends", "extiende"),
                                        new UmlRelation("cb", "abs", "extends", "extiende")
                                ),
                                "templateMethod() controla el flujo y delega solo los pasos variables."
                        ),
                        List.of(
                                selectParam("variant", "Subclase a ejecutar", "Compara A (con hook) frente a B (sin hook).", List.of(
                                        new SelectOption("both", "Ambas (ConcreteClassA y ConcreteClassB)"),
                                        new SelectOption("classA", "Solo ConcreteClassA (sobrescribe hook)"),
                                        new SelectOption("classB", "Solo ConcreteClassB (hook vacío)")
                                ))
                        ),
                        mapOf("variant", "both")
                ),
                new PatternMetadata(
                        "visitor", "Visitor", BEHAVIORAL, BEHAVIORAL.getLabel(), "Avanzado",
                        "Permite añadir nuevas operaciones sobre una estructura de objetos sin modificar sus clases.",
                        "Cada nueva exportación o cálculo obliga a editar todas las clases de elementos del dominio.",
                        "Cada elemento expone accept(visitor) que llama visitor.visit(this) (doble despacho).",
                        List.of("Recorrido de ASTs o reportes sobre estructuras estables", "Separar operaciones cruzadas del modelo"),
                        List.of("Añadir operaciones nuevas es muy limpio", "Agrupa lógica relacionada en un solo Visitor"),
                        List.of("Añadir nuevos tipos de Element obliga a actualizar todos los Visitor"),
                        List.of("ConcreteVisitor en este repo", "java.nio.file.FileVisitor"),
                        "behavioral/visitor",
                        List.of(
                                new PatternParticipant("Visitor", "Visitor / ConcreteVisitor", "Define visit() por cada elemento concreto."),
                                new PatternParticipant("Element", "Element", "Expone accept(visitor)."),
                                new PatternParticipant("ConcreteElements", "ConcreteElementA / B", "Ejecutan el doble despacho.")
                        ),
                        new UmlSpec(
                                List.of(
                                        new UmlNode("v", "Visitor", "interface", List.of("+ visit(A)", "+ visit(B)")),
                                        new UmlNode("cv", "ConcreteVisitor", "class", List.of("+ visit(A)", "+ visit(B)")),
                                        new UmlNode("e", "Element", "interface", List.of("+ accept(Visitor)")),
                                        new UmlNode("ea", "ConcreteElementA", "class", List.of("+ operationA()")),
                                        new UmlNode("eb", "ConcreteElementB", "class", List.of("+ operationB()"))
                                ),
                                List.of(
                                        new UmlRelation("cv", "v", "implements", "implementa"),
                                        new UmlRelation("ea", "e", "implements", "implementa"),
                                        new UmlRelation("eb", "e", "implements", "implementa"),
                                        new UmlRelation("e", "v", "uses", "acepta")
                                ),
                                "El doble despacho permite agregar operaciones sin tocar ConcreteElementA ni B."
                        ),
                        List.of(
                                selectParam("target", "Elementos visitados", "Elige qué nodos acepta el Visitor.", List.of(
                                        new SelectOption("both", "Ambos elementos (A y B)"),
                                        new SelectOption("elementA", "Solo ConcreteElementA"),
                                        new SelectOption("elementB", "Solo ConcreteElementB")
                                ))
                        ),
                        mapOf("target", "both")
                )
        );
    }

    private ParameterSpec textParam(String key, String label, String hint) {
        return new ParameterSpec(key, label, "text", hint, List.of(), null, null, null);
    }

    private ParameterSpec boolParam(String key, String label, String hint) {
        return new ParameterSpec(key, label, "boolean", hint, List.of(), null, null, null);
    }

    private ParameterSpec numberParam(String key, String label, String hint, double min, double max) {
        return new ParameterSpec(key, label, "number", hint, List.of(), min, max, null);
    }

    private ParameterSpec selectParam(String key, String label, String hint, List<SelectOption> options) {
        return new ParameterSpec(key, label, "select", hint, options, null, null, null);
    }

    private Map<String, Object> mapOf(Object... kvs) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < kvs.length; i += 2) {
            map.put((String) kvs[i], kvs[i + 1]);
        }
        return Map.copyOf(map);
    }

    private List<PatternMetadata> buildEnglishCatalog(List<PatternMetadata> baseCatalog) {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root;
        try (InputStream is = new ClassPathResource("i18n/patterns-en.json").getInputStream()) {
            root = mapper.readTree(is);
        } catch (IOException ex) {
            throw new UncheckedIOException("Failed to load i18n/patterns-en.json", ex);
        }

        List<PatternMetadata> translated = new ArrayList<>(baseCatalog.size());
        for (PatternMetadata p : baseCatalog) {
            JsonNode node = root.get(p.id());
            if (node == null) {
                throw new IllegalStateException("Missing English translation for pattern: " + p.id());
            }

            List<String> respList = readStringList(node.path("participantResponsibilities"));
            List<PatternParticipant> participants = new ArrayList<>(p.participants().size());
            for (int i = 0; i < p.participants().size(); i++) {
                PatternParticipant orig = p.participants().get(i);
                String resp = i < respList.size() ? respList.get(i) : orig.responsibility();
                participants.add(new PatternParticipant(orig.role(), orig.className(), resp));
            }

            List<String> relLabels = readStringList(node.path("umlRelationLabels"));
            List<UmlRelation> relations = new ArrayList<>(p.umlDiagram().relations().size());
            for (int i = 0; i < p.umlDiagram().relations().size(); i++) {
                UmlRelation orig = p.umlDiagram().relations().get(i);
                String label = i < relLabels.size() ? relLabels.get(i) : orig.label();
                relations.add(new UmlRelation(orig.from(), orig.to(), orig.type(), label));
            }
            UmlSpec uml = new UmlSpec(
                    p.umlDiagram().nodes(),
                    relations,
                    node.path("umlCaption").asText(p.umlDiagram().caption())
            );

            JsonNode paramsNode = node.path("parameters");
            List<ParameterSpec> parameters = new ArrayList<>(p.parameters().size());
            for (ParameterSpec orig : p.parameters()) {
                JsonNode pNode = paramsNode.path(orig.key());
                String label = pNode.path("label").asText(orig.label());
                String hint = pNode.path("hint").asText(orig.hint());
                List<SelectOption> options = new ArrayList<>(orig.options().size());
                JsonNode optsNode = pNode.path("options");
                for (SelectOption opt : orig.options()) {
                    String optLabel = optsNode.path(opt.value()).asText(opt.label());
                    options.add(new SelectOption(opt.value(), optLabel));
                }
                parameters.add(new ParameterSpec(
                        orig.key(), label, orig.type(), hint, options, orig.min(), orig.max(), orig.defaultValue()
                ));
            }

            Map<String, Object> defaultInputs = new LinkedHashMap<>(p.defaultInputs());
            JsonNode defaultOverrides = node.path("defaultInputs");
            if (defaultOverrides.isObject()) {
                defaultOverrides.fields().forEachRemaining(entry -> {
                    String key = entry.getKey();
                    if (defaultInputs.containsKey(key) && entry.getValue().isTextual()) {
                        defaultInputs.put(key, entry.getValue().asText());
                    }
                });
            }

            translated.add(new PatternMetadata(
                    p.id(),
                    p.name(),
                    p.category(),
                    p.category().getLabel(LocaleSupport.ENGLISH_LOCALE),
                    node.path("difficulty").asText(p.difficulty()),
                    node.path("summary").asText(p.summary()),
                    node.path("problem").asText(p.problem()),
                    node.path("solution").asText(p.solution()),
                    readStringListOrFallback(node.path("whenToUse"), p.whenToUse()),
                    readStringListOrFallback(node.path("pros"), p.pros()),
                    readStringListOrFallback(node.path("tradeoffs"), p.tradeoffs()),
                    readStringListOrFallback(node.path("realWorldUses"), p.realWorldUses()),
                    p.packagePath(),
                    participants,
                    uml,
                    parameters,
                    Map.copyOf(defaultInputs)
            ));
        }
        return translated;
    }

    private List<String> readStringList(JsonNode arrayNode) {
        if (!arrayNode.isArray()) {
            return List.of();
        }
        List<String> list = new ArrayList<>(arrayNode.size());
        for (JsonNode item : arrayNode) {
            list.add(item.asText());
        }
        return list;
    }

    private List<String> readStringListOrFallback(JsonNode arrayNode, List<String> fallback) {
        List<String> parsed = readStringList(arrayNode);
        return parsed.isEmpty() ? fallback : parsed;
    }
}
