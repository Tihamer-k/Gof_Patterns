export type AppLocale = 'es' | 'en';
export type LanguagePreference = 'auto' | AppLocale;

export type AuthErrorKey = 'offline' | 'unauthorized_domain' | 'popup_blocked' | 'generic';

export interface Translations {
  brandName: string;
  skipToMain: string;
  metaDescription: string;
  titles: {
    catalog: string;
    practice: string;
    progress: string;
    pattern: (name: string) => string;
  };
  nav: {
    ariaPrimary: string;
    ariaMobile: string;
    catalog: string;
    practice: string;
    progress: string;
  };
  header: {
    openProfile: string;
    accountFallback: string;
    signInGoogle: string;
    openSettings: string;
    switchLangLabel: string;
    switchLangTooltip: string;
    langCode: string;
  };
  authErrors: Record<AuthErrorKey, string>;
  authActions: {
    openInBrowser: string;
    dismiss: string;
  };
  common: {
    loadErrorTitle: string;
    loadErrorFallback: string;
    categories: {
      ALL: string;
      CREATIONAL: string;
      STRUCTURAL: string;
      BEHAVIORAL: string;
    };
    level: (difficulty: string) => string;
    mastered: string;
    inProgress: string;
    notStarted: string;
    favorite: string;
  };
  footer: {
    madeBy: string;
    appLabel: string;
  };
  settings: {
    title: string;
    subtitle: string;
    close: string;
    themeLegend: string;
    themeSystem: string;
    themeLight: string;
    themeDark: string;
    themeSubDark: string;
    themeSubLight: string;
    themeSubPaper: string;
    themeSubSlate: string;
    langLegend: string;
    langAuto: string;
    langAutoSub: (detectedName: string) => string;
    langEsSub: string;
    langEnSub: string;
    accountHeading: string;
    studentFallback: string;
    signOut: string;
    accountHint: string;
    signInGoogle: string;
    openBrowserToSignIn: string;
    patternsAvailable: (count: number) => string;
    version: (version: string) => string;
  };
  catalog: {
    heroTitle: string;
    heroSubtitle: string;
    openExampleLab: string;
    tryQuickQuiz: string;
    githubButton: string;
    progressEyebrow: string;
    progressSummary: (mastered: number, total: number, inProgress: number, favorites: number) => string;
    categoriesAria: string;
    searchLabel: string;
    searchPlaceholder: string;
    statusFilters: {
      ALL: string;
      FAVORITES: string;
      MASTERED: string;
      PENDING: string;
    };
    emptyTitle: string;
    emptySubtitle: string;
    explore: string;
  };
  detail: {
    openErrorTitle: string;
    openErrorMissing: string;
    openErrorFallback: string;
    backToCatalog: string;
    catalogBreadcrumb: string;
    favoriteActive: string;
    saveFavorite: string;
    practicePattern: string;
    sectionsAria: string;
    tabs: {
      guide: string;
      lab: string;
      code: string;
      notes: string;
    };
    problem: string;
    solution: string;
    whenToUse: string;
    pros: string;
    tradeoffs: string;
    participantsTitle: string;
    participantsCaption: (name: string) => string;
    colRole: string;
    colClass: string;
    colResponsibility: string;
    repoNoteTitle: string;
    masteryTitle: string;
    masteryHint: string;
    notesTitle: string;
    notesPlaceholder: string;
    notesSaved: string;
    savingNotes: string;
    saveNotes: string;
  };
  playground: {
    parameters: string;
    reset: string;
    running: string;
    runPattern: string;
    runErrorFallback: string;
    saveError: string;
    readyTitle: string;
    readySubtitle: string;
    traceTitle: string;
    saved: string;
    saving: string;
    saveRun: string;
    consoleOutput: string;
    keyTakeawayPrefix: string;
  };
  code: {
    empty: string;
    tablistAria: string;
    copied: string;
    copy: string;
    copiedAnnouncement: string;
  };
  uml: {
    ariaLabel: (patternName: string, caption: string) => string;
  };
  practice: {
    title: string;
    subtitle: string;
    loadError: string;
    evaluateError: string;
    modes: {
      quick: string;
      creational: string;
      structural: string;
      behavioral: string;
      pattern: string;
    };
    scoreSummary: (score: number, total: number, percentage: number) => string;
    scoreSubtitle: string;
    scoreSaved: string;
    savingScore: string;
    saveScore: string;
    newChallenge: string;
    questionLegend: (idx: number) => string;
    scenarioProgress: (idx: number, total: number) => string;
    correct: string;
    correctAnswerWas: (option: string) => string;
    reviewPattern: (name: string) => string;
    grading: string;
    gradeAnswers: string;
  };
  progress: {
    guestTitle: string;
    guestSubtitle: string;
    signInGoogle: string;
    openBrowserToSignIn: string;
    title: string;
    summary: (mastered: number, total: number, attempts: number, runs: number) => string;
    completedPct: (pct: number) => string;
    favoritesTitle: string;
    favoritesEmpty: string;
    quizHistoryTitle: string;
    quizHistoryEmpty: string;
    modeLabel: (mode: string) => string;
    deleteAttemptAria: (score: number, total: number) => string;
    savedRunsTitle: string;
    savedRunsEmpty: string;
    deleteRunAria: (patternName: string) => string;
  };
}

export const TRANSLATIONS: Record<AppLocale, Translations> = {
  es: {
    brandName: 'Patrones GoF',
    skipToMain: 'Saltar al contenido principal',
    metaDescription:
      'Estudia y practica los 23 patrones de diseño GoF en español e inglés con ejemplos interactivos en vivo, diagramas UML, código real y cuestionarios.',
    titles: {
      catalog: 'Catálogo Interactivo | Patrones GoF',
      practice: 'Práctica | Patrones GoF',
      progress: 'Mi Progreso | Patrones GoF',
      pattern: (name) => `${name} | Patrones GoF`,
    },
    nav: {
      ariaPrimary: 'Principal',
      ariaMobile: 'Móvil',
      catalog: 'Catálogo',
      practice: 'Práctica',
      progress: 'Progreso',
    },
    header: {
      openProfile: 'Abrir perfil y preferencias',
      accountFallback: 'Cuenta',
      signInGoogle: 'Entrar con Google',
      openSettings: 'Preferencias de tema, idioma y cuenta',
      switchLangLabel: 'Switch language to English',
      switchLangTooltip: 'Cambiar a inglés',
      langCode: 'ES',
    },
    authErrors: {
      offline: 'Sin conexión con el servicio de guardado. Revisa tu conexión e inténtalo de nuevo.',
      unauthorized_domain:
        'Este dominio aún se está autorizando para iniciar sesión. Espera unos segundos y recarga.',
      popup_blocked:
        'La ventana de Google no pudo completarse aquí. Puedes abrir la app en una pestaña del navegador.',
      generic: 'No se pudo iniciar sesión con Google. Inténtalo nuevamente.',
    },
    authActions: {
      openInBrowser: 'Abrir en navegador',
      dismiss: 'Ocultar',
    },
    common: {
      loadErrorTitle: 'No pudimos cargar el contenido',
      loadErrorFallback: 'No fue posible cargar el catálogo.',
      categories: {
        ALL: 'Todos',
        CREATIONAL: 'Creacionales',
        STRUCTURAL: 'Estructurales',
        BEHAVIORAL: 'Comportamiento',
      },
      level: (difficulty) => `Nivel ${difficulty}`,
      mastered: 'Dominado',
      inProgress: 'En estudio',
      notStarted: 'Sin empezar',
      favorite: 'Favorito',
    },
    footer: {
      madeBy: 'Hecho por',
      appLabel: 'Patrones GoF',
    },
    settings: {
      title: 'Preferencias',
      subtitle: 'Apariencia de lectura, idioma y cuenta personal.',
      close: 'Cerrar preferencias',
      themeLegend: 'Tema visual',
      themeSystem: 'Sistema',
      themeLight: 'Claro',
      themeDark: 'Oscuro',
      themeSubDark: 'Ahora oscuro',
      themeSubLight: 'Ahora claro',
      themeSubPaper: 'Papel cálido',
      themeSubSlate: 'Pizarra suave',
      langLegend: 'Idioma',
      langAuto: 'Automático',
      langAutoSub: (detectedName) => `Navegador: ${detectedName}`,
      langEsSub: 'Español',
      langEnSub: 'Inglés',
      accountHeading: 'Cuenta',
      studentFallback: 'Estudiante',
      signOut: 'Salir',
      accountHint:
        'Inicia sesión con tu cuenta de Google para guardar progreso, favoritos, notas y resultados de práctica.',
      signInGoogle: 'Iniciar sesión con Google',
      openBrowserToSignIn: 'Abrir en el navegador para iniciar sesión',
      patternsAvailable: (count) => `${count} patrones disponibles`,
      version: (version) => `Versión ${version}`,
    },
    catalog: {
      heroTitle: 'Aprende los 23 patrones de diseño practicando en vivo.',
      heroSubtitle:
        'Explora guías claras, diagramas UML interactivos, código fuente real y retos de escenario para dominar los patrones clásicos orientados a objetos.',
      openExampleLab: 'Abrir laboratorio de ejemplo',
      tryQuickQuiz: 'Probar cuestionario rápido',
      githubButton: 'GitHub · @Tihamer-k',
      progressEyebrow: 'Tu progreso actual',
      progressSummary: (mastered, total, inProgress, favorites) =>
        `${mastered} de ${total} dominados · ${inProgress} en estudio · ${favorites} favoritos`,
      categoriesAria: 'Categorías de patrones',
      searchLabel: 'Buscar patrones de diseño',
      searchPlaceholder: 'Buscar patrón o caso de uso…',
      statusFilters: {
        ALL: 'Todos',
        FAVORITES: 'Favoritos',
        MASTERED: 'Dominados',
        PENDING: 'Por completar',
      },
      emptyTitle: 'Sin coincidencias',
      emptySubtitle: 'Prueba con otro término de búsqueda o limpia los filtros activos.',
      explore: 'Explorar',
    },
    detail: {
      openErrorTitle: 'No pudimos abrir este patrón',
      openErrorMissing: 'El patrón solicitado no existe.',
      openErrorFallback: 'No se pudo cargar el patrón.',
      backToCatalog: 'Volver al catálogo',
      catalogBreadcrumb: 'Catálogo',
      favoriteActive: 'Favorito',
      saveFavorite: 'Guardar',
      practicePattern: 'Practicar este patrón',
      sectionsAria: 'Secciones del patrón',
      tabs: {
        guide: 'Guía y UML',
        lab: 'Laboratorio',
        code: 'Código fuente',
        notes: 'Notas y estado',
      },
      problem: 'El problema',
      solution: 'La solución',
      whenToUse: 'Cuándo usarlo',
      pros: 'Ventajas',
      tradeoffs: 'Compromisos',
      participantsTitle: 'Participantes en el ejemplo',
      participantsCaption: (name) => `Clases participantes del patrón ${name}`,
      colRole: 'Rol',
      colClass: 'Clase',
      colResponsibility: 'Responsabilidad',
      repoNoteTitle: 'Nota original del repositorio',
      masteryTitle: 'Estado de dominio',
      masteryHint: 'Marca tu avance para seguirlo desde tu vista de progreso.',
      notesTitle: 'Mis notas personales',
      notesPlaceholder: 'Anota ejemplos propios, dudas o casos donde aplicarías este patrón…',
      notesSaved: 'Notas guardadas correctamente.',
      savingNotes: 'Guardando…',
      saveNotes: 'Guardar notas',
    },
    playground: {
      parameters: 'Parámetros',
      reset: 'Restablecer',
      running: 'Ejecutando…',
      runPattern: 'Ejecutar patrón',
      runErrorFallback: 'No fue posible ejecutar este patrón.',
      saveError: 'No se pudo guardar la ejecución. Revisa tu sesión e inténtalo de nuevo.',
      readyTitle: 'Listo para experimentar',
      readySubtitle:
        'Ajusta los parámetros y pulsa «Ejecutar patrón» para correr la implementación real en Java y observar el flujo paso a paso.',
      traceTitle: 'Traza paso a paso',
      saved: 'Guardada',
      saving: 'Guardando…',
      saveRun: 'Guardar ejecución',
      consoleOutput: 'Salida de consola',
      keyTakeawayPrefix: 'Idea clave: ',
    },
    code: {
      empty: 'No hay archivos fuente disponibles para este patrón.',
      tablistAria: 'Clases Java del patrón',
      copied: 'Copiado',
      copy: 'Copiar',
      copiedAnnouncement: 'Código copiado al portapapeles.',
    },
    uml: {
      ariaLabel: (patternName, caption) =>
        `Diagrama UML simplificado del patrón ${patternName}: ${caption}`,
    },
    practice: {
      title: 'Práctica con escenarios reales',
      subtitle:
        'Identifica qué patrón resuelve mejor cada problema y recibe una explicación inmediata al calificar.',
      loadError: 'No fue posible cargar el cuestionario.',
      evaluateError: 'No se pudo calificar el intento.',
      modes: {
        quick: 'Reto rápido (5)',
        creational: 'Creacionales',
        structural: 'Estructurales',
        behavioral: 'Comportamiento',
        pattern: 'Por patrón',
      },
      scoreSummary: (score, total, percentage) =>
        `${score} / ${total} correctas (${percentage}%)`,
      scoreSubtitle: 'Revisa abajo la retroalimentación de cada escenario.',
      scoreSaved: 'Puntaje guardado',
      savingScore: 'Guardando…',
      saveScore: 'Guardar puntaje',
      newChallenge: 'Nuevo reto',
      questionLegend: (idx) => `Pregunta ${idx}`,
      scenarioProgress: (idx, total) => `Escenario ${idx} de ${total}`,
      correct: 'Correcto',
      correctAnswerWas: (option) => `Respuesta correcta: ${option}`,
      reviewPattern: (name) => `Repasar ${name}`,
      grading: 'Calificando…',
      gradeAnswers: 'Calificar respuestas',
    },
    progress: {
      guestTitle: 'Guarda tu progreso de estudio',
      guestSubtitle:
        'Inicia sesión con tu cuenta de Google para registrar los patrones que ya dominas, tus favoritos, notas personales, ejecuciones guardadas y puntajes de práctica.',
      signInGoogle: 'Iniciar sesión con Google',
      openBrowserToSignIn: 'Abrir en el navegador para iniciar sesión',
      title: 'Tu progreso',
      summary: (mastered, total, attempts, runs) =>
        `${mastered} de ${total} patrones dominados · ${attempts} cuestionarios guardados · ${runs} ejecuciones guardadas`,
      completedPct: (pct) => `${pct}% completado`,
      favoritesTitle: 'Patrones favoritos',
      favoritesEmpty: 'Aún no marcas favoritos. Abre cualquier patrón y pulsa «Guardar».',
      quizHistoryTitle: 'Historial de cuestionarios',
      quizHistoryEmpty: 'Todavía no tienes puntajes guardados.',
      modeLabel: (mode) => `Modo ${mode}`,
      deleteAttemptAria: (score, total) => `Eliminar intento ${score} de ${total}`,
      savedRunsTitle: 'Ejecuciones guardadas del laboratorio',
      savedRunsEmpty: 'Guarda cualquier experimento del laboratorio para revisarlo aquí más tarde.',
      deleteRunAria: (patternName) => `Eliminar ejecución de ${patternName}`,
    },
  },
  en: {
    brandName: 'GoF Patterns',
    skipToMain: 'Skip to main content',
    metaDescription:
      'Study and practice all 23 GoF design patterns in English and Spanish with live interactive examples, UML diagrams, real Java code, and scenario quizzes.',
    titles: {
      catalog: 'Interactive Catalog | GoF Patterns',
      practice: 'Practice | GoF Patterns',
      progress: 'My Progress | GoF Patterns',
      pattern: (name) => `${name} | GoF Patterns`,
    },
    nav: {
      ariaPrimary: 'Primary',
      ariaMobile: 'Mobile',
      catalog: 'Catalog',
      practice: 'Practice',
      progress: 'Progress',
    },
    header: {
      openProfile: 'Open profile and preferences',
      accountFallback: 'Account',
      signInGoogle: 'Sign in with Google',
      openSettings: 'Theme, language, and account preferences',
      switchLangLabel: 'Cambiar idioma a español',
      switchLangTooltip: 'Switch to Spanish',
      langCode: 'EN',
    },
    authErrors: {
      offline: 'Unable to reach the cloud save service. Check your connection and try again.',
      unauthorized_domain:
        'This domain is still being authorized for sign-in. Wait a few seconds and reload.',
      popup_blocked:
        'The Google sign-in window could not complete here. Try opening the app in a browser tab.',
      generic: 'Could not sign in with Google. Please try again.',
    },
    authActions: {
      openInBrowser: 'Open in browser',
      dismiss: 'Dismiss',
    },
    common: {
      loadErrorTitle: 'Could not load content',
      loadErrorFallback: 'Unable to load the catalog.',
      categories: {
        ALL: 'All',
        CREATIONAL: 'Creational',
        STRUCTURAL: 'Structural',
        BEHAVIORAL: 'Behavioral',
      },
      level: (difficulty) => `${difficulty} level`,
      mastered: 'Mastered',
      inProgress: 'Studying',
      notStarted: 'Not started',
      favorite: 'Favorite',
    },
    footer: {
      madeBy: 'Built by',
      appLabel: 'GoF Patterns',
    },
    settings: {
      title: 'Preferences',
      subtitle: 'Reading theme, language, and personal account.',
      close: 'Close preferences',
      themeLegend: 'Appearance',
      themeSystem: 'System',
      themeLight: 'Light',
      themeDark: 'Dark',
      themeSubDark: 'Currently dark',
      themeSubLight: 'Currently light',
      themeSubPaper: 'Warm paper',
      themeSubSlate: 'Soft slate',
      langLegend: 'Language',
      langAuto: 'Automatic',
      langAutoSub: (detectedName) => `Browser: ${detectedName}`,
      langEsSub: 'Spanish',
      langEnSub: 'English',
      accountHeading: 'Account',
      studentFallback: 'Learner',
      signOut: 'Sign out',
      accountHint:
        'Sign in with your Google account to save progress, favorites, notes, and quiz scores.',
      signInGoogle: 'Sign in with Google',
      openBrowserToSignIn: 'Open in browser to sign in',
      patternsAvailable: (count) => `${count} patterns available`,
      version: (version) => `Version ${version}`,
    },
    catalog: {
      heroTitle: 'Learn all 23 design patterns by practicing live.',
      heroSubtitle:
        'Explore clear guides, interactive UML diagrams, real source code, and scenario challenges to master classic object-oriented patterns.',
      openExampleLab: 'Open example lab',
      tryQuickQuiz: 'Try quick quiz',
      githubButton: 'GitHub · @Tihamer-k',
      progressEyebrow: 'Your current progress',
      progressSummary: (mastered, total, inProgress, favorites) =>
        `${mastered} of ${total} mastered · ${inProgress} studying · ${favorites} favorites`,
      categoriesAria: 'Pattern categories',
      searchLabel: 'Search design patterns',
      searchPlaceholder: 'Search pattern or use case…',
      statusFilters: {
        ALL: 'All',
        FAVORITES: 'Favorites',
        MASTERED: 'Mastered',
        PENDING: 'Remaining',
      },
      emptyTitle: 'No matches found',
      emptySubtitle: 'Try a different search term or clear the active filters.',
      explore: 'Explore',
    },
    detail: {
      openErrorTitle: 'Could not open this pattern',
      openErrorMissing: 'The requested pattern does not exist.',
      openErrorFallback: 'Unable to load the pattern.',
      backToCatalog: 'Back to catalog',
      catalogBreadcrumb: 'Catalog',
      favoriteActive: 'Favorite',
      saveFavorite: 'Save',
      practicePattern: 'Practice this pattern',
      sectionsAria: 'Pattern sections',
      tabs: {
        guide: 'Guide & UML',
        lab: 'Live Lab',
        code: 'Source Code',
        notes: 'Notes & Status',
      },
      problem: 'The problem',
      solution: 'The solution',
      whenToUse: 'When to use it',
      pros: 'Strengths',
      tradeoffs: 'Tradeoffs',
      participantsTitle: 'Participants in this example',
      participantsCaption: (name) => `Participant classes of the ${name} pattern`,
      colRole: 'Role',
      colClass: 'Class',
      colResponsibility: 'Responsibility',
      repoNoteTitle: 'Original repository note (Spanish)',
      masteryTitle: 'Mastery status',
      masteryHint: 'Track your progress so it appears in your Progress view.',
      notesTitle: 'Personal notes',
      notesPlaceholder: 'Write your own examples, questions, or places where you would apply this pattern…',
      notesSaved: 'Notes saved successfully.',
      savingNotes: 'Saving…',
      saveNotes: 'Save notes',
    },
    playground: {
      parameters: 'Parameters',
      reset: 'Reset',
      running: 'Running…',
      runPattern: 'Run pattern',
      runErrorFallback: 'Unable to run this pattern.',
      saveError: 'Could not save the run. Check your session and try again.',
      readyTitle: 'Ready to experiment',
      readySubtitle:
        'Adjust the parameters and click "Run pattern" to execute the real Java implementation and inspect the step-by-step trace.',
      traceTitle: 'Step-by-step trace',
      saved: 'Saved',
      saving: 'Saving…',
      saveRun: 'Save run',
      consoleOutput: 'Console output',
      keyTakeawayPrefix: 'Key takeaway: ',
    },
    code: {
      empty: 'No source files are available for this pattern.',
      tablistAria: 'Java classes for this pattern',
      copied: 'Copied',
      copy: 'Copy',
      copiedAnnouncement: 'Code copied to clipboard.',
    },
    uml: {
      ariaLabel: (patternName, caption) =>
        `Simplified UML diagram of the ${patternName} pattern: ${caption}`,
    },
    practice: {
      title: 'Practice with real scenarios',
      subtitle:
        'Identify which pattern best solves each problem and get immediate explanations after grading.',
      loadError: 'Unable to load the quiz.',
      evaluateError: 'Could not grade this attempt.',
      modes: {
        quick: 'Quick challenge (5)',
        creational: 'Creational',
        structural: 'Structural',
        behavioral: 'Behavioral',
        pattern: 'By pattern',
      },
      scoreSummary: (score, total, percentage) =>
        `${score} / ${total} correct (${percentage}%)`,
      scoreSubtitle: 'Review the feedback for each scenario below.',
      scoreSaved: 'Score saved',
      savingScore: 'Saving…',
      saveScore: 'Save score',
      newChallenge: 'New challenge',
      questionLegend: (idx) => `Question ${idx}`,
      scenarioProgress: (idx, total) => `Scenario ${idx} of ${total}`,
      correct: 'Correct',
      correctAnswerWas: (option) => `Correct answer: ${option}`,
      reviewPattern: (name) => `Review ${name}`,
      grading: 'Grading…',
      gradeAnswers: 'Grade answers',
    },
    progress: {
      guestTitle: 'Save your study progress',
      guestSubtitle:
        'Sign in with your Google account to track mastered patterns, favorites, personal notes, saved lab runs, and quiz scores.',
      signInGoogle: 'Sign in with Google',
      openBrowserToSignIn: 'Open in browser to sign in',
      title: 'Your progress',
      summary: (mastered, total, attempts, runs) =>
        `${mastered} of ${total} patterns mastered · ${attempts} saved quizzes · ${runs} saved runs`,
      completedPct: (pct) => `${pct}% complete`,
      favoritesTitle: 'Favorite patterns',
      favoritesEmpty: 'No favorites yet. Open any pattern and click "Save".',
      quizHistoryTitle: 'Quiz history',
      quizHistoryEmpty: 'No saved quiz scores yet.',
      modeLabel: (mode) => `${mode} mode`,
      deleteAttemptAria: (score, total) => `Delete attempt ${score} of ${total}`,
      savedRunsTitle: 'Saved lab runs',
      savedRunsEmpty: 'Save any experiment from the live lab to review it here later.',
      deleteRunAria: (patternName) => `Delete saved run for ${patternName}`,
    },
  },
};
