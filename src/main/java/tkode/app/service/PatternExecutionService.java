package tkode.app.service;

import org.springframework.stereotype.Service;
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
import java.util.Map;

@Service
public class PatternExecutionService {

    private final Object consoleLock = new Object();

    public ExecutionResult execute(PatternMetadata metadata, Map<String, Object> rawInputs) {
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
                takeaway = runPattern(metadata.id(), inputs, steps);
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

    private String runPattern(String id, Map<String, Object> in, List<ExecutionStep> steps) {
        return switch (id) {
            case "singleton" -> runSingleton(in, steps);
            case "factory-method" -> runFactoryMethod(in, steps);
            case "abstract-factory" -> runAbstractFactory(in, steps);
            case "builder" -> runBuilder(in, steps);
            case "prototype" -> runPrototype(in, steps);
            case "adapter" -> runAdapter(in, steps);
            case "bridge" -> runBridge(in, steps);
            case "composite" -> runComposite(in, steps);
            case "decorator" -> runDecorator(in, steps);
            case "facade" -> runFacade(in, steps);
            case "flyweight" -> runFlyweight(in, steps);
            case "proxy" -> runProxy(in, steps);
            case "chain-of-responsibility" -> runChain(in, steps);
            case "command" -> runCommand(in, steps);
            case "interpreter" -> runInterpreter(in, steps);
            case "iterator" -> runIterator(in, steps);
            case "mediator" -> runMediator(in, steps);
            case "memento" -> runMemento(in, steps);
            case "observer" -> runObserver(in, steps);
            case "state" -> runState(in, steps);
            case "strategy" -> runStrategy(in, steps);
            case "template-method" -> runTemplateMethod(in, steps);
            case "visitor" -> runVisitor(in, steps);
            default -> throw new IllegalArgumentException("Ejecución no soportada para el patrón: " + id);
        };
    }

    private String runSingleton(Map<String, Object> in, List<ExecutionStep> steps) {
        String first = sanitizeText(in.get("firstInstrument"), "Guitar", 40);
        String second = sanitizeText(in.get("secondInstrument"), "Violin", 40);
        boolean removeSecond = asBoolean(in.get("removeAfterAdd"), true);

        InstrumentManager refA = InstrumentManager.getInstance();
        InstrumentManager refB = InstrumentManager.getInstance();
        steps.add(new ExecutionStep(1, "InstrumentManager", "getInstance()", "refA == refB es " + (refA == refB) + " (misma dirección en memoria)."));

        refA.addInstrument(first);
        steps.add(new ExecutionStep(2, "refA", "addInstrument", "Se agregó '" + first + "' usando la primera referencia."));
        refB.addInstrument(second);
        steps.add(new ExecutionStep(3, "refB", "addInstrument", "Se agregó '" + second + "' usando la segunda referencia."));
        refA.printInstruments();
        if (removeSecond) {
            refA.removeInstrument(second);
            steps.add(new ExecutionStep(4, "refA", "removeInstrument", "Al eliminar '" + second + "' desde refA, el cambio también se refleja en refB."));
            refB.printInstruments();
        }
        // Clean state after demo so repeated runs remain deterministic.
        refA.removeInstrument(first);
        refA.removeInstrument(second);
        return "Dos llamadas a getInstance() devuelven exactamente la misma instancia única; cualquier mutación es visible globalmente.";
    }

    private String runFactoryMethod(Map<String, Object> in, List<ExecutionStep> steps) {
        String type = sanitizeText(in.get("instrumentType"), "both", 20);
        steps.add(new ExecutionStep(1, "Cliente", "Seleccionar fábrica", "Se elige la fábrica concreta sin acoplarse a la clase final del instrumento."));
        if ("guitar".equals(type) || "both".equals(type)) {
            var factory = new GuitarFactory();
            steps.add(new ExecutionStep(2, "GuitarFactory", "createInstrument()", "Instancia Guitar detrás de la interfaz Instrument."));
            factory.playInstrument();
        }
        if ("piano".equals(type) || "both".equals(type)) {
            var factory = new PianoFactory();
            steps.add(new ExecutionStep(steps.size() + 1, "PianoFactory", "createInstrument()", "Instancia Piano detrás de la interfaz Instrument."));
            factory.playInstrument();
        }
        return "Las subclases concretas deciden qué objeto crear; el cliente solo invoca la operación de la fábrica abstracta.";
    }

    private String runAbstractFactory(Map<String, Object> in, List<ExecutionStep> steps) {
        String family = sanitizeText(in.get("family"), "acoustic", 20);
        tkode.patterns.creational.abstract_factory.factory.InstrumentFactory factory =
                "electric".equals(family) ? new ElectricInstrumentFactory() : new AcousticInstrumentFactory();
        String factoryName = factory.getClass().getSimpleName();
        steps.add(new ExecutionStep(1, "Cliente", "Elegir familia", "Se selecciona " + factoryName + " para garantizar productos compatibles."));

        var guitar = factory.createGuitar();
        var piano = factory.createPiano();
        steps.add(new ExecutionStep(2, factoryName, "createGuitar() / createPiano()", "Se crean " + guitar.getClass().getSimpleName() + " y " + piano.getClass().getSimpleName() + "."));
        guitar.play();
        piano.play();
        return "Cada fábrica concreta entrega una familia coherente de instrumentos (acústicos o eléctricos) sin mezclar productos incompatibles.";
    }

    private String runBuilder(Map<String, Object> in, List<ExecutionStep> steps) {
        String name = sanitizeText(in.get("name"), "Guitarra Clásica", 40);
        String type = sanitizeText(in.get("type"), "Acoustic", 30);
        String color = sanitizeText(in.get("color"), "Sunburst", 30);
        double price = asDouble(in.get("price"), 1_200_000.0, 0.0, 100_000_000.0);

        steps.add(new ExecutionStep(1, "InstrumentBuilder", "Configuración fluida", "Se encadenan nombre, tipo, color y precio paso a paso."));
        var instrument = new InstrumentBuilder()
                .setName(name)
                .setType(type)
                .setColor(color)
                .setPrice(price)
                .build();
        steps.add(new ExecutionStep(2, "InstrumentBuilder", "build()", "Entrega la instancia final configurada sin constructores telescópicos."));
        System.out.println(instrument);
        instrument.play();
        return "Builder mejora la legibilidad y flexibilidad al construir objetos con múltiples atributos.";
    }

    private String runPrototype(Map<String, Object> in, List<ExecutionStep> steps) {
        String base = sanitizeText(in.get("prototype"), "guitar", 20);
        int copies = asInt(in.get("copies"), 2, 1, 5);
        tkode.patterns.creational.prototype.Instrument prototype =
                "piano".equals(base)
                        ? new tkode.patterns.creational.prototype.Piano()
                        : new tkode.patterns.creational.prototype.Guitar();
        steps.add(new ExecutionStep(1, prototype.getClass().getSimpleName(), "Crear prototipo base", "Se toma como plantilla para evitar inicializaciones costosas."));
        try {
            for (int i = 1; i <= copies; i++) {
                var clone = (tkode.patterns.creational.prototype.Instrument) prototype.clone();
                boolean distinct = clone != prototype;
                steps.add(new ExecutionStep(i + 1, "clone() #" + i, "Duplicar instancia", "Instancia independiente (clone != original: " + distinct + ")."));
                clone.play();
            }
        } catch (CloneNotSupportedException ex) {
            throw new IllegalStateException("No fue posible clonar el prototipo.", ex);
        }
        return "Cada llamada a clone() produce una nueva instancia independiente basada en la plantilla original.";
    }

    private String runAdapter(Map<String, Object> in, List<ExecutionStep> steps) {
        boolean useAdapter = asBoolean(in.get("useAdapter"), true);
        ElectricGuitar adaptee = new ElectricGuitar();
        steps.add(new ExecutionStep(1, "ElectricGuitar", "Clase existente incompatible", "Solo expone playElectric(), no la interfaz Instrument.play()."));
        if (useAdapter) {
            tkode.patterns.structural.adapter.Instrument adapter = new ElectricGuitarAdapter(adaptee);
            steps.add(new ExecutionStep(2, "ElectricGuitarAdapter", "play() -> playElectric()", "Traduce la interfaz esperada por el cliente hacia el método del objeto adaptado."));
            adapter.play();
            return "El adaptador permite integrar clases incompatibles sin modificar su código original ni el del cliente.";
        }
        System.out.println("Cliente: esperando Instrument.play()...");
        System.out.println("ElectricGuitar no implementa Instrument; llamada directa sin adaptador no compilaría.");
        steps.add(new ExecutionStep(2, "Cliente", "Sin adaptador", "No puede invocar play() sobre ElectricGuitar porque las interfaces no coinciden."));
        return "Sin Adapter, el cliente quedaría acoplado a métodos específicos de cada proveedor.";
    }

    private String runBridge(Map<String, Object> in, List<ExecutionStep> steps) {
        String abstraction = sanitizeText(in.get("abstraction"), "guitar", 20);
        String implementation = sanitizeText(in.get("implementation"), "acoustic", 20);
        InstrumentImpl impl = "electric".equals(implementation) ? new ElectricImpl() : new AcousticImpl();
        tkode.patterns.structural.bridge.Instrument instrument =
                "piano".equals(abstraction)
                        ? new tkode.patterns.structural.bridge.Piano(impl)
                        : new tkode.patterns.structural.bridge.Guitar(impl);

        steps.add(new ExecutionStep(1, "Abstracción", instrument.getClass().getSimpleName(), "Separa el tipo de instrumento de cómo produce su sonido."));
        steps.add(new ExecutionStep(2, "Implementador", impl.getClass().getSimpleName(), "Se inyecta por composición en tiempo de ejecución."));
        instrument.play();
        return "Bridge evita multiplicar subclases (GuitarAcoustic, GuitarElectric, PianoAcoustic, PianoElectric) combinando abstracción e implementación por composición.";
    }

    private String runComposite(Map<String, Object> in, List<ExecutionStep> steps) {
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
            steps.add(new ExecutionStep(1, "InstrumentGroup (raíz)", "Anidar subgrupo", "Un grupo compuesto contiene hojas y otro InstrumentGroup."));
        } else {
            steps.add(new ExecutionStep(1, "InstrumentGroup (raíz)", "Agregar hojas", "Agrupa los instrumentos individuales seleccionados."));
        }
        steps.add(new ExecutionStep(2, "Cliente", "rootGroup.play()", "Invoca la misma operación uniforme sobre todo el árbol."));
        rootGroup.play();
        return "Composite permite tratar objetos individuales y colecciones jerárquicas anidadas exactamente con la misma interfaz.";
    }

    private String runDecorator(Map<String, Object> in, List<ExecutionStep> steps) {
        boolean tuned = asBoolean(in.get("tuned"), true);
        boolean amplified = asBoolean(in.get("amplified"), true);

        tkode.patterns.structural.decorator.Instrument instrument = new BasicInstrument();
        steps.add(new ExecutionStep(1, "BasicInstrument", "Componente base", "Se crea la instancia sin extras."));
        if (tuned) {
            instrument = new TunedInstrument(instrument);
            steps.add(new ExecutionStep(steps.size() + 1, "TunedInstrument", "Envolver", "Añade afinación delegando primero al componente interno."));
        }
        if (amplified) {
            instrument = new AmplifiedInstrument(instrument);
            steps.add(new ExecutionStep(steps.size() + 1, "AmplifiedInstrument", "Envolver", "Añade amplificación dinámica sobre la cadena existente."));
        }
        instrument.play();
        return "Los decoradores se apilan en tiempo de ejecución sin modificar BasicInstrument ni crear subclases para cada combinación.";
    }

    private String runFacade(Map<String, Object> in, List<ExecutionStep> steps) {
        String action = sanitizeText(in.get("action"), "both", 20);
        InstrumentFacade facade = new InstrumentFacade();
        if ("play".equals(action) || "both".equals(action)) {
            steps.add(new ExecutionStep(1, "InstrumentFacade", "playInstrument()", "Orquesta Amplifier, Effects y Guitar en una sola llamada."));
            facade.playInstrument();
        }
        if ("stop".equals(action) || "both".equals(action)) {
            steps.add(new ExecutionStep(steps.size() + 1, "InstrumentFacade", "stopInstrument()", "Apaga los tres subsistemas en orden seguro."));
            facade.stopInstrument();
        }
        return "Facade oculta el orden y detalle de múltiples subsistemas detrás de operaciones claras y simples.";
    }

    private String runFlyweight(Map<String, Object> in, List<ExecutionStep> steps) {
        String type = sanitizeText(in.get("guitarType"), "Acoustic", 20);
        String note1 = sanitizeText(in.get("note1"), "C", 5);
        String note2 = sanitizeText(in.get("note2"), "G", 5);

        var first = InstrumentFactory.getInstrument(type);
        var second = InstrumentFactory.getInstrument(type);
        boolean reused = first == second;
        steps.add(new ExecutionStep(1, "InstrumentFactory", "getInstrument('" + type + "')", "Primera y segunda solicitud comparten la misma instancia: " + reused + "."));
        first.play(note1);
        second.play(note2);
        steps.add(new ExecutionStep(2, "Guitar (flyweight)", "play(nota)", "El tipo es estado intrínseco compartido; la nota (" + note1 + ", " + note2 + ") es estado extrínseco."));
        return "Flyweight reduce drásticamente el consumo de memoria compartiendo instancias con estado intrínseco idéntico.";
    }

    private String runProxy(Map<String, Object> in, List<ExecutionStep> steps) {
        int calls = asInt(in.get("calls"), 2, 1, 4);
        InstrumentProxy proxy = new InstrumentProxy();
        for (int i = 1; i <= calls; i++) {
            String note = i == 1
                    ? "Primera llamada: inicializa perezosamente la guitarra real antes de tocar."
                    : "Llamada #" + i + ": reutiliza la guitarra ya creada y vuelve a preparar/limpiar.";
            steps.add(new ExecutionStep(i, "InstrumentProxy", "play() #" + i, note));
            proxy.play();
        }
        return "Proxy controla cuándo se crea el objeto real (lazy loading) y agrega lógica transversal antes y después.";
    }

    private String runChain(Map<String, Object> in, List<ExecutionStep> steps) {
        String request = sanitizeText(in.get("instrument"), "piano", 20).toLowerCase();
        InstrumentHandler guitar = new GuitarHandler();
        InstrumentHandler drums = new DrumsHandler();
        InstrumentHandler piano = new PianoHandler();
        guitar.setSuccessor(drums);
        drums.setSuccessor(piano);

        steps.add(new ExecutionStep(1, "Cadena", "Guitar -> Drums -> Piano", "La solicitud '" + request + "' entra siempre por el primer eslabón."));
        guitar.play(request);
        String handlerNote = switch (request) {
            case "guitar" -> "Atendida inmediatamente por GuitarHandler.";
            case "drums" -> "GuitarHandler delegó en DrumsHandler.";
            case "piano" -> "GuitarHandler y DrumsHandler delegaron hasta PianoHandler.";
            default -> "Ningún eslabón pudo manejar '" + request + "'; se alcanzó el final de la cadena.";
        };
        steps.add(new ExecutionStep(2, "Resultado", "Resolución en cascada", handlerNote));
        return "La cadena desacopla al remitente del receptor permitiendo agregar o reordenar manejadores fácilmente.";
    }

    private String runCommand(Map<String, Object> in, List<ExecutionStep> steps) {
        int times = asInt(in.get("repeat"), 2, 1, 4);
        Musician invoker = new Musician();
        var receiver = new tkode.patterns.behavioral.command.Guitar();
        InstrumentCommand command = new GuitarCommand(receiver);
        invoker.setCommand(command);

        steps.add(new ExecutionStep(1, "Musician (Invoker)", "setCommand(GuitarCommand)", "El invocador no conoce la clase Guitar; solo conoce la interfaz InstrumentCommand."));
        for (int i = 1; i <= times; i++) {
            steps.add(new ExecutionStep(i + 1, "GuitarCommand", "execute() #" + i, "Encapsula y delega la acción al receptor Guitar.play()."));
            invoker.playInstrument();
        }
        return "Al convertir peticiones en objetos, Command facilita encolar, registrar o deshacer operaciones.";
    }

    private String runInterpreter(Map<String, Object> in, List<ExecutionStep> steps) {
        double guitarPrice = asDouble(in.get("guitarPrice"), 2_357_500.22, 0.0, 50_000_000.0);
        double ampPrice = asDouble(in.get("ampPrice"), 582_300.50, 0.0, 50_000_000.0);

        InstrumentContext context = new InstrumentContext();
        context.setVariable("price_guitar", guitarPrice);
        context.setVariable("price_amplifier", ampPrice);
        steps.add(new ExecutionStep(1, "InstrumentContext", "Cargar variables", "price_guitar=" + NumFormat.priceFormat(guitarPrice) + ", price_amplifier=" + NumFormat.priceFormat(ampPrice) + "."));

        InstrumentExpression expr = new AddExpression(
                new VariableExpression("price_guitar"),
                new VariableExpression("price_amplifier")
        );
        double total = expr.interpret(context);
        System.out.println("Total Price: ".concat(NumFormat.priceFormat(total)));
        steps.add(new ExecutionStep(2, "AddExpression", "interpret(context)", "Evalúa el árbol sintáctico (VariableExpression + VariableExpression) = " + NumFormat.priceFormat(total) + "."));
        return "Interpreter transforma reglas simples en un árbol de expresiones evaluable contra un contexto dinámico.";
    }

    private String runIterator(Map<String, Object> in, List<ExecutionStep> steps) {
        String custom = sanitizeText(in.get("extraInstrument"), "Saxophone", 30);
        InstrumentList list = new InstrumentList();
        list.addInstrument("Guitar");
        list.addInstrument("Piano");
        list.addInstrument("Drums");
        if (!custom.isBlank()) {
            list.addInstrument(custom);
        }
        steps.add(new ExecutionStep(1, "InstrumentList", "createIterator()", "Expone InstrumentIterator sin revelar el ArrayList interno."));
        InstrumentIterator iterator = list.createIterator();
        int idx = 1;
        while (iterator.hasNext()) {
            String value = iterator.next();
            System.out.println("Instrument: " + value);
            steps.add(new ExecutionStep(idx + 1, "InstrumentListIterator", "next() #" + idx, "Entrega el elemento '" + value + "'."));
            idx++;
        }
        return "Iterator encapsula el cursor de recorrido para cambiar la estructura interna sin romper al cliente.";
    }

    private String runMediator(Map<String, Object> in, List<ExecutionStep> steps) {
        String sender = sanitizeText(in.get("sender"), "guitar", 20);
        String message = sanitizeText(in.get("message"), "¡Empecemos el ensayo!", 80);

        MusicBand band = new MusicBand();
        GuitarPlayer guitarPlayer = new GuitarPlayer(band);
        PianoPlayer pianoPlayer = new PianoPlayer(band);
        band.addInstrumentPlayer(guitarPlayer);
        band.addInstrumentPlayer(pianoPlayer);

        steps.add(new ExecutionStep(1, "MusicBand (Mediator)", "Registrar colegas", "GuitarPlayer y PianoPlayer solo conocen al mediador."));
        if ("piano".equals(sender)) {
            pianoPlayer.sendMessage(message);
            steps.add(new ExecutionStep(2, "PianoPlayer", "sendMessage", "El mediador reenvía el aviso exclusivamente a GuitarPlayer."));
        } else {
            guitarPlayer.sendMessage(message);
            steps.add(new ExecutionStep(2, "GuitarPlayer", "sendMessage", "El mediador reenvía el aviso exclusivamente a PianoPlayer."));
        }
        band.playMusic();
        return "Mediator elimina las dependencias cruzadas muchos-a-muchos centralizando la coordinación en MusicBand.";
    }

    private String runMemento(Map<String, Object> in, List<ExecutionStep> steps) {
        String initial = sanitizeText(in.get("initialState"), "Versión 1 - Acordes en Do", 60);
        String edited = sanitizeText(in.get("modifiedState"), "Versión 2 - Cambio experimental", 60);
        boolean restore = asBoolean(in.get("restore"), true);

        Originator originator = new Originator();
        Caretaker caretaker = new Caretaker();

        originator.setState(initial);
        caretaker.saveMemento(originator.saveStateToMemento());
        steps.add(new ExecutionStep(1, "Originator -> Caretaker", "saveMemento()", "Se guarda el checkpoint: '" + initial + "'."));

        originator.setState(edited);
        steps.add(new ExecutionStep(2, "Originator", "setState()", "El estado cambia temporalmente a: '" + edited + "'."));

        if (restore) {
            originator.restoreStateFromMemento(caretaker.retrieveMemento());
            steps.add(new ExecutionStep(3, "Originator", "restoreStateFromMemento()", "Se recupera el snapshot sin exponer campos privados."));
        }
        System.out.println("Estado actual: " + originator.getState());
        return "Memento habilita funciones de deshacer/checkpoints manteniendo encapsulado el estado interno.";
    }

    private String runObserver(Map<String, Object> in, List<ExecutionStep> steps) {
        String firstMsg = sanitizeText(in.get("firstMessage"), "Nuevo ensayo programado", 70);
        String secondMsg = sanitizeText(in.get("secondMessage"), "Cambio de repertorio", 70);
        boolean unsubscribeB = asBoolean(in.get("unsubscribeB"), true);

        Subject subject = new Subject();
        Observers observerA = new ConcreteObserversA();
        Observers observerB = new ConcreteObserversB();
        subject.addObservers(observerA);
        subject.addObservers(observerB);
        steps.add(new ExecutionStep(1, "Subject", "Suscribir A y B", "Ambos observadores quedan registrados en la lista de notificaciones."));

        subject.setMessage(firstMsg);
        steps.add(new ExecutionStep(2, "Subject", "setMessage() #1", "Notifica automáticamente a todos los suscriptores activos (A y B)."));

        if (unsubscribeB) {
            subject.removeObservers(observerB);
            steps.add(new ExecutionStep(3, "Subject", "removeObservers(B)", "El Observador B se da de baja."));
        }
        subject.setMessage(secondMsg);
        steps.add(new ExecutionStep(steps.size() + 1, "Subject", "setMessage() #2", unsubscribeB ? "Solo el Observador A recibe la actualización." : "Ambos observadores reciben la actualización."));
        return "Observer desacopla al emisor de sus suscriptores, permitiendo añadir o quitar oyentes en tiempo real.";
    }

    private String runState(Map<String, Object> in, List<ExecutionStep> steps) {
        int transitions = asInt(in.get("transitions"), 3, 1, 6);
        ContextState context = new ContextState();
        steps.add(new ExecutionStep(1, "ContextState", "Estado inicial", "Inicia en ConcreteStateA."));
        for (int i = 1; i <= transitions; i++) {
            context.doAction();
            String nextState = (i % 2 == 1) ? "ConcreteStateB" : "ConcreteStateA";
            steps.add(new ExecutionStep(i + 1, "ContextState", "doAction() #" + i, "Ejecuta el estado actual y transiciona a " + nextState + "."));
        }
        return "State reemplaza grandes bloques if/switch por objetos que encapsulan comportamiento y transiciones.";
    }

    private String runStrategy(Map<String, Object> in, List<ExecutionStep> steps) {
        String op = sanitizeText(in.get("operation"), "add", 20);
        int a = asInt(in.get("operandA"), 8, -10_000, 10_000);
        int b = asInt(in.get("operandB"), 3, -10_000, 10_000);

        Context context = new Context();
        if ("subtract".equals(op)) {
            context.setStrategy(new ConcreteStrategySubtract());
            steps.add(new ExecutionStep(1, "Context", "setStrategy(ConcreteStrategySubtract)", "Se inyecta el algoritmo de resta."));
        } else {
            context.setStrategy(new ConcreteStrategyAdd());
            steps.add(new ExecutionStep(1, "Context", "setStrategy(ConcreteStrategyAdd)", "Se inyecta el algoritmo de suma."));
        }
        context.executeStrategy(a, b);
        steps.add(new ExecutionStep(2, "Context", "executeStrategy(" + a + ", " + b + ")", "Delega el cálculo a la estrategia activa sin modificar Context."));
        return "Strategy permite intercambiar algoritmos en tiempo de ejecución manteniendo el código cliente intacto.";
    }

    private String runTemplateMethod(Map<String, Object> in, List<ExecutionStep> steps) {
        String variant = sanitizeText(in.get("variant"), "both", 20);
        if ("classA".equals(variant) || "both".equals(variant)) {
            AbstractClass a = new ConcreteClassA();
            steps.add(new ExecutionStep(1, "ConcreteClassA", "templateMethod()", "Ejecuta paso común, operación específica A y sobrescribe hook()."));
            a.templateMethod();
        }
        if ("both".equals(variant)) {
            System.out.println("------------------------");
        }
        if ("classB".equals(variant) || "both".equals(variant)) {
            AbstractClass b = new ConcreteClassB();
            steps.add(new ExecutionStep(steps.size() + 1, "ConcreteClassB", "templateMethod()", "Ejecuta paso común, operación específica B y conserva el hook por defecto."));
            b.templateMethod();
        }
        return "Template Method garantiza el esqueleto del algoritmo en la clase base mientras las subclases personalizan pasos puntuales.";
    }

    private String runVisitor(Map<String, Object> in, List<ExecutionStep> steps) {
        String target = sanitizeText(in.get("target"), "both", 20);
        Visitor visitor = new ConcreteVisitor();
        if ("elementA".equals(target) || "both".equals(target)) {
            Element a = new ConcreteElementA();
            steps.add(new ExecutionStep(1, "ConcreteElementA", "accept(ConcreteVisitor)", "Doble despacho: el elemento llama visitor.visit(this)."));
            a.accept(visitor);
        }
        if ("elementB".equals(target) || "both".equals(target)) {
            Element b = new ConcreteElementB();
            steps.add(new ExecutionStep(steps.size() + 1, "ConcreteElementB", "accept(ConcreteVisitor)", "Permite añadir nuevas operaciones sin editar ConcreteElementB."));
            b.accept(visitor);
        }
        return "Visitor facilita añadir operaciones nuevas sobre una jerarquía estable de elementos mediante doble despacho.";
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
