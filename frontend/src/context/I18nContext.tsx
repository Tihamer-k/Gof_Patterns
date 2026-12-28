import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from 'react';
import {
  TRANSLATIONS,
  type AppLocale,
  type LanguagePreference,
  type Translations,
} from '../i18n/translations';

const STORAGE_KEY = 'app-lang';

function detectBrowserLocale(): AppLocale {
  if (typeof navigator === 'undefined') {
    return 'es';
  }
  const preferred =
    navigator.languages && navigator.languages.length > 0
      ? navigator.languages[0]
      : navigator.language || 'es';
  return preferred.toLowerCase().startsWith('es') ? 'es' : 'en';
}

function readLanguagePref(): LanguagePreference {
  try {
    const val = localStorage.getItem(STORAGE_KEY);
    if (val === 'es' || val === 'en') {
      return val;
    }
  } catch {
    // Ignore storage access errors
  }
  return 'auto';
}

function persistLanguagePref(pref: LanguagePreference) {
  try {
    if (pref === 'auto') {
      localStorage.removeItem(STORAGE_KEY);
    } else {
      localStorage.setItem(STORAGE_KEY, pref);
    }
  } catch {
    // Ignore storage access errors
  }
}

interface I18nContextValue {
  pref: LanguagePreference;
  locale: AppLocale;
  browserLocale: AppLocale;
  setPreference: (next: LanguagePreference) => void;
  toggleLocale: () => void;
  t: Translations;
}

const I18nContext = createContext<I18nContextValue | null>(null);

export function I18nProvider({ children }: { children: ReactNode }) {
  const [pref, setPref] = useState<LanguagePreference>(() => readLanguagePref());
  const [browserLocale, setBrowserLocale] = useState<AppLocale>(() => detectBrowserLocale());

  const locale: AppLocale = pref === 'auto' ? browserLocale : pref;
  const t = TRANSLATIONS[locale];

  useEffect(() => {
    document.documentElement.lang = locale;
    const desc = document.querySelector<HTMLMetaElement>('meta[name="description"]');
    if (desc) {
      desc.content = t.metaDescription;
    }
  }, [locale, t.metaDescription]);

  useEffect(() => {
    const onStorage = (e: StorageEvent) => {
      if (e.key === STORAGE_KEY) {
        setPref(readLanguagePref());
      }
    };
    const onLangChange = () => {
      setBrowserLocale(detectBrowserLocale());
    };
    window.addEventListener('storage', onStorage);
    window.addEventListener('languagechange', onLangChange);
    return () => {
      window.removeEventListener('storage', onStorage);
      window.removeEventListener('languagechange', onLangChange);
    };
  }, []);

  const setPreference = useCallback((next: LanguagePreference) => {
    setPref(next);
    persistLanguagePref(next);
  }, []);

  const toggleLocale = useCallback(() => {
    const next: AppLocale = locale === 'es' ? 'en' : 'es';
    setPref(next);
    persistLanguagePref(next);
  }, [locale]);

  const value = useMemo<I18nContextValue>(
    () => ({ pref, locale, browserLocale, setPreference, toggleLocale, t }),
    [pref, locale, browserLocale, setPreference, toggleLocale, t]
  );

  return <I18nContext.Provider value={value}>{children}</I18nContext.Provider>;
}

export function useI18n(): I18nContextValue {
  const ctx = useContext(I18nContext);
  if (!ctx) {
    throw new Error('useI18n must be used inside I18nProvider');
  }
  return ctx;
}
