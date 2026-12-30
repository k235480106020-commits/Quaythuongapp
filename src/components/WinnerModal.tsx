import { useEffect, useRef } from 'react';
import { WHEEL_SLICE_COLORS, type Prize } from '../types';

interface WinnerModalProps {
  prize: Prize;
  confettiEnabled: boolean;
  onClose: () => void;
  onSpinAgain: () => void;
}

interface Particle {
  x: number;
  y: number;
  vx: number;
  vy: number;
  size: number;
  rotation: number;
  vRot: number;
  color: string;
}

export function WinnerModal({ prize, confettiEnabled, onClose, onSpinAgain }: WinnerModalProps) {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);

  useEffect(() => {
    if (!confettiEnabled) return;
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const resize = () => {
      canvas.width = window.innerWidth;
      canvas.height = window.innerHeight;
    };
    resize();
    window.addEventListener('resize', resize);

    const particles: Particle[] = Array.from({ length: 85 }, (_, i) => ({
      x: Math.random() * canvas.width,
      y: -Math.random() * canvas.height * 0.5,
      vx: (Math.random() - 0.5) * 2.4,
      vy: 2.2 + Math.random() * 3.8,
      size: 6 + Math.random() * 7,
      rotation: Math.random() * Math.PI * 2,
      vRot: (Math.random() - 0.5) * 0.2,
      color: WHEEL_SLICE_COLORS[i % WHEEL_SLICE_COLORS.length],
    }));

    let frameId = 0;
    const tick = () => {
      ctx.clearRect(0, 0, canvas.width, canvas.height);
      particles.forEach((p) => {
        p.x += p.vx;
        p.y += p.vy;
        p.rotation += p.vRot;
        if (p.y > canvas.height + 20) {
          p.y = -20;
          p.x = Math.random() * canvas.width;
        }
        ctx.save();
        ctx.translate(p.x, p.y);
        ctx.rotate(p.rotation);
        ctx.fillStyle = p.color;
        ctx.fillRect(-p.size / 2, -p.size / 3, p.size, p.size * 0.66);
        ctx.restore();
      });
      frameId = window.requestAnimationFrame(tick);
    };
    frameId = window.requestAnimationFrame(tick);

    return () => {
      window.cancelAnimationFrame(frameId);
      window.removeEventListener('resize', resize);
    };
  }, [confettiEnabled]);

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/50 backdrop-blur-[2px] p-4"
      role="dialog"
      aria-modal="true"
      aria-labelledby="winner-modal-title"
    >
      {confettiEnabled && (
        <canvas ref={canvasRef} className="fixed inset-0 pointer-events-none" aria-hidden="true" />
      )}

      <div className="relative z-10 w-full max-w-md rounded-3xl bg-white p-7 sm:p-8 shadow-2xl text-center animate-modal-pop">
        <p className="text-xs font-semibold tracking-wider text-orange-600">CHÚC MỪNG BẠN!</p>
        <h2 id="winner-modal-title" className="mt-1.5 text-sm font-semibold text-slate-500">
          PHẦN THƯỞNG CỦA BẠN LÀ
        </h2>

        <div className="mt-5 rounded-2xl bg-violet-50 px-5 py-7">
          <p className="text-2xl sm:text-3xl font-extrabold text-violet-900 leading-tight break-words">
            {prize.name}
          </p>
        </div>

        <div className="mt-6 grid grid-cols-2 gap-3">
          <button
            type="button"
            onClick={onClose}
            className="h-12 rounded-xl border border-slate-200 bg-white px-4 text-sm font-semibold text-slate-700 hover:bg-slate-50 transition-colors cursor-pointer whitespace-nowrap"
          >
            ĐÓNG
          </button>
          <button
            type="button"
            onClick={onSpinAgain}
            className="h-12 rounded-xl bg-violet-800 px-4 text-sm font-semibold text-white hover:bg-violet-900 transition-colors cursor-pointer whitespace-nowrap"
          >
            QUAY TIẾP
          </button>
        </div>
      </div>
    </div>
  );
}
