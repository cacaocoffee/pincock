// Pin UI · Print layout
// One phone per A4 portrait page; cover + section dividers between groups.

function PrintPhone({ section, label, screen }) {
  return (
    <section className="ppage">
      <header className="ppage__hdr">
        <span className="ppage__sect">{section}</span>
        <span className="ppage__lbl">{label}</span>
      </header>
      <div className="ppage__body">
        <IOSDevice width={402} height={858}>
          {screen}
        </IOSDevice>
      </div>
    </section>
  );
}

function SectionCover({ idx, ko, en, sub }) {
  return (
    <section className="ppage ppage--cover">
      <div>
        <div className="ppage__num">{String(idx).padStart(2, '0')}</div>
        <h1 className="ppage__title">{ko}</h1>
        <h2 className="ppage__title-en">{en}</h2>
        {sub && <p className="ppage__sub">{sub}</p>}
      </div>
    </section>
  );
}

function FrontCover() {
  return (
    <section className="ppage ppage--front">
      <div style={{ textAlign: 'center' }}>
        <div className="pcover__pin">
          <span className="pcover__pin-head">📌</span>
        </div>
        <h1 className="pcover__title">Pin</h1>
        <p className="pcover__tag">단톡방 잡담 없는, 약속만 위한 핀보드</p>
        <hr className="pcover__rule"/>
        <p className="pcover__sub">UI Design Spec · v1</p>
        <p className="pcover__meta">5 화면 × 2 변형 + 캘린더 흐름</p>
        <p className="pcover__date">2026 · 05 · 19</p>
      </div>
    </section>
  );
}

const SECTIONS = [
  { idx: 1, ko: '진입 · 홈', en: 'Entry · Home', sub: '그룹 리스트 · 다음 약속 카드',
    phones: [
      { label: '1A · Hero + 그룹 리스트', screen: <UIHomeA/> },
      { label: '1B · 그룹 벤토 카드',      screen: <UIHomeB/> },
    ] },
  { idx: 2, ko: '세션 만들기 · 날짜 잡기', en: 'Create · When', sub: '캘린더 연결 → 자동 베스트 데이 추천',
    phones: [
      { label: '2.0 · 새 세션',                screen: <UISessionCreate/> },
      { label: '2A · 베스트 데이 추천',         screen: <UIWhenA/> },
      { label: '2B · When2meet 그리드',        screen: <UIWhenB/> },
    ] },
  { idx: 3, ko: '세션 · 지도 핀보드', en: 'Session Pinboard', sub: '장소 후보 + 찬반 투표',
    phones: [
      { label: '3A · 지도 + 바텀시트',  screen: <UISessionA/> },
      { label: '3B · 투표 카드 스택',   screen: <UISessionB/> },
    ] },
  { idx: 4, ko: '장소 확정', en: 'Confirmed', sub: '확정 결과 → 단톡방 공유',
    phones: [
      { label: '4A · 셀러브레이션',      screen: <UIConfirmedA/> },
      { label: '4B · 아이티너러리',      screen: <UIConfirmedB/> },
    ] },
  { idx: 5, ko: '추억 아카이브', en: 'Archive', sub: '세션별 · 그룹별 모아보기',
    phones: [
      { label: '5A · 그룹 폴더 카드',     screen: <UIArchiveA/> },
      { label: '5B · 타임라인 피드',      screen: <UIArchiveB/> },
    ] },
  { idx: 6, ko: '추억 상세', en: 'Memory Detail', sub: '체크인 기록 · 사진 · 메모',
    phones: [
      { label: '6A · 스토리 히어로',       screen: <UIMemoryA/> },
      { label: '6B · 스탯 + 타임라인',     screen: <UIMemoryB/> },
    ] },
];

function PrintApp() {
  return (
    <div className="print-doc">
      <FrontCover/>
      {SECTIONS.map(s => (
        <React.Fragment key={s.idx}>
          <SectionCover idx={s.idx} ko={s.ko} en={s.en} sub={s.sub}/>
          {s.phones.map(p => (
            <PrintPhone
              key={p.label}
              section={`${String(s.idx).padStart(2, '0')} · ${s.ko}`}
              label={p.label}
              screen={p.screen}
            />
          ))}
        </React.Fragment>
      ))}
    </div>
  );
}

const rootPrint = ReactDOM.createRoot(document.getElementById('root'));
rootPrint.render(<PrintApp/>);

// Auto-print only in a top-level tab (skip iframes so internal previews don't pop a dialog).
(async () => {
  if (window.top !== window.self) return;
  try { await document.fonts.ready; } catch {}
  await new Promise(r => requestAnimationFrame(() => requestAnimationFrame(r)));
  await new Promise(r => setTimeout(r, 800));
  window.print();
})();
