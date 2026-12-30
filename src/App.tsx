import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  Gift,
  History,
  Pencil,
  Play,
  Plus,
  Settings,
  Sparkles,
  Trash2,
} from 'lucide-react';
import {
  type AppSettings,
  type AppTab,
  createSamplePrizes,
  type Prize,
  type SpinHistoryItem,
} from './types';
import {
  calculateProbabilities,
  calculateSpinTarget,
  getActivePrizes,
  getIndexAtTopPointer,
} from './utils/wheelMath';
import { playTickSound, playWinSound } from './utils/sound';
import { WheelCanvas } from './components/WheelCanvas';
import { WinnerModal } from './components/WinnerModal';
import { ConfirmModal } from './components/ConfirmModal';
import { AndroidSourceView } from './components/AndroidSourceView';

const STORAGE_KEY = 'lucky_wheel_phanvanhai_v1';

interface PersistedData {
  prizes: Prize[];
  history: SpinHistoryItem[];
  settings: AppSettings;
}

const DEFAULT_SETTINGS: AppSettings = {
  soundEnabled: true,
  confettiEnabled: true,
  allowRepeat: true,
};

function loadInitialState(): PersistedData {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      return {
        prizes: createSamplePrizes(),
        history: [],
        settings: DEFAULT_SETTINGS,
      };
    }
    const parsed = JSON.parse(raw) as Partial<PersistedData>;
    const prizes = Array.isArray(parsed.prizes) ? parsed.prizes : createSamplePrizes();
    const history = Array.isArray(parsed.history) ? parsed.history : [];
    const settings: AppSettings = {
      soundEnabled:
        typeof parsed.settings?.soundEnabled === 'boolean' ? parsed.settings.soundEnabled : true,
      confettiEnabled:
        typeof parsed.settings?.confettiEnabled === 'boolean'
          ? parsed.settings.confettiEnabled
          : true,
      allowRepeat:
        typeof parsed.settings?.allowRepeat === 'boolean' ? parsed.settings.allowRepeat : true,
    };
    return { prizes, history, settings };
  } catch {
    return {
      prizes: createSamplePrizes(),
      history: [],
      settings: DEFAULT_SETTINGS,
    };
  }
}

function easeOutQuint(t: number): number {
  return 1 - Math.pow(1 - t, 5);
}

function formatDateTime(ts: number): string {
  const date = new Date(ts);
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${pad(date.getDate())}/${pad(date.getMonth() + 1)}/${date.getFullYear()} ${pad(
    date.getHours()
  )}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`;
}

export default function App() {
  const initial = useMemo(() => loadInitialState(), []);
  const [activeTab, setActiveTab] = useState<AppTab>('wheel');
  const [prizes, setPrizes] = useState<Prize[]>(initial.prizes);
  const [history, setHistory] = useState<SpinHistoryItem[]>(initial.history);
  const [settings, setSettings] = useState<AppSettings>(initial.settings);

  const [rotationDegrees, setRotationDegrees] = useState(0);
  const [isSpinning, setIsSpinning] = useState(false);
  const [pointerBounce, setPointerBounce] = useState(false);
  const [winnerPrize, setWinnerPrize] = useState<Prize | null>(null);
  const [toast, setToast] = useState<string | null>(null);

  // Prize editor modal state
  const [editorOpen, setEditorOpen] = useState(false);
  const [editingPrize, setEditingPrize] = useState<Prize | null>(null);
  const [formName, setFormName] = useState('');
  const [formQty, setFormQty] = useState('');

  // Confirm modal state
  const [confirmState, setConfirmState] = useState<{
    title: string;
    message: string;
    confirmLabel: string;
    destructive?: boolean;
    onConfirm: () => void;
  } | null>(null);

  const spinLockRef = useRef(false);
  const rafRef = useRef<number>(0);
  const bounceTimerRef = useRef<number>(0);
  const currentRotationRef = useRef(0);
  const toastTimerRef = useRef<number>(0);

  const activePrizes = useMemo(
    () => getActivePrizes(prizes, settings.allowRepeat),
    [prizes, settings.allowRepeat]
  );
  const probabilities = useMemo(
    () => calculateProbabilities(activePrizes, settings.allowRepeat),
    [activePrizes, settings.allowRepeat]
  );

  // Persist to localStorage safely
  useEffect(() => {
    try {
      const payload: PersistedData = { prizes, history, settings };
      window.localStorage.setItem(STORAGE_KEY, JSON.stringify(payload));
    } catch {
      // Ignore storage quota errors
    }
  }, [prizes, history, settings]);

  // Clean up animation frame on unmount
  useEffect(() => {
    return () => {
      window.cancelAnimationFrame(rafRef.current);
      window.clearTimeout(bounceTimerRef.current);
      window.clearTimeout(toastTimerRef.current);
    };
  }, []);

  const showToast = useCallback((message: string) => {
    setToast(message);
    window.clearTimeout(toastTimerRef.current);
    toastTimerRef.current = window.setTimeout(() => setToast(null), 3200);
  }, []);

  const triggerSpin = useCallback(() => {
    if (spinLockRef.current || isSpinning) return;

    if (prizes.length === 0) {
      showToast('Danh sách đang trống. Hãy bổ sung phần thưởng trước khi quay!');
      return;
    }

    const eligible = getActivePrizes(prizes, settings.allowRepeat);
    if (eligible.length === 0) {
      showToast('Tất cả phần thưởng đã hết! Hãy thêm hoặc đặt lại phần thưởng để tiếp tục.');
      return;
    }

    spinLockRef.current = true;
    setIsSpinning(true);
    setWinnerPrize(null);

    const startRotation = currentRotationRef.current;
    const target = calculateSpinTarget(startRotation, eligible, settings.allowRepeat);
    const startTime = performance.now();
    let lastIndex = getIndexAtTopPointer(startRotation, eligible.length);

    const prefersReduced =
      typeof window !== 'undefined' &&
      window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;
    const duration = prefersReduced ? 600 : target.durationMillis;

    const finalizeSpin = () => {
      currentRotationRef.current = target.targetRotationDegrees;
      setRotationDegrees(target.targetRotationDegrees);
      setPointerBounce(false);

      const won = target.prize;
      const allowRepeat = settings.allowRepeat;

      setPrizes((prev) =>
        !allowRepeat && won.quantity !== null
          ? prev.map((p) =>
              p.id === won.id
                ? { ...p, remainingQuantity: Math.max(0, (p.remainingQuantity ?? 0) - 1) }
                : p
            )
          : prev
      );

      setHistory((prev) => {
        const nextOrder = (prev.reduce((max, item) => Math.max(max, item.spinOrder), 0) || 0) + 1;
        let status = 'Đã quay trúng';
        if (!allowRepeat && won.quantity !== null) {
          const left = Math.max(0, (won.remainingQuantity ?? 0) - 1);
          status = left === 0 ? 'Đã hết quà' : `Còn lại ${left}`;
        }
        const record: SpinHistoryItem = {
          id: `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`,
          spinOrder: nextOrder,
          prizeName: won.name,
          timestampMillis: Date.now(),
          status,
        };
        return [record, ...prev];
      });

      if (settings.soundEnabled) {
        playWinSound();
      }

      setWinnerPrize(won);
      setIsSpinning(false);
      spinLockRef.current = false;
    };

    const step = (now: number) => {
      const elapsed = now - startTime;
      const progress = Math.min(1, elapsed / duration);
      const eased = easeOutQuint(progress);
      const current = startRotation + (target.targetRotationDegrees - startRotation) * eased;

      currentRotationRef.current = current;
      setRotationDegrees(current);

      const sliceIdx = getIndexAtTopPointer(current, eligible.length);
      if (sliceIdx !== lastIndex && eligible.length > 1) {
        lastIndex = sliceIdx;
        if (settings.soundEnabled) {
          playTickSound();
        }
        setPointerBounce(true);
        window.clearTimeout(bounceTimerRef.current);
        bounceTimerRef.current = window.setTimeout(() => setPointerBounce(false), 75);
      }

      if (progress < 1) {
        rafRef.current = window.requestAnimationFrame(step);
      } else {
        finalizeSpin();
      }
    };

    rafRef.current = window.requestAnimationFrame(step);
  }, [isSpinning, prizes, settings.allowRepeat, settings.soundEnabled, showToast]);

  const openAddPrize = () => {
    setEditingPrize(null);
    setFormName('');
    setFormQty('');
    setEditorOpen(true);
  };

  const openEditPrize = (prize: Prize) => {
    setEditingPrize(prize);
    setFormName(prize.name);
    setFormQty(prize.remainingQuantity !== null ? String(prize.remainingQuantity) : '');
    setEditorOpen(true);
  };

  const handleSavePrize = (event: React.FormEvent) => {
    event.preventDefault();
    const trimmed = formName.trim();
    if (!trimmed) {
      showToast('Vui lòng nhập tên phần thưởng.');
      return;
    }
    const parsedQty = formQty.trim() === '' ? null : Math.max(0, parseInt(formQty, 10) || 0);

    if (editingPrize) {
      setPrizes((prev) =>
        prev.map((p) =>
          p.id === editingPrize.id
            ? { ...p, name: trimmed, quantity: parsedQty, remainingQuantity: parsedQty }
            : p
        )
      );
      showToast(`Đã cập nhật "${trimmed}".`);
    } else {
      const safeNewQty = parsedQty === null ? null : Math.max(1, parsedQty);
      const newPrize: Prize = {
        id: `p-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`,
        name: trimmed,
        quantity: safeNewQty,
        remainingQuantity: safeNewQty,
      };
      setPrizes((prev) => [...prev, newPrize]);
      showToast(`Đã thêm phần thưởng "${trimmed}".`);
    }
    setEditorOpen(false);
  };

  const requestDeletePrize = (prize: Prize) => {
    setConfirmState({
      title: 'Xóa phần thưởng?',
      message: `Bạn có chắc muốn xóa "${prize.name}" khỏi danh sách vòng quay không?`,
      confirmLabel: 'Xóa',
      destructive: true,
      onConfirm: () => {
        setPrizes((prev) => prev.filter((p) => p.id !== prize.id));
        setConfirmState(null);
        showToast(`Đã xóa "${prize.name}".`);
      },
    });
  };

  const requestClearAllPrizes = () => {
    setConfirmState({
      title: 'Xóa toàn bộ phần thưởng?',
      message: 'Tất cả phần thưởng hiện có trên vòng quay sẽ bị xóa sạch.',
      confirmLabel: 'Xóa tất cả',
      destructive: true,
      onConfirm: () => {
        setPrizes([]);
        setConfirmState(null);
        showToast('Đã xóa toàn bộ danh sách phần thưởng.');
      },
    });
  };

  const requestResetSample = () => {
    setConfirmState({
      title: 'Đặt lại danh sách phần thưởng?',
      message: 'Danh sách hiện tại sẽ được thay thế bằng 8 phần thưởng mẫu ban đầu.',
      confirmLabel: 'Đặt lại',
      onConfirm: () => {
        setPrizes(createSamplePrizes());
        currentRotationRef.current = 0;
        setRotationDegrees(0);
        setConfirmState(null);
        showToast('Đã đặt lại 8 phần thưởng mẫu.');
      },
    });
  };

  const requestClearHistory = () => {
    setConfirmState({
      title: 'Xóa toàn bộ lịch sử?',
      message: `Toàn bộ ${history.length} bản ghi lịch sử sẽ bị xóa khỏi thiết bị.`,
      confirmLabel: 'Xóa lịch sử',
      destructive: true,
      onConfirm: () => {
        setHistory([]);
        setConfirmState(null);
        showToast('Đã xóa toàn bộ lịch sử trúng thưởng.');
      },
    });
  };

  return (
    <div className="min-h-screen flex flex-col">
      {/* Top Bar Contract: 1 wordmark — 4 concise links — 1 primary CTA */}
      <header className="sticky top-0 z-30 border-b border-violet-100/90 bg-white/85 backdrop-blur-md">
        <div className="mx-auto flex h-16 max-w-6xl items-center justify-between gap-8 px-4 sm:px-6">
          <button
            type="button"
            onClick={() => setActiveTab('wheel')}
            className="text-lg font-extrabold tracking-tight text-violet-900 whitespace-nowrap shrink-0 cursor-pointer"
          >
            Lucky Wheel
          </button>

          <nav className="hidden md:flex items-center gap-7 text-sm font-medium text-slate-600">
            {(
              [
                ['wheel', 'Vòng quay'],
                ['prizes', 'Phần thưởng'],
                ['history', 'Lịch sử'],
                ['settings', 'Cài đặt'],
              ] as const
            ).map(([tab, label]) => (
              <button
                key={tab}
                type="button"
                onClick={() => setActiveTab(tab)}
                className={`relative py-1 transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
                  activeTab === tab
                    ? 'text-violet-900 font-semibold after:absolute after:bottom-0 after:left-0 after:right-0 after:h-0.5 after:bg-violet-700 after:rounded-full'
                    : 'hover:text-violet-800'
                }`}
              >
                {label}
              </button>
            ))}
          </nav>

          <div className="flex items-center shrink-0">
            <button
              type="button"
              onClick={() => setActiveTab('source')}
              className={`h-9 rounded-lg px-4 text-xs font-semibold transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
                activeTab === 'source'
                  ? 'bg-orange-600 text-white hover:bg-orange-700'
                  : 'bg-violet-800 text-white hover:bg-violet-900'
              }`}
            >
              Mã Android
            </button>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="mx-auto w-full max-w-6xl flex-1 px-4 sm:px-6 py-6 sm:py-8 pb-24 md:pb-12">
        {activeTab === 'wheel' && (
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
            {/* Left / Center Stage: Wheel + Primary Spin CTA */}
            <section className="lg:col-span-7 flex flex-col items-center text-center">
              <div className="inline-flex items-center gap-2.5">
                <span
                  className="inline-flex h-9 w-9 items-center justify-center rounded-full bg-gradient-to-br from-violet-800 to-orange-600"
                  aria-hidden="true"
                >
                  <span className="h-3.5 w-3.5 rounded-full bg-amber-400" />
                </span>
                <span className="text-sm font-extrabold tracking-widest text-violet-900">
                  LUCKY WHEEL
                </span>
              </div>

              <h1 className="mt-3 text-3xl sm:text-4xl font-extrabold text-indigo-950 tracking-tight text-balance">
                VÒNG QUAY MAY MẮN
              </h1>
              <p className="mt-1.5 text-sm sm:text-base text-slate-600">
                Quay ngay – Nhận quà liền tay!
              </p>
              <p className="mt-1 text-xs text-slate-500 tabular-nums">
                {activePrizes.length} ô đang quay ·{' '}
                {settings.allowRepeat ? 'Cho phép trúng lặp lại' : 'Không cho phép trúng lặp lại'}
              </p>

              <div className="mt-4 w-full">
                <WheelCanvas
                  prizes={activePrizes}
                  rotationDegrees={rotationDegrees}
                  pointerBounce={pointerBounce}
                />
              </div>

              {prizes.length > 0 && activePrizes.length === 0 && !settings.allowRepeat && (
                <div className="mt-3 w-full max-w-md rounded-xl bg-orange-50 border border-orange-200 px-4 py-3 text-sm text-orange-900">
                  Chương trình đã kết thúc: tất cả phần thưởng đã hết. Hãy vào mục{' '}
                  <button
                    type="button"
                    onClick={() => setActiveTab('prizes')}
                    className="font-semibold underline cursor-pointer"
                  >
                    Phần thưởng
                  </button>{' '}
                  để bổ sung thêm.
                </div>
              )}

              <div className="mt-6 w-full max-w-sm space-y-3">
                <button
                  type="button"
                  onClick={triggerSpin}
                  disabled={isSpinning}
                  className="inline-flex h-14 w-full items-center justify-center gap-2 rounded-2xl bg-orange-600 px-6 text-base font-extrabold tracking-wide text-white shadow-lg shadow-orange-600/20 hover:bg-orange-700 active:scale-[0.99] disabled:bg-slate-300 disabled:shadow-none transition-all cursor-pointer"
                >
                  <Play className="w-5 h-5 fill-current" />
                  <span>{isSpinning ? 'ĐANG QUAY...' : 'QUAY NGAY'}</span>
                </button>

                <div className="grid grid-cols-3 gap-2">
                  <button
                    type="button"
                    onClick={() => setActiveTab('prizes')}
                    className="inline-flex h-11 items-center justify-center gap-1.5 rounded-xl bg-white border border-violet-100 px-2 text-xs font-semibold text-slate-700 hover:border-violet-300 hover:text-violet-900 transition-colors cursor-pointer whitespace-nowrap"
                  >
                    <Gift className="w-4 h-4 shrink-0" />
                    <span>Phần thưởng</span>
                  </button>
                  <button
                    type="button"
                    onClick={() => setActiveTab('history')}
                    className="inline-flex h-11 items-center justify-center gap-1.5 rounded-xl bg-white border border-violet-100 px-2 text-xs font-semibold text-slate-700 hover:border-violet-300 hover:text-violet-900 transition-colors cursor-pointer whitespace-nowrap"
                  >
                    <History className="w-4 h-4 shrink-0" />
                    <span>Lịch sử</span>
                  </button>
                  <button
                    type="button"
                    onClick={() => setActiveTab('settings')}
                    className="inline-flex h-11 items-center justify-center gap-1.5 rounded-xl bg-white border border-violet-100 px-2 text-xs font-semibold text-slate-700 hover:border-violet-300 hover:text-violet-900 transition-colors cursor-pointer whitespace-nowrap"
                  >
                    <Settings className="w-4 h-4 shrink-0" />
                    <span>Cài đặt</span>
                  </button>
                </div>
              </div>
            </section>

            {/* Right Column: Live Prize Snapshot & Recent Winners */}
            <aside className="lg:col-span-5 space-y-6">
              <div className="rounded-2xl bg-white border border-violet-100 p-6">
                <div className="flex items-center justify-between gap-4">
                  <h2 className="text-base font-bold text-indigo-950">Danh sách đang quay</h2>
                  <button
                    type="button"
                    onClick={() => setActiveTab('prizes')}
                    className="text-xs font-semibold text-violet-700 hover:text-violet-900 cursor-pointer whitespace-nowrap"
                  >
                    Chỉnh sửa
                  </button>
                </div>

                {activePrizes.length === 0 ? (
                  <p className="mt-4 text-sm text-slate-500">
                    Hiện chưa có phần thưởng khả dụng trên vòng quay.
                  </p>
                ) : (
                  <ul className="mt-4 divide-y divide-slate-100">
                    {activePrizes.slice(0, 8).map((prize, idx) => (
                      <li
                        key={prize.id}
                        className="flex items-center justify-between gap-3 py-2.5 text-sm"
                      >
                        <span className="truncate font-medium text-slate-800">{prize.name}</span>
                        <span className="text-xs text-slate-500 tabular-nums whitespace-nowrap shrink-0">
                          {prize.quantity === null
                            ? 'Không giới hạn'
                            : `Còn ${prize.remainingQuantity ?? 0}`}{' '}
                          · {((probabilities[idx] ?? 0) * 100).toFixed(1)}%
                        </span>
                      </li>
                    ))}
                  </ul>
                )}
              </div>

              <div className="rounded-2xl bg-white border border-violet-100 p-6">
                <div className="flex items-center justify-between gap-4">
                  <h2 className="text-base font-bold text-indigo-950">Kết quả gần đây</h2>
                  <button
                    type="button"
                    onClick={() => setActiveTab('history')}
                    className="text-xs font-semibold text-violet-700 hover:text-violet-900 cursor-pointer whitespace-nowrap"
                  >
                    Xem tất cả
                  </button>
                </div>

                {history.length === 0 ? (
                  <p className="mt-4 text-sm text-slate-500">
                    Chưa có lượt quay nào. Nhấn &ldquo;QUAY NGAY&rdquo; để bắt đầu.
                  </p>
                ) : (
                  <ul className="mt-4 divide-y divide-slate-100">
                    {history.slice(0, 4).map((item) => (
                      <li key={item.id} className="flex items-center justify-between gap-3 py-2.5">
                        <div className="min-w-0">
                          <p className="text-sm font-semibold text-slate-800 truncate">
                            Lượt #{item.spinOrder} · {item.prizeName}
                          </p>
                          <p className="text-xs text-slate-500 tabular-nums">
                            {formatDateTime(item.timestampMillis)}
                          </p>
                        </div>
                        <span className="text-xs font-medium text-violet-800 whitespace-nowrap shrink-0">
                          {item.status}
                        </span>
                      </li>
                    ))}
                  </ul>
                )}
              </div>
            </aside>
          </div>
        )}

        {activeTab === 'prizes' && (
          <section className="max-w-3xl mx-auto space-y-5">
            <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
              <div>
                <h1 className="text-2xl sm:text-3xl font-extrabold text-indigo-950 tracking-tight">
                  Quản lý phần thưởng
                </h1>
                <p className="mt-1 text-sm text-slate-600 tabular-nums">
                  {prizes.length} phần thưởng · {activePrizes.length} đang hiển thị trên vòng quay
                </p>
              </div>
              <div className="flex items-center gap-2">
                {prizes.length > 0 && (
                  <button
                    type="button"
                    onClick={requestClearAllPrizes}
                    className="inline-flex h-11 items-center gap-1.5 rounded-xl border border-red-200 bg-white px-4 text-sm font-semibold text-red-600 hover:bg-red-50 transition-colors cursor-pointer whitespace-nowrap"
                  >
                    <Trash2 className="w-4 h-4" />
                    <span>Xóa tất cả</span>
                  </button>
                )}
                <button
                  type="button"
                  onClick={openAddPrize}
                  className="inline-flex h-11 items-center gap-1.5 rounded-xl bg-violet-800 px-4 text-sm font-semibold text-white hover:bg-violet-900 transition-colors cursor-pointer whitespace-nowrap"
                >
                  <Plus className="w-4 h-4" />
                  <span>Thêm phần thưởng</span>
                </button>
              </div>
            </div>

            {prizes.length === 0 ? (
              <div className="rounded-2xl bg-white border border-violet-100 p-10 text-center">
                <p className="text-sm text-slate-600">
                  Danh sách phần thưởng đang trống. Hãy thêm phần thưởng mới hoặc đặt lại 8 mục mẫu.
                </p>
                <div className="mt-5 flex items-center justify-center gap-3">
                  <button
                    type="button"
                    onClick={openAddPrize}
                    className="h-10 rounded-xl bg-violet-800 px-4 text-sm font-semibold text-white hover:bg-violet-900 cursor-pointer"
                  >
                    Thêm ngay
                  </button>
                  <button
                    type="button"
                    onClick={requestResetSample}
                    className="h-10 rounded-xl border border-slate-200 bg-white px-4 text-sm font-semibold text-slate-700 hover:bg-slate-50 cursor-pointer"
                  >
                    Khôi phục mẫu
                  </button>
                </div>
              </div>
            ) : (
              <div className="rounded-2xl bg-white border border-violet-100 divide-y divide-slate-100">
                {prizes.map((prize) => {
                  const activeIdx = activePrizes.findIndex((p) => p.id === prize.id);
                  const prob =
                    activeIdx >= 0 ? `${(probabilities[activeIdx] * 100).toFixed(1)}%` : '0%';
                  const qtyLabel =
                    prize.quantity === null
                      ? 'Không giới hạn'
                      : `Còn ${prize.remainingQuantity ?? 0}/${prize.quantity}`;
                  return (
                    <div
                      key={prize.id}
                      className="flex items-center justify-between gap-4 px-5 py-4"
                    >
                      <div className="min-w-0">
                        <p
                          className={`text-sm sm:text-base font-semibold truncate ${
                            activeIdx >= 0 ? 'text-slate-900' : 'text-slate-400'
                          }`}
                        >
                          {prize.name}
                        </p>
                        <p className="mt-0.5 text-xs text-slate-500 tabular-nums">
                          {qtyLabel} · Tỷ lệ {prob}
                        </p>
                      </div>
                      <div className="flex items-center gap-1 shrink-0">
                        <button
                          type="button"
                          onClick={() => openEditPrize(prize)}
                          aria-label={`Sửa ${prize.name}`}
                          className="inline-flex h-10 w-10 items-center justify-center rounded-lg text-violet-700 hover:bg-violet-50 transition-colors cursor-pointer"
                        >
                          <Pencil className="w-4 h-4" />
                        </button>
                        <button
                          type="button"
                          onClick={() => requestDeletePrize(prize)}
                          aria-label={`Xóa ${prize.name}`}
                          className="inline-flex h-10 w-10 items-center justify-center rounded-lg text-red-600 hover:bg-red-50 transition-colors cursor-pointer"
                        >
                          <Trash2 className="w-4 h-4" />
                        </button>
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </section>
        )}

        {activeTab === 'history' && (
          <section className="max-w-3xl mx-auto space-y-5">
            <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
              <div>
                <h1 className="text-2xl sm:text-3xl font-extrabold text-indigo-950 tracking-tight">
                  Lịch sử trúng thưởng
                </h1>
                <p className="mt-1 text-sm text-slate-600 tabular-nums">
                  {history.length} lượt quay đã lưu · Mới nhất hiển thị đầu tiên
                </p>
              </div>
              {history.length > 0 && (
                <button
                  type="button"
                  onClick={requestClearHistory}
                  className="inline-flex h-11 items-center gap-1.5 rounded-xl border border-red-200 bg-white px-4 text-sm font-semibold text-red-600 hover:bg-red-50 transition-colors cursor-pointer whitespace-nowrap"
                >
                  <Trash2 className="w-4 h-4" />
                  <span>Xóa lịch sử</span>
                </button>
              )}
            </div>

            {history.length === 0 ? (
              <div className="rounded-2xl bg-white border border-violet-100 p-10 text-center text-sm text-slate-600">
                Chưa có lịch sử trúng thưởng nào. Hãy quay vòng quay để lưu kết quả.
              </div>
            ) : (
              <div className="rounded-2xl bg-white border border-violet-100 divide-y divide-slate-100">
                {history.map((item) => (
                  <div
                    key={item.id}
                    className="flex items-center justify-between gap-4 px-5 py-4"
                  >
                    <div className="min-w-0">
                      <p className="text-sm sm:text-base font-semibold text-slate-900 truncate">
                        Lượt #{item.spinOrder} · {item.prizeName}
                      </p>
                      <p className="mt-0.5 text-xs text-slate-500 tabular-nums">
                        {formatDateTime(item.timestampMillis)}
                      </p>
                    </div>
                    <span className="text-xs font-semibold text-violet-800 whitespace-nowrap shrink-0">
                      {item.status}
                    </span>
                  </div>
                ))}
              </div>
            )}
          </section>
        )}

        {activeTab === 'settings' && (
          <section className="max-w-2xl mx-auto space-y-5">
            <div>
              <h1 className="text-2xl sm:text-3xl font-extrabold text-indigo-950 tracking-tight">
                Cài đặt
              </h1>
              <p className="mt-1 text-sm text-slate-600">
                Tất cả tùy chọn được lưu tự động trên thiết bị.
              </p>
            </div>

            <div className="rounded-2xl bg-white border border-violet-100 divide-y divide-slate-100">
              <div className="flex items-center justify-between gap-4 px-5 py-4">
                <div>
                  <p className="text-sm font-semibold text-slate-900">Âm thanh khi quay</p>
                  <p className="text-xs text-slate-500">
                    Phát tiếng tích tắc và âm chúc mừng khi dừng vòng quay
                  </p>
                </div>
                <button
                  type="button"
                  role="switch"
                  aria-checked={settings.soundEnabled}
                  onClick={() =>
                    setSettings((s) => ({ ...s, soundEnabled: !s.soundEnabled }))
                  }
                  className={`relative h-7 w-12 rounded-full transition-colors cursor-pointer shrink-0 ${
                    settings.soundEnabled ? 'bg-violet-800' : 'bg-slate-300'
                  }`}
                >
                  <span
                    className={`absolute top-1 left-1 h-5 w-5 rounded-full bg-white transition-transform ${
                      settings.soundEnabled ? 'translate-x-5' : 'translate-x-0'
                    }`}
                  />
                </button>
              </div>

              <div className="flex items-center justify-between gap-4 px-5 py-4">
                <div>
                  <p className="text-sm font-semibold text-slate-900">Hiệu ứng pháo hoa</p>
                  <p className="text-xs text-slate-500">
                    Hiển thị pháo giấy chúc mừng khi có phần thưởng
                  </p>
                </div>
                <button
                  type="button"
                  role="switch"
                  aria-checked={settings.confettiEnabled}
                  onClick={() =>
                    setSettings((s) => ({ ...s, confettiEnabled: !s.confettiEnabled }))
                  }
                  className={`relative h-7 w-12 rounded-full transition-colors cursor-pointer shrink-0 ${
                    settings.confettiEnabled ? 'bg-violet-800' : 'bg-slate-300'
                  }`}
                >
                  <span
                    className={`absolute top-1 left-1 h-5 w-5 rounded-full bg-white transition-transform ${
                      settings.confettiEnabled ? 'translate-x-5' : 'translate-x-0'
                    }`}
                  />
                </button>
              </div>
            </div>

            <div className="rounded-2xl bg-white border border-violet-100 p-5 space-y-3">
              <h2 className="text-sm font-bold text-slate-900">Chế độ quay</h2>

              <label className="flex items-start gap-3 rounded-xl border border-slate-200 p-3.5 cursor-pointer hover:border-violet-300">
                <input
                  type="radio"
                  name="spin-mode"
                  checked={settings.allowRepeat}
                  onChange={() => setSettings((s) => ({ ...s, allowRepeat: true }))}
                  className="mt-1 accent-violet-800"
                />
                <div>
                  <p className="text-sm font-semibold text-slate-900">Cho phép trúng lặp lại</p>
                  <p className="text-xs text-slate-500">
                    Xác suất bằng nhau giữa các ô. Phần thưởng giữ nguyên sau mỗi lượt quay.
                  </p>
                </div>
              </label>

              <label className="flex items-start gap-3 rounded-xl border border-slate-200 p-3.5 cursor-pointer hover:border-violet-300">
                <input
                  type="radio"
                  name="spin-mode"
                  checked={!settings.allowRepeat}
                  onChange={() => setSettings((s) => ({ ...s, allowRepeat: false }))}
                  className="mt-1 accent-violet-800"
                />
                <div>
                  <p className="text-sm font-semibold text-slate-900">
                    Không cho phép trúng lặp lại
                  </p>
                  <p className="text-xs text-slate-500">
                    Xác suất theo trọng số P(i) = q(i) / Σq(j). Trừ 1 số lượng sau mỗi lần trúng.
                  </p>
                </div>
              </label>
            </div>

            <div className="rounded-2xl bg-white border border-violet-100 p-5 space-y-3">
              <h2 className="text-sm font-bold text-slate-900">Quản lý dữ liệu</h2>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <button
                  type="button"
                  onClick={requestResetSample}
                  className="h-11 rounded-xl border border-slate-200 bg-white px-4 text-sm font-semibold text-slate-800 hover:bg-slate-50 transition-colors cursor-pointer"
                >
                  Đặt lại phần thưởng mẫu
                </button>
                <button
                  type="button"
                  onClick={requestClearHistory}
                  className="h-11 rounded-xl border border-red-200 bg-white px-4 text-sm font-semibold text-red-600 hover:bg-red-50 transition-colors cursor-pointer"
                >
                  Xóa toàn bộ lịch sử
                </button>
              </div>
            </div>

            <div className="rounded-2xl bg-white border border-violet-100 p-5 text-sm text-slate-700 space-y-1">
              <h2 className="font-bold text-slate-900 mb-2">Thông tin tác giả</h2>
              <p>Họ và tên: Phan Văn Hải</p>
              <p>MSSV: K235480106020 · Lớp: 59KMT</p>
              <p className="text-xs text-slate-500">
                Học phần: Phát triển ứng dụng trên thiết bị di động (Android) · TEE0419
              </p>
            </div>
          </section>
        )}

        {activeTab === 'source' && <AndroidSourceView />}
      </main>

      {/* Quiet Author Footer */}
      <footer className="border-t border-violet-100/80 py-5 px-4 text-center text-xs text-slate-500 hidden md:block">
        Phan Văn Hải · MSSV: K235480106020 · Lớp: 59KMT · Học phần: TEE0419
      </footer>

      {/* Mobile Bottom Nav (64px height, thumb zone) */}
      <nav className="md:hidden fixed bottom-0 left-0 right-0 z-30 h-16 border-t border-violet-100 bg-white/95 backdrop-blur-md grid grid-cols-4 items-center">
        {(
          [
            ['wheel', 'Vòng quay', Sparkles],
            ['prizes', 'Phần thưởng', Gift],
            ['history', 'Lịch sử', History],
            ['settings', 'Cài đặt', Settings],
          ] as const
        ).map(([tab, label, Icon]) => (
          <button
            key={tab}
            type="button"
            onClick={() => setActiveTab(tab)}
            className={`flex flex-col items-center justify-center h-full text-[11px] font-medium cursor-pointer ${
              activeTab === tab ? 'text-violet-800' : 'text-slate-500'
            }`}
          >
            <Icon className="w-5 h-5" />
            <span className="mt-1 whitespace-nowrap">{label}</span>
          </button>
        ))}
      </nav>

      {/* Toast Notification */}
      {toast && (
        <div
          className="fixed bottom-20 md:bottom-6 left-1/2 -translate-x-1/2 z-40 rounded-xl bg-indigo-950 px-4 py-2.5 text-sm font-medium text-white shadow-lg max-w-[90vw] text-center"
          role="status"
        >
          {toast}
        </div>
      )}

      {/* Prize Add/Edit Modal */}
      {editorOpen && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/45 backdrop-blur-[2px] p-4"
          role="dialog"
          aria-modal="true"
        >
          <form
            onSubmit={handleSavePrize}
            className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl space-y-4"
          >
            <h2 className="text-lg font-bold text-slate-900">
              {editingPrize ? 'Chỉnh sửa phần thưởng' : 'Thêm phần thưởng mới'}
            </h2>

            <div>
              <label htmlFor="prize-name" className="block text-xs font-semibold text-slate-600 mb-1.5">
                Tên phần thưởng
              </label>
              <input
                id="prize-name"
                type="text"
                value={formName}
                onChange={(e) => setFormName(e.target.value)}
                placeholder="Ví dụ: Voucher trà sữa"
                className="h-11 w-full rounded-xl border border-slate-300 px-3.5 text-sm text-slate-900 focus:border-violet-700 focus:outline-none focus:ring-2 focus:ring-violet-200"
                autoFocus
              />
            </div>

            <div>
              <label htmlFor="prize-qty" className="block text-xs font-semibold text-slate-600 mb-1.5">
                Số lượng (để trống nếu không giới hạn)
              </label>
              <input
                id="prize-qty"
                type="number"
                min={0}
                step={1}
                value={formQty}
                onChange={(e) => setFormQty(e.target.value)}
                placeholder="Ví dụ: 5"
                className="h-11 w-full rounded-xl border border-slate-300 px-3.5 text-sm text-slate-900 tabular-nums focus:border-violet-700 focus:outline-none focus:ring-2 focus:ring-violet-200"
              />
            </div>

            <div className="pt-2 flex items-center justify-end gap-2.5">
              <button
                type="button"
                onClick={() => setEditorOpen(false)}
                className="h-10 rounded-lg px-4 text-sm font-medium text-slate-700 hover:bg-slate-100 cursor-pointer"
              >
                Hủy
              </button>
              <button
                type="submit"
                className="h-10 rounded-lg bg-violet-800 px-5 text-sm font-semibold text-white hover:bg-violet-900 cursor-pointer"
              >
                LƯU
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Winner Celebration Modal */}
      {winnerPrize && (
        <WinnerModal
          prize={winnerPrize}
          confettiEnabled={settings.confettiEnabled}
          onClose={() => setWinnerPrize(null)}
          onSpinAgain={() => {
            setWinnerPrize(null);
            window.setTimeout(() => triggerSpin(), 40);
          }}
        />
      )}

      {/* Confirmation Modal */}
      {confirmState && (
        <ConfirmModal
          title={confirmState.title}
          message={confirmState.message}
          confirmLabel={confirmState.confirmLabel}
          destructive={confirmState.destructive}
          onConfirm={confirmState.onConfirm}
          onCancel={() => setConfirmState(null)}
        />
      )}
    </div>
  );
}
