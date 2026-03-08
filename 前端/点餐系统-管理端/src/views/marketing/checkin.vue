<template>
  <div class="page-container">
    <div class="table-card">
      <div class="table-header">
        <span class="title">签到配置</span>
        <span style="color: #909399; font-size: 13px">对应用户端「活动中心」每日签到</span>
      </div>

      <el-form ref="formRef" :model="config" label-width="120px" style="max-width: 700px; margin-top: 20px">
        <el-form-item label="模板配置">
          <div class="template-actions">
            <el-button
              size="small"
              :type="activeTemplate === 'weekly' ? 'primary' : 'default'"
              @click="toggleTemplate('weekly')"
            >
              应用 7 天循环模板
            </el-button>
            <el-button
              size="small"
              :type="activeTemplate === 'monthly' ? 'primary' : 'default'"
              @click="toggleTemplate('monthly')"
            >
              应用 30 天不循环模板
            </el-button>
          </div>
          <div class="template-tip">当前高亮为已选配置，再次点击可取消；7 天与 30 天互斥。应用后可在下方奖励规则中按需修改</div>
        </el-form-item>

        <el-form-item label="奖励规则">
          <el-table :data="config.rules" border size="small" style="width: 100%">
            <el-table-column label="天数" width="80" align="center">
              <template #default="{ row }">第{{ row.day }}天</template>
            </el-table-column>
            <el-table-column label="奖励积分" width="150">
              <template #default="{ row }">
                <el-input-number v-model="row.rewardPoints" :min="0" size="small" style="width: 120px" />
              </template>
            </el-table-column>
            <el-table-column label="额外奖励优惠券" min-width="220">
              <template #default="{ row }">
                <el-select
                  v-model="row.rewardCouponId"
                  placeholder="选择优惠券（可选）"
                  size="small"
                  clearable
                  filterable
                  style="width: 100%"
                >
                  <el-option
                    v-for="c in couponList"
                    :key="c.id"
                    :value="String(c.id)"
                    :label="`[ID:${c.id}] ${c.name} (${couponTypeLabel(c.type)} ${c.value})`"
                  />
                </el-select>
              </template>
            </el-table-column>
          </el-table>
          <el-button size="small" style="margin-top: 8px" @click="addRule">+ 添加一天</el-button>
        </el-form-item>

        <el-form-item label="允许补签">
          <el-switch v-model="config.allowMakeup" />
        </el-form-item>
        <el-form-item v-if="config.allowMakeup" label="补签消耗积分">
          <el-input-number v-model="config.makeupCost" :min="0" />
          <span style="margin-left: 8px">积分/次</span>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="saving" @click="save">保存配置</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<style scoped>
.template-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
.template-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}
</style>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getCheckinConfig, updateCheckinConfig, getCoupons, type CheckinConfig, type Coupon } from '@/api/marketing'

const saving = ref(false)
const couponList = ref<Coupon[]>([])

/** 当前生效的模板：7 天 / 30 天 / 无 */
const activeTemplate = computed<'weekly' | 'monthly' | null>(() => {
  const r = config.rules
  if (config.cycleType === 'weekly' && r.length === 7) return 'weekly'
  if (config.cycleType === 'monthly' && r.length === 30) return 'monthly'
  return null
})

function couponTypeLabel(type: string) {
  if (type === 'cash') return '满减券'
  if (type === 'discount') return '折扣券'
  if (type === 'free_delivery') return '免配送费券'
  return type
}

async function loadCouponList() {
  try {
    const res = await getCoupons({ page: 1, pageSize: 200 })
    couponList.value = (res.list || []).filter((c: Coupon) => c.isActive)
  } catch { couponList.value = [] }
}

const config = reactive<CheckinConfig>({
  id: '',
  cycleType: 'weekly',
  rules: [
    { day: 1, rewardPoints: 5 },
    { day: 2, rewardPoints: 5 },
    { day: 3, rewardPoints: 5 },
    { day: 4, rewardPoints: 5 },
    { day: 5, rewardPoints: 5 },
    { day: 6, rewardPoints: 5 },
    { day: 7, rewardPoints: 50, rewardCouponId: '' },
  ],
  allowMakeup: true,
  makeupCost: 20,
})

// 7 天循环模板：前 6 天 5 积分，第 7 天 50 积分（可再在表格中选券）
const TEMPLATE_7_DAY: CheckinConfig['rules'] = [
  { day: 1, rewardPoints: 5, rewardCouponId: '' },
  { day: 2, rewardPoints: 5, rewardCouponId: '' },
  { day: 3, rewardPoints: 5, rewardCouponId: '' },
  { day: 4, rewardPoints: 5, rewardCouponId: '' },
  { day: 5, rewardPoints: 5, rewardCouponId: '' },
  { day: 6, rewardPoints: 5, rewardCouponId: '' },
  { day: 7, rewardPoints: 50, rewardCouponId: '' },
]

// 30 天不循环模板：前 29 天 5 积分，第 30 天 50 积分（可再在表格中选券）
function buildTemplate30Day(): CheckinConfig['rules'] {
  const rules: CheckinConfig['rules'] = []
  for (let d = 1; d <= 29; d++) rules.push({ day: d, rewardPoints: 5, rewardCouponId: '' })
  rules.push({ day: 30, rewardPoints: 50, rewardCouponId: '' })
  return rules
}

function applyTemplate(type: 'weekly' | 'monthly') {
  config.cycleType = type
  if (type === 'weekly') {
    config.rules = TEMPLATE_7_DAY.map((r) => ({ ...r, rewardCouponId: r.rewardCouponId ?? '' }))
  } else {
    config.rules = buildTemplate30Day()
  }
  ElMessage.success(type === 'weekly' ? '已应用 7 天循环模板' : '已应用 30 天不循环模板')
}

function clearConfig() {
  config.cycleType = 'weekly'
  config.rules = []
  ElMessage.success('已取消签到配置，用户端将不展示签到')
}

/** 点击模板按钮：当前已选中则取消，否则应用该模板（与另一模板互斥） */
function toggleTemplate(type: 'weekly' | 'monthly') {
  if (activeTemplate.value === type) {
    clearConfig()
    return
  }
  applyTemplate(type)
}

function addRule() {
  const nextDay = config.rules.length + 1
  config.rules.push({ day: nextDay, rewardPoints: 5 })
}

async function loadConfig() {
  try {
    const data = await getCheckinConfig()
    Object.assign(config, data)
  } catch {
    // 使用默认配置
  }
}

async function save() {
  saving.value = true
  try {
    await updateCheckinConfig(config)
    ElMessage.success('保存成功')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  loadConfig()
  loadCouponList()
})
</script>
