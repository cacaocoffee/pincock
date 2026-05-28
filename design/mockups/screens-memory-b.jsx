// Pin UI · Memory detail B — Stats-first layout

function UIMemoryB({ theme = 'light' }) {
  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>
      <TopBar back title="5월 24일 (土)" action={<Btn variant="ghost" icon>{Ic.dots}</Btn>}/>

      <ScreenBody pad={20} padBottom={40}>
        {/* place hero */}
        <div className="row" style={{ gap: 14, padding: '6px 0 0', alignItems: 'flex-start' }}>
          <PlaceVisual emoji="🍷" seed={0} height={88} width={88}/>
          <div style={{ flex: 1, minWidth: 0 }}>
            <Chip tone="primary">대학 친구들</Chip>
            <h1 style={{ marginTop: 8 }}>연남동 와인바</h1>
            <small className="muted">19:00 – 23:30 · 4시간 30분</small>
          </div>
        </div>

        {/* stat grid */}
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 10, marginTop: 22 }}>
          {[
            { num: '6', label: '참여', sub: '5 참석 · 1 불참' },
            { num: '12', label: '사진', sub: '+ 4 메모' },
            { num: '4.8', label: '만족도', sub: '★ 평균' },
          ].map((s, i) => (
            <Card key={i} flat style={{ padding: 14, textAlign: 'center' }}>
              <h1 className="num primary" style={{ fontSize: 28 }}>{s.num}</h1>
              <small style={{ fontWeight: 800, color: 'var(--p-ink)', display: 'block', marginTop: 2 }}>{s.label}</small>
              <small className="dim" style={{ display: 'block', marginTop: 2, fontSize: 11 }}>{s.sub}</small>
            </Card>
          ))}
        </div>

        {/* who came */}
        <div style={{ marginTop: 22 }}>
          <div className="row" style={{ justifyContent: 'space-between' }}>
            <h3>함께한 사람</h3>
            <small className="muted num">5/6</small>
          </div>
          <div className="row" style={{ marginTop: 12, gap: 10, flexWrap: 'wrap' }}>
            {['지우', '민지', '혜린', '도현', '경수'].map((n, i) => (
              <div key={i} style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', width: 56 }}>
                <Av name={n}/>
                <small style={{ marginTop: 6, fontSize: 11 }}>{n}</small>
              </div>
            ))}
            <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', width: 56, opacity: 0.5 }}>
              <span className="av" style={{ background: 'var(--p-line)', color: 'var(--p-ink-3)' }}>?</span>
              <small style={{ marginTop: 6, fontSize: 11 }} className="dim">미정</small>
            </div>
          </div>
        </div>

        {/* check-in timeline */}
        <div style={{ marginTop: 26 }}>
          <h3>체크인 타임라인</h3>

          <div style={{ marginTop: 14, position: 'relative', paddingLeft: 70 }}>
            <div style={{ position: 'absolute', left: 56, top: 8, bottom: 8, width: 2, background: 'var(--p-line)' }}/>
            {[
              { t: '19:02', n: '지우', msg: '도착!', emoji: '📍' },
              { t: '19:08', n: '민지', msg: '지하철 내림 🚇' },
              { t: '19:14', n: '혜린', msg: '주차 중 🅿️' },
              { t: '19:22', n: '도현', msg: '미안 5분만 더!' },
              { t: '23:30', n: '—',    msg: '해산 · 다음에 또 봐요', tail: true },
            ].map((c, i, arr) => (
              <div key={i} style={{ position: 'relative', paddingBottom: i === arr.length - 1 ? 0 : 14 }}>
                <small className="num" style={{
                  position: 'absolute', left: -70, top: 4, width: 50, textAlign: 'right',
                  color: 'var(--p-ink-2)', fontWeight: 700,
                }}>{c.t}</small>
                <span style={{
                  position: 'absolute', left: -22, top: 6,
                  width: 14, height: 14, borderRadius: 999,
                  background: c.tail ? 'var(--p-surface)' : 'var(--p-primary)',
                  border: c.tail ? '2px solid var(--p-line-2)' : 'none',
                }}/>
                <div className="row" style={{ alignItems: 'baseline', gap: 6 }}>
                  <h3 style={{ fontSize: 14 }}>{c.n}</h3>
                  {c.emoji && <span style={{ fontSize: 12 }}>{c.emoji}</span>}
                </div>
                <small className="muted" style={{ display: 'block', marginTop: 2 }}>{c.msg}</small>
              </div>
            ))}
          </div>
        </div>

        {/* photo strip */}
        <div style={{ marginTop: 24 }}>
          <div className="row" style={{ justifyContent: 'space-between' }}>
            <h3>사진 12</h3>
            <Btn variant="ghost" size="sm">갤러리 ›</Btn>
          </div>
          <div className="scroll-x" style={{ marginTop: 12 }}>
            <div className="row" style={{ gap: 8 }}>
              {['🍷','🥂','🍝','🌃','🍷','👥','🥂','🍰'].map((e, i) => (
                <div key={i} style={{ flex: '0 0 120px' }}>
                  <PlaceVisual emoji={e} seed={i % 4} height={120}/>
                </div>
              ))}
            </div>
          </div>
        </div>

        {/* place info card */}
        <Card style={{ marginTop: 22, padding: 14 }}>
          <div className="row" style={{ gap: 12 }}>
            <PlaceVisual emoji="🍷" seed={0} height={56} width={56}/>
            <div style={{ flex: 1 }}>
              <h3>연남동 와인바</h3>
              <small className="muted">서울 마포구 연남로 · ★ 4.6</small>
            </div>
          </div>
          <div className="row" style={{ marginTop: 12, gap: 8 }}>
            <Btn variant="outline" size="sm" style={{ flex: 1 }}>{Ic.map} 길찾기</Btn>
            <Btn variant="outline" size="sm" style={{ flex: 1 }}>📞 전화</Btn>
            <Btn variant="outline" size="sm" style={{ flex: 1 }}>↻ 다시 가기</Btn>
          </div>
        </Card>
      </ScreenBody>
    </Screen>
  );
}

Object.assign(window, { UIMemoryB });
