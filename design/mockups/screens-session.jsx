// Pin UI · Session detail / Map pinboard — 2 variations
// A: Map dominant + bottom sheet candidate list (full sheet)
// B: Map peek + scrollable card row with vote affordance prominent

const PLACES_UI = [
  { name: '연남동 와인바', tag: '🍷 와인바',     emoji: '🍷', seed: 0, by: '지우', up: 4, down: 0, comments: 2, note: '단체석 가능, 분위기 GOOD', distance: '5분', x: 130, y: 100 },
  { name: '망원 파스타',   tag: '🍝 이탈리안',   emoji: '🍝', seed: 1, by: '민지', up: 3, down: 1, comments: 1, note: '예약 가능',                 distance: '12분', x: 230, y: 80 },
  { name: '홍대 이자카야', tag: '🍶 이자카야',   emoji: '🍶', seed: 2, by: '혜린', up: 2, down: 2, comments: 0, note: '22시까지',                 distance: '3분',  x: 90,  y: 180 },
  { name: '합정 루프탑',   tag: '🌃 루프탑',     emoji: '🌃', seed: 3, by: '도현', up: 1, down: 3, comments: 1, note: '비 오면 X',                'distance': '15분', x: 280, y: 200 },
];

const MAP_PINS = PLACES_UI.map((p, i) => ({ x: p.x, y: p.y, n: i+1, votes: p.up - p.down, top: i === 0 }));

// ─── SESSION A — map dominant + bottom sheet list ────────────
function UISessionA({ theme = 'light' }) {
  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>
      <TopBar
        back
        title="5월 정기 모임"
        action={<>
          <Btn variant="ghost" icon>{Ic.share}</Btn>
          <Btn variant="ghost" icon>{Ic.dots}</Btn>
        </>}
      />

      {/* status strip */}
      <div style={{ padding: '0 20px 12px' }}>
        <div className="row" style={{ gap: 6, flexWrap: 'wrap' }}>
          <Chip tone="primary">{Ic.cal}&nbsp;5/24 (토) 19:00</Chip>
          <Chip tone="accent">D-2</Chip>
          <Chip>{Ic.user}&nbsp;5/6</Chip>
        </div>
      </div>

      {/* map */}
      <div style={{ padding: '0 16px' }}>
        <MapArt height={300} pins={MAP_PINS}/>
        {/* map control */}
        <div style={{ position: 'absolute', right: 28, top: 160, display: 'flex', flexDirection: 'column', gap: 6 }}>
          <button style={{ background: 'var(--p-surface)', border: 'none', boxShadow: 'var(--p-shadow-1)', width: 36, height: 36, borderRadius: 12, color: 'var(--p-ink)', fontWeight: 800 }}>+</button>
          <button style={{ background: 'var(--p-surface)', border: 'none', boxShadow: 'var(--p-shadow-1)', width: 36, height: 36, borderRadius: 12, color: 'var(--p-ink)', fontWeight: 800 }}>−</button>
        </div>
      </div>

      {/* bottom sheet */}
      <div style={{
        position: 'absolute', left: 0, right: 0, bottom: 0,
        background: 'var(--p-surface)',
        borderTopLeftRadius: 26, borderTopRightRadius: 26,
        boxShadow: '0 -12px 30px rgba(34, 26, 20, 0.10)',
        padding: '14px 0 100px',
        maxHeight: 410,
        overflow: 'hidden',
        zIndex: 10,
      }}>
        <div style={{ width: 40, height: 4, borderRadius: 4, background: 'var(--p-line-2)', margin: '0 auto 10px' }} />

        <div style={{ padding: '0 20px', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <div>
            <h3>장소 후보 4</h3>
            <small className="muted">5/6 투표 완료 · 마감 24h</small>
          </div>
          <div className="row" style={{ gap: 4 }}>
            <Chip tone="solid">{Ic.map}</Chip>
            <Chip>리스트</Chip>
          </div>
        </div>

        {/* candidate cards */}
        <div className="col" style={{ gap: 10, padding: '14px 20px 0', overflowY: 'auto', maxHeight: 240 }}>
          {PLACES_UI.slice(0, 3).map((p, i) => (
            <CandidateRow key={i} p={p} idx={i+1} top={i === 0}/>
          ))}
        </div>
      </div>

      {/* floating actions above tabbar */}
      <div style={{ position: 'absolute', left: 20, right: 20, bottom: 96, zIndex: 20, display: 'flex', gap: 8 }}>
        <Btn variant="ink" style={{ flex: 1 }}>{Ic.plus}&nbsp;&nbsp;장소 제안</Btn>
        <Btn variant="primary" style={{ flex: 1 }}>{Ic.check}&nbsp;&nbsp;확정하기</Btn>
      </div>

      <TabBar active="pin"/>
    </Screen>
  );
}

function CandidateRow({ p, idx, top }) {
  return (
    <div style={{
      display: 'flex', gap: 12, padding: 12,
      background: top ? 'var(--p-primary-tint)' : 'var(--p-surface-warm)',
      border: top ? '1.5px solid var(--p-primary)' : '1px solid var(--p-line)',
      borderRadius: 'var(--r-md)',
      position: 'relative',
    }}>
      <PlaceVisual emoji={p.emoji} seed={p.seed} height={56} width={56}/>
      <div style={{ flex: 1, minWidth: 0 }}>
        <div className="row" style={{ justifyContent: 'space-between' }}>
          <div className="row" style={{ gap: 6 }}>
            <span style={{
              fontSize: 11, fontWeight: 800, color: top ? 'var(--p-primary-fg)' : 'var(--p-ink-2)',
              background: top ? 'var(--p-primary)' : 'var(--p-surface)',
              padding: '2px 7px', borderRadius: 999, lineHeight: 1.2,
            }}>{top ? '★ 1위' : '#' + idx}</span>
            <h3>{p.name}</h3>
          </div>
        </div>
        <small className="muted">{p.tag} · {p.distance} · {p.by} 추천</small>
        <div className="row" style={{ marginTop: 8, gap: 8 }}>
          <span style={{ display: 'inline-flex', alignItems: 'center', gap: 4, color: 'var(--p-success)', fontWeight: 700, fontSize: 13 }}>
            <span style={{ width: 16, height: 16, display: 'flex' }}>{Ic.thumbUp}</span>{p.up}
          </span>
          <span style={{ display: 'inline-flex', alignItems: 'center', gap: 4, color: 'var(--p-ink-3)', fontWeight: 700, fontSize: 13 }}>
            <span style={{ width: 16, height: 16, display: 'flex' }}>{Ic.thumbDn}</span>{p.down}
          </span>
          <small className="dim" style={{ marginLeft: 'auto' }}>💬 {p.comments}</small>
        </div>
      </div>
    </div>
  );
}

// ─── SESSION B — map peek + horizontal candidate cards ───────
function UISessionB({ theme = 'light' }) {
  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>
      <TopBar
        back
        kicker="대학 친구들 · D-2"
        title="5월 정기 모임"
        large
        action={<Btn variant="ghost" icon>{Ic.dots}</Btn>}
      />

      <ScreenBody pad={0} padBottom={110}>
        {/* date & meta */}
        <div style={{ padding: '0 20px 14px' }}>
          <div className="row" style={{ gap: 6, flexWrap: 'wrap' }}>
            <Chip tone="primary">{Ic.cal}&nbsp;5/24 토</Chip>
            <Chip tone="primary">{Ic.clock}&nbsp;19:00</Chip>
            <Chip>👥 5/6 참여</Chip>
          </div>
        </div>

        {/* map preview */}
        <div style={{ padding: '0 16px' }}>
          <div style={{ position: 'relative', borderRadius: 'var(--r-lg)', overflow: 'hidden' }}>
            <MapArt height={180} pins={MAP_PINS}/>
            <button style={{
              position: 'absolute', right: 12, bottom: 12,
              background: 'var(--p-surface)', color: 'var(--p-ink)',
              border: 'none', boxShadow: 'var(--p-shadow-1)',
              padding: '8px 14px', borderRadius: 999, fontWeight: 700, fontSize: 13,
              display: 'inline-flex', alignItems: 'center', gap: 6,
            }}>{Ic.map} 지도 크게 보기</button>
          </div>
        </div>

        {/* section header */}
        <div style={{ padding: '20px 20px 6px', display: 'flex', justifyContent: 'space-between', alignItems: 'baseline' }}>
          <div>
            <h2>장소 후보 <span className="primary num">4</span></h2>
            <small className="muted">투표 마감까지 23시간 47분</small>
          </div>
          <Chip tone="accent">{Ic.fire} 인기 1위</Chip>
        </div>

        {/* vote cards (vertical, vote-emphasis) */}
        <div className="col" style={{ padding: '12px 20px 0', gap: 14 }}>
          {PLACES_UI.map((p, i) => (
            <VoteCard key={i} p={p} idx={i+1} top={i === 0}/>
          ))}
        </div>
      </ScreenBody>

      {/* sticky add + confirm */}
      <div style={{
        position: 'absolute', left: 12, right: 12, bottom: 90, zIndex: 20,
        display: 'flex', gap: 8, padding: 6,
        background: 'var(--p-surface)', borderRadius: 'var(--r-pill)',
        boxShadow: 'var(--p-shadow-2)', border: '1px solid var(--p-line)',
      }}>
        <Btn variant="ghost" style={{ flex: 1 }}>{Ic.plus}&nbsp;URL로 제안</Btn>
        <Btn variant="primary" style={{ flex: 1 }}>장소 확정</Btn>
      </div>

      <TabBar active="pin"/>
    </Screen>
  );
}

function VoteCard({ p, idx, top }) {
  return (
    <Card style={{
      padding: 0, overflow: 'hidden',
      border: top ? '2px solid var(--p-primary)' : '1px solid var(--p-line)',
      boxShadow: top ? 'var(--p-shadow-pop)' : 'var(--p-shadow-1)',
    }}>
      {top && (
        <div style={{
          background: 'var(--p-primary)', color: 'var(--p-primary-fg)',
          padding: '6px 14px', fontSize: 12, fontWeight: 800, letterSpacing: '0.06em',
          display: 'flex', alignItems: 'center', gap: 6,
        }}>{Ic.star}&nbsp;현재 1위 · 표차 1</div>
      )}
      <div style={{ display: 'flex', gap: 14, padding: 16 }}>
        <PlaceVisual emoji={p.emoji} seed={p.seed} height={68} width={68}/>
        <div style={{ flex: 1, minWidth: 0 }}>
          <div className="row" style={{ justifyContent: 'space-between' }}>
            <h3>{p.name}</h3>
            <small className="dim num">#{idx}</small>
          </div>
          <small className="muted">{p.tag} · 도보 {p.distance}</small>
          <div className="row" style={{ marginTop: 6, gap: 6 }}>
            <Av name={p.by} size="sm"/>
            <small className="muted">{p.by} 추천 · "{p.note}"</small>
          </div>
        </div>
      </div>

      <div className="divider"/>

      <div className="row" style={{ padding: '10px 14px', gap: 6 }}>
        <button style={voteBtn(true)}>
          <span style={{ display: 'flex', width: 16, height: 16 }}>{Ic.thumbUp}</span>
          <span>{p.up}</span>
        </button>
        <button style={voteBtn(false)}>
          <span style={{ display: 'flex', width: 16, height: 16 }}>{Ic.thumbDn}</span>
          <span>{p.down}</span>
        </button>
        <button style={{
          marginLeft: 'auto', height: 32, padding: '0 10px',
          background: 'transparent', border: 'none',
          color: 'var(--p-ink-2)', fontSize: 12, fontWeight: 700,
          display: 'inline-flex', alignItems: 'center', gap: 4,
        }}>💬 {p.comments}</button>
        <button style={{
          height: 32, padding: '0 12px',
          background: 'var(--p-primary-tint)', color: 'var(--p-primary)',
          border: 'none', borderRadius: 999, fontSize: 12, fontWeight: 700,
        }}>상세 ›</button>
      </div>
    </Card>
  );
}

function voteBtn(up) {
  return {
    height: 32, padding: '0 12px',
    background: up ? 'var(--p-success-tint)' : 'var(--p-surface-warm)',
    color: up ? 'var(--p-success)' : 'var(--p-ink-2)',
    border: 'none', borderRadius: 999,
    fontSize: 13, fontWeight: 700,
    display: 'inline-flex', alignItems: 'center', gap: 6,
    fontVariantNumeric: 'tabular-nums',
  };
}

Object.assign(window, { UISessionA, UISessionB, CandidateRow, VoteCard, PLACES_UI });
