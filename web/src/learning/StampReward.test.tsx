import { StrictMode } from 'react'
import { act, render, screen } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { StampReward } from './StampReward'
import type { CourseStarsChange } from './travel'

/** 동작 줄이기 설정을 흉내 낸다. jsdom에는 matchMedia가 없다 */
function mockReducedMotion(reduce: boolean) {
  vi.stubGlobal('matchMedia', (query: string) => ({ matches: reduce && query.includes('reduce'), media: query }))
}

afterEach(() => {
  vi.unstubAllGlobals()
  vi.useRealTimers()
})

const count = () => document.querySelector('.stamp-reward__count')!
const bar = () => screen.getByRole('progressbar', { name: /모은 별/ })
const advance = (ms: number) =>
  act(() => {
    vi.advanceTimersByTime(ms)
  })

function renderCourse(course: CourseStarsChange) {
  vi.useFakeTimers()
  // StrictMode 이중 실행에서도 숫자가 처음부터 다시 깜빡이지 않아야 한다
  render(
    <StrictMode>
      <StampReward score={80} stars={2} course={course} />
    </StrictMode>,
  )
}

describe('StampReward 「모은 별」 숫자 전 → 후 (KAN-368 4단계)', () => {
  it('기본: 「7 / 21」 → 1050ms 「7 → 10 / 21」 → 1350ms 「10 / 21」, aria-valuenow는 처음부터 끝 값', () => {
    mockReducedMotion(false)
    renderCourse({ course: 1, before: 7, after: 10, required: 21, unlocked: null, hasNext: true })
    expect(count()).toHaveTextContent(/^7 \/ 21$/)
    expect(count().querySelector('svg')).toBeNull()
    expect(bar()).toHaveAttribute('aria-valuenow', '10')
    advance(1_049)
    expect(count()).toHaveTextContent(/^7 \/ 21$/)
    advance(1)
    // 「→」는 글자가 아니라 SVG라 글자로는 7과 10이 붙어 읽힌다(화면에서는 간격 + 화살표)
    expect(count()).toHaveTextContent(/^710 \/ 21$/)
    expect(count().querySelector('svg')).not.toBeNull()
    advance(300)
    expect(count()).toHaveTextContent(/^10 \/ 21$/)
    expect(count().querySelector('svg')).toBeNull()
    expect(count()).toHaveAttribute('aria-hidden', 'true')
  })

  it('이번에 열림: 「19개」 → 「19 → 22개」 → 「22개」, 제목은 처음부터 이름으로 읽힌다', () => {
    mockReducedMotion(false)
    renderCourse({ course: 1, before: 19, after: 22, required: 21, unlocked: 2, hasNext: true })
    expect(screen.getByRole('heading', { level: 2, name: '2코스가 열렸어요' })).toBeInTheDocument()
    expect(document.querySelector('.stamp-reward__unlock-text')).toHaveAttribute('aria-hidden', 'true')
    expect(count()).toHaveTextContent(/^19개$/)
    expect(bar()).toHaveAttribute('aria-valuenow', '21')
    expect(bar()).toHaveAttribute('aria-valuetext', '별 22개')
    advance(1_050)
    expect(count()).toHaveTextContent(/^1922개$/)
    advance(300)
    expect(count()).toHaveTextContent(/^22개$/)
  })

  it('막대는 끝 폭으로 그리고 전 비율을 --bar-from(전 / 후)으로 넘긴다 — 1을 넘지 않는다', () => {
    mockReducedMotion(false)
    renderCourse({ course: 1, before: 7, after: 14, required: 21, unlocked: null, hasNext: true })
    const fill = bar().querySelector<HTMLElement>('.stamp-reward__bar-fill')!
    expect(fill.style.width).toBe(`${(14 / 21) * 100}%`)
    expect(Number(fill.style.getPropertyValue('--bar-from'))).toBeCloseTo(0.5, 5)
  })

  it('전 = 후면 전환 없이 처음부터 끝 값', () => {
    mockReducedMotion(false)
    renderCourse({ course: 1, before: 10, after: 10, required: 21, unlocked: null, hasNext: true })
    expect(count()).toHaveTextContent(/^10 \/ 21$/)
    advance(1_050)
    expect(count()).toHaveTextContent(/^10 \/ 21$/)
    expect(count().querySelector('svg')).toBeNull()
  })

  it('동작 줄이기면 처음부터 끝 값', () => {
    mockReducedMotion(true)
    renderCourse({ course: 1, before: 19, after: 22, required: 21, unlocked: 2, hasNext: true })
    expect(count()).toHaveTextContent(/^22개$/)
  })
})
