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
  GoogleAuthProvider,
  onAuthStateChanged,
  signInWithPopup,
  signOut as firebaseSignOut,
  type User,
} from 'firebase/auth';
import {
  addDoc,
  collection,
  deleteDoc,
  doc,
  onSnapshot,
  query,
  serverTimestamp,
  setDoc,
  updateDoc,
  where,
  type Unsubscribe,
} from 'firebase/firestore';
import { auth, db } from '../lib/firebase';
import { handleFirestoreError, OperationType } from '../lib/firestoreError';
import { verifyBackendSession } from '../lib/api';
import type {
  MasteryStatus,
  PatternProgressDoc,
  PlaygroundRunDoc,
  QuizAttemptDoc,
  QuizMode,
} from '../types';

interface AuthDataContextValue {
  user: User | null;
  authReady: boolean;
  authError: string | null;
  showBrowserFallback: boolean;
  standaloneUrl: string;
  progressByPattern: Record<string, PatternProgressDoc>;
  quizAttempts: QuizAttemptDoc[];
  playgroundRuns: PlaygroundRunDoc[];
  clearAuthError: () => void;
  signInWithGoogle: () => Promise<User | null>;
  signOutUser: () => Promise<void>;
  savePatternProgress: (
    patternId: string,
    patch: Partial<{ status: MasteryStatus; favorite: boolean; notes: string }>
  ) => Promise<boolean>;
  saveQuizAttempt: (payload: {
    mode: QuizMode;
    patternId: string;
    score: number;
    totalQuestions: number;
    percentage: number;
  }) => Promise<boolean>;
  savePlaygroundRun: (payload: {
    patternId: string;
    patternName: string;
    inputsJson: string;
    consoleOutput: string;
  }) => Promise<boolean>;
  deleteQuizAttempt: (id: string) => Promise<void>;
  deletePlaygroundRun: (id: string) => Promise<void>;
}

const AuthDataContext = createContext<AuthDataContextValue | null>(null);

function normalizeLocalhostUrl(): string {
  const url = new URL(window.location.href);
  if (url.hostname === '127.0.0.1') {
    url.hostname = 'localhost';
  }
  return url.toString();
}

export function AuthDataProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [authReady, setAuthReady] = useState(false);
  const [authError, setAuthError] = useState<string | null>(null);
  const [showBrowserFallback, setShowBrowserFallback] = useState(false);
  const [progressByPattern, setProgressByPattern] = useState<Record<string, PatternProgressDoc>>({});
  const [quizAttempts, setQuizAttempts] = useState<QuizAttemptDoc[]>([]);
  const [playgroundRuns, setPlaygroundRuns] = useState<PlaygroundRunDoc[]>([]);

  const standaloneUrl = useMemo(() => normalizeLocalhostUrl(), []);

  useEffect(() => {
    const isEmbedded = window.self !== window.top;
    let unsubProgress: Unsubscribe | null = null;
    let unsubAttempts: Unsubscribe | null = null;
    let unsubRuns: Unsubscribe | null = null;

    const cleanupListeners = () => {
      unsubProgress?.();
      unsubAttempts?.();
      unsubRuns?.();
      unsubProgress = null;
      unsubAttempts = null;
      unsubRuns = null;
    };

    const unsubAuth = onAuthStateChanged(auth, (nextUser) => {
      cleanupListeners();
      setUser(nextUser);
      setAuthReady(true);

      if (!nextUser) {
        setProgressByPattern({});
        setQuizAttempts([]);
        setPlaygroundRuns([]);
        return;
      }

      setAuthError(null);
      setShowBrowserFallback(false);

      // Verify ID token against backend stateless session endpoint (non-blocking)
      void nextUser
        .getIdToken()
        .then((token) => verifyBackendSession(token))
        .catch((err) => {
          console.warn('Backend token verification notice:', err);
        });

      const handleSnapshotErr = (err: unknown, path: string) => {
        const msg = err instanceof Error ? err.message : String(err);
        if (msg.toLowerCase().includes('the client is offline')) {
          setAuthError('Sin conexión con el servicio de guardado. Revisa tu conexión e inténtalo de nuevo.');
          return;
        }
        handleFirestoreError(err, OperationType.LIST, path);
      };

      const progressQuery = query(
        collection(db, 'patternProgress'),
        where('ownerId', '==', nextUser.uid)
      );
      unsubProgress = onSnapshot(
        progressQuery,
        (snap) => {
          const map: Record<string, PatternProgressDoc> = {};
          snap.forEach((docSnap) => {
            const data = docSnap.data() as Omit<PatternProgressDoc, 'id'>;
            map[data.patternId] = { id: docSnap.id, ...data };
          });
          setProgressByPattern(map);
        },
        (err) => {
          handleSnapshotErr(err, 'patternProgress');
        }
      );

      const attemptsQuery = query(
        collection(db, 'quizAttempts'),
        where('ownerId', '==', nextUser.uid)
      );
      unsubAttempts = onSnapshot(
        attemptsQuery,
        (snap) => {
          const list: QuizAttemptDoc[] = [];
          snap.forEach((docSnap) => {
            const data = docSnap.data() as Omit<QuizAttemptDoc, 'id'>;
            list.push({ id: docSnap.id, ...data });
          });
          list.sort((a, b) => (b.createdAt?.seconds ?? 0) - (a.createdAt?.seconds ?? 0));
          setQuizAttempts(list);
        },
        (err) => {
          handleSnapshotErr(err, 'quizAttempts');
        }
      );

      const runsQuery = query(
        collection(db, 'playgroundRuns'),
        where('ownerId', '==', nextUser.uid)
      );
      unsubRuns = onSnapshot(
        runsQuery,
        (snap) => {
          const list: PlaygroundRunDoc[] = [];
          snap.forEach((docSnap) => {
            const data = docSnap.data() as Omit<PlaygroundRunDoc, 'id'>;
            list.push({ id: docSnap.id, ...data });
          });
          list.sort((a, b) => (b.createdAt?.seconds ?? 0) - (a.createdAt?.seconds ?? 0));
          setPlaygroundRuns(list);
        },
        (err) => {
          handleSnapshotErr(err, 'playgroundRuns');
        }
      );
    });

    if (isEmbedded) {
      setShowBrowserFallback(true);
    }

    return () => {
      cleanupListeners();
      unsubAuth();
    };
  }, []);

  const signInWithGoogle = useCallback(async (): Promise<User | null> => {
    setAuthError(null);
    const currentUrl = new URL(window.location.href);
    if (currentUrl.hostname === '127.0.0.1') {
      currentUrl.hostname = 'localhost';
      window.location.replace(currentUrl.toString());
      return null;
    }

    try {
      const provider = new GoogleAuthProvider();
      const credential = await signInWithPopup(auth, provider);
      setShowBrowserFallback(false);
      return credential.user;
    } catch (err: unknown) {
      const code =
        typeof err === 'object' && err !== null && 'code' in err
          ? String((err as { code?: unknown }).code)
          : '';
      if (
        code === 'auth/popup-blocked' ||
        code === 'auth/popup-closed-by-user' ||
        code === 'auth/cancelled-popup-request' ||
        code === 'auth/unauthorized-domain'
      ) {
        setShowBrowserFallback(true);
        setAuthError(
          code === 'auth/unauthorized-domain'
            ? 'Este dominio aún se está autorizando para iniciar sesión. Espera unos segundos y recarga.'
            : 'La ventana de Google no pudo completarse aquí. Puedes abrir la app en una pestaña del navegador.'
        );
      } else {
        setAuthError('No se pudo iniciar sesión con Google. Inténtalo nuevamente.');
      }
      return null;
    }
  }, []);

  const signOutUser = useCallback(async () => {
    await firebaseSignOut(auth);
  }, []);

  const ensureUser = useCallback(async (): Promise<User | null> => {
    if (auth.currentUser) {
      return auth.currentUser;
    }
    return signInWithGoogle();
  }, [signInWithGoogle]);

  const savePatternProgress = useCallback(
    async (
      patternId: string,
      patch: Partial<{ status: MasteryStatus; favorite: boolean; notes: string }>
    ): Promise<boolean> => {
      const activeUser = await ensureUser();
      if (!activeUser) {
        return false;
      }
      const docId = `${activeUser.uid}_${patternId}`;
      const path = `patternProgress/${docId}`;
      const existing = progressByPattern[patternId];
      const nextNotes = (patch.notes ?? existing?.notes ?? '').slice(0, 2000);
      const nextStatus: MasteryStatus = patch.status ?? existing?.status ?? 'not_started';
      const nextFav = patch.favorite ?? existing?.favorite ?? false;

      try {
        if (existing) {
          await updateDoc(doc(db, 'patternProgress', docId), {
            status: nextStatus,
            favorite: nextFav,
            notes: nextNotes,
            updatedAt: serverTimestamp(),
          });
        } else {
          await setDoc(doc(db, 'patternProgress', docId), {
            ownerId: activeUser.uid,
            patternId,
            status: nextStatus,
            favorite: nextFav,
            notes: nextNotes,
            createdAt: serverTimestamp(),
            updatedAt: serverTimestamp(),
          });
        }
        return true;
      } catch (err) {
        handleFirestoreError(err, existing ? OperationType.UPDATE : OperationType.CREATE, path);
      }
    },
    [ensureUser, progressByPattern]
  );

  const saveQuizAttempt = useCallback(
    async (payload: {
      mode: QuizMode;
      patternId: string;
      score: number;
      totalQuestions: number;
      percentage: number;
    }): Promise<boolean> => {
      const activeUser = await ensureUser();
      if (!activeUser) {
        return false;
      }
      try {
        await addDoc(collection(db, 'quizAttempts'), {
          ownerId: activeUser.uid,
          mode: payload.mode,
          patternId: payload.patternId.slice(0, 50),
          score: payload.score,
          totalQuestions: payload.totalQuestions,
          percentage: payload.percentage,
          createdAt: serverTimestamp(),
        });
        return true;
      } catch (err) {
        handleFirestoreError(err, OperationType.CREATE, 'quizAttempts');
      }
    },
    [ensureUser]
  );

  const savePlaygroundRun = useCallback(
    async (payload: {
      patternId: string;
      patternName: string;
      inputsJson: string;
      consoleOutput: string;
    }): Promise<boolean> => {
      const activeUser = await ensureUser();
      if (!activeUser) {
        return false;
      }
      try {
        await addDoc(collection(db, 'playgroundRuns'), {
          ownerId: activeUser.uid,
          patternId: payload.patternId.slice(0, 50),
          patternName: payload.patternName.slice(0, 80),
          inputsJson: payload.inputsJson.slice(0, 2000),
          consoleOutput: payload.consoleOutput.slice(0, 4000),
          createdAt: serverTimestamp(),
        });
        return true;
      } catch (err) {
        handleFirestoreError(err, OperationType.CREATE, 'playgroundRuns');
      }
    },
    [ensureUser]
  );

  const deleteQuizAttempt = useCallback(async (id: string) => {
    try {
      await deleteDoc(doc(db, 'quizAttempts', id));
    } catch (err) {
      handleFirestoreError(err, OperationType.DELETE, `quizAttempts/${id}`);
    }
  }, []);

  const deletePlaygroundRun = useCallback(async (id: string) => {
    try {
      await deleteDoc(doc(db, 'playgroundRuns', id));
    } catch (err) {
      handleFirestoreError(err, OperationType.DELETE, `playgroundRuns/${id}`);
    }
  }, []);

  const value = useMemo<AuthDataContextValue>(
    () => ({
      user,
      authReady,
      authError,
      showBrowserFallback,
      standaloneUrl,
      progressByPattern,
      quizAttempts,
      playgroundRuns,
      clearAuthError: () => setAuthError(null),
      signInWithGoogle,
      signOutUser,
      savePatternProgress,
      saveQuizAttempt,
      savePlaygroundRun,
      deleteQuizAttempt,
      deletePlaygroundRun,
    }),
    [
      user,
      authReady,
      authError,
      showBrowserFallback,
      standaloneUrl,
      progressByPattern,
      quizAttempts,
      playgroundRuns,
      signInWithGoogle,
      signOutUser,
      savePatternProgress,
      saveQuizAttempt,
      savePlaygroundRun,
      deleteQuizAttempt,
      deletePlaygroundRun,
    ]
  );

  return <AuthDataContext.Provider value={value}>{children}</AuthDataContext.Provider>;
}

export function useAuthData(): AuthDataContextValue {
  const ctx = useContext(AuthDataContext);
  if (!ctx) {
    throw new Error('useAuthData debe usarse dentro de AuthDataProvider');
  }
  return ctx;
}
