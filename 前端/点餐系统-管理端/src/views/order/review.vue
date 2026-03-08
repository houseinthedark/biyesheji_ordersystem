<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-form inline>
        <el-form-item label="评分">
          <el-select v-model="query.rating" placeholder="全部评分" clearable style="width: 120px">
            <el-option :value="5" label="5星" />
            <el-option :value="4" label="4星" />
            <el-option :value="3" label="3星" />
            <el-option :value="2" label="2星" />
            <el-option :value="1" label="1星" />
          </el-select>
        </el-form-item>
        <el-form-item label="精选">
          <el-select v-model="query.isFeatured" placeholder="全部" clearable style="width: 120px">
            <el-option :value="true" label="已精选" />
            <el-option :value="false" label="未精选" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <el-table :data="tableData" v-loading="loading">
        <el-table-column label="用户" width="160">
          <template #default="{ row }">
            <div style="display: flex; align-items: center; gap: 8px">
              <el-avatar :size="32" :src="getAssetUrl(row.userAvatar)" />
              <span>{{ row.userName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="评分" width="140">
          <template #default="{ row }">
            <el-rate :model-value="row.rating" disabled />
          </template>
        </el-table-column>
        <el-table-column label="标签" width="200">
          <template #default="{ row }">
            <el-tag v-for="tag in (row.tags || [])" :key="tag" size="small" style="margin: 2px">{{ tag }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="250" show-overflow-tooltip />
        <el-table-column label="图片" width="120">
          <template #default="{ row }">
            <el-image
              v-for="img in (row.images || []).slice(0, 3)"
              :key="img"
              :src="getAssetUrl(img)"
              :preview-src-list="(row.images || []).map((i: string) => getAssetUrl(i))"
              fit="cover"
              style="width: 36px; height: 36px; margin-right: 4px; border-radius: 4px"
            />
          </template>
        </el-table-column>
        <el-table-column label="精选" width="80" align="center">
          <template #default="{ row }">
            <el-switch
              :model-value="row.isFeatured"
              @change="(val: boolean) => handleToggleFeatured(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="回复" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.reply" type="success" size="small">已回复</el-tag>
            <el-tag v-else type="info" size="small">未回复</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时间" width="170">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openReply(row)">
              {{ row.reply ? '修改回复' : '回复' }}
            </el-button>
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
    <el-dialog v-model="replyVisible" title="回复评价" width="480px">
      <el-input v-model="replyContent" type="textarea" :rows="4" placeholder="请输入回复内容" />
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitReply">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getReviews, replyReview, toggleFeatured, type Review } from '@/api/order'
import { formatDate } from '@/utils/format'
import { getAssetUrl } from '@/utils/assetUrl'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<Review[]>([])
const total = ref(0)
const replyVisible = ref(false)
const replyContent = ref('')
const currentReview = ref<Review | null>(null)

const query = reactive({
  page: 1,
  pageSize: 10,
  rating: undefined as number | undefined,
  isFeatured: undefined as boolean | undefined,
})

function search() {
  query.page = 1
  loadData()
}

async function loadData() {
  loading.value = true
  try {
    const res = await getReviews(query)
    tableData.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function openReply(row: Review) {
  currentReview.value = row
  replyContent.value = row.reply || ''
  replyVisible.value = true
}

async function submitReply() {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  submitting.value = true
  try {
    await replyReview(currentReview.value!.id, replyContent.value)
    ElMessage.success('回复成功')
    replyVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleToggleFeatured(row: Review, val: boolean) {
  await toggleFeatured(row.id, val)
  ElMessage.success(val ? '已设为精选' : '已取消精选')
  loadData()
}

onMounted(loadData)
</script>
