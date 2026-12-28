import { useEffect, useRef, useState } from 'react';
import { ExternalLink, Globe, LogOut, Monitor, Moon, Sun, X } from 'lucide-react';
import { useAuthData } from '../context/AuthDataContext';
import { useI18n } from '../context/I18nContext';
import type { LanguagePreference } from '../i18n/translations';
import type { AppMeta } from '../types';

type ThemePreference = 'system' | 'light' | 'dark';

function readThemePref(): ThemePreference {
  try {
    const val = localStorage.getItem('color-scheme');
    if (val === 'light' || val === 'dark') return val;
  } catch {
    // ignore storage errors
  }
  return 'system';
}

function applyThemePref(pref: ThemePreference) {
  const meta = document.querySelector<HTMLMetaElement>('meta[name="color-scheme"]');
  if (meta) {
    meta.content = pref === 'system' ? 'light dark' : pref;
  }
  try {
    if (pref === 'system') {
      localStorage.removeItem('color-scheme');
    } else {
      localStorage.setItem('color-scheme', pref);
    }
  } catch {
    // ignore storage errors
  }
}

export function SettingsDialog({
  open,
  onClose,
  meta,
}: {
  open: boolean;
  onClose: () => void;
  meta: AppMeta | null;
}) {
  const dialogRef = useRef<HTMLDialogElement | null>(null);
  const { user, signInWithGoogle, signOutUser, showBrowserFallback, standaloneUrl } = useAuthData();
  const { pref: langPref, browserLocale, setPreference: setLangPref, t } = useI18n();
  const [themePref, setThemePref] = useState<ThemePreference>(() => readThemePref());
  const [systemDark, setSystemDark] = useState(() =>
    typeof window !== 'undefined' && window.matchMedia('(prefers-color-scheme: dark)').matches
  );

  useEffect(() => {
    const mq = window.matchMedia('(prefers-color-scheme: dark)');
    const onChange = (e: MediaQueryListEvent) => setSystemDark(e.matches);
    mq.addEventListener('change', onChange);
    const onStorage = (e: StorageEvent) => {
      if (e.key === 'color-scheme') {
        const next = readThemePref();
        setThemePref(next);
        applyThemePref(next);
      }
    };
    window.addEventListener('storage', onStorage);
    return () => {
      mq.removeEventListener('change', onChange);
      window.removeEventListener('storage', onStorage);
    };
  }, []);

  useEffect(() => {
    const dialog = dialogRef.current;
    if (!dialog) return;
    if (open && !dialog.open) {
      dialog.showModal();
    } else if (!open && dialog.open) {
      dialog.close();
    }
  }, [open]);

  const selectTheme = (next: ThemePreference) => {
    setThemePref(next);
    applyThemePref(next);
  };

  const themeOptions: Array<{ value: ThemePreference; label: string; sub: string; icon: typeof Sun }> = [
    {
      value: 'system',
      label: t.settings.themeSystem,
      sub: systemDark ? t.settings.themeSubDark : t.settings.themeSubLight,
      icon: Monitor,
    },
    { value: 'light', label: t.settings.themeLight, sub: t.settings.themeSubPaper, icon: Sun },
    { value: 'dark', label: t.settings.themeDark, sub: t.settings.themeSubSlate, icon: Moon },
  ];

  const langOptions: Array<{ value: LanguagePreference; label: string; sub: string }> = [
    {
      value: 'auto',
      label: t.settings.langAuto,
      sub: t.settings.langAutoSub(browserLocale === 'es' ? 'Español' : 'English'),
    },
    { value: 'es', label: 'Español', sub: t.settings.langEsSub },
    { value: 'en', label: 'English', sub: t.settings.langEnSub },
  ];

  return (
    <dialog
      ref={dialogRef}
      aria-labelledby="settings-title"
      onClose={() => {
        if (dialogRef.current) {
          dialogRef.current.returnValue = '';
        }
        onClose();
      }}
      onClick={(e) => {
        if (e.target === dialogRef.current) {
          dialogRef.current?.close();
        }
      }}
    >
      <div className="p-6 space-y-6">
        <div className="flex items-start justify-between gap-4">
          <div>
            <h1 id="settings-title" className="font-display text-2xl font-semibold">
              {t.settings.title}
            </h1>
            <p className="text-sm mt-1" style={{ color: 'var(--muted)' }}>
              {t.settings.subtitle}
            </p>
          </div>
          <button
            type="button"
            onClick={() => dialogRef.current?.close()}
            aria-label={t.settings.close}
            className="p-2 rounded-lg transition-colors cursor-pointer"
            style={{ background: 'var(--surface-alt)', color: 'var(--ink)' }}
            autoFocus
          >
            <X className="w-4 h-4" aria-hidden="true" />
          </button>
        </div>

        <fieldset className="space-y-3">
          <legend className="text-sm font-semibold">{t.settings.langLegend}</legend>
          <div className="grid grid-cols-3 gap-2.5">
            {langOptions.map(({ value, label, sub }) => {
              const active = langPref === value;
              return (
                <button
                  key={value}
                  type="button"
                  aria-pressed={active}
                  onClick={() => setLangPref(value)}
                  className="flex flex-col items-start gap-1 rounded-xl p-3 text-left transition-colors cursor-pointer border"
                  style={{
                    background: active ? 'var(--accent-soft)' : 'var(--surface-alt)',
                    borderColor: active ? 'var(--accent)' : 'var(--border)',
                    color: 'var(--ink)',
                  }}
                >
                  <Globe
                    className="w-4 h-4"
                    style={{ color: active ? 'var(--accent)' : 'var(--muted)' }}
                    aria-hidden="true"
                  />
                  <span className="text-sm font-semibold">{label}</span>
                  <span className="text-xs" style={{ color: 'var(--muted)' }}>
                    {sub}
                  </span>
                </button>
              );
            })}
          </div>
        </fieldset>

        <fieldset className="space-y-3 pt-4 border-t" style={{ borderColor: 'var(--border)' }}>
          <legend className="text-sm font-semibold">{t.settings.themeLegend}</legend>
          <div className="grid grid-cols-3 gap-2.5">
            {themeOptions.map(({ value, label, sub, icon: Icon }) => {
              const active = themePref === value;
              return (
                <button
                  key={value}
                  type="button"
                  aria-pressed={active}
                  onClick={() => selectTheme(value)}
                  className="flex flex-col items-start gap-1 rounded-xl p-3 text-left transition-colors cursor-pointer border"
                  style={{
                    background: active ? 'var(--accent-soft)' : 'var(--surface-alt)',
                    borderColor: active ? 'var(--accent)' : 'var(--border)',
                    color: 'var(--ink)',
                  }}
                >
                  <Icon
                    className="w-4 h-4"
                    style={{ color: active ? 'var(--accent)' : 'var(--muted)' }}
                    aria-hidden="true"
                  />
                  <span className="text-sm font-semibold">{label}</span>
                  <span className="text-xs" style={{ color: 'var(--muted)' }}>
                    {sub}
                  </span>
                </button>
              );
            })}
          </div>
        </fieldset>

        <section className="space-y-3 pt-4 border-t" style={{ borderColor: 'var(--border)' }}>
          <h2 className="text-sm font-semibold">{t.settings.accountHeading}</h2>
          {user ? (
            <div className="flex items-center justify-between gap-3 rounded-xl p-3" style={{ background: 'var(--surface-alt)' }}>
              <div className="min-w-0">
                <p className="text-sm font-semibold truncate">{user.displayName || t.settings.studentFallback}</p>
                <p className="text-xs truncate" style={{ color: 'var(--muted)' }}>
                  {user.email}
                </p>
              </div>
              <button
                type="button"
                onClick={() => signOutUser()}
                className="inline-flex items-center gap-1.5 rounded-lg px-3 py-2 text-xs font-semibold cursor-pointer border shrink-0"
                style={{ borderColor: 'var(--border)', color: 'var(--ink)', background: 'var(--surface)' }}
              >
                <LogOut className="w-3.5 h-3.5" aria-hidden="true" />
                {t.settings.signOut}
              </button>
            </div>
          ) : (
            <div className="space-y-2.5">
              <p className="text-sm" style={{ color: 'var(--muted)' }}>
                {t.settings.accountHint}
              </p>
              <button
                type="button"
                onClick={() => signInWithGoogle()}
                className="w-full rounded-xl px-4 py-2.5 text-sm font-semibold cursor-pointer"
                style={{ background: 'var(--accent)', color: 'var(--accent-ink)' }}
              >
                {t.settings.signInGoogle}
              </button>
              {showBrowserFallback && (
                <a
                  href={standaloneUrl}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="inline-flex items-center gap-1.5 text-xs font-semibold underline"
                  style={{ color: 'var(--accent)' }}
                >
                  <ExternalLink className="w-3.5 h-3.5" aria-hidden="true" />
                  {t.settings.openBrowserToSignIn}
                </a>
              )}
            </div>
          )}
        </section>

        {meta && (
          <div className="flex items-center justify-between text-xs pt-3 border-t" style={{ borderColor: 'var(--border)', color: 'var(--muted)' }}>
            <span>{t.settings.patternsAvailable(meta.patternCount)}</span>
            <span>{t.settings.version(meta.version)}</span>
          </div>
        )}
      </div>
    </dialog>
  );
}
