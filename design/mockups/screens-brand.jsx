// 핀콕 브랜드 화면 — 1) Splash w/ mascot  2) 카톡 공유 카드  3) IG 스토리 익스포트  4) 빈 홈
//
// 모두 바이럴 / 브랜드 표면. 스플래시는 첫인상, 카톡 카드와 IG 스토리는
// 앱 밖에서 사용자에게 도달하므로 콕이가 화면 주인공이 되도록 설계.

// ─── SPLASH — 콕이 등장 ──────────────────────────────────────
function UISplash({ theme = 'light' }) {
  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>
      <div style={{
        flex: 1, position: 'relative', overflow: 'hidden',
        display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center',
        gap: 18,
      }}>
        {/* soft confetti dots */}
        <svg style={{ position: 'absolute', inset: 0, width: '100%', height: '100%', opacity: 0.5 }}>
          <defs>
            <pattern id="dots-splash" width="22" height="22" patternUnits="userSpaceOnUse">
              <circle cx="3" cy="3" r="1.4" fill="var(--p-primary)" opacity="0.18"/>
            </pattern>
          </defs>
          <rect width="100%" height="100%" fill="url(#dots-splash)"/>
        </svg>

        {/* mascot */}
        <div style={{ position: 'relative', zIndex: 1 }}>
          <Pincock mood="happy" size={180}/>
        </div>

        {/* wordmark */}
        <div style={{ position: 'relative', zIndex: 1, textAlign: 'center' }}>
          <h1 style={{ fontSize: 56, letterSpacing: '-0.04em', fontWeight: 900, lineHeight: 1 }}>
            핀콕
          </h1>
          <small className="hand" style={{
            display: 'block', marginTop: 12, fontSize: 22,
            color: 'var(--p-primary)', lineHeight: 1.2,
          }}>
            장소를 콕! 찍어주는 약속 메이트
          </small>
        </div>

        {/* dots loading */}
        <div style={{ position: 'absolute', bottom: 60, display: 'flex', gap: 6 }}>
          {[0,1,2].map(i => (
            <span key={i} style={{
              width: 8, height: 8, borderRadius: 999,
              background: i === 0 ? 'var(--p-primary)' : 'var(--p-line-2)',
            }}/>
          ))}
        </div>
      </div>
    </Screen>
  );
}

// ─── Kakao chat share card — 카톡 단톡방에 도착한 모습 ───────
function UIKakaoShare({ theme = 'light' }) {
  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>

      {/* Mock Kakao Talk chrome */}
      <div style={{
        flexShrink: 0,
        padding: '6px 14px 10px',
        background: '#9BB7C9',
        color: '#fff',
        display: 'flex', alignItems: 'center', gap: 10,
      }}>
        <span style={{ fontSize: 20 }}>‹</span>
        <h3 style={{ color: '#fff', flex: 1 }}>대학 친구들 단톡방</h3>
        <span style={{ fontSize: 13, opacity: 0.85 }}>6명</span>
      </div>

      <div style={{
        flex: 1, padding: '18px 12px 16px',
        background: '#9BB7C9',
        overflow: 'auto',
        position: 'relative',
      }}>
        {/* prior message bubbles */}
        <div style={{ marginBottom: 14 }}>
          <div style={{ display: 'flex', gap: 8, marginBottom: 12 }}>
            <div style={{ width: 36, height: 36, borderRadius: 999, background: '#FFD9CF', flexShrink: 0 }}/>
            <div>
              <small style={{ color: '#fff', fontSize: 11, fontWeight: 700, opacity: 0.9 }}>혜린</small>
              <div style={{
                background: '#fff', padding: '8px 12px', borderRadius: 14,
                borderTopLeftRadius: 4, fontSize: 13, color: '#221A14',
                marginTop: 2, maxWidth: 220,
              }}>토요일 어디서 만나지?ㅋㅋ</div>
            </div>
          </div>

          <div style={{ display: 'flex', gap: 8, marginBottom: 12 }}>
            <div style={{ width: 36, height: 36, borderRadius: 999, background: '#FFE3A8', flexShrink: 0 }}/>
            <div>
              <small style={{ color: '#fff', fontSize: 11, fontWeight: 700, opacity: 0.9 }}>도현</small>
              <div style={{
                background: '#fff', padding: '8px 12px', borderRadius: 14,
                borderTopLeftRadius: 4, fontSize: 13, color: '#221A14',
                marginTop: 2, maxWidth: 220,
              }}>또 30개 메시지 가즈아 ㅎ</div>
            </div>
          </div>
        </div>

        {/* THE PINCOCK SHARE CARD */}
        <div style={{ display: 'flex', gap: 8, marginBottom: 8 }}>
          <div style={{
            width: 36, height: 36, borderRadius: 999, flexShrink: 0,
            background: 'var(--p-primary-tint)',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
          }}>
            <Pincock mood="happy" size={32}/>
          </div>
          <div style={{ minWidth: 0 }}>
            <small style={{ color: '#fff', fontSize: 11, fontWeight: 700, opacity: 0.9 }}>지우 · 핀콕</small>
            <div style={{
              marginTop: 2, width: 260,
              background: 'var(--p-surface)',
              borderRadius: 14, borderTopLeftRadius: 4,
              boxShadow: '0 4px 12px rgba(34,26,20,0.15)',
              overflow: 'hidden',
            }}>
              {/* card hero strip */}
              <div style={{
                background: 'linear-gradient(135deg, var(--p-primary) 0%, #FF8B70 100%)',
                padding: '14px 16px', color: '#fff', position: 'relative',
              }}>
                <small style={{ color: '#fff', fontWeight: 800, fontSize: 11, letterSpacing: '0.08em', opacity: 0.9 }}>📌 약속이 정해졌어요</small>
                <h2 style={{ color: '#fff', marginTop: 4, fontSize: 18 }}>5/24 토 · 19:00</h2>
                <div style={{ position: 'absolute', right: 10, bottom: -16 }}>
                  <Pincock mood="party" size={56}/>
                </div>
              </div>

              <div style={{ padding: '20px 16px 14px' }}>
                {/* 1차 */}
                <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                  <div style={{
                    width: 32, height: 32, borderRadius: 10,
                    background: 'var(--p-primary-tint)', color: 'var(--p-primary)',
                    display: 'flex', alignItems: 'center', justifyContent: 'center',
                    fontSize: 16, flexShrink: 0,
                  }}>🍷</div>
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <small style={{ color: 'var(--p-primary)', fontWeight: 800, fontSize: 10, letterSpacing: '0.04em' }}>1차 · 19:00</small>
                    <h3 style={{ fontSize: 13, marginTop: 1, whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>연남동 와인바</h3>
                  </div>
                </div>
                <div style={{ height: 1, background: 'var(--p-line)', margin: '10px 0' }}/>
                {/* 2차 */}
                <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                  <div style={{
                    width: 32, height: 32, borderRadius: 10,
                    background: 'var(--p-accent-tint)', color: '#7a5a10',
                    display: 'flex', alignItems: 'center', justifyContent: 'center',
                    fontSize: 16, flexShrink: 0,
                  }}>🍶</div>
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <small style={{ color: 'var(--p-ink-2)', fontWeight: 800, fontSize: 10, letterSpacing: '0.04em' }}>2차 · 21:00</small>
                    <h3 style={{ fontSize: 13, marginTop: 1, whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>홍대 이자카야</h3>
                  </div>
                </div>

                {/* participants */}
                <div style={{
                  marginTop: 12, padding: '8px 10px',
                  background: 'var(--p-bg-2)', borderRadius: 10,
                  display: 'flex', alignItems: 'center', gap: 6,
                }}>
                  <AvStack names={['지','민','혜','도','경']} extra={1}/>
                  <small style={{ marginLeft: 'auto', fontSize: 11, color: 'var(--p-ink-2)', fontWeight: 700, whiteSpace: 'nowrap' }}>
                    5/6 참여
                  </small>
                </div>
              </div>

              {/* footer */}
              <button style={{
                width: '100%', padding: '12px 0',
                background: 'var(--p-primary)', color: '#fff',
                border: 'none', fontSize: 13, fontWeight: 800, cursor: 'pointer',
                whiteSpace: 'nowrap',
              }}>
                핀콕에서 자세히 보기 →
              </button>
            </div>
            <small style={{ color: '#fff', fontSize: 10, marginTop: 4, display: 'block', opacity: 0.7 }}>오후 7:14</small>
          </div>
        </div>

        {/* reactions */}
        <div style={{ display: 'flex', gap: 8, marginTop: 10, marginLeft: 44 }}>
          <Reaction emoji="🔥" count={4}/>
          <Reaction emoji="❤️" count={2}/>
        </div>
      </div>

      {/* kakao input bar */}
      <div style={{
        flexShrink: 0,
        padding: '8px 12px',
        background: '#F3F3F3',
        borderTop: '1px solid #DDD',
        display: 'flex', alignItems: 'center', gap: 8,
      }}>
        <span style={{ color: '#888', fontSize: 18 }}>+</span>
        <div style={{
          flex: 1, height: 32, borderRadius: 999, background: '#fff',
          padding: '0 12px', display: 'flex', alignItems: 'center',
        }}>
          <small style={{ color: '#aaa' }}>메시지 입력</small>
        </div>
        <span style={{ color: '#888', fontSize: 18 }}>😊</span>
      </div>
    </Screen>
  );
}

function Reaction({ emoji, count }) {
  return (
    <span style={{
      display: 'inline-flex', alignItems: 'center', gap: 4,
      padding: '4px 10px', borderRadius: 999,
      background: 'rgba(255,255,255,0.85)', color: '#221A14',
      fontSize: 11, fontWeight: 700,
    }}>{emoji} {count}</span>
  );
}

// ─── Instagram Story export (9:16) ──────────────────────────
function UIIGStory({ theme = 'light' }) {
  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>
      <ScreenBody pad={16} padBottom={20}>
        <small style={{
          color: 'var(--p-primary)', fontWeight: 800, letterSpacing: '0.08em',
          fontSize: 11, textTransform: 'uppercase',
        }}>📱 INSTAGRAM STORY · 1080×1920</small>
        <h2 style={{ marginTop: 4 }}>이번 달 모임 자랑</h2>
        <small className="muted">이미지로 저장 → 인스타 스토리 공유</small>

        {/* the story canvas */}
        <div style={{
          marginTop: 16,
          aspectRatio: '9 / 16',
          width: '100%',
          borderRadius: 16,
          overflow: 'hidden',
          position: 'relative',
          background: 'linear-gradient(160deg, #FFE0CC 0%, #FFF1C8 50%, #FBF6EE 100%)',
          boxShadow: '0 6px 18px rgba(34,26,20,0.12)',
        }}>
          <svg style={{ position: 'absolute', inset: 0, width: '100%', height: '100%', opacity: 0.6 }}>
            <defs>
              <pattern id="dots-ig" width="18" height="18" patternUnits="userSpaceOnUse">
                <circle cx="2" cy="2" r="1.2" fill="var(--p-primary)" opacity="0.16"/>
              </pattern>
            </defs>
            <rect width="100%" height="100%" fill="url(#dots-ig)"/>
          </svg>

          <div style={{ position: 'relative', height: '100%', padding: '18px 18px', display: 'flex', flexDirection: 'column' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
              <Pincock mood="party" size={36}/>
              <div>
                <small style={{ fontWeight: 800, color: 'var(--p-ink)', fontSize: 12 }}>핀콕 · PINCOCK</small>
                <small style={{ display: 'block', color: 'var(--p-ink-2)', fontSize: 10, fontWeight: 700 }}>대학 친구들</small>
              </div>
            </div>

            <div style={{ marginTop: 22, textAlign: 'center' }}>
              <small className="hand" style={{ color: 'var(--p-primary)', fontSize: 22 }}>이번 달 우리가 만난 횟수</small>
              <h1 style={{ fontSize: 110, letterSpacing: '-0.05em', color: 'var(--p-primary)', lineHeight: 1, marginTop: -4 }}>
                <span className="num">5</span>
                <small style={{ color: 'var(--p-ink-2)', fontWeight: 700, fontSize: 16, marginLeft: 6 }}>번</small>
              </h1>
            </div>

            <div style={{
              marginTop: 14,
              background: 'rgba(255,255,255,0.85)',
              borderRadius: 14,
              padding: 12,
              display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 0,
            }}>
              {[
                { num: '63', label: '사진' },
                { num: '14', label: '체크인' },
                { num: '4.4', label: '평균★' },
              ].map((s, i) => (
                <React.Fragment key={i}>
                  {i > 0 && <div style={{ width: 1, background: 'var(--p-line)' }}/>}
                  <div style={{ textAlign: 'center', padding: '0 4px' }}>
                    <h2 className="num" style={{ fontSize: 18 }}>{s.num}</h2>
                    <small style={{ fontSize: 10, fontWeight: 700, color: 'var(--p-ink-2)' }}>{s.label}</small>
                  </div>
                </React.Fragment>
              ))}
            </div>

            <div style={{ marginTop: 14, flex: 1, display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 4 }}>
              {[
                ['🍷', 0], ['🥾', 2], ['🍝', 1],
                ['🌸', 0], ['🥂', 0], ['🌳', 2],
              ].map(([e, s], i) => (
                <PlaceVisual key={i} emoji={e} seed={s} height="100%"/>
              ))}
            </div>

            <div style={{ marginTop: 12, textAlign: 'center' }}>
              <small className="hand" style={{ color: 'var(--p-primary)', fontSize: 18 }}>
                "다음 모임은 6/14 토요일!"
              </small>
              <div style={{ marginTop: 6 }}>
                <PincockWordmark size={20}/>
              </div>
            </div>
          </div>
        </div>

        <div className="row" style={{ marginTop: 16, gap: 8 }}>
          <Btn variant="primary" style={{ flex: 1 }}>📱 스토리에 공유</Btn>
          <Btn variant="outline">{Ic.share}</Btn>
        </div>

        <small className="muted" style={{ display: 'block', marginTop: 18, marginBottom: 8, fontWeight: 700 }}>다른 템플릿</small>
        <div className="scroll-x">
          <div className="row" style={{ gap: 8 }}>
            <Chip tone="solid">{Ic.fire} 이번 달</Chip>
            <Chip>🏆 연말 리캡</Chip>
            <Chip>📍 우리만의 장소 지도</Chip>
            <Chip>🎂 멤버 1년</Chip>
            <Chip>📷 베스트 사진</Chip>
          </div>
        </div>
      </ScreenBody>
    </Screen>
  );
}

// ─── Empty-state home with welcoming Pincock ────────────────
function UIEmptyHome({ theme = 'light' }) {
  return (
    <Screen theme={theme}>
      <StatusBar theme={theme}/>
      <ScreenBody pad={20} padBottom={120}>
        <div style={{ padding: '6px 0 0', display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end', gap: 12 }}>
          <div style={{ flex: 1, minWidth: 0 }}>
            <small style={{ color: 'var(--p-primary)', fontWeight: 800, letterSpacing: '0.08em', fontSize: 11 }}>HEY, 지우</small>
            <h1 style={{ marginTop: 4 }}>핀콕에<br/>오신 걸 환영!</h1>
          </div>
          <Btn variant="ghost" icon>{Ic.bell}</Btn>
        </div>

        {/* mascot card */}
        <Card tone="warm" style={{ marginTop: 18, padding: 22, position: 'relative', overflow: 'hidden', textAlign: 'center' }}>
          <div style={{ position: 'absolute', top: 14, right: 14 }}>
            <small className="hand" style={{ fontSize: 16, color: 'var(--p-primary)', transform: 'rotate(8deg)', display: 'inline-block' }}>안녕!</small>
          </div>
          <Pincock mood="happy" size={120}/>
          <h2 style={{ marginTop: 8 }}>장소를 콕! 찍어드릴게요</h2>
          <small className="muted" style={{ display: 'block', marginTop: 6, maxWidth: 260, marginLeft: 'auto', marginRight: 'auto' }}>
            친구들과 약속 잡고 콕이가 함께 모이고 추억까지 알아서 정리해줘요
          </small>
          <Btn variant="primary" block style={{ marginTop: 16, height: 50 }}>
            {Ic.plus}&nbsp;&nbsp;첫 그룹 만들기
          </Btn>
        </Card>

        <h3 style={{ marginTop: 24 }}>핀콕이 도와줄게요</h3>
        <div className="col" style={{ marginTop: 12, gap: 10 }}>
          {[
            { e: '🗓️', t: '캘린더 자동 동기화', s: '빈 시간만 모아 베스트 데이 추천' },
            { e: '📌', t: '지도 위 후보 핀', s: '카카오·네이버 지도 URL 붙여넣기' },
            { e: '🍷', t: '1차 · 2차 · 3차', s: '한국 모임 코스 그대로' },
            { e: '✨', t: '자동 추억 로그', s: '약속이 끝나면 자동으로 아카이브에 저장' },
          ].map((b, i) => (
            <Card key={i} flat style={{ padding: 14, display: 'flex', gap: 12, alignItems: 'center' }}>
              <div style={{
                width: 40, height: 40, borderRadius: 12,
                background: 'var(--p-primary-tint)',
                display: 'flex', alignItems: 'center', justifyContent: 'center',
                fontSize: 22, flexShrink: 0,
              }}>{b.e}</div>
              <div style={{ flex: 1, minWidth: 0 }}>
                <h3 style={{ fontSize: 14 }}>{b.t}</h3>
                <small className="muted" style={{ display: 'block' }}>{b.s}</small>
              </div>
            </Card>
          ))}
        </div>
      </ScreenBody>
      <TabBar active="home"/>
    </Screen>
  );
}

Object.assign(window, { UISplash, UIKakaoShare, UIIGStory, UIEmptyHome });
