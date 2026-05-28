// Pin UI · primitives + iconography

// ─── theming hook ───────────────────────────────────────────────
const ThemeCtx = React.createContext('light');

function Screen({ theme = 'light', children }) {
  return (
    <ThemeCtx.Provider value={theme}>
      <div className="pin-ui" data-theme={theme}>
        {children}
      </div>
    </ThemeCtx.Provider>
  );
}

// ─── icons (24px stroke) ──────────────────────────────────────
const Ic = {
  home:    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><path d="M3 11l9-7 9 7"/><path d="M5 10v10h4v-6h6v6h4V10"/></svg>,
  pin:     <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><path d="M12 22c4-5 7-9 7-13a7 7 0 0 0-14 0c0 4 3 8 7 13z"/><circle cx="12" cy="9" r="2.5"/></svg>,
  pinSolid:<svg viewBox="0 0 24 24" fill="currentColor"><path d="M12 22c4-5 7-9 7-13a7 7 0 0 0-14 0c0 4 3 8 7 13z"/><circle cx="12" cy="9" r="2.4" fill="#fff"/></svg>,
  book:    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><path d="M4 5a2 2 0 0 1 2-2h13v18H6a2 2 0 0 0-2 2z"/><path d="M19 17H6a2 2 0 0 0-2 2"/></svg>,
  user:    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><circle cx="12" cy="8" r="4"/><path d="M4 21c1.5-4.5 5-6.5 8-6.5s6.5 2 8 6.5"/></svg>,
  search:  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><circle cx="11" cy="11" r="6.5"/><path d="M20 20l-4-4"/></svg>,
  bell:    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><path d="M6 17v-6a6 6 0 0 1 12 0v6M5 17h14M10 21a2 2 0 0 0 4 0"/></svg>,
  plus:    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round"><path d="M12 5v14M5 12h14"/></svg>,
  back:    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M15 6l-6 6 6 6"/></svg>,
  chev:    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M9 6l6 6-6 6"/></svg>,
  cal:     <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><rect x="3" y="5" width="18" height="16" rx="3"/><path d="M8 3v4M16 3v4M3 10h18"/></svg>,
  clock:   <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>,
  link:    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><path d="M10 13a4 4 0 0 0 6 0l3-3a4 4 0 0 0-5.6-5.6l-1 1"/><path d="M14 11a4 4 0 0 0-6 0l-3 3a4 4 0 0 0 5.6 5.6l1-1"/></svg>,
  share:   <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><path d="M12 3v13M8 7l4-4 4 4M20 21H4v-7"/></svg>,
  heart:   <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><path d="M12 21s-7-4.5-9-10A5 5 0 0 1 12 7a5 5 0 0 1 9 4c-2 5.5-9 10-9 10z"/></svg>,
  thumbUp: <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><path d="M7 10v11H4V10z"/><path d="M7 10l4-7a2 2 0 0 1 2 2v4h6a2 2 0 0 1 2 2l-2 7a2 2 0 0 1-2 1H7"/></svg>,
  thumbDn: <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><path d="M17 14V3h3v11z"/><path d="M17 14l-4 7a2 2 0 0 1-2-2v-4H5a2 2 0 0 1-2-2l2-7a2 2 0 0 1 2-1h10"/></svg>,
  map:     <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><path d="M3 6l6-2 6 2 6-2v14l-6 2-6-2-6 2z"/><path d="M9 4v16M15 6v16"/></svg>,
  dots:    <svg viewBox="0 0 24 24" fill="currentColor"><circle cx="6" cy="12" r="1.6"/><circle cx="12" cy="12" r="1.6"/><circle cx="18" cy="12" r="1.6"/></svg>,
  x:       <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round"><path d="M6 6l12 12M18 6L6 18"/></svg>,
  check:   <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round"><path d="M5 12l5 5L20 7"/></svg>,
  star:    <svg viewBox="0 0 24 24" fill="currentColor"><path d="M12 2l3 6.5 7 .8-5.2 4.7 1.5 7-6.3-3.7-6.3 3.7 1.5-7L2 9.3l7-.8z"/></svg>,
  arrowUp: <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M12 19V5M5 12l7-7 7 7"/></svg>,
  arrowDn: <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M12 5v14M5 12l7 7 7-7"/></svg>,
  filter:  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round"><path d="M4 6h16M7 12h10M10 18h4"/></svg>,
  fire:    <svg viewBox="0 0 24 24" fill="currentColor"><path d="M12 2c1 3 4 4 4 8a4 4 0 0 1-8 0c0-2 1-3 1-5a4 4 0 0 0 3-3zM6 14a6 6 0 0 0 12 0c0 5-3 8-6 8s-6-3-6-8z"/></svg>,
  sparkle: <svg viewBox="0 0 24 24" fill="currentColor"><path d="M12 2l2 6 6 2-6 2-2 6-2-6-6-2 6-2z"/></svg>,
  pinDrop: <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><path d="M12 22l-1-3-1 3"/><path d="M12 19c4-4 6-7 6-10a6 6 0 1 0-12 0c0 3 2 6 6 10z"/><circle cx="12" cy="9" r="2"/></svg>,
};

// ─── status bar spacer ───────────────────────────────────────
// IOSDevice already paints its own status bar absolutely at top
// (z-index 10) — we just leave 47px of breathing room so our
// content doesn't slide under it.
function StatusBar({ theme = 'light' }) {
  return <div style={{ height: 47, flexShrink: 0 }} aria-hidden="true" />;
}

// ─── top app bar ───────────────────────────────────────────────
function TopBar({ back, title, action, kicker, large, accent }) {
  return (
    <div style={{ padding: large ? '8px 24px 4px' : '4px 20px 8px', flexShrink: 0 }}>
      <div className="row" style={{ justifyContent: 'space-between', minHeight: 40, alignItems: 'center', gap: 8 }}>
        <div className="row" style={{ gap: 8, minWidth: 0, flex: 1 }}>
          {back && (
            <button className="btn btn--ghost btn--icon" style={{ marginLeft: -10, flexShrink: 0 }}>
              {Ic.back}
            </button>
          )}
          {!large && title && (
            <h3 style={{ whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis', minWidth: 0 }}>{title}</h3>
          )}
        </div>
        <div className="row" style={{ gap: 4, flexShrink: 0 }}>{action}</div>
      </div>
      {large && (
        <div style={{ marginTop: 14 }}>
          {kicker && <small style={{ color: accent ? 'var(--p-primary)' : 'var(--p-ink-2)', fontWeight: 700, letterSpacing: '.04em', textTransform: 'uppercase', fontSize: 11 }}>{kicker}</small>}
          {title && <h1 style={{ marginTop: 2 }}>{title}</h1>}
        </div>
      )}
    </div>
  );
}

// ─── tab bar ──────────────────────────────────────────────────
function TabBar({ active = 'home' }) {
  const tabs = [
    { id: 'home',    label: '홈',     icon: Ic.home },
    { id: 'pin',     label: '세션',   icon: Ic.pin },
    { id: 'archive', label: '아카이브', icon: Ic.book },
    { id: 'me',      label: '나',     icon: Ic.user },
  ];
  return (
    <nav className="tabbar">
      {tabs.map(t => {
        const on = t.id === active;
        return (
          <div key={t.id} className={'tab' + (on ? ' tab--on' : '')} style={{ position: 'relative' }}>
            {on && <span className="tab__pill"/>}
            {t.icon}
            <span>{t.label}</span>
          </div>
        );
      })}
    </nav>
  );
}

// ─── avatar helpers ───────────────────────────────────────────
const AVATAR_COLORS = [
  ['#FFD2BE', '#5A2B1B'],
  ['#FFE3A8', '#7A5210'],
  ['#D7F0DE', '#1F5A3A'],
  ['#D9E5FA', '#1F3A6B'],
  ['#F1D6E8', '#5A1F47'],
  ['#E4D9F0', '#3F2871'],
];

function Av({ name = '?', size = 'md', tone }) {
  const initial = (name || '?')[0];
  const i = (name.charCodeAt(0) || 0) % AVATAR_COLORS.length;
  const [bg, fg] = tone || AVATAR_COLORS[i];
  const cls = size === 'lg' ? 'av av--lg' : size === 'sm' ? 'av av--sm' : 'av';
  return <span className={cls} style={{ background: bg, color: fg }}>{initial}</span>;
}

function AvStack({ names = [], size = 'sm', extra = 0 }) {
  return (
    <div className="av-stack">
      {names.map((n, i) => <Av key={i} name={n} size={size}/>)}
      {extra > 0 && (
        <span className={'av' + (size === 'sm' ? ' av--sm' : '')} style={{ background: 'var(--p-line)', color: 'var(--p-ink-2)' }}>+{extra}</span>
      )}
    </div>
  );
}

// ─── chip wrapper ─────────────────────────────────────────────
function Chip({ children, tone = 'default', size = 'md', ...rest }) {
  let cls = 'chip';
  if (tone === 'solid')   cls += ' chip--solid';
  if (tone === 'primary') cls += ' chip--primary';
  if (tone === 'accent')  cls += ' chip--accent';
  if (tone === 'success') cls += ' chip--success';
  if (tone === 'danger')  cls += ' chip--danger';
  if (size === 'lg')      cls += ' chip--lg';
  return <span className={cls} {...rest}>{children}</span>;
}

// ─── button wrapper ──────────────────────────────────────────
function Btn({ children, variant = 'default', size, block, icon, style, ...rest }) {
  let cls = 'btn';
  if (variant === 'primary') cls += ' btn--primary';
  if (variant === 'ghost')   cls += ' btn--ghost';
  if (variant === 'outline') cls += ' btn--outline';
  if (variant === 'soft')    cls += ' btn--soft';
  if (variant === 'ink')     cls += ' btn--ink';
  if (size === 'sm')         cls += ' btn--sm';
  if (icon)                  cls += ' btn--icon';
  if (block)                 cls += ' btn--block';
  return <button className={cls} style={style} {...rest}>{children}</button>;
}

// ─── card ─────────────────────────────────────────────────────
function Card({ tone = 'default', flat, style, children, ...rest }) {
  let cls = 'card';
  if (tone === 'warm')  cls += ' card-warm';
  if (tone === 'soft')  cls += ' card-soft';
  if (flat)             cls += ' card-flat';
  return <div className={cls} style={style} {...rest}>{children}</div>;
}

// ─── scrollable region inside phone ──────────────────────────
// ─── scrollable region inside phone ──────────────────────────
// Lives in the flex column of .pin-ui — sits below StatusBar (47px) and
// any TopBar, fills remaining space, scrolls vertically. Padding controls
// inner content gutter; padBottom adds room so TabBar (absolute, ~96px tall)
// doesn't cover the last items.
function ScreenBody({ children, pad = 20, padBottom = 100 }) {
  return (
    <div style={{
      flex: 1, minHeight: 0,
      overflowY: 'auto', overflowX: 'hidden',
      paddingLeft: pad, paddingRight: pad, paddingBottom: padBottom,
    }}>
      {children}
    </div>
  );
}

Object.assign(window, {
  ThemeCtx, Screen, StatusBar, TopBar, TabBar, Av, AvStack, Chip, Btn, Card, ScreenBody, Ic,
});
