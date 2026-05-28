// 콕이 (Koki) mascot — renders the official illustration as <img>.
// PNGs are pre-cropped from the brand sheet (uploads/pasted-...png)
// with backgrounds alpha-keyed out, so they sit cleanly on any color.
//
// Aspect ratios are baked into the source crops — we constrain by height
// and let width auto so the chick keeps its proportions.

const KOKI_SRC = {
  // Big peck pose with pin + "콕!" speech bubble — used for splash, confirmed
  peck:     'ui/koki/hero.png',
  hero:     'ui/koki/hero.png',

  // 7 moods from the brand sheet
  happy:    'ui/koki/happy.png',
  excited:  'ui/koki/excited.png',
  thinking: 'ui/koki/thinking.png',
  sleepy:   'ui/koki/sleepy.png',
  sleeping: 'ui/koki/sleeping.png',
  shy:      'ui/koki/shy.png',
  party:    'ui/koki/party.png',

  // Aliases for older mood names that the screens still pass.
  sad:      'ui/koki/shy.png',    // eyes-closed bashful pose reads as "아쉽다"
  default:  'ui/koki/happy.png',
};

// Native aspect ratio per source crop (w/h). Knowing this lets us
// compute width when only `size` (height in px) is given without
// loading the image first.
const KOKI_RATIO = {
  'ui/koki/hero.png':     410/340,
  'ui/koki/happy.png':    180/130,
  'ui/koki/excited.png':  180/130,
  'ui/koki/thinking.png': 180/135,
  'ui/koki/sleepy.png':   180/130,
  'ui/koki/sleeping.png': 195/160,
  'ui/koki/shy.png':      175/145,
  'ui/koki/party.png':    195/165,
};

function Pincock({ mood = 'happy', size = 100 }) {
  const src = KOKI_SRC[mood] || KOKI_SRC.default;
  const ratio = KOKI_RATIO[src] || 1;
  return (
    <img
      src={src}
      alt={`콕이 ${mood}`}
      className="pincock-img"
      draggable={false}
      style={{
        height: size,
        width: Math.round(size * ratio),
        display: 'inline-block',
        flexShrink: 0,
        userSelect: 'none',
        pointerEvents: 'none',
      }}
    />
  );
}

// Wordmark — 콕이 + 핀콕 horizontal
function PincockWordmark({ size = 36, color = 'var(--p-ink)' }) {
  return (
    <div style={{ display: 'inline-flex', alignItems: 'center', gap: 8, lineHeight: 1 }}>
      <Pincock mood="happy" size={size * 1.4}/>
      <span style={{
        fontFamily: 'Pretendard, sans-serif',
        fontWeight: 900, fontSize: size,
        color, letterSpacing: '-0.04em',
      }}>핀콕</span>
    </div>
  );
}

// Back-compat aliases — old code may still import these
const Morog = Pincock;
const MorogWordmark = PincockWordmark;

Object.assign(window, { Pincock, PincockWordmark, Morog, MorogWordmark, KOKI_SRC });
