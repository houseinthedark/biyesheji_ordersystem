import request from './index'
import { MOCK_MODE, mockRequest, mockDashboardOverview, mockRevenueChart } from './mock'

export interface DashboardOverview {
  todayRevenue: number
  yesterdayRevenue: number
  revenueChangeRate: number
  todayOrders: number
  deliveryOrders: number
  dineInOrders: number
  newMembers: number
  activeMembers: number
  pendingRefunds: number
  lowStockAlerts: number
  newComplaints: number
}

export interface RevenueChartData {
  dates: string[]
  revenues: number[]
  orders: number[]
}

export function getOverview() {
  if (MOCK_MODE) {
    return mockRequest<DashboardOverview>(mockDashboardOverview)
  }
  return request.get<any, DashboardOverview>('/dashboard/overview')
}

export function getRevenueChart(params: { range: 'week' | 'month' }) {
  if (MOCK_MODE) {
    return mockRequest<RevenueChartData>(mockRevenueChart)
  }
  return request.get<any, RevenueChartData>('/dashboard/revenue-chart', { params })
}

export function getOrderTrend(params: { range: 'week' | 'month' }) {
  if (MOCK_MODE) {
    return mockRequest<RevenueChartData>(mockRevenueChart)
  }
  return request.get<any, RevenueChartData>('/dashboard/order-trend', { params })
}
