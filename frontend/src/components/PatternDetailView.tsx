import { useEffect, useState } from 'react';
import {
  ArrowLeft,
  BookOpen,
  Check,
  Code2,
  FlaskConical,
  NotebookPen,
  Star,
} from 'lucide-react';
import { fetchPatternDetail } from '../lib/api';
import { useAuthData } from '../context/AuthDataContext';
import { UmlDiagram } from './UmlDiagram';
import { InteractivePlayground } from './InteractivePlayground';
import { CodeExplorer } from './CodeExplorer';
import type { MasteryStatus, PatternDetailView as DetailPayload } from '../types';

type DetailTab = 'guide' | 'lab' | 'code' | 'notes';

export function PatternDetailView({
  patternId,
  onBack,
  onPracticePattern,
}: {
  patternId: string;
  onBack: () => void;
  onPracticePattern: (id: string) => void;
}) {
  const { progressByPattern, savePatternProgress } = useAuthData();
  const [detail, setDetail] = useState<DetailPayload | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [tab, setTab] = useState<DetailTab>('guide');

  const progress = progressByPattern[patternId];
  const [noteDraft, setNoteDraft] = useState('');
  const [savingNotes, setSavingNotes] = useState(false);
  const [savedFeedback, setSavedFeedback] = useState(false);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError(null);
    setTab('guide');
    fetchPatternDetail(patternId)
      .then((data) => {
        if (!active) return;
        setDetail(data);
        document.title = `${data.metadata.name} | Patrones GoF`;
      })
      .catch((err) => {
        if (!active) return;
        setError(err instanceof Error ? err.message : 'No se pudo cargar el patrón.');
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [patternId]);

  useEffect(() => {
    setNoteDraft(progress?.notes ?? '');
  }, [progress?.notes, patternId]);

  const handleStatusChange = async (status: MasteryStatus) => {
    await savePatternProgress(patternId, { status });
  };

  const handleToggleFavorite = async () => {
    await savePatternProgress(patternId, { favorite: !progress?.favorite });
  };

  const handleSaveNotes = async () => {
    setSavingNotes(true);
    setSavedFeedback(false);
    try {
      const ok = await savePatternProgress(patternId, { notes: noteDraft });
      if (ok) {
        setSavedFeedback(true);
        setTimeout(() => setSavedFeedback(false), 2500);
      }
    } finally {
      setSavingNotes(false);
    }
  };

  if (loading) {
    return (
      <div className="space-y-4">
        <div className="h-8 w-44 rounded-lg animate-pulse" style={{ background: 'var(--surface-alt)' }} />
        <div className="h-44 rounded-2xl animate-pulse" style={{ background: 'var(--surface-alt)' }} />
      </div>
    );
  }

  if (error || !detail) {
    return (
      <div className="card-surface rounded-2xl p-6 space-y-4">
        <h1 className="font-display text-2xl font-semibold">No pudimos abrir este patrón</h1>
        <p className="text-sm" style={{ color: 'var(--muted)' }}>
          {error || 'El patrón solicitado no existe.'}
        </p>
        <button
          type="button"
          onClick={onBack}
          className="inline-flex items-center gap-2 rounded-xl px-4 py-2.5 text-sm font-semibold cursor-pointer"
          style={{ background: 'var(--accent)', color: 'var(--accent-ink)' }}
        >
          <ArrowLeft className="w-4 h-4" aria-hidden="true" />
          Volver al catálogo
        </button>
      </div>
    );
  }

  const meta = detail.metadata;
  const currentStatus: MasteryStatus = progress?.status ?? 'not_started';

  const tabs: Array<{ id: DetailTab; label: string; icon: typeof BookOpen }> = [
    { id: 'guide', label: 'Guía y UML', icon: BookOpen },
    { id: 'lab', label: 'Laboratorio', icon: FlaskConical },
    { id: 'code', label: 'Código fuente', icon: Code2 },
    { id: 'notes', label: 'Notas y estado', icon: NotebookPen },
  ];

  return (
    <div className="space-y-6">
      <div className="space-y-4">
        <button
          type="button"
          onClick={onBack}
          className="inline-flex items-center gap-1.5 text-sm font-semibold cursor-pointer"
          style={{ color: 'var(--muted)' }}
        >
          <ArrowLeft className="w-4 h-4" aria-hidden="true" />
          Catálogo
        </button>

        <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-4">
          <div className="space-y-2 max-w-2xl">
            <div className="flex flex-wrap items-center gap-2 text-xs font-semibold">
              <span
                className="rounded-md px-2.5 py-1"
                style={{ background: 'var(--accent-soft)', color: 'var(--accent)' }}
              >
                {meta.categoryLabel}
              </span>
              <span
                className="rounded-md px-2.5 py-1"
                style={{ background: 'var(--surface-alt)', color: 'var(--muted)' }}
              >
                Nivel {meta.difficulty}
              </span>
            </div>
            <h1 id="main-heading" tabIndex={-1} className="font-display font-semibold section-title outline-none">
              {meta.name}
            </h1>
            <p className="text-sm sm:text-base leading-relaxed" style={{ color: 'var(--muted)' }}>
              {meta.summary}
            </p>
          </div>

          <div className="flex items-center gap-2 shrink-0">
            <button
              type="button"
              aria-pressed={Boolean(progress?.favorite)}
              onClick={handleToggleFavorite}
              className="inline-flex items-center gap-1.5 rounded-xl px-3.5 py-2.5 text-xs font-semibold cursor-pointer border"
              style={{
                background: progress?.favorite ? 'var(--amber-soft)' : 'var(--surface)',
                borderColor: progress?.favorite ? 'var(--amber)' : 'var(--border)',
                color: progress?.favorite ? 'var(--amber)' : 'var(--ink)',
              }}
            >
              <Star
                className={`w-4 h-4 ${progress?.favorite ? 'fill-current' : ''}`}
                aria-hidden="true"
              />
              {progress?.favorite ? 'Favorito' : 'Guardar'}
            </button>
            <button
              type="button"
              onClick={() => onPracticePattern(meta.id)}
              className="rounded-xl px-3.5 py-2.5 text-xs font-semibold cursor-pointer"
              style={{ background: 'var(--accent)', color: 'var(--accent-ink)' }}
            >
              Practicar este patrón
            </button>
          </div>
        </div>
      </div>

      <div
        className="flex gap-2 overflow-x-auto pb-1 border-b"
        role="tablist"
        aria-label="Secciones del patrón"
        style={{ borderColor: 'var(--border)' }}
      >
        {tabs.map(({ id, label, icon: Icon }) => {
          const active = tab === id;
          return (
            <button
              key={id}
              type="button"
              role="tab"
              aria-selected={active}
              onClick={() => setTab(id)}
              className="inline-flex items-center gap-2 whitespace-nowrap px-4 py-2.5 text-sm font-semibold border-b-2 transition-colors cursor-pointer"
              style={{
                borderColor: active ? 'var(--accent)' : 'transparent',
                color: active ? 'var(--accent)' : 'var(--muted)',
              }}
            >
              <Icon className="w-4 h-4" aria-hidden="true" />
              {label}
            </button>
          );
        })}
      </div>

      {tab === 'guide' && (
        <div className="space-y-6">
          <UmlDiagram spec={meta.umlDiagram} patternName={meta.name} />

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <article className="card-surface rounded-2xl p-5 space-y-2">
              <h2 className="font-display text-lg font-semibold">El problema</h2>
              <p className="text-sm leading-relaxed" style={{ color: 'var(--muted)' }}>
                {meta.problem}
              </p>
            </article>
            <article className="card-surface rounded-2xl p-5 space-y-2">
              <h2 className="font-display text-lg font-semibold">La solución</h2>
              <p className="text-sm leading-relaxed" style={{ color: 'var(--muted)' }}>
                {meta.solution}
              </p>
            </article>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <article className="card-surface rounded-2xl p-5 space-y-2.5">
              <h3 className="font-semibold text-sm">Cuándo usarlo</h3>
              <ul className="space-y-1.5 text-sm pl-4 m-0" style={{ color: 'var(--muted)' }}>
                {meta.whenToUse.map((item) => (
                  <li key={item}>{item}</li>
                ))}
              </ul>
            </article>
            <article className="card-surface rounded-2xl p-5 space-y-2.5">
              <h3 className="font-semibold text-sm">Ventajas</h3>
              <ul className="space-y-1.5 text-sm pl-4 m-0" style={{ color: 'var(--muted)' }}>
                {meta.pros.map((item) => (
                  <li key={item}>{item}</li>
                ))}
              </ul>
            </article>
            <article className="card-surface rounded-2xl p-5 space-y-2.5">
              <h3 className="font-semibold text-sm">Compromisos</h3>
              <ul className="space-y-1.5 text-sm pl-4 m-0" style={{ color: 'var(--muted)' }}>
                {meta.tradeoffs.map((item) => (
                  <li key={item}>{item}</li>
                ))}
              </ul>
            </article>
          </div>

          <section className="card-surface rounded-2xl p-5 space-y-3">
            <h2 className="font-display text-lg font-semibold">Participantes en el ejemplo</h2>
            <div className="overflow-x-auto">
              <table className="w-full text-sm border-collapse">
                <caption className="visually-hidden">
                  Clases participantes del patrón {meta.name}
                </caption>
                <thead>
                  <tr className="border-b text-left" style={{ borderColor: 'var(--border)' }}>
                    <th scope="col" className="py-2 pr-4 font-semibold">Rol</th>
                    <th scope="col" className="py-2 pr-4 font-semibold">Clase</th>
                    <th scope="col" className="py-2 font-semibold">Responsabilidad</th>
                  </tr>
                </thead>
                <tbody>
                  {meta.participants.map((p) => (
                    <tr key={p.role} className="border-b last:border-b-0" style={{ borderColor: 'var(--border)' }}>
                      <td className="py-2.5 pr-4 font-medium">{p.role}</td>
                      <td className="py-2.5 pr-4 font-mono-code text-xs" style={{ color: 'var(--accent)' }}>
                        {p.className}
                      </td>
                      <td className="py-2.5" style={{ color: 'var(--muted)' }}>
                        {p.responsibility}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>

          {detail.markdownDoc && (
            <section className="card-surface rounded-2xl p-5 space-y-2">
              <h2 className="font-display text-lg font-semibold">Nota original del repositorio</h2>
              <p className="text-sm leading-relaxed whitespace-pre-line" style={{ color: 'var(--muted)' }}>
                {detail.markdownDoc.replace(/^#+\s*/gm, '').replace(/\[([^\]]+)\]\([^)]+\)/g, '$1')}
              </p>
            </section>
          )}
        </div>
      )}

      {tab === 'lab' && <InteractivePlayground pattern={meta} />}

      {tab === 'code' && <CodeExplorer files={detail.sourceFiles} />}

      {tab === 'notes' && (
        <div className="grid grid-cols-1 md:grid-cols-12 gap-5">
          <div className="md:col-span-5 card-surface rounded-2xl p-5 space-y-3">
            <h2 className="font-display text-lg font-semibold">Estado de dominio</h2>
            <p className="text-xs" style={{ color: 'var(--muted)' }}>
              Marca tu avance para seguirlo desde tu vista de progreso.
            </p>
            <div className="space-y-2">
              {(
                [
                  ['not_started', 'Sin empezar'],
                  ['in_progress', 'En estudio'],
                  ['mastered', 'Dominado'],
                ] as Array<[MasteryStatus, string]>
              ).map(([statusKey, label]) => {
                const active = currentStatus === statusKey;
                return (
                  <button
                    key={statusKey}
                    type="button"
                    aria-pressed={active}
                    onClick={() => handleStatusChange(statusKey)}
                    className="w-full flex items-center justify-between rounded-xl px-4 py-3 text-sm font-semibold border cursor-pointer"
                    style={{
                      background: active ? 'var(--accent-soft)' : 'var(--surface-alt)',
                      borderColor: active ? 'var(--accent)' : 'var(--border)',
                      color: active ? 'var(--accent)' : 'var(--ink)',
                    }}
                  >
                    <span>{label}</span>
                    {active && <Check className="w-4 h-4" aria-hidden="true" />}
                  </button>
                );
              })}
            </div>
          </div>

          <div className="md:col-span-7 card-surface rounded-2xl p-5 space-y-3">
            <div className="flex items-center justify-between gap-2">
              <label htmlFor="pattern-notes" className="font-display text-lg font-semibold">
                Mis notas personales
              </label>
              <span className="text-xs" style={{ color: 'var(--muted)' }}>
                {noteDraft.length}/2000
              </span>
            </div>
            <textarea
              id="pattern-notes"
              rows={6}
              maxLength={2000}
              value={noteDraft}
              onChange={(e) => setNoteDraft(e.target.value)}
              placeholder="Anota ejemplos propios, dudas o casos donde aplicarías este patrón…"
              className="w-full rounded-xl p-3 text-sm border resize-y"
              style={{
                background: 'var(--surface)',
                borderColor: 'var(--border)',
                color: 'var(--ink)',
              }}
            />
            <div className="flex items-center justify-between gap-3">
              <span className="text-xs font-medium" style={{ color: 'var(--accent)' }} aria-live="polite">
                {savedFeedback ? 'Notas guardadas correctamente.' : ''}
              </span>
              <button
                type="button"
                disabled={savingNotes}
                onClick={handleSaveNotes}
                className="rounded-xl px-4 py-2.5 text-sm font-semibold cursor-pointer disabled:opacity-60"
                style={{ background: 'var(--accent)', color: 'var(--accent-ink)' }}
              >
                {savingNotes ? 'Guardando…' : 'Guardar notas'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
