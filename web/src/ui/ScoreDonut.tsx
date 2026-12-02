/**
 * 점수 원그래프 공용 부품 (KAN-347 1단계 1-4, `ResultScreen`에서 꺼냈다).
 *
 * 양식: viewBox 120, r 54, 바탕 원 잉크 1px 점선(3 5), 호 벽돌 두께 10·끝 둥글게·12시부터 시계 방향, 가운데 「N점」 Jua.
 * 쓰는 곳: 레벨 테스트 결과, 단어·억양 결과, 결과 상세, 카드 피드백, 코스 지도 완료 카드 — 자리마다 크기(`size`)만 바꾼다.
 *
 * `<svg>`로 그리는 이유: 원호의 길이를 stroke-dasharray로 정확히 잘라낼 수 있고, 확대·접근성 글자 크기에서도 화질이 유지된다.
 * 숫자를 원 안에 글자로도 적는다. 원호만으로는 72와 75를 구분할 수 없고, 원호는 스크린 리더에 아무것도 아니다.
 *
 * ## count-up (움직임 타일 6·12)
 *
 * `countUp`을 켜면 0점에서 N점까지 600ms(`--duration-reveal`)로 숫자와 호가 함께 자란다. 시간은 토큰을 읽는다 —
 * 동작 줄이기에서는 토큰이 0.01ms로 접히고(tokens.css), `prefers-reduced-motion`도 따로 보아 끝 값을 바로 그린다.
 * 도는 동안 바뀌는 숫자는 눈에만 보이고(`aria-hidden`), 스크린 리더에는 끝 값 한 줄만 둔다 — 매 프레임 바뀌는 글자를
 * 읽히면 소음이다.
 *
 * `from`(KAN-368 4단계)을 주면 0이 아니라 그 값에서 센다 — 억양 결과 상세·카드 피드백이 지난번 점수에서 이번 점수로 호와 숫자를
 * 600ms에 옮긴다(올라가거나 내려간다). 같은 점수면 움직일 것이 없다. count-up이 표시 값 0에서 출발하는 동안(목표가 0이 아닐 때만)은
 * 길이 0인 둥근 끝이 12시 점으로 찍히지 않게 값 호를 `visibility: hidden`으로 둔다. 토큰 읽기는 `motion.ts`가 `StampReward`와 같이 쓴다.
 *
 * ## 지난번 눈금 (`previous`, KAN-368 3단계 2026-11-30 결정)
 *
 * 지난 기록이 있는 억양 결과 상세·카드 피드백에서만 넘긴다. 지난번 점수 자리(12시부터 시계 방향, previous/100 × 360°)에
 * 호를 가로지르는 바탕색 틈(두께 5, 반지름 47~61 — 호 49~59를 위아래로 2씩 넘긴다)과 그 바깥 잉크 1 눈금(반지름 60~68)을
 * 그린다. 시안(호 반지름 51·두께 9, 틈 44~58, 눈금 57~64)의 비율을 이 부품의 54·10에 옮긴 값이다. 눈금이 viewBox 120을
 * 넘으므로 svg는 overflow visible이다(다른 요소는 반지름 59 안이라 넘지 않는다). 「지난번 n점」 글자는 부르는 쪽이
 * 고리 밖 한 줄로 따로 적는다. 넘기지 않으면 SVG·DOM은 이 prop이 생기기 전과 같다.
 */

import { useEffect, useState, type CSSProperties } from 'react'
import { instantReveal, revealMs } from './motion'

export interface ScoreDonutProps {
  score: number
  /** 원 지름(px). 기본은 레벨 테스트 결과의 96. 큰 글자에서는 글자와 함께 커진다 */
  size?: number
  /** 스크린 리더에만 읽히는 이름 (예: 「종합 점수」). 화면에서는 배치가 이름을 말한다 */
  label?: string
  /** 0 → N점 count-up. 결과 화면 진입 움직임 (2·4·5단계) */
  countUp?: boolean
  /** 지난번 점수 — 있으면 그 자리에 틈과 바깥 눈금을 그린다 (KAN-368 3단계). 0~100으로 가둔다 */
  previous?: number
  /** count-up 시작 값 — 없으면 0. 결과 상세가 지난번 점수에서 이번 점수로 호를 옮길 때 쓴다 (KAN-368 4단계) */
  from?: number
}

const RADIUS = 54
const CIRCUMFERENCE = 2 * Math.PI * RADIUS
/** 지난번 틈·눈금의 반지름 구간 (viewBox 단위) */
const GAP_RADII = [47, 61] as const
const TICK_RADII = [60, 68] as const

/** 지난번 점수 자리의 화면 각도 단위 벡터 — 12시가 (0, −1), 시계 방향 */
function previousDirection(previous: number): { x: number; y: number } {
  const a = (Math.min(Math.max(previous, 0), 100) / 100) * 2 * Math.PI
  return { x: Math.sin(a), y: -Math.cos(a) }
}

export function ScoreDonut({ score, size, label, countUp = false, previous, from = 0 }: ScoreDonutProps) {
  const shown = useCountUp(score, countUp, from)
  // 서버가 0~100을 보장하지만, 배포 사고로 벗어난 값이 오면 원호가 한 바퀴를 넘어 그려진다. 그림만 가둔다 —
  // 숫자는 받은 그대로 보여야 이상을 알아챌 수 있다.
  const filled = Math.min(Math.max(shown, 0), 100)
  const style =
    size === undefined
      ? undefined
      : ({ '--score-donut-size': `${size}px`, '--score-donut-scale': size / 96 } as CSSProperties)

  return (
    <div className="score-donut" style={style}>
      <svg className="score-donut__ring" viewBox="0 0 120 120" aria-hidden="true">
        <circle className="score-donut__track" cx="60" cy="60" r={RADIUS} />
        <circle
          className="score-donut__value"
          cx="60"
          cy="60"
          r={RADIUS}
          strokeDasharray={CIRCUMFERENCE}
          strokeDashoffset={CIRCUMFERENCE * (1 - filled / 100)}
          // 숫자가 프레임마다 직접 움직이는 동안은 CSS 전환을 끈다 — 켜 두면 호가 숫자보다 늦게 따라온다.
          // count-up이 0에서 막 출발한 순간은 길이 0인 둥근 끝이 12시에 점으로 찍히므로 숨긴다. 실제 0점·count-up 아님은 그대로다
          style={countUp ? { transition: 'none', visibility: shown === 0 && score !== 0 ? 'hidden' : undefined } : undefined}
        />
        {previous !== undefined && <PreviousTick previous={previous} />}
      </svg>
      <div className="score-donut__label">
        {label !== undefined && <span className="sr-only">{label}</span>}
        {countUp ? (
          <>
            <span className="type-headline score-donut__score" aria-hidden="true">
              {shown}점
            </span>
            <span className="sr-only">{score}점</span>
          </>
        ) : (
          <span className="type-headline score-donut__score">{score}점</span>
        )}
      </div>
    </div>
  )
}

/**
 * 틈과 눈금. svg가 CSS로 −90° 돌아 있으므로(12시 시작) 화면 방향 (x, y)를 svg 안 좌표 (−y, x)로 옮겨 그린다
 */
function PreviousTick({ previous }: { previous: number }) {
  const { x, y } = previousDirection(previous)
  const at = (r: number) => ({ x: 60 - y * r, y: 60 + x * r })
  const line = (radii: readonly [number, number]) => {
    const [a, b] = [at(radii[0]), at(radii[1])]
    return { x1: a.x, y1: a.y, x2: b.x, y2: b.y }
  }
  return (
    <>
      <line className="score-donut__previous-gap" {...line(GAP_RADII)} />
      <line className="score-donut__previous-tick" {...line(TICK_RADII)} />
    </>
  )
}

/** from(기본 0)에서 target까지 정수로 센다. 꺼져 있거나 동작 줄이기면 처음부터 target이다 */
function useCountUp(target: number, enabled: boolean, from: number): number {
  const [value, setValue] = useState(() => (enabled && !instantReveal() ? from : target))
  useEffect(() => {
    if (!enabled || instantReveal()) {
      setValue(target)
      return
    }
    const duration = revealMs()
    let frame = 0
    const start = performance.now()
    const tick = (now: number) => {
      const t = Math.min((now - start) / duration, 1)
      // --ease-out(0, 0, 0.2, 1)에 가까운 감속 — 끝으로 갈수록 천천히 멈춘다
      const eased = 1 - (1 - t) ** 3
      setValue(Math.round(from + (target - from) * eased))
      if (t < 1) frame = requestAnimationFrame(tick)
    }
    setValue(from)
    frame = requestAnimationFrame(tick)
    return () => cancelAnimationFrame(frame)
  }, [target, enabled, from])
  return value
}
