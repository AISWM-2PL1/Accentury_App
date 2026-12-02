/**
 * 억양 학습 피드백 순수 로직 (KAN-254 1단계) — 채점 응답(KAN-267)을 화면이 고를 분기·코멘트 문장·대사 위
 * 강조 위치로 바꾼다. 코멘트 문구는 서버가 아니라 클라이언트가 만든다(2026-10-12 결정).
 */

import type { IntonationAttempt, PitchFeedbackItem } from './intonationApi'

export type AttemptOutcome =
  | { kind: 'processing' }
  | { kind: 'completed'; score: number; feedback: PitchFeedbackItem[]; previousScore: number | null }
  | { kind: 'misread' }
  | { kind: 'quiet' }
  | { kind: 'failed'; code: string | null }

/** 화면 분기. 오독·조용함만 따로 문구를 주고 나머지 실패는 code만 넘긴다(출구는 모두 [다시 녹음]). */
export function attemptOutcome(a: IntonationAttempt): AttemptOutcome {
  if (a.status === 'PROCESSING') return { kind: 'processing' }
  if (a.status === 'COMPLETED') {
    // 모양 검증을 통과했다면 score는 있다 — 직접 만든 값이 들어와도 빈 피드백 화면을 그리지 않게 막는다
    if (a.score === undefined) return { kind: 'failed', code: null }
    return { kind: 'completed', score: a.score, feedback: a.pitchFeedback ?? [], previousScore: a.previousScore ?? null }
  }
  const code = a.error?.code ?? null
  if (code === 'ANALYSIS_MISREAD') return { kind: 'misread' }
  if (code === 'AUDIO_TOO_QUIET') return { kind: 'quiet' }
  return { kind: 'failed', code }
}

/**
 * 직전 대비 보이는 문장, 줄 단위 (KAN-368 3단계, 2026-11-30 결정 — 옛 「▲9」「▼3」「±0」 기호 표기를 대체).
 * 첫 시도면 「첫 기록」 한 줄, 같으면 「지난번과 같아요」 한 줄, 오르내리면 「지난번보다」 / 「n점 올랐어요·내려갔어요」 두 줄.
 * 스크린 리더 문장은 [deltaDescription]이 따로 만든다
 */
export function deltaSentence(score: number, previousScore: number | null): string[] {
  if (previousScore === null) return ['첫 기록']
  const d = score - previousScore
  if (d === 0) return ['지난번과 같아요']
  return ['지난번보다', `${Math.abs(d)}점 ${d > 0 ? '올랐어요' : '내려갔어요'}`]
}

/** 증감의 스크린 리더 문장. 첫 시도(직전 없음)면 「첫 기록」 */
export function deltaDescription(score: number, previousScore: number | null): string {
  if (previousScore === null) return '첫 기록'
  const d = score - previousScore
  if (d === 0) return `지난번 ${previousScore}점과 같음`
  return `지난번 ${previousScore}점보다 ${Math.abs(d)}점 ${d > 0 ? '상승' : '하락'}`
}

// 음절 글자 뒤 조사(을/를)를 받침으로 고르지 않으려고 「글자」 음절 꼴로 쓴다
/** 코멘트에서 어절 이름을 뺀 조언 한 문장 — [feedbackComment]가 어절 이름을 붙인다 (옛 성적표 「다시 연습할 대사」 카드 조언 줄은 KAN-368 1단계에서 없앴다) */
export function feedbackAdvice(item: PitchFeedbackItem): string {
  const { raise, lower } = item
  if (item.split) return '경남 화자마다 높이는 음절이 달라요. 편하게 말해도 괜찮아요'
  if (raise !== null && lower !== null) return `「${raise}」 음절을 더 높이고 「${lower}」 음절은 낮춰 보세요`
  if (raise !== null) return `「${raise}」 음절을 더 높여 보세요`
  if (lower !== null) return `「${lower}」 음절을 낮춰 보세요`
  return '가장 높은 음절은 맞았어요. 나머지 높낮이를 가이드 곡선에 맞춰 보세요'
}

export function feedbackComment(item: PitchFeedbackItem): string {
  return `${item.word}: ${feedbackAdvice(item)}`
}

export interface SyllableMark {
  /** dialect 문자열 안의 인덱스 */
  index: number
  mark: 'raise' | 'lower'
  /** 코멘트 목록 번호 (1부터, pitchFeedback 순서) */
  commentNo: number
}

/**
 * 대사 위 강조 위치 (3단계에서 씀). 서버가 인덱스 대신 글자를 주므로(2026-10-10 서버 결정) 여기서 찾는다.
 * 같은 어절이 두 번 나오는 대사를 위해 어절은 직전에 찾은 위치 뒤에서부터 찾는다. 못 찾으면 그 표시만 건너뛴다.
 */
export function syllableMarks(dialect: string, feedback: PitchFeedbackItem[]): SyllableMark[] {
  const marks: SyllableMark[] = []
  let from = 0
  feedback.forEach((item, i) => {
    const start = dialect.indexOf(item.word, from)
    if (start < 0) return
    from = start + item.word.length
    const add = (syllable: string | null, mark: SyllableMark['mark']) => {
      const offset = syllable === null ? -1 : item.word.indexOf(syllable)
      if (offset >= 0) marks.push({ index: start + offset, mark, commentNo: i + 1 })
    }
    add(item.raise, 'raise')
    // 같은 글자를 올리고 내리라는 표시는 모순이라 raise만 남긴다
    if (item.lower !== item.raise) add(item.lower, 'lower')
  })
  return marks
}

// ── 억양 성적표 (KAN-347 5-4, 확정된 결정 「세트 점수」「성적표 별」 2026-11-16) ──────────────────

/** 「이번 스탬프」 별 경계 — KAN-359 구간 요약 `starThresholds`가 없을 때의 앱 상수 (5-6) */
export const STAR_THRESHOLDS: readonly number[] = [30, 70]

/** 점수 → 별 1~3. 첫 경계 미만 ★1, 둘째 미만 ★2, 그 이상 ★3 (0점이어도 ★1). 경계가 두 개가 아니면 앱 상수 */
export function starsForScore(score: number, thresholds?: readonly number[] | null): number {
  const [low, high] = thresholds?.length === 2 ? thresholds : STAR_THRESHOLDS
  return score < low ? 1 : score < high ? 2 : 3
}

/**
 * 성적표 점수 = 이번에 녹음한 대사 전부의 채점 `score` 평균 반올림(0.5는 올림, KAN-359 세트 점수와 같은 식).
 * 한 대사라도 점수가 없으면(분석 중·다시 녹음 필요·확인 필요) null — 대사 일부만의 평균을 스탬프 점수로 보이지 않는다
 */
export function reportScore(scores: (number | null)[]): number | null {
  if (scores.length === 0 || scores.some((s) => s === null)) return null
  return Math.round((scores as number[]).reduce((a, b) => a + b, 0) / scores.length)
}

/**
 * 성적표 「다시 연습」 행(KAN-368 1단계, 옛 「다시 연습할 대사」 카드) — 점수가 가장 낮은 대사의 위치, 동점이면 앞 대사. 점수 있는 대사가 없거나
 * 최저점도 ★3 경계 이상이면(전부 잘 읽었으면) null — 100점 대사를 다시 연습하라고 내밀지 않는다
 */
export function practiceIndex(scores: (number | null)[], thresholds?: readonly number[] | null): number | null {
  let pick: number | null = null
  scores.forEach((s, i) => {
    if (s !== null && (pick === null || s < scores[pick]!)) pick = i
  })
  return pick !== null && starsForScore(scores[pick]!, thresholds) < 3 ? pick : null
}

// ── 성적표 미완료 대사 (KAN-368 1단계, 2026-11-30 결정 「A안 결과 먼저」) ──────────────────

/** 채점이 끝나지 않은 대사의 결과 상태 (`CardResult['outcome']`에서 completed를 뺀 것) */
export type PendingOutcome = 'processing' | 'misread' | 'quiet' | 'failed' | 'timeout'

/** 미완료 대사 상태 문구 — 성적표 행의 점수 자리와 점선 상자 접근성 이름에 쓴다 (KAN-254 5단계 목록 행 문구 그대로) */
export const PENDING_STATUS: Record<PendingOutcome, string> = {
  processing: '분석 중',
  misread: '다시 녹음 필요',
  quiet: '다시 녹음 필요',
  failed: '다시 녹음 필요',
  timeout: '확인 필요',
}

/** 점선 상자 문구. 설명은 두 줄(시안 A3의 「…채점을」 줄바꿈 꼴) */
export interface PendingBoxCopy {
  title: string
  note: (n: number) => [string, string]
  action: string
}

const RERECORD: PendingBoxCopy = {
  title: '다시 녹음해 주세요',
  note: (n) => [`${n}번째 대사의 채점을`, '마치지 못했어요.'],
  action: '다시 녹음하기',
}

export const PENDING_BOX: Record<PendingOutcome, PendingBoxCopy> = {
  misread: RERECORD,
  quiet: RERECORD,
  failed: RERECORD,
  timeout: { title: '다시 확인해 주세요', note: (n) => [`${n}번째 대사의 분석이`, '오래 걸리고 있어요.'], action: '다시 확인하기' },
  processing: { title: '분석하고 있어요', note: (n) => [`${n}번째 대사를`, '분석하는 중이에요.'], action: '분석 화면 보기' },
}

/** 점선 상자 아래 안내 — 채점된 대사가 하나도 없으면 둘째 줄만 */
export const PENDING_NOTE_SCORED = '채점된 대사 점수는 남아 있어요.'
export const PENDING_NOTE_TOTAL = '전체 점수와 별은 아직 정해지지 않았어요.'

/** 사용자가 손댈 수 있는 것부터 — 다시 녹음 필요 > 확인 필요 > 분석 중 */
const PENDING_RANK: Record<PendingOutcome, number> = { misread: 0, quiet: 0, failed: 0, timeout: 1, processing: 2 }

/**
 * 점선 상자가 가리킬 대사 위치 — 미완료 대사 중 상태 우선순위가 가장 높은 것, 같으면 앞 대사.
 * 미완료 대사가 없으면 null. `outcomes`는 대사 순서, 회신 없는 대사는 null
 */
export function pendingIndex(outcomes: (PendingOutcome | 'completed' | null)[]): number | null {
  let pick: number | null = null
  outcomes.forEach((o, i) => {
    if (o === null || o === 'completed') return
    if (pick === null || PENDING_RANK[o] < PENDING_RANK[outcomes[pick] as PendingOutcome]) pick = i
  })
  return pick
}
