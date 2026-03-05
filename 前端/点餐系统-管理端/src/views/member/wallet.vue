<template>
  <div class="page-container">
    <div class="table-card">
      <div class="table-header">
        <span class="title">储值规则设置</span>
        <div>
          <span style="color: #909399; font-size: 13px; margin-right: 16px">对应用户端「我的钱包」充值档位</span>
          <el-button type="primary" @click="openForm()">新增套餐</el-button>
        </div>
      </div>

      <el-row :gutter="16" style="margin-bottom: 20px">
        <el-col v-for="pkg in packages" :key="pkg.id" :span="6">
          <el-card shadow="hover" :body-style="{ padding: '20px' }" class="recharge-card">
            <div v-if="pkg.tag" class="pkg-tag">{{ pkg.tag }}</div>
            <div class="pkg-pay">¥{{ pkg.payAmount }}</div>
            <div class="pkg-actual">到账 ¥{{ pkg.actualAmount }}</div>
            <div class="pkg-gift" v-if="pkg.giftAmount > 0">赠送 ¥{{ pkg.giftAmount }}</div>
            <div class="pkg-actions">
              <el-button link type="primary" size="small" @click="openForm(pkg)">编辑</el-button>
              <el-switch :model-value="pkg.isActive" size="small" @change="(val: boolean) => handleToggle(pkg, val)" />
              <el-popconfirm title="确定删除？" @confirm="handleDelete(pkg.id)">
                <template #reference>
                  <el-button link type="danger" size="small">删除</el-button>
                </template>
              </el-popconfirm>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-table :data="packages" v-loading="loading" border>
        <el-table-column prop="payAmount" label="实付金额 (元)" width="140" />
        <el-table-column prop="actualAmount" label="到账金额 (元)" width="140" />
        <el-table-column prop="giftAmount" label="赠送金额 (元)" width="140" />
        <el-table-column prop="tag" label="营销标签" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.tag" size="small" type="danger">{{ row.tag }}</el-tag>
          </template>
        </el-table-column>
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

    <!-- 弹窗 -->
    <el-dialog v-model="formVisible" :title="editId ? '编辑套餐' : '新增套餐'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="实付金额" prop="payAmount">
          <el-input-number v-model="form.payAmount" :min="0" :precision="0" style="width: 200px" />
          <span style="margin-left: 8px">元</span>
        </el-form-item>
        <el-form-item label="到账金额" prop="actualAmount">
          <el-input-number v-model="form.actualAmount" :min="0" :precision="0" style="width: 200px" />
          <span style="margin-left: 8px">元</span>
        </el-form-item>
        <el-form-item label="营销标签">
          <el-input v-model="form.tag" placeholder="如：热销、店长推荐" style="width: 200px" />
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
import {
  getRechargePackages,
  createRechargePackage,
  updateRechargePackage,
  deleteRechargePackage,
  type RechargePackage,
} from '@/api/member'

const loading = ref(false)
const submitting = ref(false)
const packages = ref<RechargePackage[]>([])
const formVisible = ref(false)
const editId = ref('')
const formRef = ref<FormInstance>()

const form = reactive({
  payAmount: 100,
  actualAmount: 110,
  tag: '',
  sort: 0,
  isActive: true,
})

const rules: FormRules = {
  payAmount: [{ required: true, message: '请输入实付金额', trigger: 'blur' }],
  actualAmount: [{ required: true, message: '请输入到账金额', trigger: 'blur' }],
}

async function loadData() {
  loading.value = true
  try {
    packages.value = await getRechargePackages()
  } finally {
    loading.value = false
  }
}

function openForm(row?: RechargePackage) {
  editId.value = row?.id || ''
  form.payAmount = row?.payAmount || 100
  form.actualAmount = row?.actualAmount || 110
  form.tag = row?.tag || ''
  form.sort = row?.sort || 0
  form.isActive = row?.isActive ?? true
  formVisible.value = true
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const data = { ...form, giftAmount: form.actualAmount - form.payAmount }
    if (editId.value) {
      await updateRechargePackage(editId.value, data)
      ElMessage.success('更新成功')
    } else {
      await createRechargePackage(data)
      ElMessage.success('创建成功')
    }
    formVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleToggle(pkg: RechargePackage, val: boolean) {
  await updateRechargePackage(pkg.id, { isActive: val })
  ElMessage.success(val ? '已启用' : '已禁用')
  loadData()
}

async function handleDelete(id: string) {
  await deleteRechargePackage(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.recharge-card {
  position: relative;
  text-align: center;
  overflow: visible;
}

.pkg-tag {
  position: absolute;
  top: -8px;
  right: -8px;
  background: #f56c6c;
  color: #fff;
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 10px;
}

.pkg-pay {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
}

.pkg-actual {
  font-size: 14px;
  color: #e6a23c;
  margin: 4px 0;
}

.pkg-gift {
  font-size: 12px;
  color: #f56c6c;
}

.pkg-actions {
  margin-top: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}
</style>
