// Pin UI · Memory detail — 2 variations

// ─── MEMORY A — Story hero ───────────────────────────────────
function UIMemoryA({ theme = 'light' }) {
  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>
      <TopBar
        back
        action={<>
          <Btn variant="ghost" icon>{Ic.heart}</Btn>
          <Btn variant="ghost" icon>{Ic.share}</Btn>
        </>}
      />

      <ScreenBody pad={0} padBottom={40}>
        {/* hero visual */}
        <div style={{ padding: '0 20px' }}>
          <div style={{ position: 'relative' }}>
            <PlaceVisual emoji="🍷" seed={0} height={220}/>
            <span style={{
              position: 'absolute', top: 14, left: 14,
              background: 'var(--p-surface)', color: 'var(--p-ink)',
              padding: '6px 12px', borderRadius: 999, fontSize: 12, fontWeight: 800,
            }}>5월 24일 · 토</span>
            <span style={{
              position: 'absolute', bottom: 14, right: 14,
              background: 'rgba(34,26,20,0.55)', color: '#fff',
              padding: '6px 12px', borderRadius: 999, fontSize: 12, fontWeight: 700,
            }}>📷 12장</span>
          </div>
        </div>

        {/* title block */}
        <div style={{ padding: '20px 24px 0' }}>
          <small className="hand" style={{ fontSize: 20, color: 'var(--p-primary)', lineHeight: 1 }}>꽂힌 추억</small>
          <h1 style={{ marginTop: 6 }}>연남동 와인바</h1>
          <small className="muted" style={{ display: 'block', marginTop: 6 }}>
            대학 친구들 · 19:00 – 23:30 · 6명
          </small>

          <div className="row" style={{ marginTop: 12, gap: 6, flexWrap: 'wrap' }}>
            <Chip tone="accent">{Ic.star} 4.8</Chip>
            <Chip>🍷 와인바</Chip>
            <Chip>🌃 분위기</Chip>
            <Chip>♿ 단체석</Chip>
          </div>
        </div>

        {/* note card */}
        <div style={{ padding: '20px 20px 0' }}>
          <Card tone="warm" style={{ padding: 18, position: 'relative' }}>
            <span style={{
              position: 'absolute', top: -8, left: 14,
              background: 'var(--p-accent)', color: 'var(--p-ink)',
              fontSize: 10, fontWeight: 800, letterSpacing: '0.06em',
              padding: '3px 10px', borderRadius: 999,
            }}>NOTE</span>
            <p className="hand" style={{ margin: 0, fontSize: 20, lineHeight: 1.4, color: 'var(--p-ink)' }}>
              "와인 시키고 한참 수다떨다가 시간 가는 줄도 몰랐어. 단체석 다음에도 여기로 ✦"
            </p>
            <small className="muted" style={{ marginTop: 10, display: 'block' }}>— 지우</small>
          </Card>
        </div>

        {/* check-ins */}
        <div style={{ padding: '24px 20px 0' }}>
          <h3>체크인 기록</h3>
          <div className="col" style={{ marginTop: 12, gap: 14, paddingLeft: 4 }}>
            {[
              { n: '지우', t: '19:02', msg: '도착!' },
              { n: '민지', t: '19:08', msg: '지하철 내림 🚇' },
              { n: '혜린', t: '19:14', msg: '주차 중 🅿️' },
              { n: '도현', t: '19:22', msg: '미안 5분만 더!' },
            ].map((c, i) => (
              <div key={i} className="row" style={{ alignItems: 'flex-start', gap: 12 }}>
                <Av name={c.n}/>
                <div style={{ flex: 1 }}>
                  <div className="row" style={{ justifyContent: 'space-between' }}>
                    <h3 style={{ fontSize: 14 }}>{c.n}</h3>
                    <small className="muted num">{c.t}</small>
                  </div>
                  <small style={{ display: 'block', marginTop: 2 }}>{c.msg}</small>
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* photos */}
        <div style={{ padding: '24px 20px 0' }}>
          <div className="row" style={{ justifyContent: 'space-between' }}>
            <h3>사진 12</h3>
            <Btn variant="ghost" size="sm">모두 보기 ›</Btn>
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 6, marginTop: 12 }}>
            {[0,1,2,1,0,2,1,2,0].map((s, i) => (
              <PlaceVisual key={i} emoji={['🍷','🍝','👥','🌃','🥂','🍽','😄','🍰','🎉'][i]} seed={s} height={100}/>
            ))}
          </div>
        </div>
      </ScreenBody>
    </Screen>
  );
}

Object.assign(window, { UIMemoryA });
