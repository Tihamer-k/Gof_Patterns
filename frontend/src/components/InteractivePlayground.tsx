import { useEffect, useState, type FormEvent } from 'react';
import { BookmarkCheck, BookmarkPlus, Play, RotateCcw, Sparkles, Terminal } from 'lucide-react';
import { executePattern } from '../lib/api';
import { useAuthData } from '../context/AuthDataContext';
import { useI18n } from '../context/I18nContext';
import type { ExecutionResult, PatternMetadata } from '../types';

export function InteractivePlayground({ pattern }: { pattern: PatternMetadata }) {
  const { savePlaygroundRun } = useAuthData();
  const { locale, t } = useI18n();
  const [inputs, setInputs] = useState<Record<string, string | number | boolean>>({ ...pattern.defaultInputs });
  const [running, setRunning] = useState(false);
  const [saving, setSaving] = useState(false);
  const [savedNotice, setSavedNotice] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [result, setResult] = useState<ExecutionResult | null>(null);

  useEffect(() => {
    setInputs({ ...pattern.defaultInputs });
    setResult(null);
    setError(null);
    setSavedNotice(false);
  }, [pattern]);

  const runSimulation = async (e?: FormEvent) => {
    e?.preventDefault();
    setRunning(true);
    setError(null);
    setSavedNotice(false);
    try {
      const response = await executePattern(pattern.id, inputs, locale);
      setResult(response);
    } catch (err) {
      setError(err instanceof Error ? err.message : t.playground.runErrorFallback);
    } finally {
      setRunning(false);
    }
  };

  const handleSaveRun = async () => {
    if (!result) return;
    setSaving(true);
    setSavedNotice(false);
    try {
      const ok = await savePlaygroundRun({
        patternId: pattern.id,
        patternName: pattern.name,
        inputsJson: JSON.stringify(result.inputs),
        consoleOutput: result.consoleOutput,
      });
      if (ok) {
        setSavedNotice(true);
      }
    } catch {
      setError(t.playground.saveError);
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-start">
      <form onSubmit={runSimulation} className="lg:col-span-5 card-surface rounded-2xl p-5 space-y-4">
        <div className="flex items-center justify-between gap-2">
          <h3 className="font-display text-lg font-semibold">{t.playground.parameters}</h3>
          <button
            type="button"
            onClick={() => setInputs({ ...pattern.defaultInputs })}
            className="inline-flex items-center gap-1 text-xs font-semibold cursor-pointer px-2 py-1 rounded-lg"
            style={{ color: 'var(--muted)', background: 'var(--surface-alt)' }}
          >
            <RotateCcw className="w-3.5 h-3.5" aria-hidden="true" />
            {t.playground.reset}
          </button>
        </div>

        <div className="space-y-4">
          {pattern.parameters.map((param) => {
            const fieldId = `param-${pattern.id}-${param.key}`;
            const hintId = `${fieldId}-hint`;
            const value = inputs[param.key];

            if (param.type === 'boolean') {
              return (
                <div
                  key={param.key}
                  className="rounded-xl p-3 border"
                  style={{ background: 'var(--surface-alt)', borderColor: 'var(--border)' }}
                >
                  <div className="flex items-start gap-3">
                    <input
                      id={fieldId}
                      type="checkbox"
                      checked={Boolean(value)}
                      aria-describedby={hintId}
                      onChange={(e) =>
                        setInputs((prev) => ({ ...prev, [param.key]: e.target.checked }))
                      }
                      className="mt-1 h-4 w-4 shrink-0 cursor-pointer"
                    />
                    <div className="space-y-0.5">
                      <label htmlFor={fieldId} className="text-sm font-semibold cursor-pointer">
                        {param.label}
                      </label>
                      <p id={hintId} className="text-xs" style={{ color: 'var(--muted)' }}>
                        {param.hint}
                      </p>
                    </div>
                  </div>
                </div>
              );
            }

            if (param.type === 'select') {
              return (
                <div key={param.key} className="space-y-1.5">
                  <label htmlFor={fieldId} className="block text-sm font-semibold">
                    {param.label}
                  </label>
                  <p id={hintId} className="text-xs" style={{ color: 'var(--muted)' }}>
                    {param.hint}
                  </p>
                  <select
                    id={fieldId}
                    aria-describedby={hintId}
                    value={String(value ?? '')}
                    onChange={(e) =>
                      setInputs((prev) => ({ ...prev, [param.key]: e.target.value }))
                    }
                    className="w-full rounded-xl px-3 py-2.5 text-sm border"
                    style={{
                      background: 'var(--surface)',
                      borderColor: 'var(--border)',
                      color: 'var(--ink)',
                    }}
                  >
                    {param.options.map((opt) => (
                      <option key={opt.value} value={opt.value}>
                        {opt.label}
                      </option>
                    ))}
                  </select>
                </div>
              );
            }

            if (param.type === 'number') {
              return (
                <div key={param.key} className="space-y-1.5">
                  <label htmlFor={fieldId} className="block text-sm font-semibold">
                    {param.label}
                  </label>
                  <p id={hintId} className="text-xs" style={{ color: 'var(--muted)' }}>
                    {param.hint}
                  </p>
                  <input
                    id={fieldId}
                    type="number"
                    step="any"
                    min={param.min}
                    max={param.max}
                    aria-describedby={hintId}
                    value={value === undefined ? '' : String(value)}
                    onChange={(e) =>
                      setInputs((prev) => ({
                        ...prev,
                        [param.key]: e.target.value === '' ? 0 : Number(e.target.value),
                      }))
                    }
                    className="w-full rounded-xl px-3 py-2.5 text-sm border"
                    style={{
                      background: 'var(--surface)',
                      borderColor: 'var(--border)',
                      color: 'var(--ink)',
                    }}
                  />
                </div>
              );
            }

            return (
              <div key={param.key} className="space-y-1.5">
                <label htmlFor={fieldId} className="block text-sm font-semibold">
                  {param.label}
                </label>
                <p id={hintId} className="text-xs" style={{ color: 'var(--muted)' }}>
                  {param.hint}
                </p>
                <input
                  id={fieldId}
                  type="text"
                  maxLength={80}
                  aria-describedby={hintId}
                  value={String(value ?? '')}
                  onChange={(e) =>
                    setInputs((prev) => ({ ...prev, [param.key]: e.target.value }))
                  }
                  className="w-full rounded-xl px-3 py-2.5 text-sm border"
                  style={{
                    background: 'var(--surface)',
                    borderColor: 'var(--border)',
                    color: 'var(--ink)',
                  }}
                />
              </div>
            );
          })}
        </div>

        <button
          type="submit"
          disabled={running}
          className="w-full inline-flex items-center justify-center gap-2 rounded-xl px-4 py-3 text-sm font-semibold cursor-pointer transition-opacity disabled:opacity-60"
          style={{ background: 'var(--accent)', color: 'var(--accent-ink)' }}
        >
          <Play className="w-4 h-4" aria-hidden="true" />
          {running ? t.playground.running : t.playground.runPattern}
        </button>

        {error && (
          <p role="alert" className="text-xs font-medium" style={{ color: 'var(--danger)' }}>
            {error}
          </p>
        )}
      </form>

      <div className="lg:col-span-7 space-y-4">
        {!result ? (
          <div className="card-surface rounded-2xl p-6 text-center space-y-2">
            <Sparkles className="w-6 h-6 mx-auto" style={{ color: 'var(--accent)' }} aria-hidden="true" />
            <h3 className="font-display text-lg font-semibold">{t.playground.readyTitle}</h3>
            <p className="text-sm max-w-md mx-auto" style={{ color: 'var(--muted)' }}>
              {t.playground.readySubtitle}
            </p>
          </div>
        ) : (
          <div className="space-y-4">
            <div className="card-surface rounded-2xl p-5 space-y-3">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <h3 className="font-display text-lg font-semibold">{t.playground.traceTitle}</h3>
                <div className="flex items-center gap-2">
                  <span className="text-xs font-mono-code" style={{ color: 'var(--muted)' }}>
                    {result.durationMs} ms
                  </span>
                  <button
                    type="button"
                    onClick={handleSaveRun}
                    disabled={saving || savedNotice}
                    className="inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-semibold cursor-pointer border disabled:opacity-70"
                    style={{
                      background: savedNotice ? 'var(--accent-soft)' : 'var(--surface-alt)',
                      borderColor: savedNotice ? 'var(--accent)' : 'var(--border)',
                      color: savedNotice ? 'var(--accent)' : 'var(--ink)',
                    }}
                  >
                    {savedNotice ? (
                      <BookmarkCheck className="w-3.5 h-3.5" aria-hidden="true" />
                    ) : (
                      <BookmarkPlus className="w-3.5 h-3.5" aria-hidden="true" />
                    )}
                    {savedNotice ? t.playground.saved : saving ? t.playground.saving : t.playground.saveRun}
                  </button>
                </div>
              </div>

              <ol className="space-y-2.5 m-0 p-0 list-none">
                {result.steps.map((step) => (
                  <li
                    key={step.step}
                    className="flex gap-3 rounded-xl p-3 border"
                    style={{ background: 'var(--surface-alt)', borderColor: 'var(--border)' }}
                  >
                    <span
                      className="flex h-6 w-6 shrink-0 items-center justify-center rounded-full text-xs font-bold"
                      style={{ background: 'var(--accent)', color: 'var(--accent-ink)' }}
                    >
                      {step.step}
                    </span>
                    <div className="min-w-0 space-y-0.5">
                      <p className="text-sm font-semibold">
                        <span>{step.actor}</span>{' '}
                        <span className="font-mono-code text-xs font-normal" style={{ color: 'var(--accent)' }}>
                          {step.action}
                        </span>
                      </p>
                      <p className="text-xs sm:text-sm" style={{ color: 'var(--muted)' }}>
                        {step.detail}
                      </p>
                    </div>
                  </li>
                ))}
              </ol>
            </div>

            <div className="code-surface rounded-2xl overflow-hidden">
              <div
                className="flex items-center gap-2 px-4 py-2 border-b text-xs font-semibold"
                style={{ borderColor: '#26303b', color: '#9fb1c3' }}
              >
                <Terminal className="w-3.5 h-3.5" aria-hidden="true" />
                {t.playground.consoleOutput}
              </div>
              <pre className="p-4 m-0 overflow-x-auto text-xs sm:text-[13px] leading-6 font-mono-code whitespace-pre-wrap">
                {result.consoleOutput}
              </pre>
            </div>

            <div
              className="rounded-2xl p-4 border text-sm"
              style={{
                background: 'var(--accent-soft)',
                borderColor: 'var(--accent)',
                color: 'var(--ink)',
              }}
            >
              <span className="font-semibold">{t.playground.keyTakeawayPrefix}</span>
              {result.keyTakeaway}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
