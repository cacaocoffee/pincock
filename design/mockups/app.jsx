// Pin UI · DesignCanvas with theme toggle

const UI_DEFAULTS = /*EDITMODE-BEGIN*/{
  "theme": "light",
  "showVariantB": true
}/*EDITMODE-END*/;

// helper — returns a DCArtboard wrapping an IOSDevice with screen content
function uiPhone({ label, id, theme, screen }) {
  return (
    <DCArtboard id={id ?? label} label={label} width={418} height={870}>
      <div style={{ display: 'flex', justifyContent: 'center', padding: 6 }}>
        <IOSDevice width={402} height={858} dark={theme === 'dark'}>
          {screen}
        </IOSDevice>
      </div>
    </DCArtboard>
  );
}

function PinUIApp() {
  const [t, setTweak] = useTweaks(UI_DEFAULTS);
  const th = t.theme;

  return (
    <DesignCanvas>
      <DCSection id="home" title="홈 · 그룹 리스트" subtitle="A: 다음 약속 히어로 + 그룹 리스트  ·  B: 컴팩트 그룹 벤토">
        {uiPhone({ label: 'A · Hero + List', id: 'ui-home-a', theme: th, screen: <UIHomeA theme={th}/> })}
        {t.showVariantB && uiPhone({ label: 'B · Bento', id: 'ui-home-b', theme: th, screen: <UIHomeB theme={th}/> })}
      </DCSection>

      <DCSection id="session-create" title="세션 만들기 + 날짜 잡기" subtitle="캘린더 연결 · 멤버별 가능 시간 → 자동 추천">
        {uiPhone({ label: '4.0 New Session', id: 'ui-sess-new', theme: th, screen: <UISessionCreate theme={th}/> })}
        {uiPhone({ label: 'A · 베스트 데이 추천', id: 'ui-when-a', theme: th, screen: <UIWhenA theme={th}/> })}
        {t.showVariantB && uiPhone({ label: 'B · When2meet 그리드', id: 'ui-when-b', theme: th, screen: <UIWhenB theme={th}/> })}
      </DCSection>

      <DCSection id="stages" title="1차 · 2차 · 3차 (다단계 세션)" subtitle="한 약속에 여러 차수 · 카테고리별 장소 제안">
        {uiPhone({ label: 'A · 탭으로 차수 전환',      id: 'ui-stg-a', theme: th, screen: <UIStagesA theme={th}/> })}
        {t.showVariantB && uiPhone({ label: 'B · 한 화면에 전체 흐름', id: 'ui-stg-b', theme: th, screen: <UIStagesB theme={th}/> })}
        {uiPhone({ label: '장소 제안 시트 (차수 선택)', id: 'ui-stg-add', theme: th, screen: <UIPlaceAdd theme={th}/> })}
      </DCSection>

      <DCSection id="session" title="세션 · 지도 핀보드 (단일 차수)" subtitle="A: 지도 + 바텀시트  ·  B: 지도 미니맵 + 투표 카드 스택">
        {uiPhone({ label: 'A · Map dominant', id: 'ui-sess-a', theme: th, screen: <UISessionA theme={th}/> })}
        {t.showVariantB && uiPhone({ label: 'B · Vote-first', id: 'ui-sess-b', theme: th, screen: <UISessionB theme={th}/> })}
      </DCSection>

      <DCSection id="confirmed" title="장소 확정" subtitle="A: 셀러브레이션 히어로  ·  B: 아이티너러리 체크리스트">
        {uiPhone({ label: 'A · Celebration', id: 'ui-conf-a', theme: th, screen: <UIConfirmedA theme={th}/> })}
        {t.showVariantB && uiPhone({ label: 'B · Itinerary', id: 'ui-conf-b', theme: th, screen: <UIConfirmedB theme={th}/> })}
      </DCSection>

      <DCSection id="archive" title="아카이브 · 세션별" subtitle="A: 그룹 폴더 카드  ·  B: 연속 타임라인 피드">
        {uiPhone({ label: 'A · Group folders', id: 'ui-arc-a', theme: th, screen: <UIArchiveA theme={th}/> })}
        {t.showVariantB && uiPhone({ label: 'B · Feed', id: 'ui-arc-b', theme: th, screen: <UIArchiveB theme={th}/> })}
      </DCSection>

      <DCSection id="memory" title="추억 상세" subtitle="A: 스토리 히어로  ·  B: 스탯 + 타임라인">
        {uiPhone({ label: 'A · Story', id: 'ui-mem-a', theme: th, screen: <UIMemoryA theme={th}/> })}
        {t.showVariantB && uiPhone({ label: 'B · Stats', id: 'ui-mem-b', theme: th, screen: <UIMemoryB theme={th}/> })}
      </DCSection>

      <TweaksPanel title="Pin UI · Tweaks">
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

const uiRoot = ReactDOM.createRoot(document.getElementById('root'));
uiRoot.render(<PinUIApp/>);
