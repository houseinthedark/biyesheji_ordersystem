<template>
  <div class="page-container">
    <!-- 数据概览 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <div class="stat-card" style="border-top: 3px solid #409eff">
          <div class="stat-value" style="color: #409eff">¥{{ overview.todayRevenue.toFixed(2) }}</div>
          <div class="stat-label">今日营业额</div>
          <div class="stat-footer">
            <span :class="overview.revenueChangeRate >= 0 ? 'up' : 'down'">
              {{ overview.revenueChangeRate >= 0 ? '↑' : '↓' }}
              {{ Math.abs(overview.revenueChangeRate).toFixed(1) }}%
            </span>
            较昨日
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="border-top: 3px solid #67c23a">
          <div class="stat-value" style="color: #67c23a">{{ overview.todayOrders }}</div>
          <div class="stat-label">今日订单量</div>
          <div class="stat-footer">
            堂食 {{ overview.dineInOrders }} / 外卖 {{ overview.deliveryOrders }}
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="border-top: 3px solid #e6a23c">
          <div class="stat-value" style="color: #e6a23c">{{ overview.newMembers }}</div>
          <div class="stat-label">新增会员</div>
          <div class="stat-footer">活跃会员 {{ overview.activeMembers }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="border-top: 3px solid #f56c6c">
          <div class="stat-value" style="color: #f56c6c">{{ pendingTotal }}</div>
          <div class="stat-label">待处理事项</div>
          <div class="stat-footer">
            退款 {{ overview.pendingRefunds }} / 库存预警 {{ overview.lowStockAlerts }} / 差评 {{ overview.newComplaints }}
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区 -->
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="12">
        <div class="table-card">
          <div class="table-header">
            <span class="title">营业额趋势</span>
            <el-radio-group v-model="revenueRange" size="small" @change="loadRevenueChart">
              <el-radio-button value="week">近7天</el-radio-button>
              <el-radio-button value="month">近30天</el-radio-button>
            </el-radio-group>
          </div>
          <div ref="revenueChartRef" style="height: 320px"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="table-card">
          <div class="table-header">
            <span class="title">订单趋势</span>
            <el-radio-group v-model="orderRange" size="small" @change="loadOrderChart">
              <el-radio-button value="week">近7天</el-radio-button>
              <el-radio-button value="month">近30天</el-radio-button>
            </el-radio-group>
          </div>
          <div ref="orderChartRef" style="height: 320px"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 快捷入口 -->
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="24">
        <div class="table-card">
          <div class="table-header">
            <span class="title">快捷操作</span>
          </div>
          <el-row :gutter="12">
            <el-col v-for="item in quickLinks" :key="item.path" :span="4">
              <router-link :to="item.path" class="quick-link">
                <el-icon :size="28" :color="item.color"><component :is="item.icon" /></el-icon>
                <span>{{ item.label }}</span>
              </router-link>
            </el-col>
          </el-row>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import * as echarts from 'echarts'
import { getOverview, getRevenueChart, getOrderTrend } from '@/api/dashboard'
import type { DashboardOverview } from '@/api/dashboard'

const revenueChartRef = ref<HTMLElement>()
const orderChartRef = ref<HTMLElement>()
const revenueRange = ref<'week' | 'month'>('week')
const orderRange = ref<'week' | 'month'>('week')

const overview = reactive<DashboardOverview>({
  todayRevenue: 0,
  yesterdayRevenue: 0,
  revenueChangeRate: 0,
  todayOrders: 0,
  deliveryOrders: 0,
  dineInOrders: 0,
  newMembers: 0,
  activeMembers: 0,
  pendingRefunds: 0,
  lowStockAlerts: 0,
  newComplaints: 0,
})

const pendingTotal = computed(
  () => overview.pendingRefunds + overview.lowStockAlerts + overview.newComplaints,
)

const quickLinks = [
  { label: '订单管理', path: '/order/list', icon: 'List', color: '#409eff' },
  { label: '菜品管理', path: '/product/list', icon: 'Dish', color: '#67c23a' },
  { label: '优惠券', path: '/marketing/coupon', icon: 'Ticket', color: '#e6a23c' },
  { label: '会员列表', path: '/member/list', icon: 'User', color: '#f56c6c' },
  { label: '意见反馈', path: '/content/feedback', icon: 'ChatDotRound', color: '#909399' },
  { label: '门店设置', path: '/system/store', icon: 'Setting', color: '#304156' },
]

let revenueChart: echarts.ECharts | null = null
let orderChart: echarts.ECharts | null = null

async function loadOverview() {
  try {
    Object.assign(overview, await getOverview())
  } catch {
    // 使用默认数据
  }
}

async function loadRevenueChart() {
  if (!revenueChartRef.value) return
  if (!revenueChart) revenueChart = echarts.init(revenueChartRef.value)
  try {
    const data = await getRevenueChart({ range: revenueRange.value })
    revenueChart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 50, right: 20, bottom: 30, top: 20 },
      xAxis: { type: 'category', data: data.dates },
      yAxis: { type: 'value' },
      series: [
        {
          name: '营业额',
          type: 'line',
          smooth: true,
          areaStyle: { opacity: 0.15 },
          data: data.revenues,
          itemStyle: { color: '#409eff' },
        },
      ],
    })
  } catch {
    revenueChart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 50, right: 20, bottom: 30, top: 20 },
      xAxis: { type: 'category', data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'] },
      yAxis: { type: 'value' },
      series: [
        {
          name: '营业额',
          type: 'line',
          smooth: true,
          areaStyle: { opacity: 0.15 },
          data: [2800, 3200, 2900, 3800, 4200, 5100, 4600],
          itemStyle: { color: '#409eff' },
        },
      ],
    })
  }
}

async function loadOrderChart() {
  if (!orderChartRef.value) return
  if (!orderChart) orderChart = echarts.init(orderChartRef.value)
  try {
    const data = await getOrderTrend({ range: orderRange.value })
    orderChart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 50, right: 20, bottom: 30, top: 20 },
      xAxis: { type: 'category', data: data.dates },
      yAxis: { type: 'value' },
      series: [
        {
          name: '订单量',
          type: 'bar',
          data: data.orders,
          itemStyle: { color: '#67c23a', borderRadius: [4, 4, 0, 0] },
        },
      ],
    })
  } catch {
    orderChart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 50, right: 20, bottom: 30, top: 20 },
      xAxis: { type: 'category', data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'] },
      yAxis: { type: 'value' },
      series: [
        {
          name: '订单量',
          type: 'bar',
          data: [45, 52, 48, 63, 71, 86, 78],
          itemStyle: { color: '#67c23a', borderRadius: [4, 4, 0, 0] },
        },
      ],
    })
  }
}

onMounted(() => {
  loadOverview()
  loadRevenueChart()
  loadOrderChart()
})
</script>

<style lang="scss" scoped>
.stat-row {
  .up { color: #f56c6c; }
  .down { color: #67c23a; }
}

.quick-link {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px 0;
  border-radius: 8px;
  text-decoration: none;
  color: #606266;
  transition: background 0.2s;

  &:hover {
    background: #f5f7fa;
  }

  span {
    font-size: 13px;
  }
}
</style>
