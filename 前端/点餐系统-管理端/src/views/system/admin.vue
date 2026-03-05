<template>
  <div class="page-container">
    <div class="table-card">
      <div class="table-header">
        <span class="title">管理员管理</span>
        <el-button type="primary" @click="openForm()">新增管理员</el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="管理员" min-width="160">
          <template #default="{ row }">
            <div style="display: flex; align-items: center; gap: 10px">
              <el-avatar :size="32" :src="getAssetUrl(row.avatar)">{{ row.nickname?.[0] }}</el-avatar>
              <div>
                <div style="font-weight: 500">{{ row.nickname }}</div>
                <div style="font-size: 12px; color: #909399">{{ row.username }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="roleName" label="角色" width="120">
          <template #default="{ row }">
            <el-tag size="small">{{ row.roleName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isActive ? 'success' : 'danger'" size="small">
              {{ row.isActive ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最后登录" width="170">
          <template #default="{ row }">{{ row.lastLoginAt ? formatDate(row.lastLoginAt) : '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openForm(row)">编辑</el-button>
            <el-button link type="warning" @click="handleResetPwd(row)">重置密码</el-button>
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
        layout="total, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end"
        @current-change="loadData"
      />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="formVisible" :title="editId ? '编辑管理员' : '新增管理员'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="!!editId" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item v-if="!editId" label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="form.roleId" style="width: 100%">
            <el-option v-for="r in roles" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.isActive" active-text="正常" inactive-text="禁用" />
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
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAdmins,
  createAdmin,
  updateAdmin,
  deleteAdmin,
  resetAdminPassword,
  getRoles,
  type Admin,
  type Role,
} from '@/api/system'
import { formatDate } from '@/utils/format'
import { getAssetUrl } from '@/utils/assetUrl'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<Admin[]>([])
const total = ref(0)
const roles = ref<Role[]>([])
const formVisible = ref(false)
const editId = ref('')
const formRef = ref<FormInstance>()

const query = reactive({ page: 1, pageSize: 10 })

const form = reactive({
  username: '',
  nickname: '',
  phone: '',
  password: '',
  roleId: '',
  isActive: true,
})

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }],
}

async function loadData() {
  loading.value = true
  try {
    const res = await getAdmins(query)
    tableData.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

async function loadRoles() {
  roles.value = await getRoles()
}

function openForm(row?: Admin) {
  editId.value = row?.id || ''
  form.username = row?.username || ''
  form.nickname = row?.nickname || ''
  form.phone = row?.phone || ''
  form.password = ''
  form.roleId = row?.roleId || ''
  form.isActive = row?.isActive ?? true
  formVisible.value = true
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (editId.value) {
      await updateAdmin(editId.value, form)
      ElMessage.success('更新成功')
    } else {
      await createAdmin(form)
      ElMessage.success('创建成功')
    }
    formVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleResetPwd(row: Admin) {
  const { value } = await ElMessageBox.prompt('请输入新密码', `重置 ${row.nickname} 的密码`, {
    inputPattern: /.{6,}/,
    inputErrorMessage: '密码至少6位',
  })
  await resetAdminPassword(row.id, value)
  ElMessage.success('密码已重置')
}

async function handleDelete(id: string) {
  await deleteAdmin(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => {
  loadRoles()
  loadData()
})
</script>
