<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-form inline>
        <el-form-item label="搜索">
          <el-input v-model="query.keyword" placeholder="昵称/手机号" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="等级">
          <el-select v-model="query.level" placeholder="全部" clearable style="width: 120px">
            <el-option v-for="lv in levelOptions" :key="lv.level" :value="lv.level" :label="`Lv${lv.level} ${lv.name}`" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.isBanned" placeholder="全部" clearable style="width: 120px">
            <el-option :value="false" label="正常" />
            <el-option :value="true" label="已封禁" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="会员" min-width="180">
          <template #default="{ row }">
            <div style="display: flex; align-items: center; gap: 10px">
              <el-avatar :size="36" :src="getAssetUrl((row.avatar || row.avatarUrl) as string)">{{ row.nickname?.[0] }}</el-avatar>
              <div>
                <div style="font-weight: 500">{{ row.nickname }}</div>
                <div style="font-size: 12px; color: #909399">{{ row.phone }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="等级" width="120">
          <template #default="{ row }">
            <el-tag :type="row.level >= 3 ? 'danger' : row.level >= 2 ? 'warning' : 'info'" size="small">
              Lv{{ row.level }} {{ row.levelName || ['', '青铜', '黄金', '黑金'][row.level] || '' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="成长值" width="160">
          <template #default="{ row }">
            <el-progress
              :percentage="Math.min((row.currentExp / 1000) * 100, 100)"
              :stroke-width="6"
              :format="() => `${row.currentExp}`"
            />
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分" width="100" />
        <el-table-column label="余额" width="110">
          <template #default="{ row }">¥{{ row.balance.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isBanned ? 'danger' : 'success'" size="small">
              {{ row.isBanned ? '封禁' : '正常' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="170">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="primary" @click="openAdjust(row, 'points')">调积分</el-button>
            <el-button link type="primary" @click="openAdjust(row, 'balance')">调余额</el-button>
            <el-button
              link
              :type="row.isBanned ? 'success' : 'danger'"
              @click="handleToggleBan(row)"
            >{{ row.isBanned ? '解封' : '封禁' }}</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 编辑资料弹窗 -->
    <el-dialog v-model="editVisible" title="编辑会员资料" width="480px" @close="editFormRef?.resetFields()">
      <el-form v-if="editMember" ref="editFormRef" :model="editForm" label-width="90px">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" placeholder="昵称" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" placeholder="手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="性别">
          <el-select v-model="editForm.gender" placeholder="请选择" style="width: 100%">
            <el-option :value="0" label="未知" />
            <el-option :value="1" label="男" />
            <el-option :value="2" label="女" />
          </el-select>
        </el-form-item>
        <el-form-item label="生日">
          <el-date-picker
            v-model="editForm.birthday"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="会员等级">
          <el-select v-model="editForm.level" placeholder="请选择等级" style="width: 100%">
            <el-option
              v-for="lv in levelOptions"
              :key="lv.level"
              :value="lv.level"
              :label="`Lv${lv.level} ${lv.name}`"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="免密支付">
          <el-select v-model="editForm.noPasswordPay" placeholder="请选择" style="width: 100%">
            <el-option :value="0" label="未开通" />
            <el-option :value="1" label="已开启" />
          </el-select>
        </el-form-item>
        <el-form-item label="头像">
          <ImageUpload v-model="editForm.avatar" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 调账弹窗 -->
    <el-dialog v-model="adjustVisible" :title="adjustType === 'points' ? '调整积分' : '调整余额'" width="420px">
      <el-form label-width="80px">
        <el-form-item label="会员">{{ adjustMember?.nickname }}</el-form-item>
        <el-form-item :label="adjustType === 'points' ? '当前积分' : '当前余额'">
          {{ adjustType === 'points' ? adjustMember?.points : adjustMember?.balance?.toFixed(2) }}
        </el-form-item>
        <el-form-item :label="adjustType === 'points' ? '调整积分' : '调整金额'">
          <el-input-number v-model="adjustAmount" :step="adjustType === 'points' ? 10 : 1" style="width: 200px" />
          <div style="font-size: 12px; color: #909399; margin-top: 4px">正数为增加，负数为扣减</div>
        </el-form-item>
        <el-form-item label="原因">
          <el-input v-model="adjustReason" placeholder="请输入调整原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="adjustVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdjust">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMembers, adjustPoints, adjustBalance, toggleBan, updateMember, getLevelConfigs, type Member, type MemberQuery, type LevelConfig } from '@/api/member'
import { formatDate } from '@/utils/format'
import { getAssetUrl } from '@/utils/assetUrl'
import type { FormInstance } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'

const loading = ref(false)
const tableData = ref<Member[]>([])
const total = ref(0)
const adjustVisible = ref(false)
const adjustType = ref<'points' | 'balance'>('points')
const adjustMember = ref<Member | null>(null)
const adjustAmount = ref(0)
const adjustReason = ref('')
const editVisible = ref(false)
const editMember = ref<Member | null>(null)
const editFormRef = ref<FormInstance>()
const editForm = reactive<{ nickname: string; phone: string; gender: number; birthday: string; noPasswordPay: number; avatar: string; level: number }>({
  nickname: '',
  phone: '',
  gender: 0,
  birthday: '',
  noPasswordPay: 0,
  avatar: '',
  level: 1,
})
const levelOptions = ref<LevelConfig[]>([])

const query = reactive<MemberQuery>({
  page: 1,
  pageSize: 10,
  keyword: '',
  level: undefined,
  isBanned: undefined,
})

function search() {
  query.page = 1
  loadData()
}

async function loadData() {
  loading.value = true
  try {
    const res = await getMembers(query)
    tableData.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function openAdjust(member: Member, type: 'points' | 'balance') {
  adjustMember.value = member
  adjustType.value = type
  adjustAmount.value = 0
  adjustReason.value = ''
  adjustVisible.value = true
}

async function submitAdjust() {
  if (!adjustReason.value.trim()) {
    ElMessage.warning('请输入调整原因')
    return
  }
  const data = { amount: adjustAmount.value, reason: adjustReason.value }
  const id = String(adjustMember.value!.id)
  if (adjustType.value === 'points') {
    await adjustPoints(id, data)
  } else {
    await adjustBalance(id, data)
  }
  ElMessage.success('调整成功')
  adjustVisible.value = false
  loadData()
}

async function handleToggleBan(row: Member) {
  const action = row.isBanned ? '解封' : '封禁'
  await ElMessageBox.confirm(`确定${action}该会员？`, '提示', { type: 'warning' })
  await toggleBan(String(row.id), !row.isBanned)
  ElMessage.success(`已${action}`)
  loadData()
}

function openEdit(row: Member) {
  editMember.value = row
  editForm.nickname = row.nickname ?? ''
  editForm.phone = row.phone ?? ''
  editForm.gender = row.gender ?? 0
  editForm.birthday = row.birthday ?? ''
  editForm.noPasswordPay = row.noPasswordPay ?? 0
  editForm.avatar = row.avatar ?? (row as any).avatarUrl ?? ''
  editForm.level = row.level ?? 1
  editVisible.value = true
}

async function submitEdit() {
  if (!editMember.value) return
  await updateMember(editMember.value.id, {
    nickname: editForm.nickname,
    phone: editForm.phone,
    gender: editForm.gender,
    birthday: editForm.birthday || undefined,
    noPasswordPay: editForm.noPasswordPay,
    avatar: editForm.avatar || undefined,
    level: editForm.level,
  })
  ElMessage.success('保存成功')
  editVisible.value = false
  loadData()
}

async function loadLevelOptions() {
  if (levelOptions.value.length > 0) return
  try {
    const list = await getLevelConfigs()
    levelOptions.value = Array.isArray(list) ? list : []
  } catch {
    levelOptions.value = [
      { id: '1', level: 1, name: '青铜', requiredExp: 0, cardBgImage: '', privileges: [] },
      { id: '2', level: 2, name: '黄金', requiredExp: 100, cardBgImage: '', privileges: [] },
      { id: '3', level: 3, name: '黑金', requiredExp: 500, cardBgImage: '', privileges: [] },
    ]
  }
}

onMounted(() => {
  loadLevelOptions()
  loadData()
})
</script>
