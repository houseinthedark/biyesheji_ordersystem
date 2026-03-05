<template>
  <div class="page-container">
    <div class="table-card">
      <div class="table-header">
        <span class="title">邀请裂变配置</span>
        <span style="color: #909399; font-size: 13px">对应用户端「活动中心」邀请好友</span>
      </div>

      <el-form label-width="130px" style="max-width: 600px; margin-top: 20px">
        <el-divider content-position="left">邀请人奖励</el-divider>
        <el-form-item label="奖励类型">
          <el-radio-group v-model="config.inviterRewardType">
            <el-radio value="points">积分</el-radio>
            <el-radio value="coupon">优惠券</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="config.inviterRewardType === 'points'" label="积分数量">
          <el-input-number v-model="config.inviterRewardValue" :min="0" />
          <span style="margin-left: 8px">积分</span>
        </el-form-item>
        <el-form-item v-else label="优惠券ID">
          <el-input v-model="config.inviterRewardCouponId" placeholder="关联优惠券ID" style="width: 280px" />
        </el-form-item>

        <el-divider content-position="left">受邀人奖励</el-divider>
        <el-form-item label="新人礼包">
          <div>
            <el-tag
              v-for="(id, i) in config.inviteeRewardCouponIds"
              :key="i"
              closable
              style="margin: 4px"
              @close="config.inviteeRewardCouponIds.splice(i, 1)"
            >优惠券: {{ id }}</el-tag>
          </div>
          <div style="margin-top: 8px; display: flex; gap: 8px">
            <el-input v-model="newCouponId" placeholder="优惠券ID" size="small" style="width: 200px" />
            <el-button size="small" @click="addCoupon">添加</el-button>
          </div>
          <div style="font-size: 12px; color: #909399; margin-top: 4px">受邀新用户注册后自动发放以上优惠券</div>
        </el-form-item>

        <el-divider />
        <el-form-item label="启用">
          <el-switch v-model="config.isActive" active-text="开启" inactive-text="关闭" />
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
import { getReferralConfig, updateReferralConfig, type ReferralConfig } from '@/api/marketing'

const saving = ref(false)
const newCouponId = ref('')

const config = reactive<ReferralConfig>({
  id: '',
  inviterRewardType: 'points',
  inviterRewardValue: 50,
  inviterRewardCouponId: '',
  inviteeRewardCouponIds: [],
  isActive: true,
})

function addCoupon() {
  const val = newCouponId.value.trim()
  if (val) {
    config.inviteeRewardCouponIds.push(val)
    newCouponId.value = ''
  }
}

async function loadConfig() {
  try {
    const data = await getReferralConfig()
    Object.assign(config, data)
  } catch {
    // 使用默认配置
  }
}

async function save() {
  saving.value = true
  try {
    await updateReferralConfig(config)
    ElMessage.success('保存成功')
  } finally {
    saving.value = false
  }
}

onMounted(loadConfig)
</script>
