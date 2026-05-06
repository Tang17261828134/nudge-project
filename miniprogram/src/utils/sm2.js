const INTERVALS = [5 * 60, 30 * 60, 12 * 60 * 60, 1 * 24 * 60 * 60, 2 * 24 * 60 * 60, 4 * 24 * 60 * 60, 7 * 24 * 60 * 60, 15 * 24 * 60 * 60, 30 * 24 * 60 * 60]

export function calculateNextReview(stage, ef, q) {
  let newEf = ef + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))
  newEf = Math.max(1.3, Math.min(2.5, newEf))

  let newStage = stage
  let nextReviewAt = Date.now()

  if (q >= 3) {
    newStage = Math.min(stage + 1, 8)
    const interval = INTERVALS[newStage] * newEf
    nextReviewAt = Date.now() + interval * 1000
  } else {
    newStage = 0
    const interval = INTERVALS[0] * newEf
    nextReviewAt = Date.now() + interval * 1000
  }

  return {
    stage: newStage,
    ef: newEf,
    nextReviewAt
  }
}

export function calculateQ(isCorrect, timeSpent, usedHint = false) {
  let q = 5
  
  if (!isCorrect) {
    q = 2
  }
  
  if (timeSpent > 10000) {
    q = Math.max(0, q - 1)
  }
  
  if (usedHint) {
    q = Math.max(0, q - 1)
  }
  
  return q
}
