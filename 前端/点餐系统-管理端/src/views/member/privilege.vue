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
            <el-tag :type="row.type === 'discount' ? 'warning' : row.type === 'gift' ? 'success' : 'info'" size="small">
              {{ typeMap[row.type] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="简介" min-width="200" show-overflow-tooltip />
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

    <!-- 新增/编辑弹窗 -->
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
            <el-radio value="service">服务类</el-radio>
            <el-radio value="gift">赠送类</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.type === 'discount'" label="折扣比例">
          <el-input-number v-model="form.relatedDiscount" :min="0" :max="1" :step="0.01" :precision="2" />
          <span style="margin-left: 8px; color: #909399">如 0.88 表示 88 折</span>
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.description" placeholder="简短描述" />
        </el-form-item>
        <el-form-item label="详情文案">
          <el-input v-model="form.detailText" type="textarea" :rows="4" placeholder="权益详情页的折叠文本" />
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
import ImageUpload from '@/components/ImageUpload.vue'
import { getAssetUrl } from '@/utils/assetUrl'

const loading = ref(false)
const submitting = ref(false)
const privileges = ref<Privilege[]>([])
const formVisible = ref(false)
const editId = ref('')
const formRef = ref<FormInstance>()

const typeMap: Record<string, string> = {
  discount: '折扣类',
  service: '服务类',
  gift: '赠送类',
}

const form = reactive({
  name: '',
  icon: '',
  type: 'discount' as 'discount' | 'service' | 'gift',
  description: '',
  detailText: '',
  relatedDiscount: 1,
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

function openForm(row?: Privilege) {
  editId.value = row?.id || ''
  form.name = row?.name || ''
  form.icon = row?.icon || ''
  form.type = row?.type || 'discount'
  form.description = row?.description || ''
  form.detailText = row?.detailText || ''
  form.relatedDiscount = row?.relatedDiscount ?? 1
  form.isActive = row?.isActive ?? true
  formVisible.value = true
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (editId.value) {
      await updatePrivilege(editId.value, form)
      ElMessage.success('更新成功')
    } else {
      await createPrivilege(form)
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
