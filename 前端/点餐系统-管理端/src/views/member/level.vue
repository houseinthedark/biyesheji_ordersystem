<template>
  <div class="page-container">
    <div class="table-card">
      <div class="table-header">
        <span class="title">会员等级配置</span>
        <span style="color: #909399; font-size: 13px"
          >对应用户端「会员中心」头部卡片 & 进度条（已在系统设计阶段固定，当前仅支持查看）</span
        >
      </div>
      <el-table :data="levels" v-loading="loading">
        <el-table-column prop="level" label="等级" width="80" />
        <el-table-column prop="name" label="等级名称" width="150" />
        <el-table-column label="升级门槛 (成长值)" width="180">
          <template #default="{ row }">{{ row.requiredExp }} XP</template>
        </el-table-column>
        <el-table-column label="卡面背景" width="120">
          <template #default="{ row }">
            <el-image
              v-if="row.cardBgImage"
              :src="getAssetUrl(row.cardBgImage)"
              fit="cover"
              style="width: 80px; height: 48px; border-radius: 6px"
              :preview-src-list="[getAssetUrl(row.cardBgImage)]"
            />
            <span v-else style="color: #c0c4cc">未设置</span>
          </template>
        </el-table-column>
        <el-table-column label="关联权益" min-width="200">
          <template #default="{ row }">
            <el-tag v-for="p in row.privileges" :key="p" size="small" style="margin: 2px">{{ p }}</el-tag>
            <span v-if="!row.privileges?.length" style="color: #c0c4cc">无</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getLevelConfigs, type LevelConfig } from '@/api/member'
import { getAssetUrl } from '@/utils/assetUrl'

const loading = ref(false)
const levels = ref<LevelConfig[]>([])

async function loadData() {
  loading.value = true
  try {
    const levelsData = await getLevelConfigs()
    levels.value = levelsData
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>
