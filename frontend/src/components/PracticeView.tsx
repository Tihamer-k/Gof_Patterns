import { useEffect, useState } from 'react';
import { Award, CheckCircle2, RotateCcw, Save, XCircle } from 'lucide-react';
import { evaluateQuiz, fetchQuiz } from '../lib/api';
import { useAuthData } from '../context/AuthDataContext';
import type { PublicQuizQuestion, QuizEvaluation, QuizMode } from '../types';

export function PracticeView({
  initialPatternId,
  onSelectPattern,
}: {
  initialPatternId?: string | null;
  onSelectPattern: (id: string) => void;
}) {
  const { saveQuizAttempt } = useAuthData();
  const [mode, setMode] = useState<QuizMode>(initialPatternId ? 'pattern' : 'quick');
  const [patternId, setPatternId] = useState<string>(initialPatternId ?? '');
  const [questions, setQuestions] = useState<PublicQuizQuestion[]>([]);
  const [answers, setAnswers] = useState<Record<string, number>>({});
  const [evaluation, setEvaluation] = useState<QuizEvaluation | null>(null);
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const loadQuiz = async (nextMode: QuizMode, nextPatternId?: string) => {
    setLoading(true);
    setError(null);
    setEvaluation(null);
    setAnswers({});
    setSaved(false);
    try {
      const limit = nextMode === 'quick' ? 5 : nextMode === 'pattern' ? 1 : 7;
      const list = await fetchQuiz(nextMode, limit, nextPatternId);
      setQuestions(list);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'No fue posible cargar el cuestionario.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (initialPatternId) {
      setMode('pattern');
      setPatternId(initialPatternId);
      loadQuiz('pattern', initialPatternId);
    } else {
      loadQuiz('quick');
    }
  }, [initialPatternId]);

  const handleModeChange = (nextMode: QuizMode) => {
    setMode(nextMode);
    setPatternId('');
    loadQuiz(nextMode);
  };

  const allAnswered = questions.length > 0 && questions.every((q) => answers[q.id] !== undefined);

  const handleEvaluate = async () => {
    if (!allAnswered) return;
    setSubmitting(true);
    setError(null);
    try {
      const payload = questions.map((q) => ({
        questionId: q.id,
        selectedIndex: answers[q.id],
      }));
      const result = await evaluateQuiz(payload);
      setEvaluation(result);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'No se pudo calificar el intento.');
    } finally {
      setSubmitting(false);
    }
  };

  const handleSaveAttempt = async () => {
    if (!evaluation) return;
    setSaving(true);
    try {
      const ok = await saveQuizAttempt({
        mode,
        patternId,
        score: evaluation.score,
        totalQuestions: evaluation.totalQuestions,
        percentage: evaluation.percentage,
      });
      if (ok) {
        setSaved(true);
      }
    } finally {
      setSaving(false);
    }
  };

  const modes: Array<{ value: QuizMode; label: string }> = [
    { value: 'quick', label: 'Reto rápido (5)' },
    { value: 'creational', label: 'Creacionales' },
    { value: 'structural', label: 'Estructurales' },
    { value: 'behavioral', label: 'Comportamiento' },
  ];

  return (
    <div className="space-y-6">
      <div className="space-y-2 max-w-2xl">
        <h1 id="main-heading" tabIndex={-1} className="font-display font-semibold section-title outline-none">
          Práctica con escenarios reales
        </h1>
        <p className="text-sm sm:text-base" style={{ color: 'var(--muted)' }}>
          Identifica qué patrón resuelve mejor cada problema y recibe una explicación inmediata al calificar.
        </p>
      </div>

      <div className="flex flex-wrap gap-2">
        {modes.map((item) => {
          const active = mode === item.value;
          return (
            <button
              key={item.value}
              type="button"
              aria-pressed={active}
              onClick={() => handleModeChange(item.value)}
              className="rounded-xl px-4 py-2 text-sm font-semibold border cursor-pointer"
              style={{
                background: active ? 'var(--accent)' : 'var(--surface)',
                color: active ? 'var(--accent-ink)' : 'var(--ink)',
                borderColor: active ? 'var(--accent)' : 'var(--border)',
              }}
            >
              {item.label}
            </button>
          );
        })}
      </div>

      {error && (
        <p role="alert" className="text-sm font-medium" style={{ color: 'var(--danger)' }}>
          {error}
        </p>
      )}

      {loading ? (
        <div className="h-56 rounded-2xl animate-pulse" style={{ background: 'var(--surface-alt)' }} />
      ) : (
        <div className="space-y-5">
          {evaluation && (
            <section className="card-surface rounded-2xl p-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
              <div className="flex items-center gap-4">
                <div
                  className="h-14 w-14 rounded-2xl flex items-center justify-center shrink-0"
                  style={{ background: 'var(--accent-soft)', color: 'var(--accent)' }}
                >
                  <Award className="w-7 h-7" aria-hidden="true" />
                </div>
                <div>
                  <h2 className="font-display text-2xl font-semibold">
                    {evaluation.score} / {evaluation.totalQuestions} correctas ({evaluation.percentage}%)
                  </h2>
                  <p className="text-sm" style={{ color: 'var(--muted)' }}>
                    Revisa abajo la retroalimentación de cada escenario.
                  </p>
                </div>
              </div>
              <div className="flex flex-wrap gap-2">
                <button
                  type="button"
                  disabled={saving || saved}
                  onClick={handleSaveAttempt}
                  className="inline-flex items-center gap-1.5 rounded-xl px-4 py-2.5 text-sm font-semibold cursor-pointer disabled:opacity-60"
                  style={{ background: 'var(--accent)', color: 'var(--accent-ink)' }}
                >
                  <Save className="w-4 h-4" aria-hidden="true" />
                  {saved ? 'Puntaje guardado' : saving ? 'Guardando…' : 'Guardar puntaje'}
                </button>
                <button
                  type="button"
                  onClick={() => loadQuiz(mode, patternId)}
                  className="inline-flex items-center gap-1.5 rounded-xl px-4 py-2.5 text-sm font-semibold border cursor-pointer"
                  style={{ background: 'var(--surface)', borderColor: 'var(--border)', color: 'var(--ink)' }}
                >
                  <RotateCcw className="w-4 h-4" aria-hidden="true" />
                  Nuevo reto
                </button>
              </div>
            </section>
          )}

          {questions.map((q, idx) => {
            const fb = evaluation?.feedback.find((f) => f.questionId === q.id);
            return (
              <fieldset key={q.id} className="card-surface rounded-2xl p-5 space-y-4 border">
                <legend className="visually-hidden">Pregunta {idx + 1}</legend>
                <div className="space-y-2">
                  <span className="text-xs font-semibold uppercase tracking-wide" style={{ color: 'var(--muted)' }}>
                    Escenario {idx + 1} de {questions.length}
                  </span>
                  <p className="text-sm sm:text-base leading-relaxed">{q.scenario}</p>
                  <p className="text-sm font-semibold">{q.question}</p>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                  {q.options.map((opt, optIdx) => {
                    const selected = answers[q.id] === optIdx;
                    let borderColor = selected ? 'var(--accent)' : 'var(--border)';
                    let bg = selected ? 'var(--accent-soft)' : 'var(--surface-alt)';
                    if (fb) {
                      if (optIdx === fb.correctIndex) {
                        borderColor = 'var(--accent)';
                        bg = 'var(--accent-soft)';
                      } else if (selected && !fb.correct) {
                        borderColor = 'var(--danger)';
                      }
                    }

                    return (
                      <button
                        key={opt}
                        type="button"
                        disabled={Boolean(evaluation)}
                        aria-pressed={selected}
                        onClick={() => setAnswers((prev) => ({ ...prev, [q.id]: optIdx }))}
                        className="rounded-xl px-4 py-3 text-left text-sm font-medium border transition-colors cursor-pointer disabled:cursor-default"
                        style={{ background: bg, borderColor, color: 'var(--ink)' }}
                      >
                        {opt}
                      </button>
                    );
                  })}
                </div>

                {fb && (
                  <div
                    className="rounded-xl p-4 text-sm space-y-2 border"
                    style={{
                      background: 'var(--surface-alt)',
                      borderColor: fb.correct ? 'var(--accent)' : 'var(--danger)',
                    }}
                  >
                    <p className="font-semibold flex items-center gap-1.5">
                      {fb.correct ? (
                        <CheckCircle2 className="w-4 h-4 shrink-0" style={{ color: 'var(--accent)' }} aria-hidden="true" />
                      ) : (
                        <XCircle className="w-4 h-4 shrink-0" style={{ color: 'var(--danger)' }} aria-hidden="true" />
                      )}
                      {fb.correct ? 'Correcto' : `Respuesta correcta: ${q.options[fb.correctIndex]}`}
                    </p>
                    <p style={{ color: 'var(--muted)' }}>{fb.explanation}</p>
                    <button
                      type="button"
                      onClick={() => onSelectPattern(fb.patternId)}
                      className="text-xs font-semibold underline cursor-pointer"
                      style={{ color: 'var(--accent)' }}
                    >
                      Repasar {fb.patternName}
                    </button>
                  </div>
                )}
              </fieldset>
            );
          })}

          {!evaluation && questions.length > 0 && (
            <div className="flex justify-end">
              <button
                type="button"
                disabled={!allAnswered || submitting}
                onClick={handleEvaluate}
                className="rounded-xl px-6 py-3 text-sm font-semibold cursor-pointer disabled:opacity-50"
                style={{ background: 'var(--accent)', color: 'var(--accent-ink)' }}
              >
                {submitting ? 'Calificando…' : 'Calificar respuestas'}
              </button>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
