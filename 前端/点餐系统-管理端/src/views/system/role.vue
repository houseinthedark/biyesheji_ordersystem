<template>
  <div class="page-container">
    <div class="table-card">
      <div class="table-header">
        <span class="title">角色管理</span>
        <el-button type="primary" @click="openForm()">新增角色</el-button>
      </div>
      <el-table :data="roles" v-loading="loading" stripe>
        <el-table-column prop="name" label="角色名称" width="150" />
        <el-table-column prop="code" label="角色编码" width="150" />
        <el-table-column prop="description" label="描述" min-width="200" />
        <el-table-column label="权限数" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ row.permissions?.length || 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button link type="primary" @click="openForm(row)">编辑</el-button>
            <el-button link type="warning" @click="openPermDialog(row)">分配权限</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 角色弹窗 -->
    <el-dialog v-model="formVisible" :title="editId ? '编辑角色' : '新增角色'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="如：店长、运营、财务" />
        </el-form-item>
        <el-form-item label="编码" prop="code">
          <el-input v-model="form.code" placeholder="如：owner、operator、finance" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 权限分配弹窗 -->
    <el-dialog v-model="permVisible" :title="`分配权限 - ${permRole?.name}`" width="520px">
      <el-tree
        ref="treeRef"
        :data="permTree"
        show-checkbox
        node-key="code"
        :default-checked-keys="permRole?.permissions || []"
        :props="{ label: 'name', children: 'children' }"
      />
      <template #footer>
        <el-button @click="permVisible = false">取消</el-button>
        <el-button type="primary" :loading="permSaving" @click="savePerm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import {
  getRoles,
  createRole,
  updateRole,
  deleteRole,
  getPermissions,
  type Role,
  type Permission,
} from '@/api/system'

const loading = ref(false)
const submitting = ref(false)
const permSaving = ref(false)
const roles = ref<Role[]>([])
const permTree = ref<Permission[]>([])
const formVisible = ref(false)
const permVisible = ref(false)
const editId = ref('')
const permRole = ref<Role | null>(null)
const formRef = ref<FormInstance>()
const treeRef = ref<any>()

const form = reactive({
  name: '',
  code: '',
  description: '',
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
}

async function loadData() {
  loading.value = true
  try {
    roles.value = await getRoles()
  } finally {
    loading.value = false
  }
}

async function loadPermissions() {
  permTree.value = await getPermissions()
}

function openForm(row?: Role) {
  editId.value = row?.id || ''
  form.name = row?.name || ''
  form.code = row?.code || ''
  form.description = row?.description || ''
  formVisible.value = true
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (editId.value) {
      await updateRole(editId.value, form)
      ElMessage.success('更新成功')
    } else {
      await createRole(form)
      ElMessage.success('创建成功')
    }
    formVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

function openPermDialog(row: Role) {
  permRole.value = row
  permVisible.value = true
  nextTick(() => {
    treeRef.value?.setCheckedKeys(row.permissions || [])
  })
}

async function savePerm() {
  const checked = treeRef.value?.getCheckedKeys() || []
  const halfChecked = treeRef.value?.getHalfCheckedKeys() || []
  const permissions = [...checked, ...halfChecked]
  permSaving.value = true
  try {
    await updateRole(permRole.value!.id, { permissions })
    ElMessage.success('权限已更新')
    permVisible.value = false
    loadData()
  } finally {
    permSaving.value = false
  }
}

async function handleDelete(id: string) {
  await deleteRole(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => {
  loadData()
  loadPermissions()
})
</script>
