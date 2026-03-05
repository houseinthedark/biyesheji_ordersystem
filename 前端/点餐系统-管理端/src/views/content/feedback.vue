<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-form inline>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 120px">
            <el-option value="pending" label="待处理" />
            <el-option value="replied" label="已回复" />
            <el-option value="resolved" label="已处理" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="query.type" placeholder="全部" clearable style="width: 120px">
            <el-option value="food" label="菜品问题" />
            <el-option value="delivery" label="配送问题" />
            <el-option value="bug" label="系统Bug" />
            <el-option value="feature" label="功能建议" />
            <el-option value="other" label="其他" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <div class="table-header">
        <span class="title">意见反馈</span>
        <span style="color: #909399; font-size: 13px">对应用户端「意见反馈」提交的内容</span>
      </div>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="用户" width="140">
          <template #default="{ row }">
            <div>{{ row.userName }}</div>
            <div style="font-size: 12px; color: #909399">{{ row.userPhone }}</div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="80">
          <template #default="{ row }">
            <el-tag size="small">{{ feedbackTypeMap[row.type] || row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="反馈内容" min-width="250" show-overflow-tooltip />
        <el-table-column label="图片" width="120">
          <template #default="{ row }">
            <el-image
              v-for="img in row.images?.slice(0, 3)"
              :key="img"
              :src="getAssetUrl(img)"
              :preview-src-list="(row.images || []).map((i: string) => getAssetUrl(i))"
              fit="cover"
              style="width: 36px; height: 36px; margin-right: 4px; border-radius: 4px"
            />
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="statusTypeMap[row.status]" size="small">
              {{ statusLabelMap[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时间" width="170">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openReply(row)">回复</el-button>
            <el-button
              v-if="row.status !== 'resolved'"
              link type="success"
              @click="handleReward(row)"
            >采纳并奖励</el-button>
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

    <!-- 回复弹窗 -->
    <el-dialog v-model="replyVisible" title="回复反馈" width="480px">
      <div style="margin-bottom: 12px; color: #606266">
        <strong>{{ replyTarget?.userName }}</strong> 的反馈：{{ replyTarget?.content }}
      </div>
      <el-input v-model="replyContent" type="textarea" :rows="4" placeholder="请输入回复内容" />
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" :loading="replying" @click="submitReply">提交回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFeedbacks, replyFeedback, rewardFeedback, type Feedback } from '@/api/content'
import { formatDate } from '@/utils/format'
import { getAssetUrl } from '@/utils/assetUrl'

const feedbackTypeMap: Record<string, string> = {
  food: '菜品问题',
  delivery: '配送问题',
  bug: '系统Bug',
  feature: '功能建议',
  other: '其他',
}

const statusLabelMap: Record<string, string> = {
  pending: '待处理',
  replied: '已回复',
  resolved: '已处理',
}

const statusTypeMap: Record<string, any> = {
  pending: 'warning',
  replied: '',
  resolved: 'success',
}

const loading = ref(false)
const replying = ref(false)
const tableData = ref<Feedback[]>([])
const total = ref(0)
const replyVisible = ref(false)
const replyTarget = ref<Feedback | null>(null)
const replyContent = ref('')

const query = reactive({
  page: 1,
  pageSize: 10,
  status: '',
  type: '',
})

function search() {
  query.page = 1
  loadData()
}

async function loadData() {
  loading.value = true
  try {
    const res = await getFeedbacks(query)
    tableData.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function openReply(row: Feedback) {
  replyTarget.value = row
  replyContent.value = row.reply || ''
  replyVisible.value = true
}

async function submitReply() {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  replying.value = true
  try {
    await replyFeedback(replyTarget.value!.id, replyContent.value)
    ElMessage.success('回复成功')
    replyVisible.value = false
    loadData()
  } finally {
    replying.value = false
  }
}

async function handleReward(row: Feedback) {
  await ElMessageBox.confirm(
    '采纳该反馈并奖励用户 100 积分？',
    '采纳并奖励',
    { type: 'success' },
  )
  await rewardFeedback(row.id, 100)
  ElMessage.success('已采纳并奖励 100 积分')
  loadData()
}

onMounted(loadData)
</script>
