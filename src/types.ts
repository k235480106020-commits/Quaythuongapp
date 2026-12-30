export interface Prize {
  id: string;
  name: string;
  quantity: number | null;
  remainingQuantity: number | null;
}

export interface SpinHistoryItem {
  id: string;
  spinOrder: number;
  prizeName: string;
  timestampMillis: number;
  status: string;
}

export interface AppSettings {
  soundEnabled: boolean;
  confettiEnabled: boolean;
  allowRepeat: boolean;
}

export type AppTab = 'wheel' | 'prizes' | 'history' | 'settings' | 'source';

export const WHEEL_SLICE_COLORS = [
  '#7C3AED', // Tím
  '#F59E0B', // Vàng
  '#0284C7', // Xanh dương
  '#EA580C', // Cam
  '#059669', // Xanh lá
  '#C026D3', // Tím hồng
  '#4338CA', // Chàm
  '#E11D48', // Đỏ hồng
];

export function createSamplePrizes(): Prize[] {
  return [
    { id: 'p1', name: 'Giải đặc biệt', quantity: 1, remainingQuantity: 1 },
    { id: 'p2', name: 'Giải nhất', quantity: 2, remainingQuantity: 2 },
    { id: 'p3', name: 'Giải nhì', quantity: 3, remainingQuantity: 3 },
    { id: 'p4', name: 'Giải ba', quantity: 5, remainingQuantity: 5 },
    { id: 'p5', name: 'Voucher đồ uống', quantity: 8, remainingQuantity: 8 },
    { id: 'p6', name: 'Gấu bông', quantity: 4, remainingQuantity: 4 },
    { id: 'p7', name: 'Móc khóa', quantity: 10, remainingQuantity: 10 },
    { id: 'p8', name: 'Chúc bạn may mắn lần sau', quantity: null, remainingQuantity: null },
  ];
}
