import type { AppLocale } from '../i18n/translations';
import type {
  AppMeta,
  ExecutionResult,
  PatternDetailView,
  PatternMetadata,
  PublicQuizQuestion,
  QuizEvaluation,
  QuizMode,
} from '../types';

function withLanguageHeaders(locale: AppLocale, headers?: HeadersInit): HeadersInit {
  return {
    ...(headers ?? {}),
    'Accept-Language': locale,
  };
}

async function readJson<T>(url: string, init?: RequestInit): Promise<T> {
  const response = await fetch(url, init);
  if (!response.ok) {
    let message = `Error ${response.status}`;
    try {
      const problem = await response.json();
      if (problem && typeof problem.detail === 'string') {
        message = problem.detail;
      }
    } catch {
      // Keep status message
    }
    throw new Error(message);
  }
  return response.json() as Promise<T>;
}

export function fetchMeta(): Promise<AppMeta> {
  return readJson<AppMeta>('/api/v1/meta');
}

export function fetchPatterns(
  category?: string,
  query?: string,
  locale: AppLocale = 'es'
): Promise<PatternMetadata[]> {
  const params = new URLSearchParams();
  if (category && category !== 'ALL') {
    params.set('category', category);
  }
  if (query && query.trim()) {
    params.set('q', query.trim());
  }
  const suffix = params.toString();
  return readJson<PatternMetadata[]>(`/api/v1/patterns${suffix ? `?${suffix}` : ''}`, {
    headers: withLanguageHeaders(locale),
  });
}

export function fetchPatternDetail(id: string, locale: AppLocale = 'es'): Promise<PatternDetailView> {
  return readJson<PatternDetailView>(`/api/v1/patterns/${encodeURIComponent(id)}`, {
    headers: withLanguageHeaders(locale),
  });
}

export function executePattern(
  id: string,
  inputs: Record<string, string | number | boolean>,
  locale: AppLocale = 'es'
): Promise<ExecutionResult> {
  return readJson<ExecutionResult>(`/api/v1/patterns/${encodeURIComponent(id)}/execute`, {
    method: 'POST',
    headers: withLanguageHeaders(locale, { 'Content-Type': 'application/json' }),
    body: JSON.stringify({ inputs }),
  });
}

export function fetchQuiz(
  mode: QuizMode,
  limit = 5,
  patternId?: string,
  locale: AppLocale = 'es'
): Promise<PublicQuizQuestion[]> {
  const params = new URLSearchParams({ mode, limit: String(limit) });
  if (patternId) {
    params.set('patternId', patternId);
  }
  return readJson<PublicQuizQuestion[]>(`/api/v1/quizzes?${params.toString()}`, {
    headers: withLanguageHeaders(locale),
  });
}

export function evaluateQuiz(
  answers: Array<{ questionId: string; selectedIndex: number }>,
  locale: AppLocale = 'es'
): Promise<QuizEvaluation> {
  return readJson<QuizEvaluation>('/api/v1/quizzes/evaluate', {
    method: 'POST',
    headers: withLanguageHeaders(locale, { 'Content-Type': 'application/json' }),
    body: JSON.stringify({ answers }),
  });
}

export function verifyBackendSession(
  idToken: string,
  locale: AppLocale = 'es'
): Promise<{ uid: string; email: string; name: string }> {
  return readJson('/api/v1/me', {
    headers: withLanguageHeaders(locale, { Authorization: `Bearer ${idToken}` }),
  });
}
