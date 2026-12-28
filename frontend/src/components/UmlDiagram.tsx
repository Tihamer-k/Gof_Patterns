import { useI18n } from '../context/I18nContext';
import type { UmlSpec } from '../types';

export function UmlDiagram({ spec, patternName }: { spec: UmlSpec; patternName: string }) {
  const { t } = useI18n();
  const count = spec.nodes.length;
  const cols = count <= 2 ? count : count === 3 ? 3 : count === 4 ? 2 : 3;
  const rows = Math.ceil(count / cols);
  const boxW = 212;
  const boxH = 104;
  const gapX = 48;
  const gapY = 48;
  const padX = 24;
  const padY = 24;
  const totalW = padX * 2 + cols * boxW + (cols - 1) * gapX;
  const totalH = padY * 2 + rows * boxH + (rows - 1) * gapY;

  const positions = new Map<string, { x: number; y: number; cx: number; cy: number }>();
  spec.nodes.forEach((node, idx) => {
    const col = idx % cols;
    const row = Math.floor(idx / cols);
    const x = padX + col * (boxW + gapX);
    const y = padY + row * (boxH + gapY);
    positions.set(node.id, { x, y, cx: x + boxW / 2, cy: y + boxH / 2 });
  });

  const stereotypeLabel = (raw: string) => {
    if (raw === 'interface') return '«interface»';
    if (raw === 'abstract') return '«abstract»';
    if (raw === 'client') return '«client»';
    return 'class';
  };

  return (
    <figure className="card-surface rounded-2xl p-4 sm:p-5 space-y-3">
      <div className="overflow-x-auto">
        <svg
          role="img"
          aria-label={t.uml.ariaLabel(patternName, spec.caption)}
          viewBox={`0 0 ${totalW} ${totalH}`}
          className="w-full h-auto min-w-[520px]"
        >
          <defs>
            <marker id="arrow-solid" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse">
              <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--accent)" />
            </marker>
            <marker id="arrow-hollow" viewBox="0 0 12 12" refX="11" refY="6" markerWidth="9" markerHeight="9" orient="auto-start-reverse">
              <path d="M 1 1 L 11 6 L 1 11 z" fill="var(--surface)" stroke="var(--ink)" strokeWidth="1.4" />
            </marker>
          </defs>

          {spec.relations.map((rel, idx) => {
            const from = positions.get(rel.from);
            const to = positions.get(rel.to);
            if (!from || !to) return null;

            const dx = to.cx - from.cx;
            const dy = to.cy - from.cy;
            let x1 = from.cx;
            let y1 = from.cy;
            let x2 = to.cx;
            let y2 = to.cy;

            if (Math.abs(dx) > Math.abs(dy)) {
              x1 = dx > 0 ? from.x + boxW : from.x;
              x2 = dx > 0 ? to.x : to.x + boxW;
            } else {
              y1 = dy > 0 ? from.y + boxH : from.y;
              y2 = dy > 0 ? to.y : to.y + boxH;
            }

            const isDashed = rel.type === 'implements' || rel.type === 'creates';
            const isInheritance = rel.type === 'extends' || rel.type === 'implements';
            const mx = (x1 + x2) / 2;
            const my = (y1 + y2) / 2;

            return (
              <g key={`${rel.from}-${rel.to}-${idx}`}>
                <line
                  x1={x1}
                  y1={y1}
                  x2={x2}
                  y2={y2}
                  stroke={isInheritance ? 'var(--ink)' : 'var(--accent)'}
                  strokeWidth="1.6"
                  strokeDasharray={isDashed ? '5 4' : undefined}
                  markerEnd={isInheritance ? 'url(#arrow-hollow)' : 'url(#arrow-solid)'}
                />
                {rel.label && (
                  <g>
                    <rect
                      x={mx - 36}
                      y={my - 9}
                      width="72"
                      height="18"
                      rx="9"
                      fill="var(--surface-alt)"
                      stroke="var(--border)"
                      strokeWidth="1"
                    />
                    <text
                      x={mx}
                      y={my + 3.5}
                      textAnchor="middle"
                      fontSize="10"
                      fontWeight="600"
                      fill="var(--muted)"
                    >
                      {rel.label}
                    </text>
                  </g>
                )}
              </g>
            );
          })}

          {spec.nodes.map((node) => {
            const pos = positions.get(node.id)!;
            const headerFill =
              node.stereotype === 'interface'
                ? 'var(--blue-soft)'
                : node.stereotype === 'abstract'
                ? 'var(--amber-soft)'
                : 'var(--accent-soft)';
            const headerText =
              node.stereotype === 'interface'
                ? 'var(--blue)'
                : node.stereotype === 'abstract'
                ? 'var(--amber)'
                : 'var(--accent)';

            return (
              <g key={node.id} transform={`translate(${pos.x}, ${pos.y})`}>
                <rect
                  width={boxW}
                  height={boxH}
                  rx="10"
                  fill="var(--surface)"
                  stroke="var(--border)"
                  strokeWidth="1.4"
                />
                <path
                  d={`M 0 10 Q 0 0 10 0 L ${boxW - 10} 0 Q ${boxW} 0 ${boxW} 10 L ${boxW} 38 L 0 38 Z`}
                  fill={headerFill}
                />
                <text x={boxW / 2} y="14" textAnchor="middle" fontSize="9.5" fontWeight="600" fill={headerText}>
                  {stereotypeLabel(node.stereotype)}
                </text>
                <text x={boxW / 2} y="30" textAnchor="middle" fontSize="12" fontWeight="700" fill="var(--ink)">
                  {node.name}
                </text>
                <line x1="0" y1="38" x2={boxW} y2="38" stroke="var(--border)" strokeWidth="1" />
                {node.members.slice(0, 3).map((member, mIdx) => (
                  <text
                    key={`${node.id}-m-${mIdx}`}
                    x="10"
                    y={56 + mIdx * 16}
                    fontSize="10.2"
                    fontFamily="JetBrains Mono, ui-monospace, monospace"
                    fill="var(--muted)"
                  >
                    {member.length > 27 ? `${member.slice(0, 26)}…` : member}
                  </text>
                ))}
              </g>
            );
          })}
        </svg>
      </div>
      <figcaption className="text-xs sm:text-sm" style={{ color: 'var(--muted)' }}>
        {spec.caption}
      </figcaption>
    </figure>
  );
}
