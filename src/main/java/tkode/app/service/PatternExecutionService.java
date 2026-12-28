package tkode.app.service;

import org.springframework.stereotype.Service;
import tkode.app.config.LocaleSupport;
import tkode.app.domain.PatternDetailView.ExecutionResult;
import tkode.app.domain.PatternDetailView.ExecutionStep;
import tkode.app.domain.PatternMetadata;
import tkode.patterns.behavioral.chain_of_responsibility.DrumsHandler;
import tkode.patterns.behavioral.chain_of_responsibility.GuitarHandler;
import tkode.patterns.behavioral.chain_of_responsibility.InstrumentHandler;
import tkode.patterns.behavioral.chain_of_responsibility.PianoHandler;
import tkode.patterns.behavioral.command.GuitarCommand;
import tkode.patterns.behavioral.command.InstrumentCommand;
import tkode.patterns.behavioral.command.Musician;
import tkode.patterns.behavioral.interpreter.AddExpression;
import tkode.patterns.behavioral.interpreter.InstrumentContext;
import tkode.patterns.behavioral.interpreter.InstrumentExpression;
import tkode.patterns.behavioral.interpreter.VariableExpression;
import tkode.patterns.behavioral.iterator.InstrumentIterator;
import tkode.patterns.behavioral.iterator.InstrumentList;
import tkode.patterns.behavioral.mediator.GuitarPlayer;
import tkode.patterns.behavioral.mediator.MusicBand;
import tkode.patterns.behavioral.mediator.PianoPlayer;
import tkode.patterns.behavioral.memento.Caretaker;
import tkode.patterns.behavioral.memento.Originator;
import tkode.patterns.behavioral.observer.ConcreteObserversA;
import tkode.patterns.behavioral.observer.ConcreteObserversB;
import tkode.patterns.behavioral.observer.Observers;
import tkode.patterns.behavioral.observer.Subject;
import tkode.patterns.behavioral.state.ContextState;
import tkode.patterns.behavioral.strategy.ConcreteStrategyAdd;
import tkode.patterns.behavioral.strategy.ConcreteStrategySubtract;
import tkode.patterns.behavioral.strategy.Context;
import tkode.patterns.behavioral.template_method.AbstractClass;
import tkode.patterns.behavioral.template_method.ConcreteClassA;
import tkode.patterns.behavioral.template_method.ConcreteClassB;
import tkode.patterns.behavioral.visitor.ConcreteElementA;
import tkode.patterns.behavioral.visitor.ConcreteElementB;
import tkode.patterns.behavioral.visitor.ConcreteVisitor;
import tkode.patterns.behavioral.visitor.Element;
import tkode.patterns.behavioral.visitor.Visitor;
import tkode.patterns.creational.abstract_factory.factory.AcousticInstrumentFactory;
import tkode.patterns.creational.abstract_factory.factory.ElectricInstrumentFactory;
import tkode.patterns.creational.builder.InstrumentBuilder;
import tkode.patterns.creational.factory_method.factory.GuitarFactory;
import tkode.patterns.creational.factory_method.factory.PianoFactory;
import tkode.patterns.creational.singleton.InstrumentManager;
import tkode.patterns.structural.adapter.ElectricGuitar;
import tkode.patterns.structural.adapter.ElectricGuitarAdapter;
import tkode.patterns.structural.bridge.impl.AcousticImpl;
import tkode.patterns.structural.bridge.impl.ElectricImpl;
import tkode.patterns.structural.bridge.impl.InstrumentImpl;
import tkode.patterns.structural.composite.InstrumentGroup;
import tkode.patterns.structural.composite.InstrumentLeaf;
import tkode.patterns.structural.decorator.AmplifiedInstrument;
import tkode.patterns.structural.decorator.BasicInstrument;
import tkode.patterns.structural.decorator.TunedInstrument;
import tkode.patterns.structural.facade.InstrumentFacade;
import tkode.patterns.structural.flyweight.InstrumentFactory;
import tkode.patterns.structural.proxy.InstrumentProxy;
import tkode.util.NumFormat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static tkode.app.config.LocaleSupport.tr;

@Service
public class PatternExecutionService {

    private final Object consoleLock = new Object();

    public ExecutionResult execute(PatternMetadata metadata, Map<String, Object> rawInputs) {
        return execute(metadata, rawInputs, LocaleSupport.DEFAULT_LOCALE);
    }

    public ExecutionResult execute(PatternMetadata metadata, Map<String, Object> rawInputs, Locale locale) {
        boolean en = LocaleSupport.isEnglish(locale);
        Map<String, Object> inputs = mergeInputs(metadata.defaultInputs(), rawInputs);
        List<ExecutionStep> steps = new ArrayList<>();
        long startNanos = System.nanoTime();
        String output;
        String takeaway;

        synchronized (consoleLock) {
            PrintStream originalOut = System.out;
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            try (PrintStream capture = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
                System.setOut(capture);
                takeaway = runPattern(metadata.id(), inputs, steps, en);
            } finally {
                System.setOut(originalOut);
            }
            output = buffer.toString(StandardCharsets.UTF_8).stripTrailing();
        }

        long durationMs = Math.max(1L, (System.nanoTime() - startNanos) / 1_000_000L);
        return new ExecutionResult(
                metadata.id(),
                metadata.name(),
                metadata.category(),
                inputs,
                steps,
                output,
                takeaway,
                durationMs
        );
    }

    private Map<String, Object> mergeInputs(Map<String, Object> defaults, Map<String, Object> overrides) {
        Map<String, Object> merged = new LinkedHashMap<>(defaults);
        if (overrides != null) {
            for (var entry : overrides.entrySet()) {
                if (defaults.containsKey(entry.getKey()) && entry.getValue() != null) {
                    merged.put(entry.getKey(), entry.getValue());
                }
            }
        }
        return merged;
    }

    private String runPattern(String id, Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        return switch (id) {
            case "singleton" -> runSingleton(in, steps, en);
            case "factory-method" -> runFactoryMethod(in, steps, en);
            case "abstract-factory" -> runAbstractFactory(in, steps, en);
            case "builder" -> runBuilder(in, steps, en);
            case "prototype" -> runPrototype(in, steps, en);
            case "adapter" -> runAdapter(in, steps, en);
            case "bridge" -> runBridge(in, steps, en);
            case "composite" -> runComposite(in, steps, en);
            case "decorator" -> runDecorator(in, steps, en);
            case "facade" -> runFacade(in, steps, en);
            case "flyweight" -> runFlyweight(in, steps, en);
            case "proxy" -> runProxy(in, steps, en);
            case "chain-of-responsibility" -> runChain(in, steps, en);
            case "command" -> runCommand(in, steps, en);
            case "interpreter" -> runInterpreter(in, steps, en);
            case "iterator" -> runIterator(in, steps, en);
            case "mediator" -> runMediator(in, steps, en);
            case "memento" -> runMemento(in, steps, en);
            case "observer" -> runObserver(in, steps, en);
            case "state" -> runState(in, steps, en);
            case "strategy" -> runStrategy(in, steps, en);
            case "template-method" -> runTemplateMethod(in, steps, en);
            case "visitor" -> runVisitor(in, steps, en);
            default -> throw new IllegalArgumentException(tr(en,
                    "Ejecución no soportada para el patrón: " + id,
                    "Execution not supported for pattern: " + id));
        };
    }

    private String runSingleton(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        String first = sanitizeText(in.get("firstInstrument"), "Guitar", 40);
        String second = sanitizeText(in.get("secondInstrument"), "Violin", 40);
        boolean removeSecond = asBoolean(in.get("removeAfterAdd"), true);

        InstrumentManager refA = InstrumentManager.getInstance();
        InstrumentManager refB = InstrumentManager.getInstance();
        steps.add(new ExecutionStep(1, "InstrumentManager", "getInstance()", tr(en,
                "refA == refB es " + (refA == refB) + " (misma dirección en memoria).",
                "refA == refB is " + (refA == refB) + " (same memory address).")));

        refA.addInstrument(first);
        steps.add(new ExecutionStep(2, "refA", "addInstrument", tr(en,
                "Se agregó '" + first + "' usando la primera referencia.",
                "Added '" + first + "' using the first reference.")));
        refB.addInstrument(second);
        steps.add(new ExecutionStep(3, "refB", "addInstrument", tr(en,
                "Se agregó '" + second + "' usando la segunda referencia.",
                "Added '" + second + "' using the second reference.")));
        refA.printInstruments();
        if (removeSecond) {
            refA.removeInstrument(second);
            steps.add(new ExecutionStep(4, "refA", "removeInstrument", tr(en,
                    "Al eliminar '" + second + "' desde refA, el cambio también se refleja en refB.",
                    "Removing '" + second + "' through refA is also reflected in refB.")));
            refB.printInstruments();
        }
        // Clean state after demo so repeated runs remain deterministic.
        refA.removeInstrument(first);
        refA.removeInstrument(second);
        return tr(en,
                "Dos llamadas a getInstance() devuelven exactamente la misma instancia única; cualquier mutación es visible globalmente.",
                "Two calls to getInstance() return the exact same unique instance; every mutation is visible globally.");
    }

    private String runFactoryMethod(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        String type = sanitizeText(in.get("instrumentType"), "both", 20);
        steps.add(new ExecutionStep(1, tr(en, "Cliente", "Client"), tr(en, "Seleccionar fábrica", "Select factory"), tr(en,
                "Se elige la fábrica concreta sin acoplarse a la clase final del instrumento.",
                "Selects the concrete factory without coupling to the final instrument class.")));
        if ("guitar".equals(type) || "both".equals(type)) {
            var factory = new GuitarFactory();
            steps.add(new ExecutionStep(2, "GuitarFactory", "createInstrument()", tr(en,
                    "Instancia Guitar detrás de la interfaz Instrument.",
                    "Instantiates Guitar behind the Instrument interface.")));
            factory.playInstrument();
        }
        if ("piano".equals(type) || "both".equals(type)) {
            var factory = new PianoFactory();
            steps.add(new ExecutionStep(steps.size() + 1, "PianoFactory", "createInstrument()", tr(en,
                    "Instancia Piano detrás de la interfaz Instrument.",
                    "Instantiates Piano behind the Instrument interface.")));
            factory.playInstrument();
        }
        return tr(en,
                "Las subclases concretas deciden qué objeto crear; el cliente solo invoca la operación de la fábrica abstracta.",
                "Concrete subclasses decide which object to create; the client only calls the abstract factory operation.");
    }

    private String runAbstractFactory(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        String family = sanitizeText(in.get("family"), "acoustic", 20);
        tkode.patterns.creational.abstract_factory.factory.InstrumentFactory factory =
                "electric".equals(family) ? new ElectricInstrumentFactory() : new AcousticInstrumentFactory();
        String factoryName = factory.getClass().getSimpleName();
        steps.add(new ExecutionStep(1, tr(en, "Cliente", "Client"), tr(en, "Elegir familia", "Choose family"), tr(en,
                "Se selecciona " + factoryName + " para garantizar productos compatibles.",
                "Selects " + factoryName + " to guarantee compatible products.")));

        var guitar = factory.createGuitar();
        var piano = factory.createPiano();
        steps.add(new ExecutionStep(2, factoryName, "createGuitar() / createPiano()", tr(en,
                "Se crean " + guitar.getClass().getSimpleName() + " y " + piano.getClass().getSimpleName() + ".",
                "Creates " + guitar.getClass().getSimpleName() + " and " + piano.getClass().getSimpleName() + ".")));
        guitar.play();
        piano.play();
        return tr(en,
                "Cada fábrica concreta entrega una familia coherente de instrumentos (acústicos o eléctricos) sin mezclar productos incompatibles.",
                "Each concrete factory delivers a coherent family of instruments (acoustic or electric) without mixing incompatible products.");
    }

    private String runBuilder(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        String name = sanitizeText(in.get("name"), tr(en, "Guitarra Clásica", "Classic Guitar"), 40);
        String type = sanitizeText(in.get("type"), "Acoustic", 30);
        String color = sanitizeText(in.get("color"), "Sunburst", 30);
        double price = asDouble(in.get("price"), 1_200_000.0, 0.0, 100_000_000.0);

        steps.add(new ExecutionStep(1, "InstrumentBuilder", tr(en, "Configuración fluida", "Fluent configuration"), tr(en,
                "Se encadenan nombre, tipo, color y precio paso a paso.",
                "Chains name, type, color, and price step by step.")));
        var instrument = new InstrumentBuilder()
                .setName(name)
                .setType(type)
                .setColor(color)
                .setPrice(price)
                .build();
        steps.add(new ExecutionStep(2, "InstrumentBuilder", "build()", tr(en,
                "Entrega la instancia final configurada sin constructores telescópicos.",
                "Delivers the configured final instance without telescoping constructors.")));
        System.out.println(instrument);
        instrument.play();
        return tr(en,
                "Builder mejora la legibilidad y flexibilidad al construir objetos con múltiples atributos.",
                "Builder improves readability and flexibility when constructing objects with multiple attributes.");
    }

    private String runPrototype(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        String base = sanitizeText(in.get("prototype"), "guitar", 20);
        int copies = asInt(in.get("copies"), 2, 1, 5);
        tkode.patterns.creational.prototype.Instrument prototype =
                "piano".equals(base)
                        ? new tkode.patterns.creational.prototype.Piano()
                        : new tkode.patterns.creational.prototype.Guitar();
        steps.add(new ExecutionStep(1, prototype.getClass().getSimpleName(), tr(en, "Crear prototipo base", "Create base prototype"), tr(en,
                "Se toma como plantilla para evitar inicializaciones costosas.",
                "Used as a template to avoid expensive repeated initialization.")));
        try {
            for (int i = 1; i <= copies; i++) {
                var clone = (tkode.patterns.creational.prototype.Instrument) prototype.clone();
                boolean distinct = clone != prototype;
                steps.add(new ExecutionStep(i + 1, "clone() #" + i, tr(en, "Duplicar instancia", "Duplicate instance"), tr(en,
                        "Instancia independiente (clone != original: " + distinct + ").",
                        "Independent instance (clone != original: " + distinct + ").")));
                clone.play();
            }
        } catch (CloneNotSupportedException ex) {
            throw new IllegalStateException(tr(en, "No fue posible clonar el prototipo.", "Failed to clone the prototype."), ex);
        }
        return tr(en,
                "Cada llamada a clone() produce una nueva instancia independiente basada en la plantilla original.",
                "Each clone() call produces a new independent instance based on the original template.");
    }

    private String runAdapter(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        boolean useAdapter = asBoolean(in.get("useAdapter"), true);
        ElectricGuitar adaptee = new ElectricGuitar();
        steps.add(new ExecutionStep(1, "ElectricGuitar", tr(en, "Clase existente incompatible", "Existing incompatible class"), tr(en,
                "Solo expone playElectric(), no la interfaz Instrument.play().",
                "Only exposes playElectric(), not the Instrument.play() interface.")));
        if (useAdapter) {
            tkode.patterns.structural.adapter.Instrument adapter = new ElectricGuitarAdapter(adaptee);
            steps.add(new ExecutionStep(2, "ElectricGuitarAdapter", "play() -> playElectric()", tr(en,
                    "Traduce la interfaz esperada por el cliente hacia el método del objeto adaptado.",
                    "Translates the client's expected interface into the adaptee's method.")));
            adapter.play();
            return tr(en,
                    "El adaptador permite integrar clases incompatibles sin modificar su código original ni el del cliente.",
                    "The adapter lets incompatible classes work together without modifying either side's source code.");
        }
        System.out.println(tr(en, "Cliente: esperando Instrument.play()...", "Client: expecting Instrument.play()..."));
        System.out.println(tr(en,
                "ElectricGuitar no implementa Instrument; llamada directa sin adaptador no compilaría.",
                "ElectricGuitar does not implement Instrument; a direct call without an adapter would not compile."));
        steps.add(new ExecutionStep(2, tr(en, "Cliente", "Client"), tr(en, "Sin adaptador", "Without adapter"), tr(en,
                "No puede invocar play() sobre ElectricGuitar porque las interfaces no coinciden.",
                "Cannot invoke play() on ElectricGuitar because the interfaces do not match.")));
        return tr(en,
                "Sin Adapter, el cliente quedaría acoplado a métodos específicos de cada proveedor.",
                "Without Adapter, the client would be coupled to each provider's specific methods.");
    }

    private String runBridge(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        String abstraction = sanitizeText(in.get("abstraction"), "guitar", 20);
        String implementation = sanitizeText(in.get("implementation"), "acoustic", 20);
        InstrumentImpl impl = "electric".equals(implementation) ? new ElectricImpl() : new AcousticImpl();
        tkode.patterns.structural.bridge.Instrument instrument =
                "piano".equals(abstraction)
                        ? new tkode.patterns.structural.bridge.Piano(impl)
                        : new tkode.patterns.structural.bridge.Guitar(impl);

        steps.add(new ExecutionStep(1, tr(en, "Abstracción", "Abstraction"), instrument.getClass().getSimpleName(), tr(en,
                "Separa el tipo de instrumento de cómo produce su sonido.",
                "Separates the instrument type from how it produces sound.")));
        steps.add(new ExecutionStep(2, tr(en, "Implementador", "Implementor"), impl.getClass().getSimpleName(), tr(en,
                "Se inyecta por composición en tiempo de ejecución.",
                "Injected via composition at runtime.")));
        instrument.play();
        return tr(en,
                "Bridge evita multiplicar subclases (GuitarAcoustic, GuitarElectric, PianoAcoustic, PianoElectric) combinando abstracción e implementación por composición.",
                "Bridge avoids multiplying subclasses (GuitarAcoustic, GuitarElectric, PianoAcoustic, PianoElectric) by combining abstraction and implementation via composition.");
    }

    private String runComposite(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        boolean includeGuitar = asBoolean(in.get("includeGuitar"), true);
        boolean includePiano = asBoolean(in.get("includePiano"), true);
        boolean includeSubgroup = asBoolean(in.get("includeSubgroup"), true);

        InstrumentGroup rootGroup = new InstrumentGroup();
        if (includeGuitar) {
            rootGroup.addInstrument(new InstrumentLeaf("Guitar"));
        }
        if (includePiano) {
            rootGroup.addInstrument(new InstrumentLeaf("Piano"));
        }
        if (includeSubgroup) {
            InstrumentGroup strings = new InstrumentGroup();
            strings.addInstrument(new InstrumentLeaf("Violin"));
            strings.addInstrument(new InstrumentLeaf("Cello"));
            rootGroup.addInstrument(strings);
            steps.add(new ExecutionStep(1, tr(en, "InstrumentGroup (raíz)", "InstrumentGroup (root)"), tr(en, "Anidar subgrupo", "Nest subgroup"), tr(en,
                    "Un grupo compuesto contiene hojas y otro InstrumentGroup.",
                    "A composite group holds leaves as well as another InstrumentGroup.")));
        } else {
            steps.add(new ExecutionStep(1, tr(en, "InstrumentGroup (raíz)", "InstrumentGroup (root)"), tr(en, "Agregar hojas", "Add leaves"), tr(en,
                    "Agrupa los instrumentos individuales seleccionados.",
                    "Groups the selected individual instruments.")));
        }
        steps.add(new ExecutionStep(2, tr(en, "Cliente", "Client"), "rootGroup.play()", tr(en,
                "Invoca la misma operación uniforme sobre todo el árbol.",
                "Invokes the exact same uniform operation across the whole tree.")));
        rootGroup.play();
        return tr(en,
                "Composite permite tratar objetos individuales y colecciones jerárquicas anidadas exactamente con la misma interfaz.",
                "Composite lets you treat individual objects and nested hierarchical collections through the exact same interface.");
    }

    private String runDecorator(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        boolean tuned = asBoolean(in.get("tuned"), true);
        boolean amplified = asBoolean(in.get("amplified"), true);

        tkode.patterns.structural.decorator.Instrument instrument = new BasicInstrument();
        steps.add(new ExecutionStep(1, "BasicInstrument", tr(en, "Componente base", "Base component"), tr(en,
                "Se crea la instancia sin extras.",
                "Creates the base instance without extras.")));
        if (tuned) {
            instrument = new TunedInstrument(instrument);
            steps.add(new ExecutionStep(steps.size() + 1, "TunedInstrument", tr(en, "Envolver", "Wrap"), tr(en,
                    "Añade afinación delegando primero al componente interno.",
                    "Adds tuning while delegating first to the wrapped component.")));
        }
        if (amplified) {
            instrument = new AmplifiedInstrument(instrument);
            steps.add(new ExecutionStep(steps.size() + 1, "AmplifiedInstrument", tr(en, "Envolver", "Wrap"), tr(en,
                    "Añade amplificación dinámica sobre la cadena existente.",
                    "Adds dynamic amplification on top of the existing chain.")));
        }
        instrument.play();
        return tr(en,
                "Los decoradores se apilan en tiempo de ejecución sin modificar BasicInstrument ni crear subclases para cada combinación.",
                "Decorators stack at runtime without modifying BasicInstrument or creating subclasses for every combination.");
    }

    private String runFacade(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        String action = sanitizeText(in.get("action"), "both", 20);
        InstrumentFacade facade = new InstrumentFacade();
        if ("play".equals(action) || "both".equals(action)) {
            steps.add(new ExecutionStep(1, "InstrumentFacade", "playInstrument()", tr(en,
                    "Orquesta Amplifier, Effects y Guitar en una sola llamada.",
                    "Orchestrates Amplifier, Effects, and Guitar in a single call.")));
            facade.playInstrument();
        }
        if ("stop".equals(action) || "both".equals(action)) {
            steps.add(new ExecutionStep(steps.size() + 1, "InstrumentFacade", "stopInstrument()", tr(en,
                    "Apaga los tres subsistemas en orden seguro.",
                    "Shuts down all three subsystems in a safe order.")));
            facade.stopInstrument();
        }
        return tr(en,
                "Facade oculta el orden y detalle de múltiples subsistemas detrás de operaciones claras y simples.",
                "Facade hides the ordering and details of multiple subsystems behind clear, simple operations.");
    }

    private String runFlyweight(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        String type = sanitizeText(in.get("guitarType"), "Acoustic", 20);
        String note1 = sanitizeText(in.get("note1"), "C", 5);
        String note2 = sanitizeText(in.get("note2"), "G", 5);

        var first = InstrumentFactory.getInstrument(type);
        var second = InstrumentFactory.getInstrument(type);
        boolean reused = first == second;
        steps.add(new ExecutionStep(1, "InstrumentFactory", "getInstrument('" + type + "')", tr(en,
                "Primera y segunda solicitud comparten la misma instancia: " + reused + ".",
                "First and second requests share the exact same instance: " + reused + ".")));
        first.play(note1);
        second.play(note2);
        steps.add(new ExecutionStep(2, "Guitar (flyweight)", tr(en, "play(nota)", "play(note)"), tr(en,
                "El tipo es estado intrínseco compartido; la nota (" + note1 + ", " + note2 + ") es estado extrínseco.",
                "The type is shared intrinsic state; the note (" + note1 + ", " + note2 + ") is extrinsic state.")));
        return tr(en,
                "Flyweight reduce drásticamente el consumo de memoria compartiendo instancias con estado intrínseco idéntico.",
                "Flyweight drastically reduces memory usage by sharing instances with identical intrinsic state.");
    }

    private String runProxy(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        int calls = asInt(in.get("calls"), 2, 1, 4);
        InstrumentProxy proxy = new InstrumentProxy();
        for (int i = 1; i <= calls; i++) {
            String note = i == 1
                    ? tr(en,
                    "Primera llamada: inicializa perezosamente la guitarra real antes de tocar.",
                    "First call: lazily initializes the real guitar before playing.")
                    : tr(en,
                    "Llamada #" + i + ": reutiliza la guitarra ya creada y vuelve a preparar/limpiar.",
                    "Call #" + i + ": reuses the already-created guitar and runs setup/cleanup again.");
            steps.add(new ExecutionStep(i, "InstrumentProxy", "play() #" + i, note));
            proxy.play();
        }
        return tr(en,
                "Proxy controla cuándo se crea el objeto real (lazy loading) y agrega lógica transversal antes y después.",
                "Proxy controls when the real object is created (lazy loading) and wraps calls with cross-cutting logic.");
    }

    private String runChain(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        String request = sanitizeText(in.get("instrument"), "piano", 20).toLowerCase();
        InstrumentHandler guitar = new GuitarHandler();
        InstrumentHandler drums = new DrumsHandler();
        InstrumentHandler piano = new PianoHandler();
        guitar.setSuccessor(drums);
        drums.setSuccessor(piano);

        steps.add(new ExecutionStep(1, tr(en, "Cadena", "Chain"), "Guitar -> Drums -> Piano", tr(en,
                "La solicitud '" + request + "' entra siempre por el primer eslabón.",
                "The request '" + request + "' always enters through the first link.")));
        guitar.play(request);
        String handlerNote = switch (request) {
            case "guitar" -> tr(en, "Atendida inmediatamente por GuitarHandler.", "Handled immediately by GuitarHandler.");
            case "drums" -> tr(en, "GuitarHandler delegó en DrumsHandler.", "GuitarHandler forwarded it to DrumsHandler.");
            case "piano" -> tr(en, "GuitarHandler y DrumsHandler delegaron hasta PianoHandler.", "GuitarHandler and DrumsHandler forwarded it down to PianoHandler.");
            default -> tr(en,
                    "Ningún eslabón pudo manejar '" + request + "'; se alcanzó el final de la cadena.",
                    "No handler could process '" + request + "'; the end of the chain was reached.");
        };
        steps.add(new ExecutionStep(2, tr(en, "Resultado", "Result"), tr(en, "Resolución en cascada", "Cascading resolution"), handlerNote));
        return tr(en,
                "La cadena desacopla al remitente del receptor permitiendo agregar o reordenar manejadores fácilmente.",
                "The chain decouples sender and receiver so handlers can be added or reordered easily.");
    }

    private String runCommand(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        int times = asInt(in.get("repeat"), 2, 1, 4);
        Musician invoker = new Musician();
        var receiver = new tkode.patterns.behavioral.command.Guitar();
        InstrumentCommand command = new GuitarCommand(receiver);
        invoker.setCommand(command);

        steps.add(new ExecutionStep(1, "Musician (Invoker)", "setCommand(GuitarCommand)", tr(en,
                "El invocador no conoce la clase Guitar; solo conoce la interfaz InstrumentCommand.",
                "The invoker does not know Guitar; it only depends on the InstrumentCommand interface.")));
        for (int i = 1; i <= times; i++) {
            steps.add(new ExecutionStep(i + 1, "GuitarCommand", "execute() #" + i, tr(en,
                    "Encapsula y delega la acción al receptor Guitar.play().",
                    "Encapsulates and delegates the action to the receiver Guitar.play().")));
            invoker.playInstrument();
        }
        return tr(en,
                "Al convertir peticiones en objetos, Command facilita encolar, registrar o deshacer operaciones.",
                "By turning requests into objects, Command makes it easy to queue, log, or undo operations.");
    }

    private String runInterpreter(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        double guitarPrice = asDouble(in.get("guitarPrice"), 2_357_500.22, 0.0, 50_000_000.0);
        double ampPrice = asDouble(in.get("ampPrice"), 582_300.50, 0.0, 50_000_000.0);

        InstrumentContext context = new InstrumentContext();
        context.setVariable("price_guitar", guitarPrice);
        context.setVariable("price_amplifier", ampPrice);
        steps.add(new ExecutionStep(1, "InstrumentContext", tr(en, "Cargar variables", "Load variables"),
                "price_guitar=" + NumFormat.priceFormat(guitarPrice) + ", price_amplifier=" + NumFormat.priceFormat(ampPrice) + "."));

        InstrumentExpression expr = new AddExpression(
                new VariableExpression("price_guitar"),
                new VariableExpression("price_amplifier")
        );
        double total = expr.interpret(context);
        System.out.println("Total Price: ".concat(NumFormat.priceFormat(total)));
        steps.add(new ExecutionStep(2, "AddExpression", "interpret(context)", tr(en,
                "Evalúa el árbol sintáctico (VariableExpression + VariableExpression) = " + NumFormat.priceFormat(total) + ".",
                "Evaluates the syntax tree (VariableExpression + VariableExpression) = " + NumFormat.priceFormat(total) + ".")));
        return tr(en,
                "Interpreter transforma reglas simples en un árbol de expresiones evaluable contra un contexto dinámico.",
                "Interpreter turns simple rules into an expression tree evaluated against a dynamic context.");
    }

    private String runIterator(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        String custom = sanitizeText(in.get("extraInstrument"), "Saxophone", 30);
        InstrumentList list = new InstrumentList();
        list.addInstrument("Guitar");
        list.addInstrument("Piano");
        list.addInstrument("Drums");
        if (!custom.isBlank()) {
            list.addInstrument(custom);
        }
        steps.add(new ExecutionStep(1, "InstrumentList", "createIterator()", tr(en,
                "Expone InstrumentIterator sin revelar el ArrayList interno.",
                "Exposes InstrumentIterator without revealing the internal ArrayList.")));
        InstrumentIterator iterator = list.createIterator();
        int idx = 1;
        while (iterator.hasNext()) {
            String value = iterator.next();
            System.out.println("Instrument: " + value);
            steps.add(new ExecutionStep(idx + 1, "InstrumentListIterator", "next() #" + idx, tr(en,
                    "Entrega el elemento '" + value + "'.",
                    "Returns element '" + value + "'.")));
            idx++;
        }
        return tr(en,
                "Iterator encapsula el cursor de recorrido para cambiar la estructura interna sin romper al cliente.",
                "Iterator encapsulates the traversal cursor so the internal structure can change without breaking clients.");
    }

    private String runMediator(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        String sender = sanitizeText(in.get("sender"), "guitar", 20);
        String message = sanitizeText(in.get("message"), tr(en, "¡Empecemos el ensayo!", "Let's start the rehearsal!"), 80);

        MusicBand band = new MusicBand();
        GuitarPlayer guitarPlayer = new GuitarPlayer(band);
        PianoPlayer pianoPlayer = new PianoPlayer(band);
        band.addInstrumentPlayer(guitarPlayer);
        band.addInstrumentPlayer(pianoPlayer);

        steps.add(new ExecutionStep(1, "MusicBand (Mediator)", tr(en, "Registrar colegas", "Register colleagues"), tr(en,
                "GuitarPlayer y PianoPlayer solo conocen al mediador.",
                "GuitarPlayer and PianoPlayer only know the mediator.")));
        if ("piano".equals(sender)) {
            pianoPlayer.sendMessage(message);
            steps.add(new ExecutionStep(2, "PianoPlayer", "sendMessage", tr(en,
                    "El mediador reenvía el aviso exclusivamente a GuitarPlayer.",
                    "The mediator forwards the message exclusively to GuitarPlayer.")));
        } else {
            guitarPlayer.sendMessage(message);
            steps.add(new ExecutionStep(2, "GuitarPlayer", "sendMessage", tr(en,
                    "El mediador reenvía el aviso exclusivamente a PianoPlayer.",
                    "The mediator forwards the message exclusively to PianoPlayer.")));
        }
        band.playMusic();
        return tr(en,
                "Mediator elimina las dependencias cruzadas muchos-a-muchos centralizando la coordinación en MusicBand.",
                "Mediator eliminates tangled many-to-many dependencies by centralizing coordination in MusicBand.");
    }

    private String runMemento(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        String initial = sanitizeText(in.get("initialState"), tr(en, "Versión 1 - Acordes en Do", "Version 1 - C Major chords"), 60);
        String edited = sanitizeText(in.get("modifiedState"), tr(en, "Versión 2 - Cambio experimental", "Version 2 - Experimental edit"), 60);
        boolean restore = asBoolean(in.get("restore"), true);

        Originator originator = new Originator();
        Caretaker caretaker = new Caretaker();

        originator.setState(initial);
        caretaker.saveMemento(originator.saveStateToMemento());
        steps.add(new ExecutionStep(1, "Originator -> Caretaker", "saveMemento()", tr(en,
                "Se guarda el checkpoint: '" + initial + "'.",
                "Saves checkpoint: '" + initial + "'.")));

        originator.setState(edited);
        steps.add(new ExecutionStep(2, "Originator", "setState()", tr(en,
                "El estado cambia temporalmente a: '" + edited + "'.",
                "State temporarily changes to: '" + edited + "'.")));

        if (restore) {
            originator.restoreStateFromMemento(caretaker.retrieveMemento());
            steps.add(new ExecutionStep(3, "Originator", "restoreStateFromMemento()", tr(en,
                    "Se recupera el snapshot sin exponer campos privados.",
                    "Restores the snapshot without exposing private fields.")));
        }
        System.out.println(tr(en, "Estado actual: ", "Current state: ") + originator.getState());
        return tr(en,
                "Memento habilita funciones de deshacer/checkpoints manteniendo encapsulado el estado interno.",
                "Memento enables undo and checkpoints while keeping internal state encapsulated.");
    }

    private String runObserver(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        String firstMsg = sanitizeText(in.get("firstMessage"), tr(en, "Nuevo ensayo programado", "New rehearsal scheduled"), 70);
        String secondMsg = sanitizeText(in.get("secondMessage"), tr(en, "Cambio de repertorio", "Setlist updated"), 70);
        boolean unsubscribeB = asBoolean(in.get("unsubscribeB"), true);

        Subject subject = new Subject();
        Observers observerA = new ConcreteObserversA();
        Observers observerB = new ConcreteObserversB();
        subject.addObservers(observerA);
        subject.addObservers(observerB);
        steps.add(new ExecutionStep(1, "Subject", tr(en, "Suscribir A y B", "Subscribe A and B"), tr(en,
                "Ambos observadores quedan registrados en la lista de notificaciones.",
                "Both observers are registered in the notification list.")));

        subject.setMessage(firstMsg);
        steps.add(new ExecutionStep(2, "Subject", "setMessage() #1", tr(en,
                "Notifica automáticamente a todos los suscriptores activos (A y B).",
                "Automatically notifies all active subscribers (A and B).")));

        if (unsubscribeB) {
            subject.removeObservers(observerB);
            steps.add(new ExecutionStep(3, "Subject", "removeObservers(B)", tr(en,
                    "El Observador B se da de baja.",
                    "Observer B unsubscribes.")));
        }
        subject.setMessage(secondMsg);
        steps.add(new ExecutionStep(steps.size() + 1, "Subject", "setMessage() #2",
                unsubscribeB
                        ? tr(en, "Solo el Observador A recibe la actualización.", "Only Observer A receives the update.")
                        : tr(en, "Ambos observadores reciben la actualización.", "Both observers receive the update.")));
        return tr(en,
                "Observer desacopla al emisor de sus suscriptores, permitiendo añadir o quitar oyentes en tiempo real.",
                "Observer decouples publishers from subscribers, allowing listeners to attach or detach at runtime.");
    }

    private String runState(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        int transitions = asInt(in.get("transitions"), 3, 1, 6);
        ContextState context = new ContextState();
        steps.add(new ExecutionStep(1, "ContextState", tr(en, "Estado inicial", "Initial state"), tr(en,
                "Inicia en ConcreteStateA.",
                "Starts in ConcreteStateA.")));
        for (int i = 1; i <= transitions; i++) {
            context.doAction();
            String nextState = (i % 2 == 1) ? "ConcreteStateB" : "ConcreteStateA";
            steps.add(new ExecutionStep(i + 1, "ContextState", "doAction() #" + i, tr(en,
                    "Ejecuta el estado actual y transiciona a " + nextState + ".",
                    "Executes the current state and transitions to " + nextState + ".")));
        }
        return tr(en,
                "State reemplaza grandes bloques if/switch por objetos que encapsulan comportamiento y transiciones.",
                "State replaces large if/switch blocks with objects encapsulating behavior and transitions.");
    }

    private String runStrategy(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        String op = sanitizeText(in.get("operation"), "add", 20);
        int a = asInt(in.get("operandA"), 8, -10_000, 10_000);
        int b = asInt(in.get("operandB"), 3, -10_000, 10_000);

        Context context = new Context();
        if ("subtract".equals(op)) {
            context.setStrategy(new ConcreteStrategySubtract());
            steps.add(new ExecutionStep(1, "Context", "setStrategy(ConcreteStrategySubtract)", tr(en,
                    "Se inyecta el algoritmo de resta.",
                    "Injects the subtraction algorithm.")));
        } else {
            context.setStrategy(new ConcreteStrategyAdd());
            steps.add(new ExecutionStep(1, "Context", "setStrategy(ConcreteStrategyAdd)", tr(en,
                    "Se inyecta el algoritmo de suma.",
                    "Injects the addition algorithm.")));
        }
        context.executeStrategy(a, b);
        steps.add(new ExecutionStep(2, "Context", "executeStrategy(" + a + ", " + b + ")", tr(en,
                "Delega el cálculo a la estrategia activa sin modificar Context.",
                "Delegates computation to the active strategy without modifying Context.")));
        return tr(en,
                "Strategy permite intercambiar algoritmos en tiempo de ejecución manteniendo el código cliente intacto.",
                "Strategy lets you swap algorithms at runtime while leaving client code unchanged.");
    }

    private String runTemplateMethod(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        String variant = sanitizeText(in.get("variant"), "both", 20);
        if ("classA".equals(variant) || "both".equals(variant)) {
            AbstractClass a = new ConcreteClassA();
            steps.add(new ExecutionStep(1, "ConcreteClassA", "templateMethod()", tr(en,
                    "Ejecuta paso común, operación específica A y sobrescribe hook().",
                    "Runs the common step, specific operation A, and overrides hook().")));
            a.templateMethod();
        }
        if ("both".equals(variant)) {
            System.out.println("------------------------");
        }
        if ("classB".equals(variant) || "both".equals(variant)) {
            AbstractClass b = new ConcreteClassB();
            steps.add(new ExecutionStep(steps.size() + 1, "ConcreteClassB", "templateMethod()", tr(en,
                    "Ejecuta paso común, operación específica B y conserva el hook por defecto.",
                    "Runs the common step, specific operation B, and keeps the default hook.")));
            b.templateMethod();
        }
        return tr(en,
                "Template Method garantiza el esqueleto del algoritmo en la clase base mientras las subclases personalizan pasos puntuales.",
                "Template Method locks down the algorithm skeleton in the base class while subclasses customize individual steps.");
    }

    private String runVisitor(Map<String, Object> in, List<ExecutionStep> steps, boolean en) {
        String target = sanitizeText(in.get("target"), "both", 20);
        Visitor visitor = new ConcreteVisitor();
        if ("elementA".equals(target) || "both".equals(target)) {
            Element a = new ConcreteElementA();
            steps.add(new ExecutionStep(1, "ConcreteElementA", "accept(ConcreteVisitor)", tr(en,
                    "Doble despacho: el elemento llama visitor.visit(this).",
                    "Double dispatch: the element calls visitor.visit(this).")));
            a.accept(visitor);
        }
        if ("elementB".equals(target) || "both".equals(target)) {
            Element b = new ConcreteElementB();
            steps.add(new ExecutionStep(steps.size() + 1, "ConcreteElementB", "accept(ConcreteVisitor)", tr(en,
                    "Permite añadir nuevas operaciones sin editar ConcreteElementB.",
                    "Lets you add new operations without editing ConcreteElementB.")));
            b.accept(visitor);
        }
        return tr(en,
                "Visitor facilita añadir operaciones nuevas sobre una jerarquía estable de elementos mediante doble despacho.",
                "Visitor makes it easy to add new operations over a stable hierarchy of elements via double dispatch.");
    }

    private String sanitizeText(Object value, String fallback, int maxLen) {
        if (value == null) {
            return fallback;
        }
        String text = String.valueOf(value).replaceAll("[\\r\\n\\t]+", " ").trim();
        if (text.isEmpty()) {
            return fallback;
        }
        return text.length() > maxLen ? text.substring(0, maxLen) : text;
    }

    private boolean asBoolean(Object value, boolean fallback) {
        if (value instanceof Boolean b) {
            return b;
        }
        if (value instanceof String s) {
            return Boolean.parseBoolean(s);
        }
        return fallback;
    }

    private int asInt(Object value, int fallback, int min, int max) {
        int parsed = fallback;
        if (value instanceof Number n) {
            parsed = n.intValue();
        } else if (value instanceof String s) {
            try {
                parsed = Integer.parseInt(s.trim());
            } catch (NumberFormatException ignored) {
                parsed = fallback;
            }
        }
        return Math.clamp(parsed, min, max);
    }

    private double asDouble(Object value, double fallback, double min, double max) {
        double parsed = fallback;
        if (value instanceof Number n) {
            parsed = n.doubleValue();
        } else if (value instanceof String s) {
            try {
                parsed = Double.parseDouble(s.trim());
            } catch (NumberFormatException ignored) {
                parsed = fallback;
            }
        }
        if (Double.isNaN(parsed) || Double.isInfinite(parsed)) {
            return fallback;
        }
        return Math.clamp(parsed, min, max);
    }
}
