import { useEffect, useRef } from 'react';
import { WHEEL_SLICE_COLORS, type Prize } from '../types';

interface WheelCanvasProps {
  prizes: Prize[];
  rotationDegrees: number;
  pointerBounce?: boolean;
}

export function WheelCanvas({ prizes, rotationDegrees, pointerBounce = false }: WheelCanvasProps) {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    const size = 460;
    canvas.width = size * dpr;
    canvas.height = size * dpr;
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    ctx.clearRect(0, 0, size, size);

    const cx = size / 2;
    const cy = size / 2;
    const outerRadius = size / 2 - 14;
    const rimWidth = 20;
    const innerRadius = outerRadius - rimWidth;

    // Soft wheel drop shadow
    ctx.save();
    ctx.beginPath();
    ctx.arc(cx, cy + 8, outerRadius, 0, Math.PI * 2);
    ctx.shadowColor = 'rgba(91, 33, 182, 0.22)';
    ctx.shadowBlur = 24;
    ctx.fillStyle = '#5B21B6';
    ctx.fill();
    ctx.restore();

    // Gradient outer rim
    const rimGradient = ctx.createConicGradient(0, cx, cy);
    rimGradient.addColorStop(0, '#5B21B6');
    rimGradient.addColorStop(0.25, '#EA580C');
    rimGradient.addColorStop(0.5, '#F59E0B');
    rimGradient.addColorStop(0.75, '#0284C7');
    rimGradient.addColorStop(1, '#5B21B6');

    ctx.beginPath();
    ctx.arc(cx, cy, outerRadius, 0, Math.PI * 2);
    ctx.fillStyle = rimGradient;
    ctx.fill();

    // Subtle inner rim separator
    ctx.beginPath();
    ctx.arc(cx, cy, innerRadius + 2, 0, Math.PI * 2);
    ctx.strokeStyle = 'rgba(255,255,255,0.65)';
    ctx.lineWidth = 2;
    ctx.stroke();

    // Decorative rivets around rim
    const rivetCount = 16;
    for (let i = 0; i < rivetCount; i++) {
      const rad = (i * (360 / rivetCount) * Math.PI) / 180;
      const rx = cx + (outerRadius - rimWidth / 2) * Math.cos(rad);
      const ry = cy + (outerRadius - rimWidth / 2) * Math.sin(rad);
      ctx.beginPath();
      ctx.arc(rx, ry, 4.2, 0, Math.PI * 2);
      ctx.fillStyle = i % 2 === 0 ? '#FFFFFF' : '#FEF08A';
      ctx.fill();
    }

    if (prizes.length === 0) {
      ctx.beginPath();
      ctx.arc(cx, cy, innerRadius, 0, Math.PI * 2);
      ctx.fillStyle = '#EDE9FE';
      ctx.fill();
      ctx.fillStyle = '#5B21B6';
      ctx.font = '700 19px "Be Vietnam Pro", system-ui, sans-serif';
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      ctx.fillText('Chưa có phần thưởng', cx, cy);
      return;
    }

    const sweepRad = (Math.PI * 2) / prizes.length;
    const rotationRad = (rotationDegrees * Math.PI) / 180;

    ctx.save();
    ctx.translate(cx, cy);
    ctx.rotate(rotationRad);

    prizes.forEach((prize, index) => {
      const startAngle = index * sweepRad;
      const endAngle = startAngle + sweepRad;
      const color = WHEEL_SLICE_COLORS[index % WHEEL_SLICE_COLORS.length];

      ctx.beginPath();
      ctx.moveTo(0, 0);
      ctx.arc(0, 0, innerRadius, startAngle, endAngle);
      ctx.closePath();
      ctx.fillStyle = color;
      ctx.fill();

      ctx.strokeStyle = 'rgba(255,255,255,0.78)';
      ctx.lineWidth = 2.4;
      ctx.stroke();

      // Label text along radial center
      ctx.save();
      ctx.rotate(startAngle + sweepRad / 2);
      const fontSize = prizes.length <= 4 ? 19 : prizes.length <= 8 ? 15.5 : prizes.length <= 12 ? 12.5 : 10.5;
      const maxChars = prizes.length <= 4 ? 20 : prizes.length <= 8 ? 16 : 13;
      const label = prize.name.length > maxChars ? `${prize.name.slice(0, maxChars - 1).trimEnd()}…` : prize.name;

      ctx.font = `700 ${fontSize}px "Be Vietnam Pro", system-ui, sans-serif`;
      ctx.textAlign = 'right';
      ctx.textBaseline = 'middle';
      ctx.fillStyle = color === '#F59E0B' ? '#3B1D00' : '#FFFFFF';
      ctx.fillText(label, innerRadius - 20, 0);
      ctx.restore();
    });

    ctx.restore();

    // Central wheel hub
    const hubRadius = innerRadius * 0.19;
    ctx.beginPath();
    ctx.arc(cx, cy, hubRadius, 0, Math.PI * 2);
    ctx.fillStyle = '#FFFFFF';
    ctx.shadowColor = 'rgba(30,27,75,0.22)';
    ctx.shadowBlur = 12;
    ctx.fill();
    ctx.shadowBlur = 0;

    ctx.beginPath();
    ctx.arc(cx, cy, hubRadius * 0.78, 0, Math.PI * 2);
    ctx.fillStyle = '#5B21B6';
    ctx.fill();

    ctx.beginPath();
    ctx.arc(cx, cy, hubRadius * 0.34, 0, Math.PI * 2);
    ctx.fillStyle = '#F59E0B';
    ctx.fill();
  }, [prizes, rotationDegrees]);

  return (
    <div className="relative mx-auto w-full max-w-[420px] aspect-square pt-4 select-none">
      {/* Fixed pointer at 12 o'clock (270 degrees) */}
      <div
        className={`absolute top-0 left-1/2 -translate-x-1/2 z-10 transition-transform duration-75 origin-top ${
          pointerBounce ? '-rotate-12' : 'rotate-0'
        }`}
        aria-hidden="true"
      >
        <svg width="42" height="46" viewBox="0 0 42 46" fill="none" className="drop-shadow-md">
          <path
            d="M21 44L5 12C5 6.477 12.163 2 21 2C29.837 2 37 6.477 37 12L21 44Z"
            fill="#EA580C"
            stroke="#FFFFFF"
            strokeWidth="3"
          />
          <circle cx="21" cy="13" r="5.5" fill="#F59E0B" />
        </svg>
      </div>

      <canvas
        ref={canvasRef}
        className="w-full h-full block"
        aria-label={`Vòng quay may mắn gồm ${prizes.length} phần thưởng`}
      />
    </div>
  );
}
