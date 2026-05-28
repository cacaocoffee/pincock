// Pin UI · Multi-stage session (1차 · 2차 · 3차)
// One session has multiple rounds, each w/ a category & candidates.

const STAGES = [
  {
    id: 1, cat: '식사', emoji: '🍽',
    time: '19:00',
    status: 'voting',
    seed: 0,
    places: [
      { name: '망원 파스타',     tag: '🍝 이탈리안',  emoji: '🍝', seed: 1, by: '민지', up: 4, down: 1 },
      { name: '연남 한식다이닝', tag: '🍚 한식',      emoji: '🍱', seed: 0, by: '지우', up: 3, down: 0 },
      { name: '홍대 스시',       tag: '🍣 일식',      emoji: '🍣', seed: 4, by: '도현', up: 2, down: 2 },
    ],
  },
  {
    id: 2, cat: '술', emoji: '🍷',
    time: '21:00',
    status: 'voting',
    seed: 2,
    places: [
      { name: '연남동 와인바', tag: '🍷 와인바',   emoji: '🍷', seed: 0, by: '혜린', up: 4, down: 0 },
      { name: '홍대 이자카야', tag: '🍶 이자카야', emoji: '🍶', seed: 2, by: '경수', up: 3, down: 1 },
    ],
  },
  {
    id: 3, cat: '카페', emoji: '☕',
    time: '23:00',
    status: 'empty',
    seed: 1,
    places: [],
  },
];

// ─── A — Tabbed stages ──────────────────────────────────────
function UIStagesA({ theme = 'light' }) {
  const stage = STAGES[0]; // currently viewing 1차

  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>
      <TopBar
        back
        title="홍대 모임 🍻"
        action={<Btn variant="ghost" icon>{Ic.dots}</Btn>}
      />

      <ScreenBody pad={0} padBottom={170}>
        {/* meta */}
        <div style={{ padding: '0 20px 14px' }}>
          <small className="muted" style={{ display: 'block' }}>대학 친구들 · 5/24 (토) 19:00</small>
          <div className="row" style={{ marginTop: 8, gap: 6 }}>
            <Chip tone="primary">D-2</Chip>
            <Chip>5/6 참여</Chip>
          </div>
        </div>

        {/* stage tabs */}
        <div className="scroll-x" style={{ padding: '0 16px 4px' }}>
          <div style={{ display: 'flex', gap: 8 }}>
            {STAGES.map(s => (
              <StageTab key={s.id} stage={s} active={s.id === stage.id}/>
            ))}
            <button style={{
              flex: '0 0 56px',
              minHeight: 88,
              border: '1.5px dashed var(--p-line-2)',
              background: 'transparent', borderRadius: 14,
              display: 'flex', alignItems: 'center', justifyContent: 'center',
              color: 'var(--p-ink-3)',
            }}>{Ic.plus}</button>
          </div>
        </div>

        {/* current stage header */}
        <div style={{ padding: '20px 20px 0' }}>
          <div className="row" style={{ justifyContent: 'space-between', alignItems: 'baseline' }}>
            <div>
              <small style={{ color: 'var(--p-primary)', fontWeight: 800, letterSpacing: '0.06em', fontSize: 11, textTransform: 'uppercase' }}>
                Stage {stage.id} · {stage.cat} {stage.emoji}
              </small>
              <h2 style={{ marginTop: 4 }}>어디서 먹을까?</h2>
            </div>
            <Chip tone="solid">{stage.time}</Chip>
          </div>
          <small className="muted" style={{ display: 'block', marginTop: 6 }}>
            후보 {stage.places.length} · 마감 23시간 47분
          </small>
        </div>

        {/* map peek */}
        <div style={{ padding: '14px 16px 0' }}>
          <div style={{ position: 'relative', borderRadius: 16, overflow: 'hidden' }}>
            <MapArt height={150} pins={[
              { x: 90, y: 80, n: 1, votes: 3, top: false },
              { x: 180, y: 60, n: 2, votes: 5, top: true },
              { x: 250, y: 100, n: 3, votes: 0, top: false },
            ]}/>
          </div>
        </div>

        {/* candidates */}
        <div style={{ padding: '14px 20px 0', display: 'flex', flexDirection: 'column', gap: 12 }}>
          {stage.places.map((p, i) => (
            <VoteCardCompact key={i} p={p} idx={i+1} top={i === 0}/>
          ))}

          <button style={{
            background: 'transparent',
            border: '1.5px dashed var(--p-line-2)',
            borderRadius: 16, padding: 14,
            color: 'var(--p-ink-2)', fontWeight: 700, fontSize: 13,
            display: 'flex', gap: 6, alignItems: 'center', justifyContent: 'center',
          }}>
            {Ic.plus}&nbsp;URL로 장소 제안
          </button>
        </div>
      </ScreenBody>

      {/* sticky controls */}
      <div style={{
        position: 'absolute', left: 12, right: 12, bottom: 90, zIndex: 20,
        display: 'flex', gap: 6, padding: 5,
        background: 'var(--p-surface)', borderRadius: 999,
        boxShadow: 'var(--p-shadow-2)', border: '1px solid var(--p-line)',
      }}>
        <Btn variant="ghost" style={{ flex: 1 }}>← 1차</Btn>
        <Btn variant="primary" style={{ flex: 1.4 }}>1차 확정</Btn>
        <Btn variant="ghost" style={{ flex: 1 }}>2차 →</Btn>
      </div>

      <TabBar active="pin"/>
    </Screen>
  );
}

function StageTab({ stage, active }) {
  return (
    <button style={{
      flex: '0 0 92px',
      display: 'flex', flexDirection: 'column', alignItems: 'center',
      gap: 2, padding: '10px 8px 12px',
      borderRadius: 14,
      border: active ? '1.5px solid var(--p-primary)' : '1px solid var(--p-line)',
      background: active ? 'var(--p-primary-tint)' : 'var(--p-surface)',
      cursor: 'pointer',
      boxShadow: active ? 'var(--p-shadow-pop)' : 'none',
    }}>
      <span style={{ fontSize: 22, lineHeight: 1, whiteSpace: 'nowrap' }}>{stage.emoji}</span>
      <span style={{
        marginTop: 4,
        fontWeight: 800, fontSize: 13,
        color: active ? 'var(--p-primary)' : 'var(--p-ink)',
        whiteSpace: 'nowrap',
      }}>{stage.id}차</span>
      <span style={{
        fontSize: 10, fontWeight: 700,
        color: active ? 'var(--p-primary)' : 'var(--p-ink-3)',
        marginTop: 2,
        whiteSpace: 'nowrap',
      }}>{stage.cat}</span>
    </button>
  );
}

// Compact vote card (smaller than VoteCard)
function VoteCardCompact({ p, idx, top }) {
  return (
    <div style={{
      display: 'flex', gap: 12, padding: 12,
      borderRadius: 14,
      background: 'var(--p-surface)',
      border: top ? '1.5px solid var(--p-primary)' : '1px solid var(--p-line)',
      boxShadow: top ? 'var(--p-shadow-pop)' : 'none',
      alignItems: 'center',
    }}>
      <PlaceVisual emoji={p.emoji} seed={p.seed} height={52} width={52}/>
      <div style={{ flex: 1, minWidth: 0 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
          <span style={{
            fontSize: 10, fontWeight: 800,
            background: top ? 'var(--p-primary)' : 'var(--p-bg-2)',
            color: top ? 'var(--p-primary-fg)' : 'var(--p-ink-2)',
            padding: '2px 7px', borderRadius: 999, lineHeight: 1.4,
          }}>{top ? '★ 1위' : '#' + idx}</span>
          <h3 style={{ fontSize: 14, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{p.name}</h3>
        </div>
        <small className="muted" style={{ display: 'block', marginTop: 2, fontSize: 11, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{p.tag} · {p.by} 추천</small>
      </div>
      <div style={{ display: 'flex', gap: 4, alignItems: 'center', flexShrink: 0 }}>
        <span style={{
          display: 'inline-flex', alignItems: 'center', gap: 3,
          background: 'var(--p-success-tint)', color: 'var(--p-success)',
          padding: '4px 9px', borderRadius: 999, fontSize: 12, fontWeight: 700,
        }}>{Ic.thumbUp}{p.up}</span>
        <span style={{
          display: 'inline-flex', alignItems: 'center', gap: 3,
          background: 'var(--p-bg-2)', color: 'var(--p-ink-3)',
          padding: '4px 9px', borderRadius: 999, fontSize: 12, fontWeight: 700,
        }}>{Ic.thumbDn}{p.down}</span>
      </div>
    </div>
  );
}

// ─── B — Vertical stack: all stages on one page ─────────────
function UIStagesB({ theme = 'light' }) {
  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>
      <TopBar
        back
        title="홍대 모임 🍻"
        action={<>
          <Btn variant="ghost" icon>{Ic.share}</Btn>
          <Btn variant="ghost" icon>{Ic.dots}</Btn>
        </>}
      />

      <ScreenBody pad={20} padBottom={120}>
        <small className="muted" style={{ display: 'block' }}>대학 친구들 · 5/24 (토)</small>
        <div className="row" style={{ marginTop: 8, gap: 6, flexWrap: 'wrap' }}>
          <Chip tone="primary">D-2</Chip>
          <Chip>19:00 시작</Chip>
          <Chip>5/6 참여</Chip>
        </div>

        <h2 style={{ marginTop: 22 }}>오늘의 코스</h2>

        {/* rail */}
        <div style={{ marginTop: 14, position: 'relative' }}>
          <div style={{
            position: 'absolute', left: 17, top: 18, bottom: 18,
            width: 2, background: 'var(--p-line)',
          }}/>

          {STAGES.map((stage, si) => (
            <StageRow key={stage.id} stage={stage} last={si === STAGES.length - 1}/>
          ))}

          <div style={{ position: 'relative', paddingLeft: 50, marginTop: 6 }}>
            <button style={{
              position: 'absolute', left: 0, top: -2,
              width: 36, height: 36, borderRadius: 999,
              background: 'var(--p-surface)',
              border: '2px dashed var(--p-line-2)',
              display: 'flex', alignItems: 'center', justifyContent: 'center',
              color: 'var(--p-ink-3)', cursor: 'pointer',
            }}>{Ic.plus}</button>
            <button style={{
              background: 'transparent',
              border: '1.5px dashed var(--p-line-2)',
              borderRadius: 12, padding: '10px 14px',
              color: 'var(--p-ink-2)', fontWeight: 700, fontSize: 13,
              width: '100%', textAlign: 'left',
            }}>차수 추가하기</button>
          </div>
        </div>
      </ScreenBody>
      <TabBar active="pin"/>
    </Screen>
  );
}

function StageRow({ stage, last }) {
  const top = stage.places.reduce((acc, p) =>
    (p.up - p.down) > ((acc?.up ?? -99) - (acc?.down ?? 0)) ? p : acc, null);

  return (
    <div style={{ position: 'relative', paddingLeft: 50, paddingBottom: last ? 6 : 22 }}>
      {/* node */}
      <div style={{
        position: 'absolute', left: 0, top: -2,
        width: 36, height: 36, borderRadius: 999,
        background: stage.status === 'empty' ? 'var(--p-bg-2)' : 'var(--p-primary)',
        color: stage.status === 'empty' ? 'var(--p-ink-3)' : 'var(--p-primary-fg)',
        display: 'flex', alignItems: 'center', justifyContent: 'center',
        fontSize: 18, fontWeight: 800,
        border: stage.status === 'empty' ? '2px solid var(--p-line-2)' : 'none',
        boxShadow: stage.status !== 'empty' ? 'var(--p-shadow-pop)' : 'none',
      }}>{stage.id}</div>

      {/* header row */}
      <div style={{ display: 'flex', alignItems: 'center', gap: 8, minHeight: 36 }}>
        <span style={{ fontSize: 18, lineHeight: 1 }}>{stage.emoji}</span>
        <h3 style={{ fontSize: 15, flex: 1, minWidth: 0 }}>{stage.id}차 · {stage.cat}</h3>
        <small className="num muted" style={{ fontWeight: 700, flexShrink: 0, whiteSpace: 'nowrap' }}>{stage.time}</small>
      </div>

      {stage.status === 'empty' ? (
        <div style={{
          marginTop: 10, padding: '14px 16px', textAlign: 'center',
          border: '1.5px dashed var(--p-line-2)',
          borderRadius: 14,
        }}>
          <small className="muted" style={{ display: 'block' }}>아직 장소 제안이 없어요</small>
          <Btn variant="soft" size="sm" style={{ marginTop: 8 }}>
            {Ic.plus} 제안하기
          </Btn>
        </div>
      ) : (
        <>
          <div className="row" style={{ marginTop: 6, gap: 6 }}>
            <small className="muted">{stage.places.length}개 후보 · 투표 중</small>
            {top && (
              <Chip size="sm" tone="primary" style={{ marginLeft: 'auto' }}>
                ★ {top.name}
              </Chip>
            )}
          </div>

          <div className="scroll-x" style={{ marginTop: 10, marginRight: -20 }}>
            <div style={{ display: 'flex', gap: 10, paddingRight: 20 }}>
              {stage.places.map((p, i) => (
                <MiniPlaceCard key={i} p={p} idx={i+1} top={p === top}/>
              ))}
              <button style={{
                flex: '0 0 96px', minHeight: 140,
                border: '1.5px dashed var(--p-line-2)',
                background: 'transparent', borderRadius: 14,
                display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center',
                color: 'var(--p-ink-3)', fontWeight: 700, fontSize: 11,
              }}>
                {Ic.plus}
                <span style={{ marginTop: 6 }}>제안</span>
              </button>
            </div>
          </div>
        </>
      )}
    </div>
  );
}

function MiniPlaceCard({ p, idx, top }) {
  return (
    <div style={{
      flex: '0 0 156px',
      background: 'var(--p-surface)',
      borderRadius: 14,
      border: top ? '1.5px solid var(--p-primary)' : '1px solid var(--p-line)',
      overflow: 'hidden',
      boxShadow: top ? 'var(--p-shadow-pop)' : 'none',
    }}>
      <div style={{ position: 'relative' }}>
        <PlaceVisual emoji={p.emoji} seed={p.seed} height={84}/>
        <span style={{
          position: 'absolute', top: 6, left: 6,
          background: top ? 'var(--p-primary)' : 'rgba(255,255,255,0.92)',
          color: top ? 'var(--p-primary-fg)' : 'var(--p-ink)',
          padding: '2px 7px', borderRadius: 999,
          fontSize: 10, fontWeight: 800, letterSpacing: '0.04em', lineHeight: 1.4,
          whiteSpace: 'nowrap',
        }}>{top ? '★ 1위' : '#' + idx}</span>
      </div>
      <div style={{ padding: 10 }}>
        <h3 style={{ fontSize: 13, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{p.name}</h3>
        <small className="muted" style={{ display: 'block', fontSize: 10, marginTop: 2, whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>{p.tag}</small>
        <div style={{ display: 'flex', gap: 4, marginTop: 8 }}>
          <span style={{
            display: 'inline-flex', alignItems: 'center', gap: 3,
            background: 'var(--p-success-tint)', color: 'var(--p-success)',
            padding: '2px 7px', borderRadius: 999, fontSize: 11, fontWeight: 700,
            whiteSpace: 'nowrap',
          }}>{Ic.thumbUp}{p.up}</span>
          <span style={{
            display: 'inline-flex', alignItems: 'center', gap: 3,
            background: 'var(--p-bg-2)', color: 'var(--p-ink-3)',
            padding: '2px 7px', borderRadius: 999, fontSize: 11, fontWeight: 700,
            whiteSpace: 'nowrap',
          }}>{Ic.thumbDn}{p.down}</span>
        </div>
      </div>
    </div>
  );
}

// ─── Add Place sheet (URL paste + stage picker) ────────────
// Shown over a peek of the pinboard map so the modal feels contextual.
function UIPlaceAdd({ theme = 'light' }) {
  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>

      {/* faint context behind the sheet */}
      <div style={{ position: 'absolute', top: 47, left: 0, right: 0, bottom: 0, overflow: 'hidden' }}>
        <div style={{ padding: '20px 20px 0' }}>
          <small className="muted">대학 친구들 · 5/24 (토)</small>
          <h2 style={{ marginTop: 6 }}>홍대 모임 🍻</h2>
        </div>
        <div style={{ padding: '16px 16px 0' }}>
          <MapArt height={180} pins={[
            { x: 90, y: 80, n: 1, votes: 3, top: false },
            { x: 180, y: 60, n: 2, votes: 5, top: true },
          ]}/>
        </div>
      </div>

      {/* backdrop */}
      <div style={{
        position: 'absolute', top: 47, left: 0, right: 0, bottom: 0,
        background: 'rgba(34,26,20,0.45)',
      }}/>

      {/* sheet */}
      <div style={{
        position: 'absolute', left: 0, right: 0, bottom: 0,
        background: 'var(--p-surface)',
        borderTopLeftRadius: 26, borderTopRightRadius: 26,
        padding: '14px 20px 28px',
        zIndex: 30,
        maxHeight: '78%',
        overflowY: 'auto',
        boxShadow: '0 -12px 30px rgba(34,26,20,0.18)',
      }}>
        <div style={{ width: 40, height: 4, borderRadius: 4, background: 'var(--p-line-2)', margin: '0 auto 14px' }}/>

        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <h2>📌&nbsp;장소 제안</h2>
          <Btn variant="ghost" icon>{Ic.x}</Btn>
        </div>
        <small className="muted" style={{ display: 'block', marginTop: 2 }}>카카오·네이버 지도에서 공유 → URL</small>

        {/* stage picker */}
        <small className="muted" style={{ display: 'block', marginTop: 18, marginBottom: 8, fontWeight: 700 }}>
          어느 차에 추가할까요?
        </small>
        <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
          {STAGES.map(s => (
            <button key={s.id} style={{
              padding: '8px 12px',
              borderRadius: 999,
              border: s.id === 1 ? '1.5px solid var(--p-primary)' : '1px solid var(--p-line)',
              background: s.id === 1 ? 'var(--p-primary-tint)' : 'var(--p-surface)',
              color: s.id === 1 ? 'var(--p-primary)' : 'var(--p-ink-2)',
              fontWeight: 700, fontSize: 13, cursor: 'pointer',
              display: 'inline-flex', alignItems: 'center', gap: 6,
            }}>
              <span style={{ fontSize: 14 }}>{s.emoji}</span>
              <span style={{ whiteSpace: 'nowrap' }}>{s.id}차 · {s.cat}</span>
            </button>
          ))}
        </div>

        {/* URL field */}
        <small className="muted" style={{ display: 'block', marginTop: 18, marginBottom: 8, fontWeight: 700 }}>지도 URL</small>
        <div style={{
          display: 'flex', alignItems: 'center', gap: 8,
          padding: '10px 12px',
          background: 'var(--p-bg)', borderRadius: 12,
          border: '1px solid var(--p-line)',
        }}>
          <span style={{ color: 'var(--p-ink-3)', display: 'flex', flexShrink: 0 }}>{Ic.link}</span>
          <small style={{ flex: 1, color: 'var(--p-ink-2)', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', minWidth: 0 }}>
            https://place.map.kakao.com/27381…
          </small>
          <Btn size="sm" variant="ink">붙여넣기</Btn>
        </div>

        {/* note */}
        <div style={{
          marginTop: 10, padding: '8px 12px',
          background: 'var(--p-accent-tint)', borderRadius: 12,
          display: 'flex', gap: 8, alignItems: 'flex-start',
        }}>
          <span style={{ fontSize: 14, lineHeight: 1.4, flexShrink: 0 }}>💡</span>
          <small style={{ color: 'var(--p-ink-2)', fontSize: 11, lineHeight: 1.4 }}>
            나중에 카카오/네이버 지도의 <b>공유 → Pin</b>으로 자동 인식되게 처리 예정
          </small>
        </div>

        {/* preview card */}
        <small className="muted" style={{ display: 'block', marginTop: 16, marginBottom: 8, fontWeight: 700 }}>자동 인식 결과</small>
        <div style={{
          padding: 12, display: 'flex', gap: 12,
          border: '1px solid var(--p-line)', borderRadius: 14,
        }}>
          <PlaceVisual emoji="🍝" seed={1} height={56} width={56}/>
          <div style={{ flex: 1, minWidth: 0 }}>
            <h3 style={{ fontSize: 14 }}>망원 파스타</h3>
            <small className="muted" style={{ display: 'block', fontSize: 11 }}>서울 마포구 망원로 · 🍝 이탈리안</small>
            <div style={{ display: 'flex', gap: 4, marginTop: 6, flexWrap: 'wrap' }}>
              <Chip size="sm">kakao</Chip>
              <Chip size="sm">★ 4.6</Chip>
              <Chip size="sm">예약 ✓</Chip>
            </div>
          </div>
        </div>

        <Btn variant="primary" block style={{ marginTop: 16, height: 48 }}>
          1차 · 식사 후보로 추가
        </Btn>
      </div>
    </Screen>
  );
}

Object.assign(window, { UIStagesA, UIStagesB, UIPlaceAdd, STAGES, StageTab, StageRow, MiniPlaceCard, VoteCardCompact });
