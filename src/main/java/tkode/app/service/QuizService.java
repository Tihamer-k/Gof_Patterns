package tkode.app.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tkode.app.config.LocaleSupport;
import tkode.app.domain.PatternCategory;
import tkode.app.domain.PatternDetailView.PublicQuizQuestion;
import tkode.app.domain.PatternDetailView.QuizEvaluation;
import tkode.app.domain.PatternDetailView.QuizFeedback;
import tkode.app.domain.PatternDetailView.QuizQuestion;
import tkode.app.web.QuizController.QuizAnswer;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static tkode.app.domain.PatternCategory.BEHAVIORAL;
import static tkode.app.domain.PatternCategory.CREATIONAL;
import static tkode.app.domain.PatternCategory.STRUCTURAL;

@Service
public class QuizService {

    private final List<QuizQuestion> questionsEs;
    private final Map<String, QuizQuestion> byIdEs;
    private final List<QuizQuestion> questionsEn;
    private final Map<String, QuizQuestion> byIdEn;

    public QuizService() {
        this.questionsEs = buildQuestions();
        Map<String, QuizQuestion> indexEs = new LinkedHashMap<>();
        for (QuizQuestion q : questionsEs) {
            indexEs.put(q.id(), q);
        }
        this.byIdEs = Collections.unmodifiableMap(indexEs);

        this.questionsEn = buildEnglishQuestions(this.questionsEs);
        Map<String, QuizQuestion> indexEn = new LinkedHashMap<>();
        for (QuizQuestion q : questionsEn) {
            indexEn.put(q.id(), q);
        }
        this.byIdEn = Collections.unmodifiableMap(indexEn);
    }

    public List<PublicQuizQuestion> getQuestions(String mode, String patternId, int limit) {
        return getQuestions(mode, patternId, limit, LocaleSupport.DEFAULT_LOCALE);
    }

    public List<PublicQuizQuestion> getQuestions(String mode, String patternId, int limit, Locale locale) {
        List<QuizQuestion> activeQuestions = LocaleSupport.isEnglish(locale) ? questionsEn : questionsEs;
        List<QuizQuestion> filtered = new ArrayList<>();
        String normalizedMode = mode == null ? "quick" : mode.trim().toLowerCase(Locale.ROOT);

        switch (normalizedMode) {
            case "pattern" -> {
                if (patternId != null && !patternId.isBlank()) {
                    for (QuizQuestion q : activeQuestions) {
                        if (q.patternId().equalsIgnoreCase(patternId.trim())) {
                            filtered.add(q);
                        }
                    }
                }
            }
            case "creational" -> filtered.addAll(filterByCategory(activeQuestions, CREATIONAL));
            case "structural" -> filtered.addAll(filterByCategory(activeQuestions, STRUCTURAL));
            case "behavioral" -> filtered.addAll(filterByCategory(activeQuestions, BEHAVIORAL));
            default -> filtered.addAll(activeQuestions);
        }

        if (filtered.isEmpty()) {
            filtered.addAll(activeQuestions);
        }
        if ("quick".equals(normalizedMode)) {
            Collections.shuffle(filtered);
        }
        int safeLimit = Math.min(limit, filtered.size());
        return filtered.subList(0, safeLimit).stream().map(PublicQuizQuestion::from).toList();
    }

    public QuizEvaluation evaluate(List<QuizAnswer> answers) {
        return evaluate(answers, LocaleSupport.DEFAULT_LOCALE);
    }

    public QuizEvaluation evaluate(List<QuizAnswer> answers, Locale locale) {
        Map<String, QuizQuestion> activeIndex = LocaleSupport.isEnglish(locale) ? byIdEn : byIdEs;
        List<QuizFeedback> feedback = new ArrayList<>();
        int score = 0;

        for (QuizAnswer answer : answers) {
            QuizQuestion question = activeIndex.get(answer.questionId());
            if (question == null) {
                throw new IllegalArgumentException(LocaleSupport.tr(
                        locale,
                        "Pregunta desconocida: " + answer.questionId(),
                        "Unknown question: " + answer.questionId()
                ));
            }
            boolean correct = answer.selectedIndex() == question.correctIndex();
            if (correct) {
                score++;
            }
            feedback.add(new QuizFeedback(
                    question.id(),
                    question.patternId(),
                    question.patternName(),
                    answer.selectedIndex(),
                    question.correctIndex(),
                    correct,
                    question.explanation()
            ));
        }

        int total = feedback.size();
        int percentage = total == 0 ? 0 : Math.round((score * 100f) / total);
        return new QuizEvaluation(score, total, percentage, feedback);
    }

    private List<QuizQuestion> filterByCategory(List<QuizQuestion> source, PatternCategory category) {
        return source.stream().filter(q -> q.category() == category).toList();
    }

    private List<QuizQuestion> buildEnglishQuestions(List<QuizQuestion> base) {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root;
        try (InputStream is = new ClassPathResource("i18n/quizzes-en.json").getInputStream()) {
            root = mapper.readTree(is);
        } catch (IOException ex) {
            throw new UncheckedIOException("Failed to load i18n/quizzes-en.json", ex);
        }
        List<QuizQuestion> translated = new ArrayList<>(base.size());
        for (QuizQuestion q : base) {
            JsonNode node = root.get(q.id());
            if (node == null) {
                throw new IllegalStateException("Missing English quiz translation for: " + q.id());
            }
            translated.add(new QuizQuestion(
                    q.id(),
                    q.patternId(),
                    q.patternName(),
                    q.category(),
                    node.path("scenario").asText(q.scenario()),
                    node.path("question").asText(q.question()),
                    q.options(),
                    q.correctIndex(),
                    node.path("explanation").asText(q.explanation())
            ));
        }
        return translated;
    }

    private List<QuizQuestion> buildQuestions() {
        return List.of(
                new QuizQuestion("q-singleton", "singleton", "Singleton", CREATIONAL,
                        "Una plataforma musical necesita un único registro global de instrumentos activos para que todos los módulos compartan exactamente la misma lista.",
                        "¿Qué patrón garantiza una sola instancia y un punto de acceso global?",
                        List.of("Factory Method", "Singleton", "Prototype", "Facade"), 1,
                        "Singleton asegura una única instancia (como InstrumentManager.getInstance()) compartida en toda la aplicación."),
                new QuizQuestion("q-factory-method", "factory-method", "Factory Method", CREATIONAL,
                        "Un estudio permite agregar nuevos tipos de instrumentos en el futuro sin modificar la clase base que orquesta cómo tocarlos.",
                        "¿Qué patrón delega en las subclases la decisión de qué objeto instanciar?",
                        List.of("Factory Method", "Singleton", "Decorator", "Adapter"), 0,
                        "Factory Method define createInstrument() en InstrumentFactory y permite que GuitarFactory o PianoFactory decidan el producto concreto."),
                new QuizQuestion("q-abstract-factory", "abstract-factory", "Abstract Factory", CREATIONAL,
                        "Necesitas crear kits coherentes (guitarra y piano) ya sea en línea acústica o eléctrica, evitando mezclar familias incompatibles.",
                        "¿Qué patrón produce familias completas de objetos relacionados?",
                        List.of("Builder", "Prototype", "Abstract Factory", "Bridge"), 2,
                        "Abstract Factory (AcousticInstrumentFactory / ElectricInstrumentFactory) crea familias consistentes sin acoplar al cliente a clases concretas."),
                new QuizQuestion("q-builder", "builder", "Builder", CREATIONAL,
                        "Configurar un instrumento requiere nombre, tipo, color y precio opcionales, y un constructor con muchos parámetros sería difícil de leer.",
                        "¿Qué patrón permite construir objetos paso a paso de forma fluida?",
                        List.of("Builder", "Composite", "Strategy", "Memento"), 0,
                        "InstrumentBuilder encadena setters legibles y finaliza la construcción con build(), evitando constructores telescópicos."),
                new QuizQuestion("q-prototype", "prototype", "Prototype", CREATIONAL,
                        "Preparar un instrumento desde cero es costoso, por lo que prefieres duplicar una plantilla ya configurada.",
                        "¿Qué patrón crea objetos nuevos clonando una instancia existente?",
                        List.of("Flyweight", "Prototype", "Factory Method", "Proxy"), 1,
                        "Prototype usa clone() sobre Instrument para duplicar instancias existentes en lugar de reconfigurarlas desde cero."),
                new QuizQuestion("q-adapter", "adapter", "Adapter", STRUCTURAL,
                        "Tu aplicación espera la interfaz Instrument con play(), pero tienes una clase externa ElectricGuitar que solo expone playElectric().",
                        "¿Qué patrón traduce una interfaz incompatible a la que espera el cliente?",
                        List.of("Proxy", "Bridge", "Adapter", "Decorator"), 2,
                        "ElectricGuitarAdapter envuelve ElectricGuitar e implementa Instrument, redirigiendo play() hacia playElectric()."),
                new QuizQuestion("q-bridge", "bridge", "Bridge", STRUCTURAL,
                        "Quieres combinar libremente tipos de instrumento (Guitar, Piano) con implementaciones de sonido (Acoustic, Electric) sin multiplicar subclases.",
                        "¿Qué patrón desacopla una abstracción de su implementación para variarlas por separado?",
                        List.of("Bridge", "Composite", "Facade", "Abstract Factory"), 0,
                        "Bridge inyecta InstrumentImpl dentro de Instrument, evitando explosión combinatoria de subclases."),
                new QuizQuestion("q-composite", "composite", "Composite", STRUCTURAL,
                        "Deseas tocar tanto un instrumento individual como un grupo completo (que contiene más instrumentos o subgrupos) usando el mismo método play().",
                        "¿Qué patrón organiza objetos en árbol y trata hojas y compuestos de forma uniforme?",
                        List.of("Iterator", "Composite", "Chain of Responsibility", "Mediator"), 1,
                        "InstrumentLeaf e InstrumentGroup comparten InstrumentComponent, permitiendo tratar grupos y elementos de manera uniforme."),
                new QuizQuestion("q-decorator", "decorator", "Decorator", STRUCTURAL,
                        "Necesitas añadir afinación y amplificación dinámicamente a un instrumento en tiempo de ejecución sin crear una subclase por cada combinación.",
                        "¿Qué patrón añade responsabilidades a un objeto de forma dinámica envolviéndolo?",
                        List.of("Proxy", "Template Method", "Decorator", "Adapter"), 2,
                        "TunedInstrument y AmplifiedInstrument extienden InstrumentDecorator para apilar comportamientos sobre BasicInstrument."),
                new QuizQuestion("q-facade", "facade", "Facade", STRUCTURAL,
                        "Para comenzar un ensayo hay que encender el amplificador, fijar volumen, activar efectos y encender la guitarra en orden exacto.",
                        "¿Qué patrón ofrece una interfaz simple para ocultar un subsistema complejo?",
                        List.of("Facade", "Mediator", "Command", "Proxy"), 0,
                        "InstrumentFacade agrupa Amplifier, Effects y Guitar detrás de playInstrument() y stopInstrument()."),
                new QuizQuestion("q-flyweight", "flyweight", "Flyweight", STRUCTURAL,
                        "Un concierto virtual dibuja miles de notas tocadas por guitarras acústicas y eléctricas y no quieres instanciar miles de objetos idénticos.",
                        "¿Qué patrón reutiliza estado intrínseco compartido para ahorrar memoria?",
                        List.of("Singleton", "Prototype", "Flyweight", "Composite"), 2,
                        "InstrumentFactory cachea instancias de Guitar por tipo y reutiliza el mismo objeto para tocar distintas notas (estado extrínseco)."),
                new QuizQuestion("q-proxy", "proxy", "Proxy", STRUCTURAL,
                        "La creación de la guitarra real es pesada y quieres instanciarla solo cuando alguien intente tocarla, agregando preparación y limpieza.",
                        "¿Qué patrón actúa como representante para controlar el acceso o ciclo de vida de otro objeto?",
                        List.of("Decorator", "Proxy", "Facade", "Adapter"), 1,
                        "InstrumentProxy difiere la instanciación de Guitar hasta la primera llamada a play() y ejecuta tareas previas/posteriores."),
                new QuizQuestion("q-chain", "chain-of-responsibility", "Chain of Responsibility", BEHAVIORAL,
                        "Una solicitud de tocar un instrumento pasa por GuitarHandler, DrumsHandler y PianoHandler hasta que el primero compatible la procesa.",
                        "¿Qué patrón evita acoplar remitente y receptor pasando la solicitud por una cadena?",
                        List.of("Chain of Responsibility", "Mediator", "Observer", "Command"), 0,
                        "Cada InstrumentHandler decide si atiende la petición o la delega al successor, evitando condicionales rígidos en el cliente."),
                new QuizQuestion("q-command", "command", "Command", BEHAVIORAL,
                        "Un músico quiere parametrizar acciones (tocar guitarra, encolar o deshacer órdenes) encapsulando cada petición como un objeto.",
                        "¿Qué patrón convierte una solicitud en un objeto independiente?",
                        List.of("Strategy", "Command", "State", "Visitor"), 1,
                        "GuitarCommand encapsula la invocación a Guitar.play() detrás de InstrumentCommand.execute(), desacoplando al Musician (invoker)."),
                new QuizQuestion("q-interpreter", "interpreter", "Interpreter", BEHAVIORAL,
                        "Necesitas evaluar expresiones simples de precios sumando variables definidas en un contexto como price_guitar + price_amplifier.",
                        "¿Qué patrón modela una gramática y evalúa sentencias sobre un contexto?",
                        List.of("Visitor", "Strategy", "Interpreter", "Builder"), 2,
                        "VariableExpression y AddExpression implementan InstrumentExpression.interpret(context) para evaluar árboles de expresión."),
                new QuizQuestion("q-iterator", "iterator", "Iterator", BEHAVIORAL,
                        "Quieres recorrer la colección de instrumentos secuencialmente con hasNext() y next() sin exponer la lista interna.",
                        "¿Qué patrón encapsula el recorrido secuencial de una colección?",
                        List.of("Iterator", "Composite", "Observer", "Memento"), 0,
                        "InstrumentListIterator recorre InstrumentList mediante InstrumentIterator ocultando su representación interna."),
                new QuizQuestion("q-mediator", "mediator", "Mediator", BEHAVIORAL,
                        "Los músicos de una banda deben enviarse avisos y coordinarse para tocar juntos sin mantener referencias directas todos contra todos.",
                        "¿Qué patrón centraliza la comunicación entre objetos para reducir el acoplamiento?",
                        List.of("Observer", "Facade", "Mediator", "Bridge"), 2,
                        "MusicBand implementa InstrumentMediator y coordina los mensajes entre GuitarPlayer y PianoPlayer."),
                new QuizQuestion("q-memento", "memento", "Memento", BEHAVIORAL,
                        "Un editor musical necesita guardar un punto de control del estado actual y restaurarlo luego sin romper el encapsulamiento.",
                        "¿Qué patrón captura y restaura instantáneas internas de un objeto?",
                        List.of("Command", "Memento", "Prototype", "State"), 1,
                        "Originator crea y restaura instancias de Memento gestionadas por Caretaker, implementando checkpoints o deshacer."),
                new QuizQuestion("q-observer", "observer", "Observer", BEHAVIORAL,
                        "Cuando el estado de un canal cambia, todos los suscriptores registrados deben recibir la notificación automáticamente.",
                        "¿Qué patrón establece una relación uno-a-muchos de suscripción y notificación?",
                        List.of("Mediator", "Chain of Responsibility", "Observer", "Template Method"), 2,
                        "Subject mantiene una lista de Observers y llama a update(message) cada vez que cambia su mensaje."),
                new QuizQuestion("q-state", "state", "State", BEHAVIORAL,
                        "Un componente cambia su comportamiento y pasa automáticamente de un estado interno a otro en cada llamada a doAction().",
                        "¿Qué patrón permite alterar el comportamiento cuando cambia el estado interno?",
                        List.of("Strategy", "State", "Template Method", "Memento"), 1,
                        "ContextState delega doAction() en el objeto State activo, y ConcreteStateA/ConcreteStateB alternan el estado del contexto."),
                new QuizQuestion("q-strategy", "strategy", "Strategy", BEHAVIORAL,
                        "En tiempo de ejecución el usuario elige entre sumar o restar dos números usando la misma clase Context.",
                        "¿Qué patrón encapsula una familia de algoritmos intercambiables?",
                        List.of("Strategy", "State", "Command", "Factory Method"), 0,
                        "Context recibe distintas implementaciones de Strategy (ConcreteStrategyAdd / ConcreteStrategySubtract) intercambiables en caliente."),
                new QuizQuestion("q-template-method", "template-method", "Template Method", BEHAVIORAL,
                        "Varias clases comparten la misma secuencia (paso común -> paso específico -> hook opcional), variando solo el paso específico.",
                        "¿Qué patrón fija el esqueleto de un algoritmo delegando pasos variables a subclases?",
                        List.of("Strategy", "Builder", "Template Method", "Decorator"), 2,
                        "AbstractClass.templateMethod() fija el orden de ejecución y ConcreteClassA/B sobrescriben specificOperation() y opcionalmente hook()."),
                new QuizQuestion("q-visitor", "visitor", "Visitor", BEHAVIORAL,
                        "Quieres agregar nuevas operaciones sobre ConcreteElementA y ConcreteElementB sin modificar sus clases existentes.",
                        "¿Qué patrón separa nuevas operaciones de la estructura de objetos sobre la que actúan?",
                        List.of("Decorator", "Visitor", "Interpreter", "Composite"), 1,
                        "Visitor utiliza doble despacho (element.accept(visitor) -> visitor.visit(this)) para añadir operaciones sin editar los elementos.")
        );
    }
}
