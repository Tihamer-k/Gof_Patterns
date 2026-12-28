import { useCallback, useEffect, useState } from 'react';
import {
  BarChart3,
  BookOpen,
  ExternalLink,
  GraduationCap,
  SlidersHorizontal,
  UserCircle2,
} from 'lucide-react';
import { fetchMeta, fetchPatterns } from './lib/api';
import { useAuthData } from './context/AuthDataContext';
import { CatalogView } from './components/CatalogView';
import { PatternDetailView } from './components/PatternDetailView';
import { PracticeView } from './components/PracticeView';
import { ProgressView } from './components/ProgressView';
import { SettingsDialog } from './components/SettingsDialog';
import type { AppMeta, PatternMetadata } from './types';

type Route =
  | { view: 'catalog' }
  | { view: 'pattern'; patternId: string }
  | { view: 'practice'; patternId?: string | null }
  | { view: 'progress' };

function parseLocation(): Route {
  const path = window.location.pathname;
  const match = path.match(/^\/patterns\/([a-z0-9-]+)$/i);
  if (match) {
    return { view: 'pattern', patternId: match[1].toLowerCase() };
  }
  if (path === '/practice') {
    return { view: 'practice' };
  }
  if (path === '/progress') {
    return { view: 'progress' };
  }
  return { view: 'catalog' };
}

export default function App() {
  const { user, authError, clearAuthError, showBrowserFallback, standaloneUrl, signInWithGoogle } =
    useAuthData();
  const [route, setRoute] = useState<Route>(() => parseLocation());
  const [patterns, setPatterns] = useState<PatternMetadata[]>([]);
  const [meta, setMeta] = useState<AppMeta | null>(null);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [settingsOpen, setSettingsOpen] = useState(false);

  const navigate = useCallback((next: Route) => {
    setRoute(next);
    let url = '/';
    if (next.view === 'pattern') url = `/patterns/${next.patternId}`;
    if (next.view === 'practice') url = '/practice';
    if (next.view === 'progress') url = '/progress';
    window.history.pushState({}, '', url);
    window.scrollTo({ top: 0, behavior: 'auto' });
  }, []);

  useEffect(() => {
    const onPop = () => setRoute(parseLocation());
    window.addEventListener('popstate', onPop);
    return () => window.removeEventListener('popstate', onPop);
  }, []);

  useEffect(() => {
    if (route.view === 'catalog') document.title = 'Catálogo Interactivo | Patrones GoF';
    if (route.view === 'practice') document.title = 'Práctica | Patrones GoF';
    if (route.view === 'progress') document.title = 'Mi Progreso | Patrones GoF';
  }, [route]);

  useEffect(() => {
    Promise.all([fetchPatterns(), fetchMeta()])
      .then(([list, appMeta]) => {
        setPatterns(list);
        setMeta(appMeta);
      })
      .catch((err) => {
        setLoadError(err instanceof Error ? err.message : 'No fue posible cargar el catálogo.');
      })
      .finally(() => setLoading(false));
  }, []);

  const navItems = [
    { key: 'catalog' as const, label: 'Catálogo', icon: BookOpen },
    { key: 'practice' as const, label: 'Práctica', icon: GraduationCap },
    { key: 'progress' as const, label: 'Progreso', icon: BarChart3 },
  ];

  const isNavActive = (key: 'catalog' | 'practice' | 'progress') => {
    if (key === 'catalog') return route.view === 'catalog' || route.view === 'pattern';
    return route.view === key;
  };

  return (
    <div className="min-h-dvh flex flex-col pb-20 md:pb-0">
      <a href="#main-heading" className="skip-link visually-hidden">
        Saltar al contenido principal
      </a>

      <header
        className="sticky top-0 z-30 border-b backdrop-blur-md"
        style={{
          background: 'color-mix(in srgb, var(--bg) 90%, transparent)',
          borderColor: 'var(--border)',
        }}
      >
        <div className="max-w-6xl mx-auto px-4 sm:px-6 h-16 flex items-center justify-between gap-4">
          <button
            type="button"
            onClick={() => navigate({ view: 'catalog' })}
            className="inline-flex items-center gap-2.5 cursor-pointer text-left"
          >
            <span
              className="h-8 w-8 rounded-lg flex items-center justify-center font-display font-bold text-sm"
              style={{ background: 'var(--accent)', color: 'var(--accent-ink)' }}
              aria-hidden="true"
            >
              G
            </span>
            <span className="font-display text-lg font-semibold tracking-tight">
              Patrones GoF
            </span>
          </button>

          <nav aria-label="Principal" className="hidden md:flex items-center gap-1">
            {navItems.map(({ key, label, icon: Icon }) => {
              const active = isNavActive(key);
              return (
                <button
                  key={key}
                  type="button"
                  aria-current={active ? 'page' : undefined}
                  onClick={() => navigate({ view: key })}
                  className="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-sm font-semibold cursor-pointer transition-colors"
                  style={{
                    background: active ? 'var(--accent-soft)' : 'transparent',
                    color: active ? 'var(--accent)' : 'var(--muted)',
                  }}
                >
                  <Icon className="w-4 h-4" aria-hidden="true" />
                  {label}
                </button>
              );
            })}
          </nav>

          <div className="flex items-center gap-2">
            {user ? (
              <button
                type="button"
                onClick={() => setSettingsOpen(true)}
                className="inline-flex items-center gap-2 rounded-xl px-3 py-2 text-xs font-semibold border cursor-pointer"
                style={{ background: 'var(--surface)', borderColor: 'var(--border)', color: 'var(--ink)' }}
                aria-label="Abrir perfil y preferencias"
              >
                <UserCircle2 className="w-4 h-4 shrink-0" style={{ color: 'var(--accent)' }} aria-hidden="true" />
                <span className="hidden sm:inline max-w-[120px] truncate">
                  {user.displayName?.split(' ')[0] || 'Cuenta'}
                </span>
              </button>
            ) : (
              <button
                type="button"
                onClick={() => signInWithGoogle()}
                className="rounded-xl px-3.5 py-2 text-xs sm:text-sm font-semibold cursor-pointer"
                style={{ background: 'var(--accent)', color: 'var(--accent-ink)' }}
              >
                Entrar con Google
              </button>
            )}
            <button
              type="button"
              onClick={() => setSettingsOpen(true)}
              aria-label="Preferencias de tema y cuenta"
              className="p-2 rounded-xl border cursor-pointer"
              style={{ background: 'var(--surface)', borderColor: 'var(--border)', color: 'var(--ink)' }}
            >
              <SlidersHorizontal className="w-4 h-4" aria-hidden="true" />
            </button>
          </div>
        </div>
      </header>

      {authError && (
        <div
          role="alert"
          className="max-w-6xl mx-auto w-full px-4 sm:px-6 pt-4"
        >
          <div
            className="rounded-xl p-4 border flex flex-wrap items-center justify-between gap-3 text-sm"
            style={{ background: 'var(--amber-soft)', borderColor: 'var(--amber)', color: 'var(--ink)' }}
          >
            <span>{authError}</span>
            <div className="flex items-center gap-3">
              {showBrowserFallback && (
                <a
                  href={standaloneUrl}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="inline-flex items-center gap-1 font-semibold underline"
                  style={{ color: 'var(--accent)' }}
                >
                  <ExternalLink className="w-3.5 h-3.5" aria-hidden="true" />
                  Abrir en navegador
                </a>
              )}
              <button
                type="button"
                onClick={clearAuthError}
                className="text-xs font-semibold underline cursor-pointer"
              >
                Ocultar
              </button>
            </div>
          </div>
        </div>
      )}

      <main className="flex-1 max-w-6xl mx-auto w-full px-4 sm:px-6 py-6 sm:py-8">
        {loading ? (
          <div className="space-y-4">
            <div className="h-12 w-3/4 rounded-xl animate-pulse" style={{ background: 'var(--surface-alt)' }} />
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
              {[1, 2, 3, 4, 5, 6].map((i) => (
                <div key={i} className="h-44 rounded-2xl animate-pulse" style={{ background: 'var(--surface-alt)' }} />
              ))}
            </div>
          </div>
        ) : loadError ? (
          <div role="alert" className="card-surface rounded-2xl p-6 space-y-2">
            <h1 id="main-heading" className="font-display text-2xl font-semibold">
              No pudimos cargar el contenido
            </h1>
            <p className="text-sm" style={{ color: 'var(--muted)' }}>
              {loadError}
            </p>
          </div>
        ) : route.view === 'catalog' ? (
          <CatalogView
            patterns={patterns}
            onSelectPattern={(id) => navigate({ view: 'pattern', patternId: id })}
            onOpenPractice={() => navigate({ view: 'practice' })}
          />
        ) : route.view === 'pattern' ? (
          <PatternDetailView
            patternId={route.patternId}
            onBack={() => navigate({ view: 'catalog' })}
            onPracticePattern={(id) => navigate({ view: 'practice', patternId: id })}
          />
        ) : route.view === 'practice' ? (
          <PracticeView
            initialPatternId={route.patternId}
            onSelectPattern={(id) => navigate({ view: 'pattern', patternId: id })}
          />
        ) : (
          <ProgressView
            patterns={patterns}
            onSelectPattern={(id) => navigate({ view: 'pattern', patternId: id })}
          />
        )}
      </main>

      <footer
        className="border-t py-6 text-xs"
        style={{ borderColor: 'var(--border)', color: 'var(--muted)' }}
      >
        <div className="max-w-6xl mx-auto px-4 sm:px-6 flex flex-col sm:flex-row items-center justify-between gap-2 text-center sm:text-left">
          <span>
            © {new Date().getFullYear()} Hecho por{' '}
            <strong className="font-semibold" style={{ color: 'var(--ink)' }}>
              Tihamer Karlovich
            </strong>{' '}
            · Patrones GoF
          </span>
          <div className="flex flex-wrap items-center justify-center gap-x-2 gap-y-1">
            <a
              href="https://github.com/Tihamer-k"
              target="_blank"
              rel="noopener noreferrer"
              className="inline-flex items-center gap-1.5 py-1.5 font-semibold underline-offset-4 hover:underline"
              style={{ color: 'var(--accent)' }}
            >
              <svg
                viewBox="0 0 16 16"
                fill="currentColor"
                className="w-3.5 h-3.5 shrink-0"
                aria-hidden="true"
              >
                <path d="M8 0C3.58 0 0 3.58 0 8c0 3.54 2.29 6.53 5.47 7.59.4.07.55-.17.55-.38 0-.19-.01-.82-.01-1.49-2.01.37-2.53-.49-2.69-.94-.09-.23-.48-.94-.82-1.13-.28-.15-.68-.52-.01-.53.63-.01 1.08.58 1.23.82.72 1.21 1.87.87 2.33.66.07-.52.28-.87.51-1.07-1.78-.2-3.64-.89-3.64-3.95 0-.87.31-1.59.82-2.15-.08-.2-.36-1.02.08-2.12 0 0 .67-.21 2.2.82a7.65 7.65 0 0 1 2-.27c.68 0 1.36.09 2 .27 1.53-1.04 2.2-.82 2.2-.82.44 1.1.16 1.92.08 2.12.51.56.82 1.27.82 2.15 0 3.07-1.87 3.75-3.65 3.95.29.25.54.73.54 1.48 0 1.07-.01 1.93-.01 2.2 0 .21.15.46.55.38A8.01 8.01 0 0 0 16 8c0-4.42-3.58-8-8-8Z" />
              </svg>
              github.com/Tihamer-k
              <ExternalLink className="w-3 h-3 shrink-0" aria-hidden="true" />
            </a>
            {meta && <span>· v{meta.version}</span>}
          </div>
        </div>
      </footer>

      <nav
        aria-label="Móvil"
        className="md:hidden fixed bottom-0 inset-x-0 z-30 border-t backdrop-blur-md"
        style={{
          background: 'color-mix(in srgb, var(--surface) 94%, transparent)',
          borderColor: 'var(--border)',
          paddingBottom: 'env(safe-area-inset-bottom)',
        }}
      >
        <div className="grid grid-cols-3 h-16">
          {navItems.map(({ key, label, icon: Icon }) => {
            const active = isNavActive(key);
            return (
              <button
                key={key}
                type="button"
                aria-current={active ? 'page' : undefined}
                onClick={() => navigate({ view: key })}
                className="flex flex-col items-center justify-center gap-1 text-xs font-semibold cursor-pointer"
                style={{ color: active ? 'var(--accent)' : 'var(--muted)' }}
              >
                <Icon className="w-5 h-5" aria-hidden="true" />
                <span>{label}</span>
              </button>
            );
          })}
        </div>
      </nav>

      <SettingsDialog open={settingsOpen} onClose={() => setSettingsOpen(false)} meta={meta} />
    </div>
  );
}
