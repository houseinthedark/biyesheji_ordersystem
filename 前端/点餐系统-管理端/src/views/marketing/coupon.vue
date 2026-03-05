<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-form inline>
        <el-form-item label="类型">
          <el-select v-model="query.type" placeholder="全部类型" clearable style="width: 130px">
            <el-option value="cash" label="满减券" />
            <el-option value="discount" label="折扣券" />
            <el-option value="free_delivery" label="免配送费券" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <div class="table-header">
        <span class="title">优惠券管理</span>
        <el-button type="primary" @click="openForm()">创建优惠券</el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="name" label="名称" width="160" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ couponTypeLabel(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="面额/折扣" width="120">
          <template #default="{ row }">
            <span v-if="row.type === 'cash'" style="color: #f56c6c; font-weight: 600">¥{{ row.value }}</span>
            <span v-else-if="row.type === 'discount'" style="color: #e6a23c; font-weight: 600">{{ row.value }}折</span>
            <span v-else style="color: #67c23a; font-weight: 600">免配送费</span>
          </template>
        </el-table-column>
        <el-table-column label="门槛" width="100">
          <template #default="{ row }">满{{ row.minSpend }}元</template>
        </el-table-column>
        <el-table-column label="有效期" width="200">
          <template #default="{ row }">
            <span v-if="row.validType === 'days'">领取后{{ row.validDays }}天</span>
            <span v-else>{{ row.startDate }} ~ {{ row.endDate }}</span>
          </template>
        </el-table-column>
        <el-table-column label="领取进度" width="150">
          <template #default="{ row }">
            <el-progress
              :percentage="row.totalCount ? (row.claimedCount / row.totalCount) * 100 : 0"
              :stroke-width="6"
              :format="() => `${row.claimedCount}/${row.totalCount}`"
            />
          </template>
        </el-table-column>
        <el-table-column label="投放渠道" width="200">
          <template #default="{ row }">
            <el-tag v-for="ch in row.channels" :key="ch" size="small" style="margin: 2px" type="info">
              {{ channelLabel(ch) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isActive ? 'success' : 'info'" size="small">
              {{ row.isActive ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openForm(row)">编辑</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 创建/编辑弹窗 -->
    <el-dialog v-model="formVisible" :title="editId ? '编辑优惠券' : '创建优惠券'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="如：新人满减券" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="类型" prop="type">
              <el-select v-model="form.type" style="width: 100%">
                <el-option value="cash" label="满减券" />
                <el-option value="discount" label="折扣券" />
                <el-option value="free_delivery" label="免配送费券" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="form.type === 'discount' ? '折扣' : '面额'" prop="value">
              <el-input-number v-model="form.value" :min="0" :precision="form.type === 'discount' ? 1 : 0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="使用门槛" prop="minSpend">
          <el-input-number v-model="form.minSpend" :min="0" />
          <span style="margin-left: 8px">元起用</span>
        </el-form-item>
        <el-form-item label="有效期类型">
          <el-radio-group v-model="form.validType">
            <el-radio value="days">领取后N天</el-radio>
            <el-radio value="range">固定日期</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.validType === 'days'" label="有效天数">
          <el-input-number v-model="form.validDays" :min="1" />
          <span style="margin-left: 8px">天</span>
        </el-form-item>
        <el-form-item v-else label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            start-placeholder="开始"
            end-placeholder="结束"
            value-format="YYYY-MM-DD"
            @change="onDateChange"
          />
        </el-form-item>
        <el-form-item label="发放总量" prop="totalCount">
          <el-input-number v-model="form.totalCount" :min="1" />
        </el-form-item>
        <el-form-item label="投放渠道">
          <el-checkbox-group v-model="form.channels">
            <el-checkbox value="coupon_center">领券中心</el-checkbox>
            <el-checkbox value="points_mall">积分商城</el-checkbox>
            <el-checkbox value="new_user">新人礼包</el-checkbox>
            <el-checkbox value="birthday">生日礼包</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.isActive" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import { getCoupons, createCoupon, updateCoupon, deleteCoupon, type Coupon } from '@/api/marketing'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<Coupon[]>([])
const total = ref(0)
const formVisible = ref(false)
const editId = ref('')
const formRef = ref<FormInstance>()
const dateRange = ref<string[]>([])

const query = reactive({ page: 1, pageSize: 10, type: '' })

const form = reactive({
  name: '',
  type: 'cash' as Coupon['type'],
  value: 10,
  minSpend: 30,
  validType: 'days' as 'days' | 'range',
  validDays: 7,
  startDate: '',
  endDate: '',
  totalCount: 100,
  channels: [] as string[],
  isActive: true,
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  value: [{ required: true, message: '请输入面额', trigger: 'blur' }],
  totalCount: [{ required: true, message: '请输入发放总量', trigger: 'blur' }],
}

function couponTypeLabel(t: string) {
  const map: Record<string, string> = { cash: '满减券', discount: '折扣券', free_delivery: '免配送费' }
  return map[t] || t
}

function channelLabel(ch: string) {
  const map: Record<string, string> = {
    coupon_center: '领券中心',
    points_mall: '积分商城',
    new_user: '新人礼包',
    birthday: '生日礼包',
  }
  return map[ch] || ch
}

function search() {
  query.page = 1
  loadData()
}

function onDateChange(val: string[] | null) {
  form.startDate = val?.[0] || ''
  form.endDate = val?.[1] || ''
}

async function loadData() {
  loading.value = true
  try {
    const res = await getCoupons(query)
    tableData.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function openForm(row?: Coupon) {
  editId.value = row?.id || ''
  form.name = row?.name || ''
  form.type = row?.type || 'cash'
  form.value = row?.value || 10
  form.minSpend = row?.minSpend || 30
  form.validType = row?.validType || 'days'
  form.validDays = row?.validDays || 7
  form.startDate = row?.startDate || ''
  form.endDate = row?.endDate || ''
  form.totalCount = row?.totalCount || 100
  form.channels = row?.channels ? [...row.channels] : []
  form.isActive = row?.isActive ?? true
  dateRange.value = row?.startDate ? [row.startDate, row.endDate!] : []
  formVisible.value = true
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (editId.value) {
      await updateCoupon(editId.value, form)
      ElMessage.success('更新成功')
    } else {
      await createCoupon(form)
      ElMessage.success('创建成功')
    }
    formVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id: string) {
  await deleteCoupon(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>
