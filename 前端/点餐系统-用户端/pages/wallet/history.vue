<template>
  <view class="wallet-history-page">
    <view class="wallet-history__header">
      <text class="wallet-history__tip">交易记录</text>
    </view>
    <view v-if="records.length > 0" class="history-list">
      <view v-for="item in records" :key="item.id" class="history-item">
        <view class="history-item__left">
          <text class="history-item__title">{{ item.title }}</text>
          <text class="history-item__time">{{ item.time }}</text>
        </view>
        <text :class="'history-item__amount ' + item.amountClass">
          {{ formatAmount(item) }}
        </text>
      </view>
    </view>
    <view v-if="loading" class="loading-tip">正在加载交易明细...</view>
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
    /** 下拉刷新：重新拉取交易明细并渲染 */
    loadData() {
      return this.loadLogs();
    },
    sanitizeText(raw) {
      const s = raw == null ? '' : String(raw);
      return s
        .replace(/<[^>]*>/g, '')
        .replace(/style\s*=\s*['"][^'"]*['"]>?/gi, '')
        .replace(/[<>]/g, '')
        .trim();
    },
    parseAmount(raw) {
      if (typeof raw === 'number') return raw;
      const s = this.sanitizeText(raw);
      const m = s.match(/-?\d+(?:\.\d+)?/);
      return m ? Number(m[0]) : 0;
    },
    resolveListPayload(res) {
      if (Array.isArray(res)) return res;
      if (res && Array.isArray(res.list)) return res.list;
      if (res && res.list && Array.isArray(res.list.records)) return res.list.records;
      if (res && Array.isArray(res.records)) return res.records;
      if (res && res.data && Array.isArray(res.data.list)) return res.data.list;
      if (res && res.data && res.data.list && Array.isArray(res.data.list.records)) return res.data.list.records;
      if (res && res.data && Array.isArray(res.data.records)) return res.data.records;
      return [];
    },
    mergeWithLocalLogs(serverList) {
      const local = uni.getStorageSync('walletLocalLogs')
      const localList = Array.isArray(local) ? local : []
      const merged = [...(Array.isArray(serverList) ? serverList : []), ...localList]
      const seen = new Set()
      return merged.filter((item, idx) => {
        const one = item || {}
        const key = [
          one.id != null ? String(one.id) : '',
          this.sanitizeText(one.reason || one.title || ''),
          this.parseAmount(one.amount),
          this.sanitizeText(one.createdAt || one.createTime || one.time || '')
        ].join('|') || `idx-${idx}`
        if (seen.has(key)) return false
        seen.add(key)
        return true
      })
    },
    async loadLogs() {
      this.loading = true;
      try {
        const res = await getWalletLogs({ page: 1, pageSize: 50 });
        const list = this.mergeWithLocalLogs(this.resolveListPayload(res));
        const safeList = (Array.isArray(list) ? list : []).filter(Boolean);
        this.records = safeList.map((i, index) => {
          const item = i || {};
          const rawType = Number(item.type);
          const type = rawType === 1 ? 'recharge' : rawType === 3 ? 'refund' : 'expense';
          const createdAt = item.createdAt || item.createTime || item.time || item.created_at || '';
          return {
            id: item.id != null ? item.id : `row-${index}`,
            type,
            title: this.sanitizeText(item.reason || item.title || item.remark) || '余额变动',
            amount: this.parseAmount(item.amount),
            time: this.sanitizeText(createdAt).replace('T', ' ').slice(0, 16),
            status: 'success',
            amountClass: type === 'recharge' ? 'amount--recharge' : type === 'refund' ? 'amount--refund' : 'amount--expense'
          };
        });
      } catch (e) {
        this.records = [];
        uni.showToast({ title: '交易明细加载失败', icon: 'none' });
      } finally {
        this.loading = false;
      }
    },
    formatAmount(item) {
      const sign = item.amount >= 0 ? '+' : '';
      return `${sign}${Number(item.amount).toFixed(2)}`;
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

.history-list {
  background-color: #ffffff;
  border-radius: 12rpx;
  overflow: hidden;
}

.history-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 20rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.history-item:last-child {
  border-bottom: none;
}

.history-item__left {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.history-item__title {
  font-size: 30rpx;
  color: #333333;
  margin-bottom: 8rpx;
}

.history-item__time {
  font-size: 24rpx;
  color: #999999;
}

.history-item__amount {
  font-size: 30rpx;
  margin-left: 16rpx;
  font-weight: 600;
}

.amount--recharge {
  color: #FF7043;
}

.amount--refund {
  color: #4CAF50;
}

.amount--expense {
  color: #333333;
}

.loading-tip {
  text-align: center;
  padding: 80rpx;
  color: #999;
  font-size: 26rpx;
}

.empty-tip {
  text-align: center;
  padding: 80rpx;
  color: #999;
  font-size: 28rpx;
}
</style>

