// Pin · decorative illustrations (SVG)
// Friendly, low-detail shapes used for group icons, empty-state, hero accents.

// Soft blob group avatars — distinct per group seed
function GroupBlob({ seed = 0, size = 56, emoji }) {
  const palettes = [
    ['#FFD2BE', '#FF5A36'], // warm coral
    ['#FFE3A8', '#F6C145'], // mustard
    ['#D7F0DE', '#2D9A6E'], // sage
    ['#D9E5FA', '#3A6BCC'], // sky
    ['#F1D6E8', '#C73E89'], // berry
    ['#E4D9F0', '#7C4DC4'], // lilac
    ['#FFD9CF', '#E84720'], // tomato
    ['#F5E4C8', '#A47030'], // cinnamon
  ];
  const [bg, fg] = palettes[seed % palettes.length];
  return (
    <div style={{
      width: size, height: size, position: 'relative',
      borderRadius: 18,
      background: bg,
      display: 'flex', alignItems: 'center', justifyContent: 'center',
      overflow: 'hidden',
      flex: '0 0 ' + size + 'px',
    }}>
      <svg viewBox="0 0 60 60" style={{ position: 'absolute', inset: 0, width: '100%', height: '100%' }}>
        <circle cx={45} cy={12} r={18} fill={fg} opacity="0.18"/>
        <circle cx={10} cy={50} r={14} fill={fg} opacity="0.13"/>
      </svg>
      <span style={{ position: 'relative', fontSize: size * 0.4, lineHeight: 1 }}>{emoji}</span>
    </div>
  );
}

// Bigger square cover with same paletted look
function GroupCover({ seed = 0, height = 100, emoji }) {
  const palettes = [
    ['#FFE2D2', '#FF5A36'],
    ['#FFF1C8', '#F6C145'],
    ['#DEF1E4', '#2D9A6E'],
    ['#DDE7F8', '#3A6BCC'],
    ['#F4DBE9', '#C73E89'],
    ['#E8DEF2', '#7C4DC4'],
  ];
  const [bg, fg] = palettes[seed % palettes.length];
  return (
    <div style={{
      height, width: '100%', position: 'relative',
      borderRadius: 'var(--r-lg)',
      background: bg,
      overflow: 'hidden',
      display: 'flex', alignItems: 'center', justifyContent: 'center',
    }}>
      <svg viewBox="0 0 200 100" preserveAspectRatio="xMidYMid slice" style={{ position: 'absolute', inset: 0, width: '100%', height: '100%' }}>
        <circle cx="160" cy="20" r="36" fill={fg} opacity="0.22"/>
        <circle cx="30" cy="80" r="32" fill={fg} opacity="0.18"/>
        <path d="M0 90 Q50 70 100 90 T200 90 L200 100 L0 100 Z" fill={fg} opacity="0.12"/>
      </svg>
      <span style={{ position: 'relative', fontSize: height * 0.45, lineHeight: 1 }}>{emoji}</span>
    </div>
  );
}

// Sketchy decorative svg — "scribble" handwritten underline
function Scribble({ color = 'var(--p-primary)', width = 80 }) {
  return (
    <svg width={width} height="10" viewBox="0 0 80 10" fill="none">
      <path d="M2 6 Q15 1 30 6 T 60 6 T 78 5" stroke={color} strokeWidth="2.4" strokeLinecap="round" fill="none"/>
    </svg>
  );
}

// Decorative dots pattern (for hero card backgrounds)
function DotsBg({ color = 'var(--p-primary)' }) {
  return (
    <svg style={{ position: 'absolute', inset: 0, width: '100%', height: '100%', opacity: 0.08 }}>
      <defs>
        <pattern id="dotsbg" width="14" height="14" patternUnits="userSpaceOnUse">
          <circle cx="2" cy="2" r="1.4" fill={color}/>
        </pattern>
      </defs>
      <rect width="100%" height="100%" fill="url(#dotsbg)"/>
    </svg>
  );
}

// Stylized map illustration for pinboard hero
function MapArt({ height = 320, pins = [] }) {
  return (
    <div style={{ position: 'relative', height, width: '100%', borderRadius: 'var(--r-lg)', overflow: 'hidden', background: '#EFE2C9' }}>
      <svg viewBox="0 0 360 320" preserveAspectRatio="xMidYMid slice" style={{ position: 'absolute', inset: 0, width: '100%', height: '100%' }}>
        {/* land tint */}
        <rect width="360" height="320" fill="#F0E2C5"/>
        {/* parks */}
        <path d="M30 30 q40 -10 70 10 t60 -5 t60 10 t90 30 v50 q-40 20 -90 10 t-80 -5 t-70 5 t-40 -10 z" fill="#D6E8C2" opacity="0.85"/>
        <circle cx="290" cy="120" r="42" fill="#D6E8C2"/>
        {/* river */}
        <path d="M0 200 Q90 195 150 205 T 260 215 T 360 210 L360 232 L0 232 Z" fill="#B9D8E8"/>
        {/* roads */}
        <g stroke="#E8D7B0" strokeWidth="14" fill="none" strokeLinecap="round">
          <path d="M-10 100 Q120 110 240 95 T 380 100"/>
          <path d="M70 -10 L 110 340"/>
          <path d="M220 -10 Q230 160 280 230 L 290 340"/>
          <path d="M-10 270 L 380 280"/>
        </g>
        <g stroke="#FFFFFF" strokeWidth="2.5" strokeDasharray="6 8" fill="none" strokeLinecap="round" opacity="0.7">
          <path d="M-10 100 Q120 110 240 95 T 380 100"/>
          <path d="M70 -10 L 110 340"/>
          <path d="M-10 270 L 380 280"/>
        </g>
        {/* tiny block details */}
        <g fill="#E0CFA6" opacity="0.65">
          <rect x="20" y="40" width="34" height="22" rx="3"/>
          <rect x="140" y="40" width="40" height="20" rx="3"/>
          <rect x="200" y="140" width="50" height="34" rx="3"/>
          <rect x="40" y="240" width="46" height="20" rx="3"/>
          <rect x="240" y="40" width="46" height="20" rx="3"/>
        </g>
      </svg>
      {pins.map((p, i) => (
        <MapPin key={i} x={p.x} y={p.y} n={p.n} top={p.top} votes={p.votes}/>
      ))}
    </div>
  );
}

function MapPin({ x, y, n, top, votes }) {
  return (
    <div style={{
      position: 'absolute', left: x, top: y, transform: 'translate(-50%, -100%)',
      pointerEvents: 'none',
    }}>
      <div style={{
        background: top ? 'var(--p-primary)' : 'var(--p-surface)',
        color:      top ? 'var(--p-primary-fg)' : 'var(--p-ink)',
        border:     top ? 'none' : '1.5px solid var(--p-line)',
        boxShadow:  top ? 'var(--p-shadow-pop)' : 'var(--p-shadow-1)',
        padding: '5px 10px', borderRadius: 'var(--r-pill)',
        fontWeight: 700, fontSize: 12,
        display: 'inline-flex', alignItems: 'center', gap: 6, whiteSpace: 'nowrap',
        fontVariantNumeric: 'tabular-nums',
      }}>
        <span>{top ? '★' : '#' + n}</span>
        {top ? <span>1위</span> : null}
        <span style={{ opacity: 0.85 }}>▲{votes}</span>
      </div>
      {/* stem */}
      <div style={{
        width: 0, height: 0,
        margin: '0 auto',
        borderLeft: '5px solid transparent',
        borderRight: '5px solid transparent',
        borderTop: top ? '8px solid var(--p-primary)' : '8px solid var(--p-surface)',
        filter: top ? 'none' : 'drop-shadow(0 1px 0 var(--p-line))',
      }}/>
    </div>
  );
}

// Small inline illustration of a wine bar / pasta / etc. (emoji cards)
function PlaceVisual({ emoji = '📍', seed = 0, height = 84, width = '100%' }) {
  const palettes = [
    ['#FFE0CC', '#FF5A36'],
    ['#FFF1C8', '#F6C145'],
    ['#DEF1E4', '#2D9A6E'],
    ['#DDE7F8', '#3A6BCC'],
    ['#F4DBE9', '#C73E89'],
  ];
  const [bg, fg] = palettes[seed % palettes.length];
  return (
    <div style={{ height, width, borderRadius: 'var(--r-md)', background: bg, position: 'relative', overflow: 'hidden', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
      <svg viewBox="0 0 100 80" preserveAspectRatio="xMidYMid slice" style={{ position: 'absolute', inset: 0, width: '100%', height: '100%' }}>
        <circle cx="80" cy="14" r="20" fill={fg} opacity="0.22"/>
        <circle cx="14" cy="62" r="16" fill={fg} opacity="0.15"/>
      </svg>
      <span style={{ position: 'relative', fontSize: typeof height === 'number' ? height * 0.42 : 36 }}>{emoji}</span>
    </div>
  );
}

// Sketchy ribbon / ornament
function Ribbon({ children, tone = 'primary', rotate = -2 }) {
  return (
    <span style={{
      display: 'inline-block', padding: '4px 12px', borderRadius: 6,
      background: tone === 'primary' ? 'var(--p-primary)' : tone === 'accent' ? 'var(--p-accent)' : 'var(--p-ink)',
      color: tone === 'accent' ? 'var(--p-ink)' : '#fff',
      fontWeight: 700, fontSize: 12, transform: `rotate(${rotate}deg)`,
    }}>{children}</span>
  );
}

Object.assign(window, { GroupBlob, GroupCover, Scribble, DotsBg, MapArt, MapPin, PlaceVisual, Ribbon });
