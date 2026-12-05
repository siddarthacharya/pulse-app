/**
 * Number of started minutes for an elapsed call.
 * 0 seconds -> 0; 1..60 -> 1; 61..120 -> 2.
 */
export function startedMinutes(elapsedSeconds: number): number {
  if (elapsedSeconds <= 0) return 0;
  return Math.ceil(elapsedSeconds / 60);
}

/**
 * Calculates how many additional rupees should be debited.
 * Repeated heartbeats in the same billing minute return 0.
 */
export function additionalCharge(elapsedSeconds: number, alreadyBilledMinutes: number): number {
  return Math.max(0, startedMinutes(elapsedSeconds) - alreadyBilledMinutes);
}
