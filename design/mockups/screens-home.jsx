// Pin UI · Home (group list) — 2 variations

const GROUPS_UI = [
  { name: '대학 친구들', emoji: '🍻', seed: 0, members: 6, next: { date: '5/24', day: '土', time: '19:00', label: '홍대' }, status: '진행중', badge: 2 },
  { name: '주말 등산',  emoji: '🥾', seed: 2, members: 4, next: { date: '5/26', day: '日', time: '06:30', label: '북한산' }, status: '확정', badge: 0 },
  { name: '독서모임',   emoji: '📚', seed: 5, members: 5, next: null, status: '대기중', badge: 0 },
  { name: '회사 점심',  emoji: '🥗', seed: 3, members: 8, next: { date: '내일', day: '', time: '12:30', label: '강남' }, status: '진행중', badge: 1 },
  { name: '가족',       emoji: '🏡', seed: 4, members: 5, next: null, status: '대기중', badge: 0 },
];

// ─── HOME A — hero "next session" + group list ───────────────
function UIHomeA({ theme = 'light' }) {
  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>
      <ScreenBody pad={20}>
        {/* greeting */}
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '8px 0 4px', gap: 12 }}>
          <div style={{ flex: 1, minWidth: 0 }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 6, marginBottom: 4 }}>
              <Pincock mood="happy" size={22}/>
              <small style={{ color: 'var(--p-primary)', fontWeight: 800, letterSpacing: '0.06em' }}>핀콕 · HEY 지우</small>
            </div>
            <h1 style={{ marginTop: 4, fontSize: 24 }}>오늘은 어디서 모일까요?</h1>
          </div>
          <div className="row" style={{ gap: 4, flexShrink: 0 }}>
            <Btn variant="ghost" icon>{Ic.search}</Btn>
            <Btn variant="ghost" icon style={{ position: 'relative' }}>
              {Ic.bell}
              <span style={{ position: 'absolute', top: 8, right: 8, width: 8, height: 8, borderRadius: 999, background: 'var(--p-primary)' }} />
            </Btn>
          </div>
        </div>

        {/* hero next-session card */}
        <Card tone="warm" style={{ marginTop: 18, position: 'relative', overflow: 'hidden', padding: 0 }}>
          <DotsBg color="var(--p-primary)"/>
          <div style={{ position: 'relative', padding: 22 }}>
            <div className="row" style={{ justifyContent: 'space-between', alignItems: 'flex-start' }}>
              <div>
                <small className="hand" style={{ fontSize: 20, color: 'var(--p-primary)', lineHeight: 1 }}>다음 약속</small>
                <h2 style={{ marginTop: 6 }}>홍대 모임 🍻</h2>
                <small className="muted">대학 친구들 · 5/24 (토) 19:00</small>
              </div>
              <Chip tone="solid">D-2</Chip>
            </div>

            <div className="row" style={{ marginTop: 16, justifyContent: 'space-between' }}>
              <AvStack names={['지','민','혜','도','경']} extra={1}/>
              <small className="muted">5/6 확정</small>
            </div>

            <div className="row" style={{ marginTop: 16, gap: 8 }}>
              <Btn variant="primary" style={{ flex: 1 }}>{Ic.pin}&nbsp;&nbsp;모로그 핀보드 열기</Btn>
              <Btn variant="outline" icon>{Ic.share}</Btn>
            </div>
          </div>
        </Card>

        {/* group section */}
        <div className="row" style={{ justifyContent: 'space-between', alignItems: 'baseline', marginTop: 28 }}>
          <h2>내 그룹 <small className="muted num" style={{ fontWeight: 700 }}>5</small></h2>
          <Btn variant="ghost" size="sm">전체 보기 ›</Btn>
        </div>

        <div className="col" style={{ gap: 12, marginTop: 12 }}>
          {GROUPS_UI.map((g, i) => (
            <Card key={i} flat style={{ display: 'flex', gap: 14, alignItems: 'center', padding: 14 }}>
              <GroupBlob seed={g.seed} emoji={g.emoji} size={52}/>
              <div style={{ flex: 1, minWidth: 0 }}>
                <div className="row" style={{ justifyContent: 'space-between', gap: 8 }}>
                  <h3 style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', minWidth: 0 }}>{g.name}</h3>
                  {g.badge > 0 && <Chip tone="primary">{g.badge}</Chip>}
                </div>
                <div className="row" style={{ marginTop: 6, gap: 4, flexWrap: 'wrap' }}>
                  <small className="muted">{g.members}명</small>
                  {g.next ? (
                    <>
                      <small className="muted dot">{g.next.date} {g.next.time}</small>
                      <small className="muted dot">{g.next.label}</small>
                    </>
                  ) : (
                    <small className="dim dot">대기중</small>
                  )}
                </div>
              </div>
            </Card>
          ))}

          {/* new group */}
          <button style={{
            background: 'transparent', border: '1.5px dashed var(--p-line-2)',
            borderRadius: 'var(--r-lg)', padding: '16px',
            color: 'var(--p-ink-2)', fontWeight: 700, fontSize: 14,
            display: 'flex', gap: 8, alignItems: 'center', justifyContent: 'center',
          }}>
            {Ic.plus} 새 그룹 / 초대 링크로 합류
          </button>
        </div>
      </ScreenBody>
      <TabBar active="home"/>
    </Screen>
  );
}

// ─── HOME B — compact warm bento ──────────────────────────────
function UIHomeB({ theme = 'light' }) {
  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>
      <ScreenBody pad={20}>
        <div className="row" style={{ justifyContent: 'space-between', padding: '6px 0 0' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <Pincock mood="happy" size={32}/>
            <h1 style={{ fontSize: 32, letterSpacing: '-0.03em' }}>핀콕</h1>
          </div>
          <Av name="지우"/>
        </div>

        {/* compact next-up strip */}
        <Card tone="warm" style={{ marginTop: 18, padding: '14px 16px', display: 'flex', gap: 14, alignItems: 'center' }}>
          <div style={{
            width: 56, height: 56, borderRadius: 'var(--r-md)',
            background: 'var(--p-primary)', color: 'var(--p-primary-fg)',
            display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center',
          }}>
            <small style={{ color: '#fff', fontWeight: 700, fontSize: 10, letterSpacing: 1 }}>5월</small>
            <h2 style={{ color: '#fff', fontSize: 22 }}>24</h2>
          </div>
          <div style={{ flex: 1, minWidth: 0 }}>
            <small className="muted">대학 친구들 · D-2</small>
            <h3 style={{ marginTop: 2 }}>홍대 모임 🍻</h3>
            <small className="muted">19:00 · 5/6 확정 · 장소 정하는 중</small>
          </div>
          <Btn variant="primary" icon style={{ width: 44, height: 44 }}>{Ic.chev}</Btn>
        </Card>

        {/* search */}
        <div style={{ marginTop: 18, position: 'relative' }}>
          <span style={{ position: 'absolute', left: 14, top: 12, color: 'var(--p-ink-3)', display: 'flex' }}>{Ic.search}</span>
          <input
            placeholder="그룹·세션 검색"
            readOnly
            style={{
              width: '100%', height: 44, padding: '0 16px 0 42px',
              borderRadius: 'var(--r-pill)', border: '1px solid var(--p-line)',
              background: 'var(--p-surface)', color: 'var(--p-ink-2)',
              fontFamily: 'inherit', fontSize: 14, outline: 'none',
            }}
          />
        </div>

        {/* group bento (2-col mixed sizes) */}
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12, marginTop: 18 }}>
          {GROUPS_UI.map((g, i) => (
            <Card key={i} flat style={{ padding: 14, position: 'relative', minHeight: 132 }}>
              {g.badge > 0 && (
                <span style={{
                  position: 'absolute', top: 10, right: 10,
                  background: 'var(--p-primary)', color: 'var(--p-primary-fg)',
                  fontSize: 11, fontWeight: 800,
                  width: 22, height: 22, borderRadius: 999, display: 'flex', alignItems: 'center', justifyContent: 'center',
                  boxShadow: 'var(--p-shadow-pop)',
                }}>{g.badge}</span>
              )}
              <GroupBlob seed={g.seed} emoji={g.emoji} size={44}/>
              <h3 style={{ marginTop: 10 }}>{g.name}</h3>
              <small className="muted" style={{ display: 'block' }}>{g.members}명</small>
              <small className="dim" style={{ display: 'block', marginTop: 2 }}>
                {g.next ? `${g.next.date} ${g.next.time}` : '대기중'}
              </small>
            </Card>
          ))}
          <button style={{
            background: 'transparent', border: '1.5px dashed var(--p-line-2)',
            borderRadius: 'var(--r-lg)', minHeight: 132,
            color: 'var(--p-ink-2)', fontWeight: 700, fontSize: 13,
            display: 'flex', flexDirection: 'column', gap: 4, alignItems: 'center', justifyContent: 'center',
          }}>
            <span style={{ display: 'flex' }}>{Ic.plus}</span>
            새 그룹
          </button>
        </div>
      </ScreenBody>
      <TabBar active="home"/>
    </Screen>
  );
}

Object.assign(window, { UIHomeA, UIHomeB, GROUPS_UI });
