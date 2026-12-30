import type { Prize } from '../types';

export interface SpinTarget {
  prizeIndex: number;
  prize: Prize;
  targetRotationDegrees: number;
  extraTurns: number;
  durationMillis: number;
}

function secureRandomUnit(): number {
  if (typeof window !== 'undefined' && window.crypto?.getRandomValues) {
    const buffer = new Uint32Array(1);
    window.crypto.getRandomValues(buffer);
    return buffer[0] / 0x100000000;
  }
  return Math.random();
}

export function normalizeAngle(degrees: number): number {
  const mod = degrees % 360;
  return mod < 0 ? mod + 360 : mod;
}

export function isPrizeAvailable(prize: Prize, allowRepeat: boolean): boolean {
  if (allowRepeat) return true;
  if (prize.quantity === null) return true;
  return (prize.remainingQuantity ?? 0) > 0;
}

export function getActivePrizes(prizes: Prize[], allowRepeat: boolean): Prize[] {
  return prizes.filter((p) => isPrizeAvailable(p, allowRepeat));
}

export function calculateProbabilities(activePrizes: Prize[], allowRepeat: boolean): number[] {
  if (activePrizes.length === 0) return [];
  if (allowRepeat) {
    const equal = 1 / activePrizes.length;
    return activePrizes.map(() => equal);
  }
  const weights = activePrizes.map((p) => (p.quantity === null ? 1 : Math.max(0, p.remainingQuantity ?? 0)));
  const total = weights.reduce((acc, w) => acc + w, 0);
  if (total <= 0) {
    const equal = 1 / activePrizes.length;
    return activePrizes.map(() => equal);
  }
  return weights.map((w) => w / total);
}

export function pickWinnerIndex(activePrizes: Prize[], allowRepeat: boolean): number {
  if (activePrizes.length <= 1) return 0;

  if (allowRepeat) {
    return Math.floor(secureRandomUnit() * activePrizes.length);
  }

  const weights = activePrizes.map((p) => (p.quantity === null ? 1 : Math.max(0, p.remainingQuantity ?? 0)));
  const totalWeight = weights.reduce((acc, w) => acc + w, 0);
  if (totalWeight <= 0) {
    return Math.floor(secureRandomUnit() * activePrizes.length);
  }

  const target = Math.floor(secureRandomUnit() * totalWeight);
  let cumulative = 0;
  for (let i = 0; i < weights.length; i++) {
    cumulative += weights[i];
    if (target < cumulative) {
      return i;
    }
  }
  return activePrizes.length - 1;
}

export function computeTargetRotation(
  currentRotationDegrees: number,
  prizeCount: number,
  winnerIndex: number,
  extraTurns: number,
  jitterRatio = 0
): number {
  const safeIndex = Math.max(0, Math.min(prizeCount - 1, winnerIndex));
  const safeJitter = Math.max(-0.32, Math.min(0.32, jitterRatio));
  const sweepAngle = 360 / prizeCount;

  const desiredMod = normalizeAngle(270 - (safeIndex + 0.5 + safeJitter) * sweepAngle);
  const currentMod = normalizeAngle(currentRotationDegrees);
  const delta = normalizeAngle(desiredMod - currentMod);

  return currentRotationDegrees + extraTurns * 360 + delta;
}

export function calculateSpinTarget(
  currentRotationDegrees: number,
  activePrizes: Prize[],
  allowRepeat: boolean
): SpinTarget {
  const winnerIndex = pickWinnerIndex(activePrizes, allowRepeat);
  const extraTurns = 5 + Math.floor(secureRandomUnit() * 4);
  const durationMillis = 4200 + Math.floor(secureRandomUnit() * 1600);
  const jitterRatio = secureRandomUnit() * 0.5 - 0.25;

  return {
    prizeIndex: winnerIndex,
    prize: activePrizes[winnerIndex],
    targetRotationDegrees: computeTargetRotation(
      currentRotationDegrees,
      activePrizes.length,
      winnerIndex,
      extraTurns,
      jitterRatio
    ),
    extraTurns,
    durationMillis,
  };
}

export function getIndexAtTopPointer(rotationDegrees: number, prizeCount: number): number {
  if (prizeCount <= 0) return -1;
  if (prizeCount === 1) return 0;
  const sweepAngle = 360 / prizeCount;
  const pointerAngleInWheel = normalizeAngle(270 - rotationDegrees);
  return Math.max(0, Math.min(prizeCount - 1, Math.floor(pointerAngleInWheel / sweepAngle)));
}
