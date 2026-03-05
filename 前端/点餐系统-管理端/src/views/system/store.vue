<template>
  <div class="page-container">
    <div class="table-card">
      <div class="table-header">
        <span class="title">门店设置</span>
        <span style="color: #909399; font-size: 13px">对应用户端「联系客服」弹窗 & 小程序基础信息</span>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        style="max-width: 600px; margin-top: 20px"
        v-loading="loading"
      >
        <el-form-item label="门店名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="门店Logo">
          <ImageUpload v-model="form.logo" />
        </el-form-item>
        <el-form-item label="客服电话" prop="phone">
          <el-input v-model="form.phone" placeholder="如 400-123-4567" />
        </el-form-item>
        <el-form-item label="门店地址">
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="营业时间" prop="businessHours">
          <el-input v-model="form.businessHours" placeholder="如 09:00 - 22:00" />
        </el-form-item>
        <el-form-item label="公告">
          <el-input v-model="form.announcement" type="textarea" :rows="3" placeholder="首页公告内容" />
        </el-form-item>
        <el-form-item label="在线客服">
          <el-switch v-model="form.onlineServiceEnabled" active-text="开启" inactive-text="关闭" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="save">保存设置</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import { getStoreSettings, updateStoreSettings } from '@/api/system'
import ImageUpload from '@/components/ImageUpload.vue'

const loading = ref(false)
const saving = ref(false)
const formRef = ref<FormInstance>()

const form = reactive({
  id: '',
  name: '',
  logo: '',
  phone: '',
  address: '',
  businessHours: '',
  announcement: '',
  onlineServiceEnabled: true,
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入门店名称', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入客服电话', trigger: 'blur' }],
  businessHours: [{ required: true, message: '请输入营业时间', trigger: 'blur' }],
}

async function loadData() {
  loading.value = true
  try {
    const data = await getStoreSettings()
    Object.assign(form, data)
  } catch {
    // 使用空数据
  } finally {
    loading.value = false
  }
}

async function save() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    await updateStoreSettings(form)
    ElMessage.success('保存成功')
  } finally {
    saving.value = false
  }
}

onMounted(loadData)
</script>
