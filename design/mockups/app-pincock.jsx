// 핀콕 UI — Final brand pass with 콕이 mascot & viral surfaces

const PINCOCK_DEFAULTS = /*EDITMODE-BEGIN*/{
  "theme": "light",
  "showVariantB": true
}/*EDITMODE-END*/;

function uiPhone({ label, id, theme, screen, w = 418, h = 870 }) {
  return (
    <DCArtboard id={id ?? label} label={label} width={w} height={h}>
      <div style={{ display: 'flex', justifyContent: 'center', padding: 6 }}>
        <IOSDevice width={402} height={858} dark={theme === 'dark'}>
          {screen}
        </IOSDevice>
      </div>
    </DCArtboard>
  );
}

function PincockApp() {
  const [t, setTweak] = useTweaks(PINCOCK_DEFAULTS);
  const th = t.theme;

  return (
    <DesignCanvas>
      <DCSection
        id="brand"
        title="브랜드 · 첫인상"
        subtitle="핀콕 (Pincock) — 지도에 콕, 의견에 콕. 약속을 빠르게 정하는 앱"
      >
        {uiPhone({ label: '0.1 Splash (콕이 등장)',  id: 'p-splash', theme: th, screen: <UISplash theme={th}/> })}
        {uiPhone({ label: '0.2 빈 홈 (첫 진입)',      id: 'p-empty',  theme: th, screen: <UIEmptyHome theme={th}/> })}
      </DCSection>

      <DCSection id="home" title="1 · 홈 — 비공개 그룹 리스트" subtitle="다음 약속 카드 + 그룹 카드">
        {uiPhone({ label: 'A · 다음 약속 히어로',    id: 'p-home-a', theme: th, screen: <UIHomeA theme={th}/> })}
        {t.showVariantB && uiPhone({ label: 'B · 그룹 벤토', id: 'p-home-b', theme: th, screen: <UIHomeB theme={th}/> })}
      </DCSection>

      <DCSection id="when" title="2 · 세션 만들기 → 날짜 정하기" subtitle="캘린더 자동 연결 · When2meet 자동화">
        {uiPhone({ label: '2.0 새 세션 만들기',     id: 'p-sess-new', theme: th, screen: <UISessionCreate theme={th}/> })}
        {uiPhone({ label: 'A · 베스트 데이 추천',    id: 'p-when-a',   theme: th, screen: <UIWhenA theme={th}/> })}
        {t.showVariantB && uiPhone({ label: 'B · When2meet 그리드', id: 'p-when-b', theme: th, screen: <UIWhenB theme={th}/> })}
      </DCSection>

      <DCSection id="stages" title="3 · 1차 · 2차 · 3차 (다단계)" subtitle="한 약속에 차수별 핀보드">
        {uiPhone({ label: 'A · 탭 차수 전환',        id: 'p-stg-a',   theme: th, screen: <UIStagesA theme={th}/> })}
        {t.showVariantB && uiPhone({ label: 'B · 한 화면 전체 흐름', id: 'p-stg-b', theme: th, screen: <UIStagesB theme={th}/> })}
        {uiPhone({ label: '장소 제안 시트',          id: 'p-stg-add', theme: th, screen: <UIPlaceAdd theme={th}/> })}
      </DCSection>

      <DCSection id="confirmed" title="4 · 장소 확정 (콕이 등장)" subtitle="셀러브레이션 → 단톡방 공유">
        {uiPhone({ label: 'A · 콕이 셀러브레이션',  id: 'p-conf-a', theme: th, screen: <UIConfirmedA theme={th}/> })}
        {t.showVariantB && uiPhone({ label: 'B · 아이티너러리', id: 'p-conf-b', theme: th, screen: <UIConfirmedB theme={th}/> })}
      </DCSection>

      <DCSection id="archive" title="5 · 추억 아카이브" subtitle="자동 저장 · 세션별 카드">
        {uiPhone({ label: 'A · 그룹 폴더 카드',     id: 'p-arch-a', theme: th, screen: <UIArchiveA theme={th}/> })}
        {t.showVariantB && uiPhone({ label: 'B · 타임라인 피드', id: 'p-arch-b', theme: th, screen: <UIArchiveB theme={th}/> })}
      </DCSection>

      <DCSection id="memory" title="6 · 추억 상세" subtitle="사진 · 체크인 · 메모">
        {uiPhone({ label: 'A · 스토리 히어로',  id: 'p-mem-a', theme: th, screen: <UIMemoryA theme={th}/> })}
        {t.showVariantB && uiPhone({ label: 'B · 스탯 + 타임라인', id: 'p-mem-b', theme: th, screen: <UIMemoryB theme={th}/> })}
      </DCSection>

      <DCSection
        id="viral"
        title="🔥 바이럴 마케팅 — 앱 밖에서 콕이를 만나는 순간"
        subtitle="카톡 단톡방 공유 카드 + 인스타 스토리 익스포트"
      >
        {uiPhone({ label: '카톡 단톡방에 도착한 핀콕 카드',  id: 'p-viral-kakao', theme: th, screen: <UIKakaoShare theme={th}/> })}
        {uiPhone({ label: '인스타 스토리 9:16 익스포트',   id: 'p-viral-ig',    theme: th, screen: <UIIGStory theme={th}/> })}
      </DCSection>

      <DCSection id="mascot" title="🐣 마스코트 · 콕이" subtitle="7가지 무드 변형 (콕 찍기 모션 포함)">
        <DCArtboard id="p-mascot" label="콕이 무드 변형" width={920} height={520}>
          <MascotSheet/>
        </DCArtboard>
      </DCSection>

      <TweaksPanel title="핀콕 · Tweaks">
        <TweakSection label="테마">
          <TweakRadio
            label="모드"
            value={t.theme}
            options={[{label:'☀ 라이트', value:'light'},{label:'🌙 다크', value:'dark'}]}
            onChange={(v) => setTweak('theme', v)}
          />
        </TweakSection>
        <TweakSection label="변형">
          <TweakToggle
            label="B 변형 표시"
            value={t.showVariantB}
            onChange={(v) => setTweak('showVariantB', v)}
          />
        </TweakSection>
      </TweaksPanel>
    </DesignCanvas>
  );
}

function MascotSheet() {
  const moods = [
    { mood: 'happy',    label: 'happy',    sub: '기본 · 기쁨' },
    { mood: 'excited',  label: 'excited',  sub: '신남' },
    { mood: 'thinking', label: 'thinking', sub: '생각중' },
    { mood: 'sleepy',   label: 'sleepy',   sub: '졸림' },
    { mood: 'sleeping', label: 'sleeping', sub: '수면 모드' },
    { mood: 'shy',      label: 'shy',      sub: '부끄러움' },
    { mood: 'party',    label: 'party',    sub: '파티 모드' },
    { mood: 'peck',     label: '콕!',       sub: '장소 찍는 순간' },
  ];
  return (
    <div className="pin-ui" style={{
      background: 'var(--p-bg)', padding: 28, height: '100%',
      display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 16,
    }}>
      {moods.map(m => (
        <div key={m.mood} style={{
          background: 'var(--p-surface)',
          borderRadius: 20, padding: 18,
          display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 4,
          boxShadow: 'var(--p-shadow-1)',
        }}>
          <Pincock mood={m.mood} size={92}/>
          <h3 className="hand" style={{ color: 'var(--p-primary)', fontSize: 20, marginTop: 4 }}>{m.label}</h3>
          <small className="muted" style={{ textAlign: 'center' }}>{m.sub}</small>
        </div>
      ))}
    </div>
  );
}

const pincockRoot = ReactDOM.createRoot(document.getElementById('root'));
pincockRoot.render(<PincockApp/>);
