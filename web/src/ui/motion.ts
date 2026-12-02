/**
 * JS로 도는 움직임(숫자 count-up·전환 타이머)이 시간 토큰을 읽는 곳 (KAN-368 4단계, `ScoreDonut`에서 꺼냈다).
 *
 * CSS 움직임은 토큰을 바로 쓰고, JS는 여기서 같은 토큰을 ms로 읽는다 — 동작 줄이기에서는 토큰이 0.01ms로 접히고(tokens.css)
 * `prefers-reduced-motion`도 따로 보아 끝 상태를 바로 그린다. 그래서 CSS와 JS가 같은 기준으로 「연출 없음」을 정한다.
 */

/** 토큰을 읽지 못할 때(jsdom 등)의 값 — tokens.css와 같다 */
const FALLBACK_MS: Record<string, number> = {
  '--duration-press': 75,
  '--duration-fast': 150,
  '--duration-base': 300,
  '--duration-reveal': 600,
}

function reducedMotion(): boolean {
  return typeof window.matchMedia === 'function' && window.matchMedia('(prefers-reduced-motion: reduce)').matches
}

/** 시간 토큰(ms). 동작 줄이기에서는 0.01ms로 접힌다 */
export function durationMs(token: '--duration-press' | '--duration-fast' | '--duration-base' | '--duration-reveal'): number {
  const raw = getComputedStyle(document.documentElement).getPropertyValue(token).trim()
  const ms = raw.endsWith('ms') ? parseFloat(raw) : raw.endsWith('s') ? parseFloat(raw) * 1000 : NaN
  return Number.isFinite(ms) ? ms : FALLBACK_MS[token]
}

/** `--duration-reveal` 토큰(ms) */
export function revealMs(): number {
  return durationMs('--duration-reveal')
}

/** 연출 없이 끝 상태를 바로 그릴지 — 동작 줄이기이거나 토큰이 접혀 있으면 */
export function instantReveal(): boolean {
  return reducedMotion() || revealMs() < 1
}
