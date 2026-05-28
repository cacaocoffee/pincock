// Pin UI · Date-polling / availability picker — 2 variations
// A: 캘린더 자동 연결 + 히트맵 베스트 데이 추천
// B: 멤버 그리드 (When2meet 식) · 시간대까지

// ─── A — Best Days · 캘린더 연결 + 자동 추천 ───────────────
function UIWhenA({ theme = 'light' }) {
  // 7 candidate days w/ availability counts
  const days = [
    { d: 22, w: 'THU', count: 3, busy: false },
    { d: 23, w: 'FRI', count: 5, busy: false },
    { d: 24, w: 'SAT', count: 6, busy: false, best: true },
    { d: 25, w: 'SUN', count: 4, busy: false },
    { d: 26, w: 'MON', count: 2, busy: true  },
    { d: 27, w: 'TUE', count: 4, busy: false },
    { d: 28, w: 'WED', count: 5, busy: false },
  ];
  const total = 6;

  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>
      <TopBar back action={<Btn variant="ghost" icon>{Ic.dots}</Btn>}/>

      <ScreenBody pad={20} padBottom={120}>
        <small style={{ color: 'var(--p-primary)', fontWeight: 800, fontSize: 11, letterSpacing: '0.08em', textTransform: 'uppercase' }}>STEP 1 · 날짜</small>
        <h1 style={{ marginTop: 6, fontSize: 30 }}>언제 만날까?</h1>
        <small className="muted" style={{ display: 'block', marginTop: 6 }}>대학 친구들 · 5월 정기 모임</small>

        {/* calendar connect card */}
        <Card tone="warm" style={{ marginTop: 18, padding: 16, display: 'flex', gap: 12, alignItems: 'center' }}>
          <div style={{
            width: 42, height: 42, borderRadius: 12,
            background: 'var(--p-primary)', color: 'var(--p-primary-fg)',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
          }}>{Ic.cal}</div>
          <div style={{ flex: 1, minWidth: 0 }}>
            <h3 style={{ fontSize: 14 }}>iOS 캘린더 연결됨</h3>
            <small className="muted">바쁜 시간은 자동으로 빼드려요</small>
          </div>
          <Chip tone="success">{Ic.check} ON</Chip>
        </Card>

        {/* member status */}
        <div className="row" style={{ marginTop: 22, justifyContent: 'space-between', alignItems: 'baseline' }}>
          <h3>응답 현황 <span className="primary num">{total - 1}</span><span className="muted num">/{total}</span></h3>
          <Btn variant="ghost" size="sm">다시 보내기</Btn>
        </div>
        <div className="row" style={{ marginTop: 10, gap: 8, flexWrap: 'wrap' }}>
          {[
            { n: '지우', ok: true },
            { n: '민지', ok: true },
            { n: '혜린', ok: true },
            { n: '도현', ok: true },
            { n: '경수', ok: true },
            { n: '하늘', ok: false },
          ].map((m, i) => (
            <div key={i} style={{ position: 'relative' }}>
              <Av name={m.n}/>
              <span style={{
                position: 'absolute', bottom: -2, right: -2,
                width: 14, height: 14, borderRadius: 999,
                background: m.ok ? 'var(--p-success)' : 'var(--p-line-2)',
                border: '2px solid var(--p-surface)',
                display: 'flex', alignItems: 'center', justifyContent: 'center',
                fontSize: 8, color: '#fff', fontWeight: 800,
              }}>{m.ok ? '✓' : '?'}</span>
            </div>
          ))}
        </div>

        {/* week heatmap */}
        <div className="row" style={{ marginTop: 26, justifyContent: 'space-between', alignItems: 'baseline' }}>
          <h2>이번 주 가능한 날</h2>
          <small className="muted num">5월</small>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(7, 1fr)', gap: 6, marginTop: 12 }}>
          {days.map((day, i) => {
            const ratio = day.count / total;
            const bg = day.busy
              ? 'var(--p-bg-2)'
              : day.best
                ? 'var(--p-primary)'
                : ratio >= 0.7 ? 'var(--p-primary-tint)'
                : ratio >= 0.4 ? 'var(--p-accent-tint)'
                : 'var(--p-surface)';
            const fg = day.best ? 'var(--p-primary-fg)' : day.busy ? 'var(--p-ink-3)' : 'var(--p-ink)';
            const border = day.best ? 'none' : '1px solid var(--p-line)';
            return (
              <div key={i} style={{
                background: bg, color: fg, border,
                borderRadius: 'var(--r-md)', padding: '12px 0 10px',
                textAlign: 'center', position: 'relative',
                boxShadow: day.best ? 'var(--p-shadow-pop)' : 'none',
              }}>
                <small style={{ fontSize: 10, fontWeight: 800, opacity: 0.7 }}>{day.w}</small>
                <h2 className="num" style={{ marginTop: 2, color: 'inherit' }}>{day.d}</h2>
                <small style={{
                  marginTop: 4, display: 'block', fontSize: 11, fontWeight: 700,
                  color: 'inherit', opacity: day.busy ? 0.6 : 1,
                }}>
                  {day.busy ? '바쁨' : `${day.count}/${total}`}
                </small>
                {day.best && (
                  <span style={{
                    position: 'absolute', top: -6, right: -6,
                    background: 'var(--p-accent)', color: 'var(--p-ink)',
                    fontSize: 9, fontWeight: 800, padding: '2px 6px',
                    borderRadius: 999, letterSpacing: '0.04em',
                  }}>BEST</span>
                )}
              </div>
            );
          })}
        </div>

        {/* recommended timeslot */}
        <Card style={{ marginTop: 22, padding: 0, overflow: 'hidden', border: '1.5px solid var(--p-primary)' }}>
          <div style={{ background: 'var(--p-primary)', color: 'var(--p-primary-fg)', padding: '8px 14px', fontSize: 12, fontWeight: 800, letterSpacing: '0.06em', display: 'flex', alignItems: 'center', gap: 6 }}>
            {Ic.sparkle}&nbsp;PIN 추천
          </div>
          <div style={{ padding: 18 }}>
            <h2>5월 24일 (土) · 19:00</h2>
            <small className="muted">6명 모두 가능 · 가장 빠른 주말</small>

            <div className="row" style={{ marginTop: 14, gap: 6 }}>
              {['18:00', '19:00', '20:00', '21:00'].map((t, i) => (
                <button key={i} style={{
                  flex: 1, padding: '10px 0',
                  background: i === 1 ? 'var(--p-primary)' : 'var(--p-surface-warm)',
                  color: i === 1 ? 'var(--p-primary-fg)' : 'var(--p-ink-2)',
                  border: 'none', borderRadius: 'var(--r-md)',
                  fontWeight: 700, fontSize: 13,
                  fontVariantNumeric: 'tabular-nums',
                }}>{t}</button>
              ))}
            </div>
          </div>
        </Card>

        <Btn variant="primary" block style={{ marginTop: 18, height: 52, fontSize: 16 }}>
          {Ic.check}&nbsp;&nbsp;이 시간으로 확정
        </Btn>
        <Btn variant="ghost" block style={{ marginTop: 6 }}>다른 주 보기</Btn>
      </ScreenBody>
    </Screen>
  );
}

// ─── B — When2meet · 멤버 그리드 ───────────────────────────
function UIWhenB({ theme = 'light' }) {
  // 4 days × 6 timeslots heatmap
  const days = [
    { d: 23, w: '금' },
    { d: 24, w: '토' },
    { d: 25, w: '일' },
    { d: 26, w: '월' },
  ];
  const slots = ['11', '13', '15', '17', '19', '21'];

  // matrix[day][slot] = count (0..6)
  const matrix = [
    [1, 2, 2, 3, 4, 3], // FRI
    [3, 4, 5, 5, 6, 5], // SAT (best at 19)
    [3, 4, 4, 4, 5, 4], // SUN
    [0, 0, 0, 2, 3, 2], // MON
  ];
  const max = 6;

  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>
      <TopBar back title="언제 만날까?" action={<Btn variant="ghost" icon>{Ic.share}</Btn>}/>

      <ScreenBody pad={20} padBottom={120}>
        <Card tone="warm" style={{ padding: 14, display: 'flex', gap: 12, alignItems: 'center' }}>
          <div style={{ fontSize: 28 }}>🗓️</div>
          <div style={{ flex: 1, minWidth: 0 }}>
            <h3 style={{ fontSize: 14 }}>각자 가능한 시간 표시해 주세요</h3>
            <small className="muted">진하게 = 다 가능 · 마감 D-1</small>
          </div>
          <Chip tone="primary">{Ic.cal} 자동</Chip>
        </Card>

        {/* current user state */}
        <div className="row" style={{ marginTop: 16, justifyContent: 'space-between' }}>
          <div>
            <small className="muted">내 응답</small>
            <h3>지우님</h3>
          </div>
          <div className="row" style={{ gap: 6 }}>
            <Chip tone="solid">탭으로 표시</Chip>
            <Chip>드래그</Chip>
          </div>
        </div>

        {/* heatmap grid */}
        <div style={{ marginTop: 18 }}>
          {/* header row */}
          <div style={{ display: 'grid', gridTemplateColumns: '32px repeat(4, 1fr)', gap: 4, marginBottom: 4 }}>
            <span/>
            {days.map((d, i) => (
              <div key={i} style={{ textAlign: 'center' }}>
                <small style={{ fontSize: 10, fontWeight: 800, color: 'var(--p-ink-3)' }}>{d.w}</small>
                <h3 className="num" style={{ fontSize: 16 }}>{d.d}</h3>
              </div>
            ))}
          </div>

          {/* rows */}
          {slots.map((slot, si) => (
            <div key={si} style={{ display: 'grid', gridTemplateColumns: '32px repeat(4, 1fr)', gap: 4, marginBottom: 4 }}>
              <small className="num" style={{
                color: 'var(--p-ink-3)', fontWeight: 700, fontSize: 11,
                display: 'flex', alignItems: 'center', justifyContent: 'flex-end', paddingRight: 4,
              }}>{slot}시</small>
              {days.map((_, di) => {
                const v = matrix[di][si];
                const ratio = v / max;
                const isBest = di === 1 && si === 4; // SAT 19
                const bg = isBest
                  ? 'var(--p-primary)'
                  : ratio >= 0.83 ? '#FF8B70'
                  : ratio >= 0.66 ? 'var(--p-primary-tint)'
                  : ratio >= 0.5  ? 'var(--p-accent-tint)'
                  : ratio >= 0.33 ? 'var(--p-surface-warm)'
                  : v === 0       ? 'var(--p-bg-2)'
                  : 'var(--p-surface)';
                const fg = isBest ? 'var(--p-primary-fg)' : ratio >= 0.83 ? '#fff' : 'var(--p-ink)';
                return (
                  <div key={di} style={{
                    background: bg, color: fg,
                    borderRadius: 8, padding: '10px 0',
                    textAlign: 'center', fontSize: 12, fontWeight: 700,
                    position: 'relative',
                    border: v === 0 ? '1px solid var(--p-line)' : 'none',
                    boxShadow: isBest ? 'var(--p-shadow-pop)' : 'none',
                    fontVariantNumeric: 'tabular-nums',
                  }}>
                    {v === 0 ? '—' : `${v}/${max}`}
                    {isBest && (
                      <span style={{
                        position: 'absolute', top: -5, right: -5,
                        background: 'var(--p-accent)', color: 'var(--p-ink)',
                        fontSize: 8, fontWeight: 800, padding: '1px 5px',
                        borderRadius: 999,
                      }}>★</span>
                    )}
                  </div>
                );
              })}
            </div>
          ))}
        </div>

        {/* legend */}
        <div className="row" style={{ marginTop: 14, gap: 6, justifyContent: 'center' }}>
          <small className="muted">불가</small>
          {[0, 0.33, 0.5, 0.66, 0.83, 1].map((r, i) => (
            <span key={i} style={{
              width: 16, height: 16, borderRadius: 4,
              background: r === 0 ? 'var(--p-bg-2)'
                : r === 0.33 ? 'var(--p-surface-warm)'
                : r === 0.5  ? 'var(--p-accent-tint)'
                : r === 0.66 ? 'var(--p-primary-tint)'
                : r === 0.83 ? '#FF8B70'
                : 'var(--p-primary)',
              border: r === 0 ? '1px solid var(--p-line)' : 'none',
            }}/>
          ))}
          <small className="muted">모두 가능</small>
        </div>

        {/* recommend */}
        <Card style={{ marginTop: 22, padding: 16, border: '1.5px solid var(--p-primary)' }}>
          <div className="row" style={{ justifyContent: 'space-between' }}>
            <div>
              <small style={{ color: 'var(--p-primary)', fontWeight: 800, letterSpacing: '0.06em' }}>{Ic.sparkle} 베스트 매치</small>
              <h2 style={{ marginTop: 4 }}>5/24 (토) 19시</h2>
              <small className="muted">6명 모두 가능</small>
            </div>
            <Btn variant="primary">확정</Btn>
          </div>
        </Card>
      </ScreenBody>
    </Screen>
  );
}

// ─── New Session — with "when" mode included ────────────────
function UISessionCreate({ theme = 'light' }) {
  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>
      <TopBar back title="새 세션" action={<Btn variant="ghost" size="sm">취소</Btn>}/>

      <ScreenBody pad={20} padBottom={120}>
        {/* title */}
        <small className="muted">세션 이름</small>
        <div style={{
          marginTop: 6, padding: '14px 16px',
          background: 'var(--p-surface)', borderRadius: 'var(--r-md)',
          border: '1px solid var(--p-line)',
        }}>
          <span style={{ fontSize: 16, fontWeight: 700 }}>5월 정기 모임 🍻</span>
        </div>

        {/* template */}
        <small className="muted" style={{ display: 'block', marginTop: 18 }}>분위기</small>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 8, marginTop: 8 }}>
          {[
            ['🍻', '술자리'],
            ['☕', '카페'],
            ['🍱', '식사'],
            ['🏞', '야외'],
            ['🎬', '영화'],
            ['⋯', '기타'],
          ].map(([e, l], i) => (
            <button key={i} style={{
              background: i === 0 ? 'var(--p-primary-tint)' : 'var(--p-surface)',
              border: i === 0 ? '1.5px solid var(--p-primary)' : '1px solid var(--p-line)',
              borderRadius: 'var(--r-md)',
              padding: '12px 0 10px',
              display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 4,
              color: i === 0 ? 'var(--p-primary)' : 'var(--p-ink)',
              fontWeight: 700, fontSize: 13,
            }}>
              <span style={{ fontSize: 22 }}>{e}</span>
              {l}
            </button>
          ))}
        </div>

        {/* WHEN — date picker mode (the new bit) */}
        <small className="muted" style={{ display: 'block', marginTop: 22 }}>언제</small>
        <div className="col" style={{ marginTop: 8, gap: 8 }}>
          <button style={modeRow(true)}>
            <span style={{ fontSize: 22 }}>🤝</span>
            <div style={{ flex: 1, textAlign: 'left' }}>
              <h3 style={{ fontSize: 14 }}>다 같이 정하기 <Chip tone="primary" style={{ marginLeft: 6 }}>추천</Chip></h3>
              <small className="muted">멤버들이 가능한 시간 표시 → 자동 추천</small>
            </div>
            <span style={radioOn()}/>
          </button>
          <button style={modeRow(false)}>
            <span style={{ fontSize: 22 }}>{Ic.cal}</span>
            <div style={{ flex: 1, textAlign: 'left' }}>
              <h3 style={{ fontSize: 14 }}>내가 미리 정함</h3>
              <small className="muted">고정 날짜로 진행</small>
            </div>
            <span style={radioOff()}/>
          </button>
        </div>

        {/* calendar connect */}
        <Card tone="warm" style={{ marginTop: 18, padding: 14, display: 'flex', gap: 12, alignItems: 'center' }}>
          <div style={{ fontSize: 24 }}>🗓️</div>
          <div style={{ flex: 1 }}>
            <h3 style={{ fontSize: 14 }}>캘린더 연결</h3>
            <small className="muted">iOS · Google · 카카오 일정에서 자동으로 빈 시간 채움</small>
          </div>
          <span style={toggleOn()}/>
        </Card>

        {/* members */}
        <small className="muted" style={{ display: 'block', marginTop: 22 }}>참여 멤버</small>
        <div className="row" style={{ marginTop: 8, gap: 6, flexWrap: 'wrap' }}>
          {['지우','민지','혜린','도현','경수','하늘'].map((n, i) => (
            <div key={i} className="row" style={{
              gap: 6, padding: '4px 12px 4px 4px',
              background: 'var(--p-surface)', border: '1px solid var(--p-line)',
              borderRadius: 999,
            }}>
              <Av name={n} size="sm"/>
              <small style={{ fontWeight: 700 }}>{n}</small>
            </div>
          ))}
        </div>

        {/* deadline */}
        <small className="muted" style={{ display: 'block', marginTop: 22 }}>응답 마감</small>
        <div className="row" style={{ marginTop: 8, gap: 6, flexWrap: 'wrap' }}>
          {['3시간', '24시간', '3일', '응답 마감 없음'].map((t, i) => (
            <Chip key={i} tone={i === 1 ? 'solid' : 'default'}>{t}</Chip>
          ))}
        </div>

        <Btn variant="primary" block style={{ marginTop: 28, height: 52, fontSize: 16 }}>
          {Ic.sparkle}&nbsp;&nbsp;세션 만들고 일정 받기
        </Btn>
      </ScreenBody>
    </Screen>
  );
}

function modeRow(on) {
  return {
    background: on ? 'var(--p-primary-tint)' : 'var(--p-surface)',
    border: on ? '1.5px solid var(--p-primary)' : '1px solid var(--p-line)',
    borderRadius: 'var(--r-md)',
    padding: '12px 14px',
    display: 'flex', alignItems: 'center', gap: 12,
    cursor: 'pointer',
  };
}
function radioOn() {
  return {
    width: 22, height: 22, borderRadius: 999,
    background: 'var(--p-primary)',
    boxShadow: 'inset 0 0 0 4px #fff',
    border: '2px solid var(--p-primary)',
    display: 'inline-block',
  };
}
function radioOff() {
  return {
    width: 22, height: 22, borderRadius: 999,
    background: 'transparent',
    border: '2px solid var(--p-line-2)',
    display: 'inline-block',
  };
}
function toggleOn() {
  return {
    width: 44, height: 26, borderRadius: 999,
    background: 'var(--p-primary)',
    position: 'relative',
    display: 'inline-block',
    boxShadow: 'inset 0 0 0 0 transparent',
  };
}

Object.assign(window, { UIWhenA, UIWhenB, UISessionCreate });
