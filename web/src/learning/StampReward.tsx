/**
 * 스탬프 성적표의 보상 부분 (KAN-347 4-4, 시안 s-15-A·s-07-A, 움직임 타일 12 → KAN-368 2단계 시안 A1·A2). 단어 성적표(4단계)와
 * 억양 성적표(5단계 5-4)가 같이 쓴다 — 그래서 단어 응답이 아니라 숫자만 받는다.
 *
 * - 점수 원 144(이번 시도 점수) → 별 3칸 30(이번 시도 별)이 최소 220 높이 영역 가운데 → 「모은 별」 줄(최고 기록 기준, KAN-359 구간 요약).
 * - 「모은 별」 줄은 세 경우다(KAN-368 2단계, 2026-11-30 결정). 「이번 스탬프 +n」은 쓰지 않고, 전 → 후는 움직이는 300ms 동안만 보인다(아래).
 *   기본(after < required): 「after / required」 + 막대 + (다음 코스가 있으면) 「다음 코스까지 별 n개가 남았어요.」
 *   이번에 열림(unlocked): 열린 자물쇠 + 「n코스가 열렸어요」 제목 줄 + 「after개」 + 막대 100%
 *   이미 닿아 있음(이미 열린 코스 재도전·마지막 코스): 「after개」 + 막대 100%
 * - 움직임 (KAN-368 4단계, t = 화면이 선 순간부터, 시간은 전부 토큰):
 *   0~600ms 점수 원 0 → 점수(`countUp`) / 600~1050ms 채운 별이 150ms 간격으로 하나씩 scale 0 → 1(각 150ms, 빈 별은 처음부터)
 *   / 1050~1350ms 막대 전 → 후(scaleX), 숫자 「전 → 후」, 자물쇠 고리 열림(지도 `travel-shackle-open`), 「n코스가 열렸어요」 왼쪽부터 드러남.
 *   나타남은 scale·clip-path·visibility로만 만든다(반투명 없음). 동작 줄이기면 처음부터 끝 상태다.
 * - 숫자(`aria-hidden`) 3단계: 「7 / 21」 → 「7 → 10 / 21」 → 「10 / 21」, 닿았으면 「19개」 → 「19 → 22개」 → 「22개」, 전 = 후면 끝 값만.
 *   기본 경우 아래 줄 「다음 코스까지 별 n개가 남았어요.」도 같은 1050ms에 한 번 전 값(required − before) → 끝 값으로 바뀐다(2026-12-03).
 *   열림·이미 닿아 있음·마지막 코스는 처음부터 이 줄이 없다(잠깐 보였다 지우면 아래가 밀린다).
 *   CSS 시점과 같은 토큰으로 JS 타이머 두 개가 바꾼다(`motion.ts`). 값은 막대 `aria-valuenow`가 처음부터 끝 값으로 나른다.
 * - 「n코스가 열렸어요」 글자는 드러나기 전 `visibility: hidden`이라 접근성 트리에서 빠진다 — 그래서 보이는 글자는 `aria-hidden`,
 *   제목 이름은 `aria-label`로 처음부터 읽힌다. 막대 `aria-valuetext`는 「별 n개」만 말한다(제목과 같은 문장을 두 번 읽지 않게).
 * - `stars`가 null이면 별 칸을, `course`가 null이면 「모은 별」 줄을 그리지 않는다(서버 필드 전 동작 4-5·5-6).
 */

import { useEffect, useState, type CSSProperties } from 'react'
import { ScoreDonut, Stars } from '../ui'
import { ArrowRightIcon, LockIcon } from '../ui/icons'
import { durationMs, instantReveal } from '../ui/motion'
import type { CourseStarsChange } from './travel'

export interface StampRewardProps {
  /** 이번 시도 점수 0~100 */
  score: number
  /** 이번 시도 별 1~3. null이면 숨긴다 */
  stars: number | null
  /** 코스 별 전후. null이면 숨긴다 */
  course: CourseStarsChange | null
}

export function StampReward({ score, stars, course }: StampRewardProps) {
  return (
    <div className="stamp-reward">
      <div className="stamp-reward__score">
        <ScoreDonut score={score} size={144} label="이번 점수" countUp />
        {stars !== null && (
          <div className="stamp-reward__stars">
            <Stars count={stars} size={30} />
          </div>
        )}
      </div>
      {course !== null && <CourseStarsLine course={course} />}
    </div>
  )
}

/** 숫자 단계 — 전 값 → 「전 → 후」(막대가 움직이는 300ms) → 끝 값 */
type CountPhase = 'before' | 'moving' | 'after'

/** 막대·숫자가 움직이기 시작하는 시점 = 점수 원(reveal) + 별 세 칸(fast × 3). CSS의 지연과 같은 식이다 */
function useCountPhase(changes: boolean): CountPhase {
  const [phase, setPhase] = useState<CountPhase>(() => (changes && !instantReveal() ? 'before' : 'after'))
  useEffect(() => {
    if (!changes || instantReveal()) {
      setPhase('after')
      return
    }
    const start = durationMs('--duration-reveal') + durationMs('--duration-fast') * 3
    const moving = setTimeout(() => setPhase('moving'), start)
    const done = setTimeout(() => setPhase('after'), start + durationMs('--duration-base'))
    return () => {
      clearTimeout(moving)
      clearTimeout(done)
    }
  }, [changes])
  return phase
}

/** 막대 비율 0~1. 닿았으면 1, 필요 별 0(이미 닿은 셈)도 1 */
function barRatio(stars: number, required: number): number {
  return stars >= required ? 1 : Math.max(stars, 0) / required
}

function CourseStarsLine({ course }: { course: CourseStarsChange }) {
  const { before, after, required, unlocked, hasNext } = course
  const reached = after >= required
  const phase = useCountPhase(before !== after)
  const ratio = barRatio(after, required)
  const max = Math.max(required, 1)
  // 막대는 끝 폭으로 그리고 처음에만 전 비율로 줄여 둔다(scaleX). 별이 줄어든 응답은 없다고 보되 1을 넘지 않게 가둔다
  const fromScale = ratio === 0 ? 1 : Math.min(barRatio(before, required) / ratio, 1)
  const unit = reached ? '개' : ` / ${required}`
  return (
    <div className="stamp-reward__course" data-before={before}>
      {unlocked !== null && (
        <h2 className="stamp-reward__unlock" aria-label={`${unlocked}코스가 열렸어요`}>
          <LockIcon size={24} />
          <span className="stamp-reward__unlock-text" aria-hidden="true">
            {unlocked}코스가 열렸어요
          </span>
        </h2>
      )}
      <div className="stamp-reward__course-head">
        <span>모은 별</span>
        <span className="stamp-reward__count" aria-hidden="true">
          {phase === 'after' ? after : before}
          {phase === 'moving' && (
            <>
              <ArrowRightIcon size={16} />
              {after}
            </>
          )}
          {unit}
        </span>
      </div>
      <div
        className="stamp-reward__bar"
        role="progressbar"
        aria-label={hasNext ? '다음 코스까지 모은 별' : '모은 별'}
        aria-valuemin={0}
        // 필요 별 0(세트 0개 코스)이면 범위가 0~0이 되어 화면 100%와 어긋난다 — 최대를 1로 가두고 닿았으면 끝까지 (KAN-368 리뷰)
        aria-valuemax={max}
        aria-valuenow={reached ? max : Math.min(Math.max(after, 0), max)}
        aria-valuetext={reached ? `별 ${after}개` : undefined}
      >
        <span
          className="stamp-reward__bar-fill"
          style={{ width: `${ratio * 100}%`, '--bar-from': fromScale } as CSSProperties}
        />
      </div>
      {!reached && hasNext && (
        <p className="stamp-reward__note">
          {/* 남은 별도 숫자와 같은 순간(1050ms)에 전 → 후로 바뀐다. 전 값 동안은 보이는 문장을 aria-hidden으로 두고 끝 값 문장을
              sr-only로 함께 둔다 — 스크린 리더에는 처음부터 끝 값이다. 바뀐 뒤에는 끝 값 문장 하나만 남는다 (KAN-368 4단계, 2026-12-03) */}
          {phase === 'before' ? (
            <>
              <span aria-hidden="true">다음 코스까지 별 {required - before}개가 남았어요.</span>
              <span className="sr-only">다음 코스까지 별 {required - after}개가 남았어요.</span>
            </>
          ) : (
            `다음 코스까지 별 ${required - after}개가 남았어요.`
          )}
        </p>
      )}
    </div>
  )
}

/**
 * 앱 바 오른쪽 「스탬프 완료」 (s-15-A·s-07-A). 앱 바는 `main.tsx`가 `App` 밖에 한 번 그리므로, 출석 배지(`.streak-badge`)처럼
 * 이 글자를 앱 바 위 고정 위치에 둔다. 성적표가 그리는 동안만 보인다
 */
export function StampDoneBadge() {
  return <span className="type-caption stamp-done-badge">스탬프 완료</span>
}
