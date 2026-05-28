// Pin UI · Archive (by session) — 2 variations
// A: Group "folders" with session cards inside, segment chips on top
// B: Continuous timeline feed with group tags, grouped by group

const MEMORIES_UI = [
  { date: '5/24', day: 'SAT', time: '19:00', place: '연남동 와인바',  emoji: '🍷', seed: 0, group: '대학 친구들', groupSeed: 0, ppl: 5, photos: 12, note: '🍷 첫 와인바 성공!',     mood: 5 },
  { date: '5/10', day: 'FRI', time: '12:30', place: '망원 파스타',     emoji: '🍝', seed: 1, group: '회사 점심',   groupSeed: 3, ppl: 4, photos: 5,  note: '바질 파스타 ❤︎',         mood: 4 },
  { date: '4/27', day: 'SUN', time: '06:30', place: '북한산 백운대',   emoji: '🥾', seed: 2, group: '주말 등산',   groupSeed: 2, ppl: 4, photos: 8,  note: '정상에서 라면 🍜',         mood: 5 },
  { date: '4/13', day: 'SAT', time: '14:00', place: '뚝섬 한강공원',   emoji: '🌸', seed: 0, group: '대학 친구들', groupSeed: 0, ppl: 6, photos: 28, note: '벚꽃 막바지',             mood: 5 },
  { date: '3/22', day: 'SAT', time: '20:00', place: '강남 이자카야',   emoji: '🍶', seed: 1, group: '대학 친구들', groupSeed: 0, ppl: 5, photos: 4,  note: '하이볼 5잔...',            mood: 3 },
  { date: '3/15', day: 'SAT', time: '11:00', place: '안산 자락길',     emoji: '🌳', seed: 2, group: '주말 등산',   groupSeed: 2, ppl: 3, photos: 6,  note: '봄 산책',                  mood: 4 },
];

// ─── ARCHIVE A — Group folder layout ─────────────────────────
function UIArchiveA({ theme = 'light' }) {
  const groups = [
    { name: '대학 친구들', seed: 0, emoji: '🍻', count: 8, items: MEMORIES_UI.filter(m => m.group === '대학 친구들') },
    { name: '주말 등산',   seed: 2, emoji: '🥾', count: 4, items: MEMORIES_UI.filter(m => m.group === '주말 등산') },
    { name: '회사 점심',   seed: 3, emoji: '🥗', count: 6, items: MEMORIES_UI.filter(m => m.group === '회사 점심') },
  ];

  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>
      <ScreenBody pad={20}>
        {/* header */}
        <div style={{ padding: '6px 0 0', display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end' }}>
          <div>
            <small className="hand" style={{ fontSize: 22, color: 'var(--p-primary)', lineHeight: 1 }}>꽂아둔 추억</small>
            <h1 style={{ marginTop: 4 }}>아카이브</h1>
            <small className="muted">총 23개 세션 · 4 그룹</small>
          </div>
          <Btn variant="ghost" icon>{Ic.filter}</Btn>
        </div>

        {/* segments */}
        <div className="scroll-x" style={{ marginTop: 18 }}>
          <div className="row" style={{ gap: 6 }}>
            <Chip tone="solid">전체</Chip>
            <Chip>이번 달</Chip>
            <Chip>장소별</Chip>
            <Chip>인기 ✨</Chip>
          </div>
        </div>

        {/* groups */}
        <div className="col" style={{ marginTop: 22, gap: 22 }}>
          {groups.map((g, gi) => (
            <div key={gi}>
              {/* group header */}
              <div className="row" style={{ gap: 12, marginBottom: 12 }}>
                <GroupBlob seed={g.seed} emoji={g.emoji} size={40}/>
                <div style={{ flex: 1 }}>
                  <h3>{g.name}</h3>
                  <small className="muted">{g.count}개 세션 · 사진 36장</small>
                </div>
                <Btn variant="ghost" size="sm">모두 보기 ›</Btn>
              </div>

              {/* horizontal session cards */}
              <div className="scroll-x">
                <div className="row" style={{ gap: 12, paddingRight: 10 }}>
                  {g.items.map((m, mi) => (
                    <SessionTile key={mi} m={m}/>
                  ))}
                </div>
              </div>
            </div>
          ))}
        </div>
      </ScreenBody>
      <TabBar active="archive"/>
    </Screen>
  );
}

function SessionTile({ m }) {
  return (
    <div style={{
      flex: '0 0 220px',
      background: 'var(--p-surface)',
      borderRadius: 'var(--r-lg)',
      overflow: 'hidden',
      boxShadow: 'var(--p-shadow-1)',
    }}>
      <div style={{ position: 'relative' }}>
        <PlaceVisual emoji={m.emoji} seed={m.seed} height={120}/>
        <span style={{
          position: 'absolute', top: 10, left: 10,
          background: 'var(--p-surface)', color: 'var(--p-ink)',
          padding: '4px 10px', borderRadius: 999,
          fontSize: 11, fontWeight: 800, lineHeight: 1.2,
        }}>{m.date}</span>
        <span style={{
          position: 'absolute', top: 10, right: 10,
          background: 'rgba(34,26,20,0.5)', color: '#fff',
          padding: '4px 8px', borderRadius: 999,
          fontSize: 10, fontWeight: 700,
        }}>📷 {m.photos}</span>
      </div>
      <div style={{ padding: 12 }}>
        <h3 style={{ fontSize: 14 }}>{m.place}</h3>
        <small className="muted" style={{ display: 'block', marginTop: 2 }}>{m.note}</small>
        <div className="row" style={{ marginTop: 8 }}>
          <AvStack names={['지','민','혜']} size="sm" extra={m.ppl > 3 ? m.ppl - 3 : 0}/>
        </div>
      </div>
    </div>
  );
}

// ─── ARCHIVE B — Continuous timeline feed by group ───────────
function UIArchiveB({ theme = 'light' }) {
  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>
      <ScreenBody pad={20}>
        <div style={{ padding: '6px 0 0', display: 'flex', justifyContent: 'space-between', alignItems: 'baseline' }}>
          <h1 style={{ fontSize: 30 }}>추억<span className="hand" style={{ fontSize: 22, color: 'var(--p-primary)' }}> · 세션별</span></h1>
          <Btn variant="ghost" icon>{Ic.search}</Btn>
        </div>

        {/* filter chip strip */}
        <div className="scroll-x" style={{ marginTop: 18 }}>
          <div className="row" style={{ gap: 6 }}>
            <Chip tone="solid">전체</Chip>
            <Chip><GroupBlob seed={0} emoji="🍻" size={18}/>&nbsp;&nbsp;대학</Chip>
            <Chip><GroupBlob seed={2} emoji="🥾" size={18}/>&nbsp;&nbsp;등산</Chip>
            <Chip><GroupBlob seed={3} emoji="🥗" size={18}/>&nbsp;&nbsp;회사</Chip>
            <Chip>+</Chip>
          </div>
        </div>

        {/* stats card */}
        <Card tone="warm" style={{ marginTop: 16, padding: 18, display: 'flex', gap: 20 }}>
          <div>
            <small className="muted">이번 달</small>
            <h2 className="num" style={{ marginTop: 2 }}>5<small className="muted" style={{ fontWeight: 700 }}> 세션</small></h2>
          </div>
          <div style={{ width: 1, background: 'var(--p-line)' }}/>
          <div>
            <small className="muted">사진</small>
            <h2 className="num" style={{ marginTop: 2 }}>63<small className="muted" style={{ fontWeight: 700 }}> 장</small></h2>
          </div>
          <div style={{ width: 1, background: 'var(--p-line)' }}/>
          <div>
            <small className="muted">평균 만족</small>
            <h2 className="num" style={{ marginTop: 2 }}>4.4<small className="muted" style={{ fontWeight: 700 }}> ★</small></h2>
          </div>
        </Card>

        {/* feed */}
        <div className="col" style={{ marginTop: 20, gap: 14 }}>
          {MEMORIES_UI.map((m, i) => (
            <FeedRow key={i} m={m}/>
          ))}
        </div>
      </ScreenBody>
      <TabBar active="archive"/>
    </Screen>
  );
}

function FeedRow({ m }) {
  return (
    <Card flat style={{ padding: 14, display: 'flex', gap: 14, alignItems: 'stretch' }}>
      {/* date stamp */}
      <div style={{
        width: 56, padding: '6px 0',
        display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center',
        background: 'var(--p-bg-2)', borderRadius: 'var(--r-md)',
        flexShrink: 0,
      }}>
        <small className="muted" style={{ fontSize: 10, fontWeight: 800, letterSpacing: '0.06em' }}>{m.day}</small>
        <h2 className="num" style={{ marginTop: -2, fontSize: 24 }}>{m.date.split('/')[1]}</h2>
        <small className="muted" style={{ fontSize: 10 }}>{m.date.split('/')[0]}월</small>
      </div>

      <div style={{ flex: 1, minWidth: 0 }}>
        <div className="row" style={{ gap: 6 }}>
          <GroupBlob seed={m.groupSeed} emoji="" size={18}/>
          <small className="muted">{m.group} · {m.time}</small>
        </div>
        <h3 style={{ marginTop: 4 }}>{m.emoji}&nbsp; {m.place}</h3>
        <small className="muted" style={{ display: 'block', marginTop: 2 }}>{m.note}</small>
        <div className="row" style={{ marginTop: 8, gap: 6 }}>
          <Chip size="sm">📷 {m.photos}</Chip>
          <Chip size="sm">👥 {m.ppl}</Chip>
          <Chip size="sm">{'★'.repeat(m.mood)}</Chip>
        </div>
      </div>

      <PlaceVisual emoji={m.emoji} seed={m.seed} height={70} width={70}/>
    </Card>
  );
}

Object.assign(window, { UIArchiveA, UIArchiveB, MEMORIES_UI, SessionTile, FeedRow });
