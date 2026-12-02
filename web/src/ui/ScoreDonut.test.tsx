import { act, render, screen } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { previousLabelTop, ScoreDonut } from './ScoreDonut'

/** 동작 줄이기 설정을 흉내 낸다. jsdom에는 matchMedia가 없다 */
function mockReducedMotion(reduce: boolean) {
  vi.stubGlobal('matchMedia', (query: string) => ({ matches: reduce && query.includes('reduce'), media: query }))
}

afterEach(() => {
  vi.unstubAllGlobals()
  vi.useRealTimers()
})

function dashOffset(container: HTMLElement): number {
  return Number(container.querySelector('.score-donut__value')!.getAttribute('stroke-dashoffset'))
}

describe('ScoreDonut', () => {
  it('가운데 「N점」과 스크린 리더 이름을 그린다 — 레벨 테스트 결과 마크업 그대로', () => {
    const { container } = render(<ScoreDonut score={72} label="종합 점수" />)
    expect(screen.getByText('72점')).toHaveClass('type-headline', 'score-donut__score')
    expect(screen.getByText('종합 점수')).toHaveClass('sr-only')
    // r 54 원 둘레의 28%가 남는다
    expect(dashOffset(container)).toBeCloseTo(2 * Math.PI * 54 * 0.28, 3)
    // 크기를 주지 않으면 결과 화면 기본(96)이라 인라인 크기가 없다
    expect(container.querySelector('.score-donut')).not.toHaveAttribute('style')
  })

  it('원호는 0~100으로 가두고 숫자는 받은 그대로 둔다', () => {
    const { container } = render(<ScoreDonut score={130} />)
    expect(dashOffset(container)).toBe(0)
    expect(screen.getByText('130점')).toBeInTheDocument()
  })

  it('size를 주면 크기·배율 변수만 바뀐다', () => {
    const { container } = render(<ScoreDonut score={50} size={144} />)
    const style = (container.querySelector('.score-donut') as HTMLElement).style
    expect(style.getPropertyValue('--score-donut-size')).toBe('144px')
    expect(style.getPropertyValue('--score-donut-scale')).toBe('1.5')
  })

  it('count-up은 0점에서 시작해 600ms 뒤 끝 값에 닿는다', () => {
    mockReducedMotion(false)
    vi.useFakeTimers({ toFake: ['requestAnimationFrame', 'cancelAnimationFrame', 'performance'] })
    const { container } = render(<ScoreDonut score={80} countUp />)
    expect(container.querySelector('.score-donut__score')).toHaveTextContent('0점')
    // 도는 숫자는 읽히지 않고 끝 값 한 줄만 읽힌다
    expect(container.querySelector('.score-donut__score')).toHaveAttribute('aria-hidden', 'true')
    expect(screen.getByText('80점')).toHaveClass('sr-only')

    act(() => {
      vi.advanceTimersByTime(300)
    })
    const mid = Number(container.querySelector('.score-donut__score')!.textContent!.replace('점', ''))
    expect(mid).toBeGreaterThan(0)
    expect(mid).toBeLessThan(80)

    act(() => {
      vi.advanceTimersByTime(400)
    })
    expect(container.querySelector('.score-donut__score')).toHaveTextContent('80점')
    expect(dashOffset(container)).toBeCloseTo(2 * Math.PI * 54 * 0.2, 3)
  })

  it('동작 줄이기면 count-up이 끝 값으로 바로 그린다', () => {
    mockReducedMotion(true)
    const { container } = render(<ScoreDonut score={80} countUp />)
    expect(container.querySelector('.score-donut__score')).toHaveTextContent('80점')
  })

  it('previous가 없으면 틈·눈금이 없다 — svg 자식은 바탕 원·호 둘뿐 (다른 쓰는 곳 마크업 그대로)', () => {
    const { container } = render(<ScoreDonut score={64} size={44} />)
    expect(container.querySelector('line')).toBeNull()
    expect(Array.from(container.querySelector('svg')!.children).map((c) => c.getAttribute('class'))).toEqual([
      'score-donut__track',
      'score-donut__value',
    ])
  })

  it('previous가 있으면 그 자리(12시부터 시계 방향)에 바탕색 틈과 바깥 눈금을 그린다 (KAN-368 3단계)', () => {
    const { container } = render(<ScoreDonut score={78} size={144} previous={25} />)
    const gap = container.querySelector('.score-donut__previous-gap')!
    const tick = container.querySelector('.score-donut__previous-tick')!
    // 25점 = 화면 3시. svg는 −90° 돌아 있어 svg 안에서는 6시(아래) 방향이다
    expect(Number(gap.getAttribute('x1'))).toBeCloseTo(60, 5)
    expect(Number(gap.getAttribute('y1'))).toBeCloseTo(60 + 47, 5)
    expect(Number(gap.getAttribute('y2'))).toBeCloseTo(60 + 61, 5)
    expect(Number(tick.getAttribute('y1'))).toBeCloseTo(60 + 60, 5)
    expect(Number(tick.getAttribute('y2'))).toBeCloseTo(60 + 68, 5)
    // 라벨 top = 눈금 바깥 끝 화면 y × (144/120) + 4 — 64점은 시안 식 (60 − 68·cos 230.4°)·1.2 + 4
    expect(previousLabelTop(25, 144)).toBeCloseTo(60 * 1.2 + 4, 5)
    expect(previousLabelTop(64, 144)).toBeCloseTo((60 - 68 * Math.cos(0.64 * 2 * Math.PI)) * 1.2 + 4, 5)
  })
})
