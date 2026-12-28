import { useMemo, useState } from 'react';
import { ArrowRight, CheckCircle2, Clock, Search, Star } from 'lucide-react';
import { useAuthData } from '../context/AuthDataContext';
import { useI18n } from '../context/I18nContext';
import type { PatternCategory, PatternMetadata } from '../types';

type CategoryFilter = 'ALL' | PatternCategory;
type StatusFilter = 'ALL' | 'FAVORITES' | 'MASTERED' | 'PENDING';

function categoryBadgeStyle(category: PatternCategory) {
  if (category === 'CREATIONAL') {
    return { background: 'var(--accent-soft)', color: 'var(--accent)' };
  }
  if (category === 'STRUCTURAL') {
    return { background: 'var(--amber-soft)', color: 'var(--amber)' };
  }
  return { background: 'var(--blue-soft)', color: 'var(--blue)' };
}

export function CatalogView({
  patterns,
  onSelectPattern,
  onOpenPractice,
}: {
  patterns: PatternMetadata[];
  onSelectPattern: (id: string) => void;
  onOpenPractice: () => void;
}) {
  const { user, progressByPattern } = useAuthData();
  const { t } = useI18n();
  const [query, setQuery] = useState('');
  const [category, setCategory] = useState<CategoryFilter>('ALL');
  const [statusFilter, setStatusFilter] = useState<StatusFilter>('ALL');

  const counts = useMemo(() => {
    const mastered = patterns.filter((p) => progressByPattern[p.id]?.status === 'mastered').length;
    const inProgress = patterns.filter((p) => progressByPattern[p.id]?.status === 'in_progress').length;
    const favorites = patterns.filter((p) => progressByPattern[p.id]?.favorite).length;
    return { mastered, inProgress, favorites };
  }, [patterns, progressByPattern]);

  const filtered = useMemo(() => {
    const needle = query.trim().toLowerCase();
    return patterns.filter((p) => {
      if (category !== 'ALL' && p.category !== category) return false;
      const prog = progressByPattern[p.id];
      if (statusFilter === 'FAVORITES' && !prog?.favorite) return false;
      if (statusFilter === 'MASTERED' && prog?.status !== 'mastered') return false;
      if (statusFilter === 'PENDING' && prog?.status === 'mastered') return false;
      if (!needle) return true;
      return (
        p.name.toLowerCase().includes(needle) ||
        p.summary.toLowerCase().includes(needle) ||
        p.categoryLabel.toLowerCase().includes(needle) ||
        p.realWorldUses.some((u) => u.toLowerCase().includes(needle))
      );
    });
  }, [patterns, category, statusFilter, query, progressByPattern]);

  const categoryTabs: Array<{ value: CategoryFilter; label: string; count: number }> = [
    { value: 'ALL', label: t.common.categories.ALL, count: patterns.length },
    { value: 'CREATIONAL', label: t.common.categories.CREATIONAL, count: patterns.filter((p) => p.category === 'CREATIONAL').length },
    { value: 'STRUCTURAL', label: t.common.categories.STRUCTURAL, count: patterns.filter((p) => p.category === 'STRUCTURAL').length },
    { value: 'BEHAVIORAL', label: t.common.categories.BEHAVIORAL, count: patterns.filter((p) => p.category === 'BEHAVIORAL').length },
  ];

  return (
    <div className="space-y-8">
      <section className="space-y-5 pt-2">
        <div className="max-w-3xl space-y-3">
          <h1 id="main-heading" tabIndex={-1} className="font-display font-semibold hero-title outline-none">
            {t.catalog.heroTitle}
          </h1>
          <p className="text-base sm:text-lg leading-relaxed" style={{ color: 'var(--muted)' }}>
            {t.catalog.heroSubtitle}
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <button
            type="button"
            onClick={() => onSelectPattern('decorator')}
            className="inline-flex items-center gap-2 rounded-xl px-5 py-3 text-sm font-semibold cursor-pointer"
            style={{ background: 'var(--accent)', color: 'var(--accent-ink)' }}
          >
            {t.catalog.openExampleLab}
            <ArrowRight className="w-4 h-4" aria-hidden="true" />
          </button>
          <button
            type="button"
            onClick={onOpenPractice}
            className="inline-flex items-center gap-2 rounded-xl px-5 py-3 text-sm font-semibold cursor-pointer border"
            style={{ background: 'var(--surface)', borderColor: 'var(--border)', color: 'var(--ink)' }}
          >
            {t.catalog.tryQuickQuiz}
          </button>
          <a
            href="https://github.com/Tihamer-k"
            target="_blank"
            rel="noopener noreferrer"
            className="inline-flex items-center gap-2 rounded-xl px-4 py-3 text-sm font-semibold border transition-colors"
            style={{ background: 'var(--surface)', borderColor: 'var(--border)', color: 'var(--ink)' }}
          >
            <svg
              viewBox="0 0 16 16"
              fill="currentColor"
              className="w-4 h-4 shrink-0"
              aria-hidden="true"
            >
              <path d="M8 0C3.58 0 0 3.58 0 8c0 3.54 2.29 6.53 5.47 7.59.4.07.55-.17.55-.38 0-.19-.01-.82-.01-1.49-2.01.37-2.53-.49-2.69-.94-.09-.23-.48-.94-.82-1.13-.28-.15-.68-.52-.01-.53.63-.01 1.08.58 1.23.82.72 1.21 1.87.87 2.33.66.07-.52.28-.87.51-1.07-1.78-.2-3.64-.89-3.64-3.95 0-.87.31-1.59.82-2.15-.08-.2-.36-1.02.08-2.12 0 0 .67-.21 2.2.82a7.65 7.65 0 0 1 2-.27c.68 0 1.36.09 2 .27 1.53-1.04 2.2-.82 2.2-.82.44 1.1.16 1.92.08 2.12.51.56.82 1.27.82 2.15 0 3.07-1.87 3.75-3.65 3.95.29.25.54.73.54 1.48 0 1.07-.01 1.93-.01 2.2 0 .21.15.46.55.38A8.01 8.01 0 0 0 16 8c0-4.42-3.58-8-8-8Z" />
            </svg>
            {t.catalog.githubButton}
          </a>
        </div>

        {user && (
          <div className="card-surface rounded-2xl px-5 py-4 flex flex-wrap items-center justify-between gap-4">
            <div className="space-y-0.5">
              <p className="text-xs font-semibold uppercase tracking-wide" style={{ color: 'var(--muted)' }}>
                {t.catalog.progressEyebrow}
              </p>
              <p className="text-sm sm:text-base font-semibold">
                {t.catalog.progressSummary(counts.mastered, patterns.length, counts.inProgress, counts.favorites)}
              </p>
            </div>
            <div className="w-full sm:w-48 h-2.5 rounded-full overflow-hidden" style={{ background: 'var(--surface-alt)' }}>
              <div
                className="h-full rounded-full transition-all"
                style={{
                  width: `${patterns.length ? Math.round((counts.mastered / patterns.length) * 100) : 0}%`,
                  background: 'var(--accent)',
                }}
              />
            </div>
          </div>
        )}
      </section>

      <section className="space-y-4">
        <div className="flex flex-col md:flex-row md:items-center gap-3 justify-between">
          <div className="flex flex-wrap gap-2" role="tablist" aria-label={t.catalog.categoriesAria}>
            {categoryTabs.map((tab) => {
              const active = category === tab.value;
              return (
                <button
                  key={tab.value}
                  type="button"
                  role="tab"
                  aria-selected={active}
                  onClick={() => setCategory(tab.value)}
                  className="rounded-xl px-3.5 py-2 text-sm font-semibold cursor-pointer border transition-colors"
                  style={{
                    background: active ? 'var(--accent)' : 'var(--surface)',
                    color: active ? 'var(--accent-ink)' : 'var(--ink)',
                    borderColor: active ? 'var(--accent)' : 'var(--border)',
                  }}
                >
                  {tab.label} <span className="opacity-75 font-normal">{tab.count}</span>
                </button>
              );
            })}
          </div>

          <div className="relative w-full md:w-72">
            <label htmlFor="catalog-search" className="visually-hidden">
              {t.catalog.searchLabel}
            </label>
            <Search
              className="w-4 h-4 absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
              style={{ color: 'var(--muted)' }}
              aria-hidden="true"
            />
            <input
              id="catalog-search"
              type="search"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder={t.catalog.searchPlaceholder}
              className="w-full rounded-xl pl-10 pr-4 py-2.5 text-sm border"
              style={{
                background: 'var(--surface)',
                borderColor: 'var(--border)',
                color: 'var(--ink)',
              }}
            />
          </div>
        </div>

        {user && (
          <div className="flex flex-wrap gap-2">
            {(
              [
                ['ALL', t.catalog.statusFilters.ALL],
                ['FAVORITES', t.catalog.statusFilters.FAVORITES],
                ['MASTERED', t.catalog.statusFilters.MASTERED],
                ['PENDING', t.catalog.statusFilters.PENDING],
              ] as Array<[StatusFilter, string]>
            ).map(([key, label]) => {
              const active = statusFilter === key;
              return (
                <button
                  key={key}
                  type="button"
                  aria-pressed={active}
                  onClick={() => setStatusFilter(key)}
                  className="rounded-lg px-3 py-1.5 text-xs font-semibold cursor-pointer border"
                  style={{
                    background: active ? 'var(--surface-alt)' : 'transparent',
                    borderColor: active ? 'var(--accent)' : 'var(--border)',
                    color: active ? 'var(--accent)' : 'var(--muted)',
                  }}
                >
                  {label}
                </button>
              );
            })}
          </div>
        )}

        {filtered.length === 0 ? (
          <div className="card-surface rounded-2xl p-8 text-center space-y-2">
            <h2 className="font-display text-xl font-semibold">{t.catalog.emptyTitle}</h2>
            <p className="text-sm" style={{ color: 'var(--muted)' }}>
              {t.catalog.emptySubtitle}
            </p>
          </div>
        ) : (
          <ul className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 list-none p-0 m-0">
            {filtered.map((pattern) => {
              const prog = progressByPattern[pattern.id];
              return (
                <li key={pattern.id}>
                  <button
                    type="button"
                    onClick={() => onSelectPattern(pattern.id)}
                    className="w-full h-full card-surface rounded-2xl p-5 text-left flex flex-col justify-between gap-4 transition-transform hover:-translate-y-0.5 cursor-pointer"
                  >
                    <div className="space-y-3">
                      <div className="flex items-center justify-between gap-2">
                        <span
                          className="rounded-md px-2.5 py-1 text-xs font-semibold"
                          style={categoryBadgeStyle(pattern.category)}
                        >
                          {pattern.categoryLabel}
                        </span>
                        <div className="flex items-center gap-1.5">
                          {prog?.favorite && (
                            <Star
                              className="w-4 h-4 fill-amber-500 text-amber-500"
                              aria-label={t.common.favorite}
                            />
                          )}
                          {prog?.status === 'mastered' && (
                            <CheckCircle2
                              className="w-4 h-4"
                              style={{ color: 'var(--accent)' }}
                              aria-label={t.common.mastered}
                            />
                          )}
                          {prog?.status === 'in_progress' && (
                            <Clock
                              className="w-4 h-4"
                              style={{ color: 'var(--amber)' }}
                              aria-label={t.common.inProgress}
                            />
                          )}
                        </div>
                      </div>
                      <div className="space-y-1.5">
                        <h2 className="font-display text-xl font-semibold leading-snug">
                          {pattern.name}
                        </h2>
                        <p className="text-sm leading-relaxed" style={{ color: 'var(--muted)' }}>
                          {pattern.summary}
                        </p>
                      </div>
                    </div>

                    <div className="flex items-center justify-between pt-3 border-t text-xs font-semibold" style={{ borderColor: 'var(--border)' }}>
                      <span style={{ color: 'var(--muted)' }}>{t.common.level(pattern.difficulty)}</span>
                      <span className="inline-flex items-center gap-1" style={{ color: 'var(--accent)' }}>
                        {t.catalog.explore}
                        <ArrowRight className="w-3.5 h-3.5" aria-hidden="true" />
                      </span>
                    </div>
                  </button>
                </li>
              );
            })}
          </ul>
        )}
      </section>
    </div>
  );
}
