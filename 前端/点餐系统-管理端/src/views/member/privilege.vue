<template>
  <div class="page-container">
    <div class="table-card">
      <div class="table-header">
        <span class="title">权益库管理</span>
        <div>
          <span style="color: #909399; font-size: 13px; margin-right: 16px">对应用户端「会员中心」权益宫格 & 「我的权益」详情页</span>
          <el-button type="primary" @click="openForm()">新增权益</el-button>
        </div>
      </div>
      <el-table :data="privileges" v-loading="loading">
        <el-table-column label="图标" width="80">
          <template #default="{ row }">
            <el-image v-if="row.icon" :src="getAssetUrl(row.icon)" fit="cover" style="width: 36px; height: 36px" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="权益名称" width="150" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.type === 'discount' ? 'warning' : 'success'" size="small">
              {{ typeMap[row.type] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="简介" min-width="200" show-overflow-tooltip />
        <el-table-column label="解锁等级" width="110">
          <template #default="{ row }">
            <el-tag :type="row.minLevel >= 3 ? 'danger' : row.minLevel >= 2 ? 'warning' : 'info'" size="small">
              Lv{{ row.minLevel || 1 }} {{ row.minLevel >= 3 ? '黑金' : row.minLevel >= 2 ? '黄金' : '青铜' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="领取周期" width="110">
          <template #default="{ row }">
            {{ periodMap[row.claimPeriod] || '每月' }}
          </template>
        </el-table-column>
        <el-table-column label="每周期上限" width="110">
          <template #default="{ row }">
            {{ row.claimLimit || 1 }} 次
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isActive ? 'success' : 'info'" size="small">
              {{ row.isActive ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="openForm(row)">编辑</el-button>
            <el-popconfirm title="确定删除该权益？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="formVisible" :title="editId ? '编辑权益' : '新增权益'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="权益名称" prop="name">
          <el-input v-model="form.name" placeholder="如：免配送费、每月优惠券" />
        </el-form-item>
        <el-form-item label="权益图标">
          <ImageUpload v-model="form.icon" />
        </el-form-item>
        <el-form-item label="权益类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio value="discount">折扣类</el-radio>
            <el-radio value="gift">赠送类</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.type === 'discount'" label="折扣比例">
          <el-input-number v-model="form.relatedDiscount" :min="0" :max="10" :step="0.1" :precision="1" />
          <span style="margin-left: 8px; color: #909399">如 8.5 表示 85 折</span>
        </el-form-item>
        <el-form-item v-if="form.type === 'gift'" label="关联优惠券">
          <el-select v-model="form.relatedCouponId" placeholder="请选择优惠券模板" style="width: 100%" filterable clearable>
            <el-option v-for="c in couponList" :key="c.id" :value="c.id" :label="c.name + ' (' + couponTypeLabel(c.type) + ' ' + c.value + ')'" />
          </el-select>
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.description" placeholder="简短描述" />
        </el-form-item>
        <el-form-item label="详情文案">
          <el-input v-model="form.detailText" type="textarea" :rows="4" placeholder="权益详情页的折叠文本" />
        </el-form-item>
        <el-form-item label="解锁等级" prop="minLevel">
          <el-select v-model="form.minLevel" style="width: 160px">
            <el-option :value="1" label="Lv1 青铜" />
            <el-option :value="2" label="Lv2 黄金" />
            <el-option :value="3" label="Lv3 黑金" />
          </el-select>
          <span style="margin-left: 8px; color: #909399; font-size: 12px">用户达到此等级后解锁</span>
        </el-form-item>
        <el-form-item label="领取周期" prop="claimPeriod">
          <el-select v-model="form.claimPeriod" style="width: 160px">
            <el-option value="daily" label="每天" />
            <el-option value="weekly" label="每周" />
            <el-option value="monthly" label="每月" />
            <el-option value="once" label="仅一次" />
          </el-select>
        </el-form-item>
        <el-form-item label="每周期上限" prop="claimLimit">
          <el-input-number v-model="form.claimLimit" :min="1" :max="99" />
          <span style="margin-left: 8px; color: #909399; font-size: 12px">次</span>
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
import { getPrivileges, createPrivilege, updatePrivilege, deletePrivilege, type Privilege } from '@/api/member'
import { getCoupons } from '@/api/marketing'
import ImageUpload from '@/components/ImageUpload.vue'
import { getAssetUrl } from '@/utils/assetUrl'

const loading = ref(false)
const submitting = ref(false)
const privileges = ref<Privilege[]>([])
const formVisible = ref(false)
const editId = ref('')
const formRef = ref<FormInstance>()
const couponList = ref<any[]>([])

const typeMap: Record<string, string> = {
  discount: '折扣类',
  gift: '赠送类',
}

const periodMap: Record<string, string> = {
  daily: '每天',
  weekly: '每周',
  monthly: '每月',
  once: '仅一次',
}

function couponTypeLabel(type: string | number) {
  const t = Number(type)
  if (t === 1) return '满减'
  if (t === 2) return '折扣'
  if (t === 3) return '免配送费'
  return '其他'
}

const form = reactive({
  name: '',
  icon: '',
  type: 'discount' as 'discount' | 'gift',
  description: '',
  detailText: '',
  relatedDiscount: 9.5,
  relatedCouponId: null as number | string | null,
  minLevel: 1,
  claimPeriod: 'monthly',
  claimLimit: 1,
  isActive: true,
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入权益名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择权益类型', trigger: 'change' }],
}

async function loadData() {
  loading.value = true
  try {
    privileges.value = await getPrivileges()
  } finally {
    loading.value = false
  }
}

async function loadCoupons() {
  try {
    const res = await getCoupons({ page: 1, pageSize: 200 })
    couponList.value = (res?.list || res || []).filter((c: any) => c.isActive !== false && c.isActive !== 0)
  } catch {
    couponList.value = []
  }
}

function openForm(row?: Privilege) {
  editId.value = row?.id || ''
  form.name = row?.name || ''
  form.icon = row?.icon || ''
  form.type = (row?.type === 'gift' ? 'gift' : 'discount') as 'discount' | 'gift'
  form.description = row?.description || ''
  form.detailText = row?.detailText || ''
  form.relatedDiscount = row?.relatedDiscount ?? 9.5
  form.relatedCouponId = row?.relatedCouponId ?? null
  form.minLevel = row?.minLevel ?? 1
  form.claimPeriod = row?.claimPeriod || 'monthly'
  form.claimLimit = row?.claimLimit ?? 1
  form.isActive = row?.isActive ?? true
  formVisible.value = true
  loadCoupons()
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (editId.value) {
      await updatePrivilege(editId.value, form as any)
      ElMessage.success('更新成功')
    } else {
      await createPrivilege(form as any)
      ElMessage.success('创建成功')
    }
    formVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id: string) {
  await deletePrivilege(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>
