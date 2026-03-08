<template>
  <div class="page-container">
    <!-- 顶部操作栏 -->
    <el-card shadow="never" class="filter-card">
      <div class="filter-bar">
        <div class="filter-bar__left">
          <el-input
            v-model="queryParams.keyword"
            placeholder="搜索活动名称"
            clearable
            style="width: 220px"
            @clear="loadData"
            @keyup.enter="loadData"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-select v-model="queryParams.type" placeholder="活动类型" clearable style="width: 140px" @change="loadData">
            <el-option v-for="(label, key) in campaignTypeMap" :key="key" :label="label" :value="key" />
          </el-select>
          <el-select v-model="queryParams.status" placeholder="活动状态" clearable style="width: 130px" @change="loadData">
            <el-option v-for="(label, key) in campaignStatusMap" :key="key" :label="label" :value="key" />
          </el-select>
        </div>
        <el-button type="primary" @click="openCreateDialog">
          <el-icon><Plus /></el-icon>发布活动
        </el-button>
      </div>
    </el-card>

    <!-- 数据统计卡片 -->
    <div class="stats-row">
      <el-card v-for="stat in statsCards" :key="stat.label" shadow="never" class="stats-card">
        <div class="stats-card__value" :style="{ color: stat.color }">{{ stat.value }}</div>
        <div class="stats-card__label">{{ stat.label }}</div>
      </el-card>
    </div>

    <!-- 活动列表 -->
    <el-card shadow="never">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="活动信息" min-width="320">
          <template #default="{ row }">
            <div class="campaign-info">
              <el-image
                v-if="row.coverImage"
                :src="getAssetUrl(row.coverImage)"
                class="campaign-cover"
                fit="cover"
              >
                <template #error>
                  <div class="campaign-cover__placeholder">
                    <el-icon :size="24"><PictureFilled /></el-icon>
                  </div>
                </template>
              </el-image>
              <div v-else class="campaign-cover campaign-cover__placeholder">
                <el-icon :size="24"><PictureFilled /></el-icon>
              </div>
              <div class="campaign-text">
                <div class="campaign-text__title">
                  {{ row.title }}
                  <el-tag v-if="row.tag" size="small" type="warning" effect="plain" style="margin-left: 6px">{{ row.tag }}</el-tag>
                </div>
                <div class="campaign-text__subtitle">{{ row.subtitle }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="活动类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="typeTagMap[row.type]" effect="plain">{{ campaignTypeMap[row.type] || row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="活动时间" width="200">
          <template #default="{ row }">
            <div style="font-size: 13px; line-height: 1.6">
              <div>{{ formatTime(row.startTime) }}</div>
              <div style="color: #999">至</div>
              <div>{{ formatTime(row.endTime) }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" effect="dark" round>
              {{ campaignStatusMap[row.status] || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="数据" width="140" align="center">
          <template #default="{ row }">
            <div style="font-size: 13px; line-height: 1.8">
              <div>参与 <b>{{ row.participantCount }}</b> 人</div>
              <div>浏览 <b>{{ row.pageViews }}</b> 次</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="上架" width="80" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.isActive"
              @change="(val: boolean) => handleToggleActive(row, val)"
              :disabled="row.status === 'ended'"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEditDialog(row)">编辑</el-button>
            <el-button link type="primary" @click="handleCopy(row)">复制</el-button>
            <el-popconfirm title="确定删除该活动？" @confirm="handleDelete(row)">
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑活动' : '发布活动'"
      width="760px"
      destroy-on-close
      @closed="resetForm"
    >
      <el-steps :active="activeStep" finish-status="success" align-center style="margin-bottom: 24px">
        <el-step title="基本信息" />
        <el-step title="规则与条件" />
        <el-step title="奖励设置" />
      </el-steps>

      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <!-- Step 1: 基本信息 -->
        <div v-show="activeStep === 0">
          <el-form-item label="活动标题" prop="title">
            <el-input v-model="form.title" placeholder="如：【新品尝鲜】点评送可乐" maxlength="50" show-word-limit />
          </el-form-item>
          <el-form-item label="活动副标题" prop="subtitle">
            <el-input v-model="form.subtitle" placeholder="一句话描述活动亮点" maxlength="80" show-word-limit />
          </el-form-item>
          <el-form-item label="活动类型" prop="type">
            <el-radio-group v-model="form.type">
              <el-radio-button v-for="(label, key) in campaignTypeMap" :key="key" :value="key">{{ label }}</el-radio-button>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="封面图">
            <el-upload
              action="#"
              :auto-upload="false"
              :show-file-list="false"
              accept="image/*"
              :on-change="handleCoverChange"
            >
              <el-image
                v-if="form.coverImage"
                :src="getAssetUrl(form.coverImage)"
                class="cover-preview"
                fit="cover"
              />
              <div v-else class="cover-upload-trigger">
                <el-icon :size="28"><Plus /></el-icon>
                <span>上传封面</span>
              </div>
            </el-upload>
            <div class="form-tip">建议尺寸 750×400，支持 jpg/png</div>
          </el-form-item>
          <el-form-item label="营销标签">
            <el-radio-group v-model="form.tag">
              <el-radio-button v-for="t in presetTags" :key="t" :value="t">{{ t }}</el-radio-button>
            </el-radio-group>
            <el-input
              v-model="customTag"
              placeholder="自定义标签"
              style="width: 120px; margin-left: 8px"
              maxlength="4"
              @blur="form.tag = customTag || form.tag"
            />
          </el-form-item>
          <el-form-item label="排序权重">
            <el-input-number v-model="form.sort" :min="1" :max="999" />
            <span style="margin-left: 8px; color: #999; font-size: 13px">数字越小越靠前</span>
          </el-form-item>
        </div>

        <!-- Step 2: 规则与条件 -->
        <div v-show="activeStep === 1">
          <el-form-item label="活动时间" prop="timeRange">
            <el-date-picker
              v-model="form.timeRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
              format="YYYY-MM-DD HH:mm"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="参与条件" prop="targetScope">
            <el-radio-group v-model="form.targetScope">
              <el-radio value="all">无条件参与</el-radio>
              <el-radio value="category">需购买指定分类</el-radio>
              <el-radio value="product">需购买指定商品</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item v-if="form.targetScope === 'category'" label="选择分类">
            <el-select v-model="form.targetIds" multiple placeholder="选择适用分类" style="width: 100%">
              <el-option v-for="cat in categoryOptions" :key="cat.id" :label="cat.name" :value="cat.id" />
            </el-select>
          </el-form-item>
          <el-form-item v-if="form.targetScope === 'product'" label="选择商品">
            <el-select v-model="form.targetIds" multiple filterable placeholder="选择适用商品" style="width: 100%">
              <el-option v-for="p in productOptions" :key="p.id" :label="p.name" :value="p.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="最低消费">
            <el-input-number v-model="form.minSpend" :min="0" :precision="2" :step="1" />
            <span style="margin-left: 8px; color: #999; font-size: 13px">元，0 或空表示无门槛</span>
          </el-form-item>
          <el-form-item label="每人参与次数">
            <el-input-number v-model="form.perUserLimit" :min="1" :max="9999" />
            <span style="margin-left: 8px; color: #999; font-size: 13px">每位用户最多参与的次数</span>
          </el-form-item>
          <el-form-item label="总参与上限">
            <el-input-number v-model="form.maxParticipants" :min="0" :max="9999999" />
            <span style="margin-left: 8px; color: #999; font-size: 13px">0 表示不限人数</span>
          </el-form-item>
          <el-form-item label="活动规则说明">
            <el-input
              v-model="form.ruleDescription"
              type="textarea"
              :rows="4"
              maxlength="500"
              show-word-limit
              placeholder="向用户展示的活动规则说明，如：每日22:00后下单即享，仅限堂食等"
            />
          </el-form-item>
          <el-form-item label="立即上架">
            <el-switch v-model="form.isActive" />
            <span style="margin-left: 8px; color: #999; font-size: 13px">
              {{ form.isActive ? '发布后用户端可见' : '存为草稿，后续手动上架' }}
            </span>
          </el-form-item>
        </div>

        <!-- Step 3: 奖励设置 -->
        <div v-show="activeStep === 2">
          <el-form-item label="奖励类型" prop="rewardType">
            <el-radio-group v-model="form.reward.type" @change="onRewardTypeChange">
              <el-radio-button v-for="opt in currentRewardOptions" :key="opt.value" :value="opt.value">
                {{ opt.label }}
              </el-radio-button>
            </el-radio-group>
          </el-form-item>
          <el-form-item v-if="form.reward.type === 'coupon'" label="关联优惠券">
            <el-select v-model="form.reward.couponId" placeholder="选择优惠券" style="width: 100%">
              <el-option
                v-for="c in couponOptions"
                :key="c.id"
                :label="`${c.name}（剩余${Math.max((c.totalCount || 0) - (c.claimedCount || 0), 0)}）`"
                :value="c.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item v-if="form.reward.type === 'points'" label="赠送积分">
            <el-input-number v-model="form.reward.points" :min="1" :max="99999" />
          </el-form-item>
          <el-form-item v-if="form.reward.type === 'gift_product'" label="赠送菜品">
            <el-select v-model="form.reward.giftProductId" placeholder="选择赠送的菜品" style="width: 100%" @change="onGiftProductChange">
              <el-option v-for="p in productOptions" :key="p.id" :label="p.name" :value="p.id" />
            </el-select>
          </el-form-item>
          <el-form-item v-if="form.reward.type === 'discount_rate'" label="折扣率">
            <el-slider v-model="discountPercent" :min="10" :max="99" :step="1" show-input style="padding-right: 16px" />
            <div class="form-tip">当前设置：{{ discountPercent / 10 }} 折（即 {{ discountPercent }}%）</div>
          </el-form-item>
          <el-form-item v-if="showRewardScope" label="奖励适用范围">
            <el-radio-group v-model="form.reward.rewardScope">
              <el-radio value="all">全场可用</el-radio>
              <el-radio value="category">指定分类可用</el-radio>
              <el-radio value="product">指定商品可用</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item v-if="showRewardScope && form.reward.rewardScope === 'category'" label="奖励指定分类">
            <el-select v-model="form.reward.rewardTargetIds" multiple placeholder="选择分类" style="width: 100%">
              <el-option v-for="cat in categoryOptions" :key="cat.id" :label="cat.name" :value="cat.id" />
            </el-select>
          </el-form-item>
          <el-form-item v-if="showRewardScope && form.reward.rewardScope === 'product'" label="奖励指定商品">
            <el-select v-model="form.reward.rewardTargetIds" multiple filterable placeholder="选择商品" style="width: 100%">
              <el-option v-for="p in productOptions" :key="p.id" :label="p.name" :value="p.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="奖励描述" prop="rewardDesc">
            <el-input v-model="form.reward.description" placeholder="简要描述奖励内容，将展示给用户" maxlength="60" show-word-limit />
          </el-form-item>
          <el-form-item label="发放方式">
            <el-radio-group v-model="form.fulfillMode">
              <el-radio value="instant">立即发放（参与即得）</el-radio>
              <el-radio value="order_bind">下单生效（满足条件时自动应用）</el-radio>
            </el-radio-group>
          </el-form-item>
        </div>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button v-if="activeStep > 0" @click="activeStep--">上一步</el-button>
          <el-button v-if="activeStep < 2" type="primary" @click="nextStep">下一步</el-button>
          <el-button v-if="activeStep === 2" type="primary" @click="handleSubmit" :loading="submitLoading">
            {{ isEdit ? '保存修改' : '发布活动' }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Plus, Delete, PictureFilled } from '@element-plus/icons-vue'
import {
  getCampaigns,
  createCampaign,
  updateCampaign,
  deleteCampaign,
  toggleCampaignActive,
  campaignTypeMap,
  campaignStatusMap,
  allowedRewardTypes,
  getCoupons,
  type Campaign,
  type CampaignType,
  type CampaignStatus,
  type Coupon,
} from '@/api/marketing'
import { getCategories, getProducts } from '@/api/product'
import { getAssetUrl } from '@/utils/assetUrl'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref<Campaign[]>([])
const total = ref(0)

const queryParams = reactive({
  page: 1,
  pageSize: 10,
  keyword: '',
  type: '',
  status: '',
})

const typeTagMap: Record<string, string> = {
  discount: '',
  gift: 'success',
  package: 'warning',
  flash_sale: 'danger',
  new_product: 'info',
  custom: 'info',
}

function statusTagType(status: CampaignStatus) {
  const map: Record<CampaignStatus, string> = {
    draft: 'info',
    upcoming: 'warning',
    ongoing: 'success',
    ended: 'info',
  }
  return map[status] || 'info'
}

function formatTime(t: string) {
  if (!t) return '-'
  return t.replace(/:00$/, '').slice(0, 16)
}

const statsCards = computed(() => {
  const all = tableData.value
  return [
    { label: '全部活动', value: total.value, color: '#409EFF' },
    { label: '进行中', value: all.filter(c => c.status === 'ongoing').length, color: '#67C23A' },
    { label: '未开始', value: all.filter(c => c.status === 'upcoming').length, color: '#E6A23C' },
    { label: '已结束', value: all.filter(c => c.status === 'ended').length, color: '#909399' },
  ]
})

async function loadData() {
  loading.value = true
  try {
    const res = await getCampaigns(queryParams)
    tableData.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

// ========== 对话框状态 ==========
const dialogVisible = ref(false)
const isEdit = ref(false)
const editingId = ref('')
const activeStep = ref(0)
const presetTags = ['火热', '夜宵', '限时', '新品', '学生', '家庭']
const customTag = ref('')

const categoryOptions = ref<{ id: string; name: string }[]>([])
const productOptions = ref<{ id: string; name: string }[]>([])
const couponOptions = ref<Coupon[]>([])

const defaultReward = () => ({
  type: 'coupon' as const,
  couponId: '',
  points: 0,
  giftProductId: '',
  giftProductName: '',
  discountRate: 0.88,
  rewardScope: 'all' as 'all' | 'category' | 'product',
  rewardTargetIds: [] as string[],
  description: '',
})

const form = reactive({
  title: '',
  subtitle: '',
  type: 'discount' as CampaignType,
  coverImage: '',
  tag: '火热',
  sort: 1,
  timeRange: [] as string[],
  targetScope: 'all' as 'all' | 'category' | 'product',
  targetIds: [] as string[],
  rules: [] as any[],
  perUserLimit: 1,
  maxParticipants: 0,
  minSpend: null as number | null,
  fulfillMode: 'instant' as 'instant' | 'order_bind',
  ruleDescription: '',
  reward: defaultReward(),
  isActive: true,
})

const discountPercent = ref(88)

const formRef = ref()

const formRules = {
  title: [{ required: true, message: '请输入活动标题', trigger: 'blur' }],
  subtitle: [{ required: true, message: '请输入活动副标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择活动类型', trigger: 'change' }],
  timeRange: [{ required: true, message: '请选择活动时间', trigger: 'change' }],
}

function resetForm() {
  activeStep.value = 0
  isEdit.value = false
  editingId.value = ''
  customTag.value = ''
  discountPercent.value = 88
  form.title = ''
  form.subtitle = ''
  form.type = 'discount'
  form.coverImage = ''
  form.tag = '火热'
  form.sort = 1
  form.timeRange = []
  form.targetScope = 'all'
  form.targetIds = []
  form.rules = []
  form.perUserLimit = 1
  form.maxParticipants = 0
  form.minSpend = null
  form.fulfillMode = 'instant'
  form.ruleDescription = ''
  Object.assign(form.reward, defaultReward())
  form.isActive = true
}

function openCreateDialog() {
  resetForm()
  dialogVisible.value = true
}

function openEditDialog(row: Campaign) {
  resetForm()
  isEdit.value = true
  editingId.value = row.id
  form.title = row.title
  form.subtitle = row.subtitle
  form.type = row.type
  form.coverImage = row.coverImage
  form.tag = row.tag
  form.sort = row.sort
  form.timeRange = [row.startTime, row.endTime]
  form.targetScope = row.targetScope
  form.targetIds = (row.targetIds || []).map((id: any) => String(id))
  form.rules = Array.isArray(row.rules) ? row.rules.map(r => ({ ...r })) : []
  form.perUserLimit = Number((row as any).perUserLimit || 1)
  form.maxParticipants = Number((row as any).maxParticipants || 0)
  form.minSpend = (row as any).minSpend != null ? Number((row as any).minSpend) : null
  form.fulfillMode = ((row as any).fulfillMode || 'instant') as 'instant' | 'order_bind'
  form.ruleDescription = (row as any).ruleDescription || ''
  Object.assign(form.reward, row.reward)
  form.reward.rewardScope = ((row.reward as any)?.rewardScope || 'all') as 'all' | 'category' | 'product'
  form.reward.rewardTargetIds = Array.isArray((row.reward as any)?.rewardTargetIds)
    ? (row.reward as any).rewardTargetIds.map((id: any) => String(id))
    : []
  form.isActive = row.isActive
  if (row.reward.type === 'discount_rate' && row.reward.discountRate) {
    discountPercent.value = Math.round(row.reward.discountRate * 100)
  }
  if (!presetTags.includes(row.tag) && row.tag) {
    customTag.value = row.tag
  }
  dialogVisible.value = true
}

function handleCopy(row: Campaign) {
  openEditDialog(row)
  isEdit.value = false
  editingId.value = ''
  form.title = row.title + '（副本）'
  form.isActive = false
}

const currentRewardOptions = computed(() => allowedRewardTypes[form.type] || allowedRewardTypes.custom)
const showRewardScope = computed(() => form.reward.type === 'coupon' || form.reward.type === 'discount_rate')
watch(() => form.type, () => {
  const allowed = currentRewardOptions.value.map(o => o.value)
  if (!allowed.includes(form.reward.type as any)) {
    form.reward.type = allowed[0] as any
    onRewardTypeChange()
  }
})

function nextStep() {
  if (activeStep.value === 0) {
    formRef.value?.validateField(['title', 'subtitle', 'type'], (valid: boolean) => {
      if (valid !== false) activeStep.value++
    })
  } else if (activeStep.value === 1) {
    formRef.value?.validateField(['timeRange'], (valid: boolean) => {
      if (valid !== false) activeStep.value++
    })
  }
}

function onRewardTypeChange() {
  const allowed = currentRewardOptions.value.map(o => o.value)
  if (!allowed.includes(form.reward.type as any)) {
    form.reward.type = allowed[0] as any
  }
  form.reward.couponId = ''
  form.reward.points = 0
  form.reward.giftProductId = ''
  form.reward.giftProductName = ''
  form.reward.discountRate = 0.88
  form.reward.rewardScope = 'all'
  form.reward.rewardTargetIds = []
  form.reward.description = ''
  discountPercent.value = 88
}

function onGiftProductChange(val: string) {
  const p = productOptions.value.find(item => item.id === val)
  if (p) form.reward.giftProductName = p.name
}

function handleCoverChange(file: any) {
  if (!file?.raw) return
  const reader = new FileReader()
  reader.onload = () => {
    form.coverImage = String(reader.result || '')
  }
  reader.onerror = () => {
    ElMessage.error('封面图读取失败')
  }
  reader.readAsDataURL(file.raw)
}

async function handleSubmit() {
  try {
    await formRef.value?.validate()
  } catch {
    const firstErr = activeStep.value
    if (firstErr !== 0 && (!form.title || !form.subtitle)) {
      activeStep.value = 0
    }
    return
  }

  if (form.reward.type === 'discount_rate') {
    form.reward.discountRate = discountPercent.value / 100
  }

  const payload: Partial<Campaign> = {
    title: form.title,
    subtitle: form.subtitle,
    type: form.type,
    coverImage: form.coverImage,
    tag: form.tag,
    sort: form.sort,
    startTime: form.timeRange[0],
    endTime: form.timeRange[1],
    targetScope: form.targetScope,
    targetIds: form.targetScope === 'all' ? [] : form.targetIds,
    rules: [],
    perUserLimit: form.perUserLimit,
    maxParticipants: form.maxParticipants,
    minSpend: form.minSpend,
    fulfillMode: form.fulfillMode,
    ruleDescription: form.ruleDescription,
    reward: {
      ...form.reward,
      rewardTargetIds: form.reward.rewardScope === 'all' ? [] : form.reward.rewardTargetIds,
    } as any,
    isActive: form.isActive,
  }

  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateCampaign(editingId.value, payload)
      ElMessage.success('活动已更新')
    } else {
      await createCampaign(payload)
      ElMessage.success('活动已发布')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row: Campaign) {
  await deleteCampaign(row.id)
  ElMessage.success('已删除')
  loadData()
}

async function handleToggleActive(row: Campaign, val: boolean) {
  await toggleCampaignActive(row.id, val)
  ElMessage.success(val ? '已上架' : '已下架')
}

async function loadCoupons() {
  try {
    const res = await getCoupons({ page: 1, pageSize: 100 })
    couponOptions.value = res.list
  } catch { /* ignore */ }
}

async function loadCategoryAndProducts() {
  try {
    const [cats, productsRes] = await Promise.all([
      getCategories(),
      getProducts({ page: 1, pageSize: 500 }),
    ])
    categoryOptions.value = (cats || []).map((c: any) => ({
      id: String(c.id),
      name: c.name,
    }))
    productOptions.value = (productsRes?.list || []).map((p: any) => ({
      id: String(p.id),
      name: p.name,
    }))
  } catch {
    categoryOptions.value = []
    productOptions.value = []
  }
}

onMounted(() => {
  loadData()
  loadCoupons()
  loadCategoryAndProducts()
})
</script>

<style lang="scss" scoped>
.filter-card {
  margin-bottom: 16px;
}

.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;

  &__left {
    display: flex;
    gap: 12px;
  }
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.stats-card {
  text-align: center;

  &__value {
    font-size: 28px;
    font-weight: 700;
    line-height: 1.4;
  }

  &__label {
    font-size: 13px;
    color: #909399;
    margin-top: 4px;
  }
}

.campaign-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.campaign-cover {
  width: 80px;
  height: 54px;
  border-radius: 6px;
  flex-shrink: 0;
  overflow: hidden;

  &__placeholder {
    width: 80px;
    height: 54px;
    background: #f5f7fa;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 6px;
    color: #c0c4cc;
  }
}

.campaign-text {
  min-width: 0;

  &__title {
    font-weight: 600;
    font-size: 14px;
    color: #303133;
    display: flex;
    align-items: center;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  &__subtitle {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
}

.pagination-wrap {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.cover-preview {
  width: 200px;
  height: 120px;
  border-radius: 8px;
}

.cover-upload-trigger {
  width: 200px;
  height: 120px;
  border: 1px dashed #dcdfe6;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  color: #909399;
  cursor: pointer;
  transition: border-color 0.2s;

  &:hover {
    border-color: #409eff;
    color: #409eff;
  }
}

.form-tip {
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
  margin-top: 4px;
}

.rules-editor {
  width: 100%;
}

.rule-row {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>
