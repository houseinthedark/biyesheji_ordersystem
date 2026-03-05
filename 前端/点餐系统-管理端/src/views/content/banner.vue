<template>
  <div class="page-container">
    <div class="table-card">
      <div class="table-header">
        <span class="title">装修管理 (Banner)</span>
        <el-button type="primary" @click="openForm()">新增Banner</el-button>
      </div>

      <el-tabs v-model="activePosition" @tab-change="loadData">
        <el-tab-pane label="首页顶部" name="home" />
        <el-tab-pane label="会员中心" name="member" />
        <el-tab-pane label="活动中心" name="activity" />
      </el-tabs>

      <el-table :data="banners" v-loading="loading">
        <el-table-column label="图片" width="200">
          <template #default="{ row }">
            <el-image
              :src="getAssetUrl(row.image)"
              fit="cover"
              style="width: 160px; height: 70px; border-radius: 6px"
              :preview-src-list="[getAssetUrl(row.image)]"
            />
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="150" />
        <el-table-column prop="jumpUrl" label="跳转链接" min-width="200" show-overflow-tooltip />
        <el-table-column prop="sort" label="排序" width="80" />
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
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="formVisible" :title="editId ? '编辑Banner' : '新增Banner'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="位置" prop="position">
          <el-select v-model="form.position" style="width: 100%">
            <el-option value="home" label="首页顶部" />
            <el-option value="member" label="会员中心" />
            <el-option value="activity" label="活动中心" />
          </el-select>
        </el-form-item>
        <el-form-item label="图片" prop="image">
          <ImageUpload v-model="form.image" />
          <div style="font-size: 12px; color: #909399">建议尺寸: 750×300px</div>
        </el-form-item>
        <el-form-item label="跳转链接">
          <el-input v-model="form.jumpUrl" placeholder="小程序页面路径，如 /pages/activity/index" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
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
import { getBanners, createBanner, updateBanner, deleteBanner, type Banner } from '@/api/content'
import ImageUpload from '@/components/ImageUpload.vue'
import { getAssetUrl } from '@/utils/assetUrl'

const loading = ref(false)
const submitting = ref(false)
const banners = ref<Banner[]>([])
const formVisible = ref(false)
const editId = ref('')
const formRef = ref<FormInstance>()
const activePosition = ref('home')

const form = reactive({
  title: '',
  position: 'home' as Banner['position'],
  image: '',
  jumpUrl: '',
  sort: 0,
  isActive: true,
})

const rules: FormRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  position: [{ required: true, message: '请选择位置', trigger: 'change' }],
}

async function loadData() {
  loading.value = true
  try {
    banners.value = await getBanners({ position: activePosition.value })
  } finally {
    loading.value = false
  }
}

function openForm(row?: Banner) {
  editId.value = row?.id || ''
  form.title = row?.title || ''
  form.position = row?.position || (activePosition.value as Banner['position'])
  form.image = row?.image || ''
  form.jumpUrl = row?.jumpUrl || ''
  form.sort = row?.sort || 0
  form.isActive = row?.isActive ?? true
  formVisible.value = true
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (editId.value) {
      await updateBanner(editId.value, form)
      ElMessage.success('更新成功')
    } else {
      await createBanner(form)
      ElMessage.success('创建成功')
    }
    formVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id: string) {
  await deleteBanner(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>
