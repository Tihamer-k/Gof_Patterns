import { useMemo, useState } from 'react';
import { Check, Copy, FileCode2 } from 'lucide-react';
import { useI18n } from '../context/I18nContext';
import type { SourceFileView } from '../types';

const JAVA_KEYWORDS = new Set([
  'package', 'import', 'public', 'private', 'protected', 'class', 'interface', 'abstract',
  'extends', 'implements', 'return', 'new', 'void', 'if', 'else', 'for', 'while', 'switch',
  'case', 'default', 'final', 'static', 'this', 'super', 'null', 'true', 'false', 'throws',
  'throw', 'try', 'catch', 'finally', 'boolean', 'int', 'double', 'long', 'byte', 'char',
]);

function renderHighlightedLine(line: string, lineIndex: number) {
  const trimmed = line.trimStart();
  if (trimmed.startsWith('//') || trimmed.startsWith('/*') || trimmed.startsWith('*')) {
    return (
      <span key={lineIndex} className="tok-comment">
        {line}
      </span>
    );
  }

  const tokens = line.split(/(\s+|"[^"]*"|@[A-Za-z]+|[(){}[\].,;<>+=*/&|!:-]+)/);
  return tokens.map((tok, i) => {
    if (!tok) return null;
    if (tok.startsWith('"') && tok.endsWith('"')) {
      return (
        <span key={`${lineIndex}-${i}`} className="tok-str">
          {tok}
        </span>
      );
    }
    if (tok.startsWith('@') && tok.length > 1) {
      return (
        <span key={`${lineIndex}-${i}`} className="tok-ann">
          {tok}
        </span>
      );
    }
    if (JAVA_KEYWORDS.has(tok)) {
      return (
        <span key={`${lineIndex}-${i}`} className="tok-kw">
          {tok}
        </span>
      );
    }
    if (/^[0-9_]+(\.[0-9_]+)?$/.test(tok)) {
      return (
        <span key={`${lineIndex}-${i}`} className="tok-num">
          {tok}
        </span>
      );
    }
    if (/^[A-Z][A-Za-z0-9_]*$/.test(tok)) {
      return (
        <span key={`${lineIndex}-${i}`} className="tok-type">
          {tok}
        </span>
      );
    }
    return <span key={`${lineIndex}-${i}`}>{tok}</span>;
  });
}

export function CodeExplorer({ files }: { files: SourceFileView[] }) {
  const { t } = useI18n();
  const [selectedIndex, setSelectedIndex] = useState(0);
  const [copied, setCopied] = useState(false);

  const safeIndex = selectedIndex < files.length ? selectedIndex : 0;
  const current = files[safeIndex];

  const highlightedLines = useMemo(() => {
    if (!current) return [];
    return current.content.replace(/\r\n/g, '\n').split('\n');
  }, [current]);

  if (!current) {
    return (
      <p className="text-sm" style={{ color: 'var(--muted)' }}>
        {t.code.empty}
      </p>
    );
  }

  const copyCode = async () => {
    try {
      await navigator.clipboard.writeText(current.content);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    } catch {
      setCopied(false);
    }
  };

  return (
    <div className="space-y-3">
      <div className="flex flex-wrap gap-2" role="tablist" aria-label={t.code.tablistAria}>
        {files.map((file, idx) => {
          const active = idx === safeIndex;
          return (
            <button
              key={file.relativePath}
              type="button"
              role="tab"
              aria-selected={active}
              onClick={() => setSelectedIndex(idx)}
              className="inline-flex items-center gap-1.5 rounded-xl px-3 py-2 text-xs font-semibold cursor-pointer border transition-colors"
              style={{
                background: active ? 'var(--accent)' : 'var(--surface)',
                color: active ? 'var(--accent-ink)' : 'var(--ink)',
                borderColor: active ? 'var(--accent)' : 'var(--border)',
              }}
            >
              <FileCode2 className="w-3.5 h-3.5" aria-hidden="true" />
              {file.fileName}
            </button>
          );
        })}
      </div>

      <div className="code-surface rounded-2xl overflow-hidden">
        <div
          className="flex items-center justify-between gap-3 px-4 py-2.5 border-b text-xs"
          style={{ borderColor: '#26303b', color: '#9fb1c3' }}
        >
          <span className="font-mono-code truncate">{current.relativePath}</span>
          <button
            type="button"
            onClick={copyCode}
            className="inline-flex items-center gap-1.5 rounded-lg px-2.5 py-1 text-xs font-medium cursor-pointer shrink-0"
            style={{ background: '#212a34', color: '#e6edf3' }}
          >
            {copied ? <Check className="w-3.5 h-3.5 text-emerald-400" aria-hidden="true" /> : <Copy className="w-3.5 h-3.5" aria-hidden="true" />}
            {copied ? t.code.copied : t.code.copy}
          </button>
        </div>
        <pre className="p-4 overflow-x-auto text-xs sm:text-[13px] leading-6 font-mono-code m-0">
          <code lang="en">
            {highlightedLines.map((line, idx) => (
              <div key={idx} className="table-row">
                <span
                  className="table-cell pr-4 select-none text-right"
                  style={{ color: '#5c6a79', minWidth: '2.2rem' }}
                  aria-hidden="true"
                >
                  {idx + 1}
                </span>
                <span className="table-cell whitespace-pre">
                  {line.length === 0 ? ' ' : renderHighlightedLine(line, idx)}
                </span>
              </div>
            ))}
          </code>
        </pre>
      </div>
      <div className="visually-hidden" aria-live="polite">
        {copied ? t.code.copiedAnnouncement : ''}
      </div>
    </div>
  );
}
