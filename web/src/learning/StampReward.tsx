/**
 * 스탬프 성적표의 보상 부분 (KAN-347 4-4, 시안 s-15-A·s-07-A, 움직임 타일 12 → KAN-368 2단계 시안 A1·A2). 단어 성적표(4단계)와
 * 억양 성적표(5단계 5-4)가 같이 쓴다 — 그래서 단어 응답이 아니라 숫자만 받는다.
 *
 * - 점수 원 144(이번 시도 점수) → 별 3칸 30(이번 시도 별)이 최소 220 높이 영역 가운데 → 「모은 별」 줄(최고 기록 기준, KAN-359 구간 요약).
 * - 「모은 별」 줄은 세 경우다(KAN-368 2단계, 2026-11-30 결정). 전 → 후 값과 「이번 스탬프 +n」은 글자로 쓰지 않는다.
 *   기본(after < required): 「after / required」 + 막대 + (다음 코스가 있으면) 「다음 코스까지 별 n개가 남았어요.」
 *   이번에 열림(unlocked): 열린 자물쇠 + 「n코스가 열렸어요」 제목 줄 + 「after개」 + 막대 100%
 *   이미 닿아 있음(이미 열린 코스 재도전·마지막 코스): 「after개」 + 막대 100%
 * - 움직임: 점수 원 count-up 600ms → 별이 150ms 간격으로 하나씩(각 300ms). 「모은 별」 줄은 끝 상태로 바로 그린다 — 막대 전 → 후,
 *   숫자 전 → 후, 자물쇠 열림의 새 순서는 KAN-368 4단계. 그때 쓰려고 전 값을 `data-before`로 남긴다. 시간은 전부 토큰(tokens.css).
 * - `stars`가 null이면 별 칸을, `course`가 null이면 「모은 별」 줄을 그리지 않는다(서버 필드 전 동작 4-5·5-6).
 */

import { ScoreDonut, Stars } from '../ui'
import { LockIcon } from '../ui/icons'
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

function CourseStarsLine({ course }: { course: CourseStarsChange }) {
  const { before, after, required, unlocked, hasNext } = course
  const reached = after >= required
  const percent = reached ? 100 : (Math.max(after, 0) / required) * 100
  return (
    <div className="stamp-reward__course" data-before={before}>
      {unlocked !== null && (
        <h2 className="stamp-reward__unlock">
          <LockIcon size={24} />
          {unlocked}코스가 열렸어요
        </h2>
      )}
      <div className="stamp-reward__course-head">
        <span>모은 별</span>
        <span className="stamp-reward__count" aria-hidden="true">
          {reached ? `${after}개` : `${after} / ${required}`}
        </span>
      </div>
      <div
        className="stamp-reward__bar"
        role="progressbar"
        aria-label={hasNext ? '다음 코스까지 모은 별' : '모은 별'}
        aria-valuemin={0}
        aria-valuemax={required}
        aria-valuenow={Math.min(after, required)}
        aria-valuetext={
          unlocked !== null ? `별 ${after}개를 모아 ${unlocked}코스가 열렸어요` : reached ? `별 ${after}개` : undefined
        }
      >
        <span className="stamp-reward__bar-fill" style={{ width: `${percent}%` }} />
      </div>
      {!reached && hasNext && <p className="stamp-reward__note">다음 코스까지 별 {required - after}개가 남았어요.</p>}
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
