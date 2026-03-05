<template>
  <div class="page-container">
    <!-- 筛选栏 -->
    <div class="filter-bar">
      <el-form :model="query" inline>
        <el-form-item label="订单号">
          <el-input v-model="query.orderNo" placeholder="请输入订单号" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px">
            <el-option v-for="(v, k) in orderStatusMap" :key="k" :label="v.label" :value="k" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="query.type" placeholder="全部类型" clearable style="width: 130px">
            <el-option v-for="(v, k) in orderTypeMap" :key="k" :label="v" :value="k" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
            @change="onDateChange"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格 -->
    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column prop="userName" label="用户" width="120" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            {{ orderTypeMap[row.type] || row.type }}
          </template>
        </el-table-column>
        <el-table-column label="商品" min-width="200">
          <template #default="{ row }">
            <span v-for="(item, i) in row.items" :key="i">
              {{ item.productName }}×{{ item.quantity }}{{ i < row.items.length - 1 ? '、' : '' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="实付金额" width="110" align="right">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: 600">¥{{ row.payAmount.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="(orderStatusMap[row.status]?.type as any) || 'info'" size="small">
              {{ orderStatusMap[row.status]?.label || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="下单时间" width="170">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="showDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'paid'" link type="success" @click="handleAccept(row)">接单</el-button>
            <el-button v-if="row.status === 'paid'" link type="danger" @click="handleReject(row)">拒单</el-button>
            <el-button
              v-if="row.status === 'paid' || row.status === 'preparing'"
              link type="warning"
              @click="handleRefund(row)"
            >退款审核</el-button>
            <el-button
              v-if="row.status === 'preparing' || row.status === 'delivering'"
              link type="success"
              @click="handleComplete(row)"
            >完成订单</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 详情弹窗 -->
    <el-drawer v-model="detailVisible" title="订单详情" size="480px">
      <template v-if="currentOrder">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="用户">{{ currentOrder.userName }} ({{ currentOrder.userPhone }})</el-descriptions-item>
          <el-descriptions-item label="类型">{{ orderTypeMap[currentOrder.type] }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="(orderStatusMap[currentOrder.status]?.type as any)">
              {{ orderStatusMap[currentOrder.status]?.label }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="总金额">¥{{ currentOrder.totalAmount.toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="优惠金额">-¥{{ currentOrder.discountAmount.toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="实付金额">
            <span style="color: #f56c6c; font-weight: 600">¥{{ currentOrder.payAmount.toFixed(2) }}</span>
          </el-descriptions-item>
          <el-descriptions-item v-if="currentOrder.couponName" label="优惠券">{{ currentOrder.couponName }}</el-descriptions-item>
          <el-descriptions-item v-if="currentOrder.address" label="配送地址">{{ currentOrder.address }}</el-descriptions-item>
          <el-descriptions-item v-if="currentOrder.tableNo" label="桌号">{{ currentOrder.tableNo }}</el-descriptions-item>
          <el-descriptions-item label="备注">{{ currentOrder.remark || '无' }}</el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ formatDate(currentOrder.createdAt) }}</el-descriptions-item>
        </el-descriptions>
        <h4 style="margin: 16px 0 8px">商品明细</h4>
        <el-table :data="currentOrder.items" border size="small">
          <el-table-column prop="productName" label="商品" />
          <el-table-column prop="spec" label="规格" width="100" />
          <el-table-column prop="quantity" label="数量" width="60" align="center" />
          <el-table-column label="小计" width="80" align="right">
            <template #default="{ row }">¥{{ (row.price * row.quantity).toFixed(2) }}</template>
          </el-table-column>
        </el-table>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrders, acceptOrder, rejectOrder, approveRefund, completeOrder, type Order, type OrderQuery } from '@/api/order'
import { orderStatusMap, orderTypeMap, formatDate } from '@/utils/format'

const loading = ref(false)
const tableData = ref<Order[]>([])
const total = ref(0)
const dateRange = ref<string[]>([])
const detailVisible = ref(false)
const currentOrder = ref<Order | null>(null)

const query = reactive<OrderQuery>({
  page: 1,
  pageSize: 10,
  orderNo: '',
  status: '',
  type: '',
  startDate: '',
  endDate: '',
})

function onDateChange(val: string[] | null) {
  query.startDate = val?.[0] || ''
  query.endDate = val?.[1] || ''
}

function search() {
  query.page = 1
  loadData()
}

function resetQuery() {
  query.orderNo = ''
  query.status = ''
  query.type = ''
  query.startDate = ''
  query.endDate = ''
  dateRange.value = []
  search()
}

async function loadData() {
  loading.value = true
  try {
    const res = await getOrders(query)
    tableData.value = res.list
    total.value = res.total
  } catch {
    // 错误已由拦截器处理
  } finally {
    loading.value = false
  }
}

function showDetail(row: Order) {
  currentOrder.value = row
  detailVisible.value = true
}

async function handleAccept(row: Order) {
  await ElMessageBox.confirm('确认接单？', '提示')
  await acceptOrder(row.id)
  ElMessage.success('已接单')
  loadData()
}

async function handleReject(row: Order) {
  const { value } = await ElMessageBox.prompt('请输入拒单原因', '拒单确认', {
    inputPattern: /.+/,
    inputErrorMessage: '请输入拒单原因',
  })
  await rejectOrder(row.id, value)
  ElMessage.success('已拒单')
  loadData()
}

async function handleRefund(row: Order) {
  await ElMessageBox.confirm(`确认审核通过退款 ¥${row.payAmount.toFixed(2)}？`, '退款审核', {
    type: 'warning',
  })
  await approveRefund(row.id)
  ElMessage.success('退款已通过')
  loadData()
}

async function handleComplete(row: Order) {
  await ElMessageBox.confirm('确认将该订单标记为已完成？', '完成订单', {
    type: 'warning',
  })
  await completeOrder(row.id)
  ElMessage.success('订单已完成')
  loadData()
}

onMounted(loadData)
</script>
