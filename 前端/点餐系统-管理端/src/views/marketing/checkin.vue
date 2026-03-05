<template>
  <div class="page-container">
    <div class="table-card">
      <div class="table-header">
        <span class="title">签到配置</span>
        <span style="color: #909399; font-size: 13px">对应用户端「活动中心」每日签到</span>
      </div>

      <el-form ref="formRef" :model="config" label-width="120px" style="max-width: 700px; margin-top: 20px">
        <el-form-item label="签到周期">
          <el-radio-group v-model="config.cycleType">
            <el-radio value="weekly">7天循环</el-radio>
            <el-radio value="monthly">30天不循环</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="奖励规则">
          <el-table :data="config.rules" border size="small" style="width: 100%">
            <el-table-column label="天数" width="80" align="center">
              <template #default="{ row }">第{{ row.day }}天</template>
            </el-table-column>
            <el-table-column label="奖励积分" width="150">
              <template #default="{ row }">
                <el-input-number v-model="row.rewardPoints" :min="0" size="small" style="width: 120px" />
              </template>
            </el-table-column>
            <el-table-column label="额外奖励优惠券">
              <template #default="{ row }">
                <el-input v-model="row.rewardCouponId" placeholder="优惠券ID（可选）" size="small" />
              </template>
            </el-table-column>
          </el-table>
          <el-button size="small" style="margin-top: 8px" @click="addRule">+ 添加一天</el-button>
        </el-form-item>

        <el-form-item label="允许补签">
          <el-switch v-model="config.allowMakeup" />
        </el-form-item>
        <el-form-item v-if="config.allowMakeup" label="补签消耗积分">
          <el-input-number v-model="config.makeupCost" :min="0" />
          <span style="margin-left: 8px">积分/次</span>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="saving" @click="save">保存配置</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getCheckinConfig, updateCheckinConfig, type CheckinConfig } from '@/api/marketing'

const saving = ref(false)

const config = reactive<CheckinConfig>({
  id: '',
  cycleType: 'weekly',
  rules: [
    { day: 1, rewardPoints: 5 },
    { day: 2, rewardPoints: 5 },
    { day: 3, rewardPoints: 5 },
    { day: 4, rewardPoints: 5 },
    { day: 5, rewardPoints: 5 },
    { day: 6, rewardPoints: 5 },
    { day: 7, rewardPoints: 50, rewardCouponId: '' },
  ],
  allowMakeup: true,
  makeupCost: 20,
})

function addRule() {
  const nextDay = config.rules.length + 1
  config.rules.push({ day: nextDay, rewardPoints: 5 })
}

async function loadConfig() {
  try {
    const data = await getCheckinConfig()
    Object.assign(config, data)
  } catch {
    // 使用默认配置
  }
}

async function save() {
  saving.value = true
  try {
    await updateCheckinConfig(config)
    ElMessage.success('保存成功')
  } finally {
    saving.value = false
  }
}

onMounted(loadConfig)
</script>
