import dayjs from 'dayjs'

export function formatDate(date: string | number | Date, fmt = 'YYYY-MM-DD HH:mm:ss') {
  return dayjs(date).format(fmt)
}

export function formatMoney(value: number) {
  return `¥${value.toFixed(2)}`
}

export function formatPercent(value: number) {
  return `${(value * 100).toFixed(1)}%`
}

export const orderStatusMap: Record<string, { label: string; type: string }> = {
  pending: { label: '待支付', type: 'info' },
  paid: { label: '已支付', type: 'warning' },
  preparing: { label: '制作中', type: 'primary' },
  delivering: { label: '配送中', type: '' },
  completed: { label: '已完成', type: 'success' },
  cancelled: { label: '已取消', type: 'info' },
  refunded: { label: '已退款', type: 'danger' },
}

export const orderTypeMap: Record<string, string> = {
  dine_in: '堂食',
  takeaway: '外卖自提',
  delivery: '外卖配送',
}

export const couponTypeMap: Record<string, string> = {
  cash: '满减券',
  discount: '折扣券',
  free_delivery: '免配送费券',
}

export const memberLevelMap: Record<number, string> = {
  1: '青铜',
  2: '黄金',
  3: '黑金',
}
