export type PatternCategory = 'CREATIONAL' | 'STRUCTURAL' | 'BEHAVIORAL';

export interface PatternParticipant {
  role: string;
  className: string;
  responsibility: string;
}

export interface UmlNode {
  id: string;
  name: string;
  stereotype: string;
  members: string[];
}

export interface UmlRelation {
  from: string;
  to: string;
  type: string;
  label: string;
}

export interface UmlSpec {
  nodes: UmlNode[];
  relations: UmlRelation[];
  caption: string;
}

export interface SelectOption {
  value: string;
  label: string;
}

export interface ParameterSpec {
  key: string;
  label: string;
  type: 'text' | 'boolean' | 'number' | 'select';
  hint: string;
  options: SelectOption[];
  min?: number;
  max?: number;
}

export interface PatternMetadata {
  id: string;
  name: string;
  category: PatternCategory;
  categoryLabel: string;
  difficulty: string;
  summary: string;
  problem: string;
  solution: string;
  whenToUse: string[];
  pros: string[];
  tradeoffs: string[];
  realWorldUses: string[];
  packagePath: string;
  participants: PatternParticipant[];
  umlDiagram: UmlSpec;
  parameters: ParameterSpec[];
  defaultInputs: Record<string, string | number | boolean>;
}

export interface SourceFileView {
  fileName: string;
  relativePath: string;
  content: string;
}

export interface PatternDetailView {
  metadata: PatternMetadata;
  markdownDoc: string;
  sourceFiles: SourceFileView[];
}

export interface ExecutionStep {
  step: number;
  actor: string;
  action: string;
  detail: string;
}

export interface ExecutionResult {
  patternId: string;
  patternName: string;
  category: PatternCategory;
  inputs: Record<string, unknown>;
  steps: ExecutionStep[];
  consoleOutput: string;
  keyTakeaway: string;
  durationMs: number;
}

export interface PublicQuizQuestion {
  id: string;
  patternId: string;
  patternName: string;
  category: PatternCategory;
  scenario: string;
  question: string;
  options: string[];
}

export interface QuizFeedback {
  questionId: string;
  patternId: string;
  patternName: string;
  selectedIndex: number;
  correctIndex: number;
  correct: boolean;
  explanation: string;
}

export interface QuizEvaluation {
  score: number;
  totalQuestions: number;
  percentage: number;
  feedback: QuizFeedback[];
}

export type MasteryStatus = 'not_started' | 'in_progress' | 'mastered';

export interface PatternProgressDoc {
  id: string;
  ownerId: string;
  patternId: string;
  status: MasteryStatus;
  favorite: boolean;
  notes: string;
  createdAt?: { seconds: number; nanoseconds: number } | null;
  updatedAt?: { seconds: number; nanoseconds: number } | null;
}

export type QuizMode = 'quick' | 'creational' | 'structural' | 'behavioral' | 'pattern';

export interface QuizAttemptDoc {
  id: string;
  ownerId: string;
  mode: QuizMode;
  patternId: string;
  score: number;
  totalQuestions: number;
  percentage: number;
  createdAt?: { seconds: number; nanoseconds: number } | null;
}

export interface PlaygroundRunDoc {
  id: string;
  ownerId: string;
  patternId: string;
  patternName: string;
  inputsJson: string;
  consoleOutput: string;
  createdAt?: { seconds: number; nanoseconds: number } | null;
}

export interface AppMeta {
  name: string;
  version: string;
  gitSha: string;
  javaVersion: string;
  patternCount: number;
}
