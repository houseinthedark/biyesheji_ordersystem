<template>
  <view class="wallet-history-page">
    <view class="wallet-history__header">
      <text class="wallet-history__tip">交易记录</text>
    </view>
    <u-cell-group>
      <u-cell-item
        v-for="item in records"
        :key="item.id"
        :title="item.title"
        :label="item.time"
        :value="formatAmount(item)"
      ></u-cell-item>
    </u-cell-group>
    <view v-if="records.length === 0 && !loading" class="empty-tip">暂无记录</view>
  </view>
</template>

<script>
import { getWalletLogs } from '@/common/api.js';
export default {
  name: 'WalletHistory',
  data() {
    return {
      records: [],
      loading: false
    }
  },
  onLoad() {
    this.loadLogs();
  },
  onShow() {
    this.loadLogs();
  },
  methods: {
    async loadLogs() {
      this.loading = true;
      try {
        const res = await getWalletLogs({ page: 1, pageSize: 50 });
        const list = res && res.list ? res.list : [];
        this.records = list.map(i => ({
          id: i.id,
          type: i.type === 1 ? 'recharge' : i.type === 3 ? 'refund' : 'expense',
          title: i.reason || '余额变动',
          amount: Number(i.amount || 0),
          time: (i.createdAt || '').replace('T', ' ').slice(0, 16),
          status: 'success'
        }));
      } catch (e) {
        this.records = [];
      } finally {
        this.loading = false;
      }
    },
    formatAmount(item) {
      const sign = item.amount >= 0 ? '+' : '';
      const color = item.type === 'recharge' ? '#FF7043' : item.type === 'refund' ? '#4CAF50' : '#333333';
      return `<span style="color:${color}">${sign}${Number(item.amount).toFixed(2)}</span>`;
    }
  }
}
</script>

<style scoped lang="scss">
.wallet-history-page {
  min-height: 100vh;
  background-color: #f5f7fa;
  padding: 16rpx 30rpx 30rpx;
  box-sizing: border-box;
}

.wallet-history__header {
  margin-bottom: 10rpx;
}

.wallet-history__tip {
  font-size: 22rpx;
  color: #999999;
}

.empty-tip {
  text-align: center;
  padding: 80rpx;
  color: #999;
  font-size: 28rpx;
}
</style>

