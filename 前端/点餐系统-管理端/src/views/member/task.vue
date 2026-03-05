<template>
  <div class="page-container">
    <div class="table-card">
      <div class="table-header">
        <span class="title">任务管理</span>
        <div>
          <span style="color: #909399; font-size: 13px; margin-right: 16px">对应用户端「会员中心」赚积分任务列表</span>
          <el-button type="primary" @click="openForm()">新增任务</el-button>
        </div>
      </div>
      <el-table :data="tasks" v-loading="loading">
        <el-table-column prop="name" label="任务名称" width="160" />
        <el-table-column label="类型" width="120">
          <template #default="{ row }">
            <el-tag size="small">{{ taskTypeMap[row.type] || row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="奖励积分" width="100">
          <template #default="{ row }">
            <span style="color: #e6a23c; font-weight: 600">+{{ row.rewardPoints }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="jumpUrl" label="跳转链接" width="200" show-overflow-tooltip />
        <el-table-column prop="dailyLimit" label="每日限次" width="100" />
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

    <el-dialog v-model="formVisible" :title="editId ? '编辑任务' : '新增任务'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="任务名称" prop="name">
          <el-input v-model="form.name" placeholder="如：完善个人资料" />
        </el-form-item>
        <el-form-item label="任务类型" prop="type">
          <el-select v-model="form.type" style="width: 100%">
            <el-option v-for="(v, k) in taskTypeMap" :key="k" :value="k" :label="v" />
          </el-select>
        </el-form-item>
        <el-form-item label="奖励积分" prop="rewardPoints">
          <el-input-number v-model="form.rewardPoints" :min="1" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="跳转链接">
          <el-input v-model="form.jumpUrl" placeholder="/pages/my/profile" />
        </el-form-item>
        <el-form-item label="每日限次">
          <el-input-number v-model="form.dailyLimit" :min="0" />
          <span style="margin-left: 8px; color: #909399">0 表示不限</span>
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
import { getTasks, createTask, updateTask, deleteTask, type MemberTask } from '@/api/member'

const taskTypeMap: Record<string, string> = {
  profile: '完善资料',
  invite: '邀请好友',
  daily_order: '每日首单',
  share: '分享小程序',
  review: '评价订单',
}

const loading = ref(false)
const submitting = ref(false)
const tasks = ref<MemberTask[]>([])
const formVisible = ref(false)
const editId = ref('')
const formRef = ref<FormInstance>()

const form = reactive({
  name: '',
  type: 'profile' as MemberTask['type'],
  rewardPoints: 20,
  description: '',
  jumpUrl: '',
  dailyLimit: 1,
  isActive: true,
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入任务名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择任务类型', trigger: 'change' }],
  rewardPoints: [{ required: true, message: '请输入奖励积分', trigger: 'blur' }],
}

async function loadData() {
  loading.value = true
  try {
    tasks.value = await getTasks()
  } finally {
    loading.value = false
  }
}

function openForm(row?: MemberTask) {
  editId.value = row?.id || ''
  form.name = row?.name || ''
  form.type = row?.type || 'profile'
  form.rewardPoints = row?.rewardPoints || 20
  form.description = row?.description || ''
  form.jumpUrl = row?.jumpUrl || ''
  form.dailyLimit = row?.dailyLimit ?? 1
  form.isActive = row?.isActive ?? true
  formVisible.value = true
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (editId.value) {
      await updateTask(editId.value, form)
      ElMessage.success('更新成功')
    } else {
      await createTask(form)
      ElMessage.success('创建成功')
    }
    formVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id: string) {
  await deleteTask(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>
