<template>
  <div class="page-container">
    <div class="table-card">
      <div class="table-header">
        <span class="title">幸运大转盘配置</span>
        <span style="color: #909399; font-size: 13px">对应用户端「活动中心」转盘抽奖</span>
      </div>

      <el-form label-width="120px" style="max-width: 750px; margin-top: 20px">
        <!-- 奖品配置 -->
        <el-form-item label="奖品配置">
          <el-table :data="config.sectors" border size="small" style="width: 100%">
            <el-table-column label="扇区" width="60" align="center">
              <template #default="{ $index }">{{ $index + 1 }}</template>
            </el-table-column>
            <el-table-column label="奖品名称" width="140">
              <template #default="{ row }">
                <el-input v-model="row.name" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="类型" width="130">
              <template #default="{ row }">
                <el-select v-model="row.type" size="small">
                  <el-option value="points" label="积分" />
                  <el-option value="coupon" label="优惠券" />
                  <el-option value="nothing" label="谢谢惠顾" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="奖品值" width="120">
              <template #default="{ row }">
                <el-input-number
                  v-if="row.type === 'points'"
                  v-model="row.value"
                  :min="0"
                  size="small"
                  style="width: 100px"
                />
                <el-input
                  v-else-if="row.type === 'coupon'"
                  v-model="row.couponId"
                  placeholder="优惠券ID"
                  size="small"
                />
                <span v-else style="color: #909399">—</span>
              </template>
            </el-table-column>
            <el-table-column label="概率(%)" width="110">
              <template #default="{ row }">
                <el-input-number v-model="row.probability" :min="0" :max="100" size="small" style="width: 90px" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="70">
              <template #default="{ $index }">
                <el-button link type="danger" size="small" @click="config.sectors.splice($index, 1)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div style="margin-top: 8px; display: flex; justify-content: space-between; align-items: center">
            <el-button size="small" @click="addSector">+ 添加扇区</el-button>
            <span :style="{ color: totalProb === 100 ? '#67c23a' : '#f56c6c' }">
              概率合计: {{ totalProb }}%{{ totalProb !== 100 ? ' (需为100%)' : '' }}
            </span>
          </div>
        </el-form-item>

        <!-- 消耗规则 -->
        <el-form-item label="免费次数">
          <el-input-number v-model="config.freeSpins" :min="0" />
          <span style="margin-left: 8px">次/天</span>
        </el-form-item>
        <el-form-item label="之后每次消耗">
          <el-input-number v-model="config.costPerSpin" :min="0" />
          <span style="margin-left: 8px">积分</span>
        </el-form-item>

        <!-- 跑马灯 -->
        <el-form-item label="中奖跑马灯">
          <el-switch v-model="config.showFakeWinners" active-text="开启虚拟数据" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="saving" @click="save">保存配置</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getWheelConfig, updateWheelConfig, type WheelConfig, type WheelSector } from '@/api/marketing'

const saving = ref(false)

const config = reactive<WheelConfig>({
  id: '',
  sectors: [
    { name: '10积分', type: 'points', value: 10, probability: 50 },
    { name: '优惠券', type: 'coupon', value: 0, couponId: '', probability: 20 },
    { name: '谢谢惠顾', type: 'nothing', value: 0, probability: 30 },
  ],
  freeSpins: 1,
  costPerSpin: 50,
  showFakeWinners: true,
})

const totalProb = computed(() =>
  config.sectors.reduce((sum, s) => sum + (s.probability || 0), 0),
)

function addSector() {
  config.sectors.push({ name: '', type: 'points', value: 0, probability: 0 })
}

async function loadConfig() {
  try {
    const data = await getWheelConfig()
    Object.assign(config, data)
  } catch {
    // 使用默认配置
  }
}

async function save() {
  if (totalProb.value !== 100) {
    ElMessage.warning('概率合计必须为 100%')
    return
  }
  saving.value = true
  try {
    await updateWheelConfig(config)
    ElMessage.success('保存成功')
  } finally {
    saving.value = false
  }
}

onMounted(loadConfig)
</script>
