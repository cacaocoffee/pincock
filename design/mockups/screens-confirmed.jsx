// Pin UI · Place confirmed — 2 variations

// ─── CONFIRMED A — Celebration hero (with Morog mascot) ─────
function UIConfirmedA({ theme = 'light' }) {
  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>
      <TopBar back action={<Btn variant="ghost" icon>{Ic.share}</Btn>}/>

      <ScreenBody pad={20} padBottom={140}>
        {/* hero card with mascot */}
        <Card tone="warm" style={{ position: 'relative', overflow: 'hidden', padding: 0, marginTop: 4 }}>
          <DotsBg/>
          <div style={{ position: 'relative', padding: '28px 22px 24px', textAlign: 'center' }}>
            {/* Morog celebrating */}
            <div style={{ position: 'relative', display: 'inline-block', margin: '0 auto' }}>
              <Pincock mood="party" size={140}/>
              {/* confetti accents */}
              <span style={{ position: 'absolute', top: -8, right: -28, color: 'var(--p-accent)', fontSize: 24 }}>✦</span>
              <span style={{ position: 'absolute', bottom: 8, left: -30, color: 'var(--p-primary)', fontSize: 18 }}>✦</span>
              <span style={{ position: 'absolute', top: 18, left: -22, fontSize: 18 }}>🎉</span>
            </div>
            <small className="hand" style={{ fontSize: 22, color: 'var(--p-primary)', display: 'block', marginTop: 8 }}>약속이 정해졌어요!</small>
            <h1 style={{ marginTop: 6 }}>5/24 (土) 19:00</h1>
            <small className="muted" style={{ display: 'block', marginTop: 6 }}>대학 친구들 · 6명 중 5명 참여</small>

            <div className="row" style={{ marginTop: 18, justifyContent: 'center' }}>
              <AvStack names={['지','민','혜','도','경']} extra={0}/>
            </div>
          </div>
        </Card>

        {/* place card */}
        <Card style={{ marginTop: 14, padding: 0, overflow: 'hidden' }}>
          <div style={{ position: 'relative' }}>
            <PlaceVisual emoji="🍷" seed={0} height={140}/>
            <div style={{ position: 'absolute', left: 16, bottom: 14, display: 'flex', alignItems: 'center', gap: 8 }}>
              <span style={{
                background: 'var(--p-surface)', color: 'var(--p-ink)',
                padding: '4px 10px', borderRadius: 999, fontSize: 11, fontWeight: 800,
              }}>{Ic.star}&nbsp;4.6</span>
              <Chip>10분</Chip>
            </div>
          </div>
          <div style={{ padding: 18 }}>
            <h2>연남동 와인바</h2>
            <small className="muted">서울 마포구 연남로 · 🍷 와인바</small>

            <div className="row" style={{ marginTop: 14, gap: 6, flexWrap: 'wrap' }}>
              <Chip>{Ic.map} 길찾기</Chip>
              <Chip>📞 전화</Chip>
              <Chip>🪑 예약</Chip>
              <Chip>📋 메뉴</Chip>
            </div>
          </div>
        </Card>

        {/* CTA */}
        <Btn variant="primary" block style={{ marginTop: 20, height: 52, fontSize: 16 }}>
          {Ic.share}&nbsp;&nbsp;단톡방에 핀콕 카드 보내기
        </Btn>
        <div className="row" style={{ marginTop: 12, gap: 10 }}>
          <Btn variant="outline" style={{ flex: 1 }}>{Ic.cal} 캘린더</Btn>
          <Btn variant="outline" style={{ flex: 1 }}>{Ic.link} 링크 복사</Btn>
        </div>
      </ScreenBody>

      <TabBar active="pin"/>
    </Screen>
  );
}

// ─── CONFIRMED B — Itinerary checklist ───────────────────────
function UIConfirmedB({ theme = 'light' }) {
  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>
      <TopBar back title="확정 완료" action={<Btn variant="ghost" icon>{Ic.share}</Btn>}/>

      <ScreenBody pad={20} padBottom={120}>
        {/* date bar */}
        <Card tone="soft" style={{ padding: 18, display: 'flex', gap: 14, alignItems: 'center' }}>
          <div style={{
            width: 72, height: 72, borderRadius: 'var(--r-md)',
            background: 'var(--p-primary)', color: 'var(--p-primary-fg)',
            display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center',
            boxShadow: 'var(--p-shadow-pop)',
          }}>
            <small style={{ color: '#fff', fontWeight: 800, fontSize: 11, letterSpacing: 1 }}>MAY · SAT</small>
            <h1 style={{ color: '#fff', fontSize: 36, marginTop: -2 }}>24</h1>
          </div>
          <div style={{ flex: 1 }}>
            <h2>홍대 모임 🍻</h2>
            <small className="muted">대학 친구들 · D-2 · 19:00</small>
            <div className="row" style={{ marginTop: 8 }}>
              <AvStack names={['지','민','혜','도','경']} size="sm" extra={1}/>
              <small className="muted" style={{ marginLeft: 6 }}>5/6</small>
            </div>
          </div>
        </Card>

        {/* itinerary */}
        <div style={{ marginTop: 22, position: 'relative' }}>
          <small style={{ color: 'var(--p-primary)', fontWeight: 800, letterSpacing: '0.06em', textTransform: 'uppercase', fontSize: 11 }}>ITINERARY</small>
          <h2 style={{ marginTop: 4 }}>그날의 흐름</h2>

          {/* steps */}
          <div style={{ marginTop: 16, position: 'relative', paddingLeft: 30 }}>
            {/* timeline rail */}
            <div style={{ position: 'absolute', left: 11, top: 8, bottom: 8, width: 2, background: 'var(--p-line)' }}/>

            {[
              { time: '18:30', title: '홍대입구역 9번 출구 집합', sub: '경민이 늦을 수도 있음', done: true },
              { time: '19:00', title: '연남동 와인바 도착', sub: '🍷 1차 · 6명 예약', primary: true },
              { time: '21:00', title: '2차는 그때 정해요', sub: 'maybe 이자카야?', muted: true },
            ].map((s, i, arr) => (
              <div key={i} style={{ position: 'relative', paddingBottom: i === arr.length - 1 ? 0 : 22 }}>
                <span style={{
                  position: 'absolute', left: -30, top: 4,
                  width: 24, height: 24, borderRadius: 999,
                  background: s.primary ? 'var(--p-primary)' : s.done ? 'var(--p-success)' : 'var(--p-surface)',
                  color: s.primary || s.done ? '#fff' : 'var(--p-ink-3)',
                  border: s.primary || s.done ? 'none' : '2px solid var(--p-line-2)',
                  display: 'flex', alignItems: 'center', justifyContent: 'center',
                  fontSize: 12, fontWeight: 800,
                  boxShadow: s.primary ? 'var(--p-shadow-pop)' : 'none',
                }}>{s.done ? '✓' : s.primary ? '◆' : i + 1}</span>
                <div className="row" style={{ alignItems: 'baseline', gap: 6 }}>
                  <small className="num" style={{ color: s.primary ? 'var(--p-primary)' : 'var(--p-ink-2)', fontWeight: 800 }}>{s.time}</small>
                  {s.primary && <Chip tone="primary" style={{ height: 22 }}>장소 확정</Chip>}
                </div>
                <h3 style={{ marginTop: 4, color: s.muted ? 'var(--p-ink-2)' : 'var(--p-ink)' }}>{s.title}</h3>
                <small className="muted" style={{ display: 'block', marginTop: 2 }}>{s.sub}</small>
              </div>
            ))}
          </div>
        </div>

        {/* main place card */}
        <Card style={{ marginTop: 16, padding: 14, display: 'flex', gap: 12 }}>
          <PlaceVisual emoji="🍷" seed={0} height={64} width={64}/>
          <div style={{ flex: 1, minWidth: 0 }}>
            <h3>연남동 와인바</h3>
            <small className="muted">서울 마포구 연남로 · ★ 4.6</small>
            <div className="row" style={{ marginTop: 8, gap: 6 }}>
              <Chip size="sm">{Ic.map} 길찾기</Chip>
              <Chip size="sm">📞</Chip>
              <Chip size="sm">🪑 예약</Chip>
            </div>
          </div>
        </Card>

        {/* share row */}
        <div className="row" style={{ marginTop: 20, gap: 8 }}>
          <Btn variant="primary" style={{ flex: 1 }}>{Ic.share}&nbsp;공유</Btn>
          <Btn variant="outline" style={{ flex: 1 }}>{Ic.cal}&nbsp;캘린더</Btn>
        </div>
      </ScreenBody>

      <TabBar active="pin"/>
    </Screen>
  );
}

Object.assign(window, { UIConfirmedA, UIConfirmedB });
