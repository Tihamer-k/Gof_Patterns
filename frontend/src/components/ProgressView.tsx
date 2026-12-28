import { CheckCircle2, ExternalLink, Star, Trash2 } from 'lucide-react';
import { useAuthData } from '../context/AuthDataContext';
import type { PatternCategory, PatternMetadata } from '../types';

export function ProgressView({
  patterns,
  onSelectPattern,
}: {
  patterns: PatternMetadata[];
  onSelectPattern: (id: string) => void;
}) {
  const {
    user,
    signInWithGoogle,
    showBrowserFallback,
    standaloneUrl,
    progressByPattern,
    quizAttempts,
    playgroundRuns,
    deleteQuizAttempt,
    deletePlaygroundRun,
  } = useAuthData();

  if (!user) {
    return (
      <div className="card-surface rounded-2xl p-8 max-w-xl mx-auto text-center space-y-4">
        <h1 id="main-heading" tabIndex={-1} className="font-display font-semibold section-title outline-none">
          Guarda tu progreso de estudio
        </h1>
        <p className="text-sm sm:text-base leading-relaxed" style={{ color: 'var(--muted)' }}>
          Inicia sesión con tu cuenta de Google para registrar los patrones que ya dominas, tus favoritos, notas personales, ejecuciones guardadas y puntajes de práctica.
        </p>
        <button
          type="button"
          onClick={() => signInWithGoogle()}
          className="rounded-xl px-6 py-3 text-sm font-semibold cursor-pointer"
          style={{ background: 'var(--accent)', color: 'var(--accent-ink)' }}
        >
          Iniciar sesión con Google
        </button>
        {showBrowserFallback && (
          <div>
            <a
              href={standaloneUrl}
              target="_blank"
              rel="noopener noreferrer"
              className="inline-flex items-center gap-1.5 text-xs font-semibold underline"
              style={{ color: 'var(--accent)' }}
            >
              <ExternalLink className="w-3.5 h-3.5" aria-hidden="true" />
              Abrir en el navegador para iniciar sesión
            </a>
          </div>
        )}
      </div>
    );
  }

  const categories: Array<{ key: PatternCategory; label: string }> = [
    { key: 'CREATIONAL', label: 'Creacionales' },
    { key: 'STRUCTURAL', label: 'Estructurales' },
    { key: 'BEHAVIORAL', label: 'Comportamiento' },
  ];

  const favorites = patterns.filter((p) => progressByPattern[p.id]?.favorite);
  const masteredCount = patterns.filter((p) => progressByPattern[p.id]?.status === 'mastered').length;

  return (
    <div className="space-y-8">
      <div className="space-y-1">
        <h1 id="main-heading" tabIndex={-1} className="font-display font-semibold section-title outline-none">
          Tu progreso
        </h1>
        <p className="text-sm sm:text-base" style={{ color: 'var(--muted)' }}>
          {masteredCount} de {patterns.length} patrones dominados · {quizAttempts.length} cuestionarios guardados · {playgroundRuns.length} ejecuciones guardadas
        </p>
      </div>

      <section className="grid grid-cols-1 md:grid-cols-3 gap-4">
        {categories.map((cat) => {
          const items = patterns.filter((p) => p.category === cat.key);
          const done = items.filter((p) => progressByPattern[p.id]?.status === 'mastered').length;
          const pct = items.length ? Math.round((done / items.length) * 100) : 0;
          return (
            <article key={cat.key} className="card-surface rounded-2xl p-5 space-y-3">
              <div className="flex items-center justify-between">
                <h2 className="font-display text-lg font-semibold">{cat.label}</h2>
                <span className="text-sm font-semibold" style={{ color: 'var(--accent)' }}>
                  {done}/{items.length}
                </span>
              </div>
              <div className="h-2.5 rounded-full overflow-hidden" style={{ background: 'var(--surface-alt)' }}>
                <div className="h-full rounded-full" style={{ width: `${pct}%`, background: 'var(--accent)' }} />
              </div>
              <p className="text-xs" style={{ color: 'var(--muted)' }}>
                {pct}% completado
              </p>
            </article>
          );
        })}
      </section>

      <section className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <article className="card-surface rounded-2xl p-5 space-y-4">
          <h2 className="font-display text-lg font-semibold flex items-center gap-2">
            <Star className="w-4 h-4 fill-amber-500 text-amber-500" aria-hidden="true" />
            Patrones favoritos
          </h2>
          {favorites.length === 0 ? (
            <p className="text-sm" style={{ color: 'var(--muted)' }}>
              Aún no marcas favoritos. Abre cualquier patrón y pulsa «Guardar».
            </p>
          ) : (
            <ul className="space-y-2 list-none p-0 m-0">
              {favorites.map((p) => (
                <li key={p.id}>
                  <button
                    type="button"
                    onClick={() => onSelectPattern(p.id)}
                    className="w-full flex items-center justify-between rounded-xl px-4 py-3 text-sm font-medium border cursor-pointer"
                    style={{ background: 'var(--surface-alt)', borderColor: 'var(--border)', color: 'var(--ink)' }}
                  >
                    <span>{p.name}</span>
                    {progressByPattern[p.id]?.status === 'mastered' && (
                      <CheckCircle2 className="w-4 h-4" style={{ color: 'var(--accent)' }} aria-label="Dominado" />
                    )}
                  </button>
                </li>
              ))}
            </ul>
          )}
        </article>

        <article className="card-surface rounded-2xl p-5 space-y-4">
          <h2 className="font-display text-lg font-semibold">Historial de cuestionarios</h2>
          {quizAttempts.length === 0 ? (
            <p className="text-sm" style={{ color: 'var(--muted)' }}>
              Todavía no tienes puntajes guardados.
            </p>
          ) : (
            <ul className="space-y-2 list-none p-0 m-0">
              {quizAttempts.slice(0, 10).map((attempt) => (
                <li
                  key={attempt.id}
                  className="flex items-center justify-between gap-3 rounded-xl px-4 py-3 border"
                  style={{ background: 'var(--surface-alt)', borderColor: 'var(--border)' }}
                >
                  <div className="min-w-0">
                    <p className="text-sm font-semibold">
                      {attempt.score}/{attempt.totalQuestions} ({attempt.percentage}%)
                    </p>
                    <p className="text-xs capitalize" style={{ color: 'var(--muted)' }}>
                      Modo {attempt.mode}
                    </p>
                  </div>
                  <button
                    type="button"
                    onClick={() => deleteQuizAttempt(attempt.id)}
                    aria-label={`Eliminar intento ${attempt.score} de ${attempt.totalQuestions}`}
                    className="p-2 rounded-lg cursor-pointer"
                    style={{ color: 'var(--muted)' }}
                  >
                    <Trash2 className="w-4 h-4" aria-hidden="true" />
                  </button>
                </li>
              ))}
            </ul>
          )}
        </article>
      </section>

      <section className="card-surface rounded-2xl p-5 space-y-4">
        <h2 className="font-display text-lg font-semibold">Ejecuciones guardadas del laboratorio</h2>
        {playgroundRuns.length === 0 ? (
          <p className="text-sm" style={{ color: 'var(--muted)' }}>
            Guarda cualquier experimento del laboratorio para revisarlo aquí más tarde.
          </p>
        ) : (
          <ul className="space-y-3 list-none p-0 m-0">
            {playgroundRuns.slice(0, 10).map((run) => (
              <li
                key={run.id}
                className="rounded-xl p-4 border space-y-2"
                style={{ background: 'var(--surface-alt)', borderColor: 'var(--border)' }}
              >
                <div className="flex items-center justify-between gap-2">
                  <button
                    type="button"
                    onClick={() => onSelectPattern(run.patternId)}
                    className="font-semibold text-sm underline cursor-pointer"
                    style={{ color: 'var(--accent)' }}
                  >
                    {run.patternName}
                  </button>
                  <button
                    type="button"
                    onClick={() => deletePlaygroundRun(run.id)}
                    aria-label={`Eliminar ejecución de ${run.patternName}`}
                    className="p-1.5 rounded-lg cursor-pointer"
                    style={{ color: 'var(--muted)' }}
                  >
                    <Trash2 className="w-4 h-4" aria-hidden="true" />
                  </button>
                </div>
                <pre className="code-surface rounded-lg p-3 m-0 text-xs font-mono-code overflow-x-auto whitespace-pre-wrap">
                  {run.consoleOutput}
                </pre>
              </li>
            ))}
          </ul>
        )}
      </section>
    </div>
  );
}
