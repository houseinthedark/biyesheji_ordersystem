<template>
  <view class="rate-page">
    <view class="rate-card">
      <view class="rate-mascot">
        <u-icon :name="mascotIcon" :color="mascotColor" size="80"></u-icon>
        <view class="rate-mascot__text">{{ mascotText }}</view>
      </view>

      <view class="rate-section">
        <view class="rate-section__title">本次用餐整体感觉如何？</view>
        <view class="rate-stars">
          <view
            v-for="(item, index) in 5"
            :key="index"
            class="rate-star"
            @tap="setScore(index + 1)"
          >
            <u-icon
              :name="index < score ? 'star-fill' : 'star'"
              :color="index < score ? '#FFC107' : '#E0E0E0'"
              size="48"
            ></u-icon>
          </view>
        </view>
      </view>

      <view v-if="score >= 4" class="rate-section">
        <view class="rate-section__title">觉得我们哪里做得好？（可多选）</view>
        <view class="rate-tags">
          <view
            v-for="item in tagOptions"
            :key="item"
            class="rate-tag"
            :class="{ 'rate-tag--active': selectedTags.includes(item) }"
            @tap="toggleTag(item)"
          >
            {{ item }}
          </view>
        </view>
      </view>
    </view>

    <view class="rate-footer">
      <u-button
        type="primary"
        shape="circle"
        :loading="submitting"
        :disabled="submitting"
        @click="handleSubmit"
      >
        {{ submitting ? '提交中...' : '提交评价' }}
      </u-button>
    </view>

    <u-modal
      v-model="showHighScoreModal"
      title="感谢你的好评！"
      :show-cancel-button="true"
      cancel-text="知道了"
      confirm-text="分享给好友"
      @confirm="enableShareHint"
    >
      <view class="rate-modal__content">
        <view>感谢你的喜爱，分享给好友可得「好评专属福利」～</view>
      </view>
    </u-modal>

    <u-modal
      v-model="showLowScoreModal"
      title="很抱歉没做好"
      :show-cancel-button="true"
      cancel-text="下次再说"
      confirm-text="去反馈"
      @confirm="goFeedback"
    >
      <view class="rate-modal__content">
        <view>能告诉我们哪里需要改进吗？你的建议对我们非常重要。</view>
      </view>
    </u-modal>

    <view v-if="showShareButton" class="rate-share-hint">
      <view class="rate-share-hint__text">已经为你准备好分享按钮，邀请好友一起来吃~</view>
      <button open-type="share" class="rate-share-hint__button">
        <u-icon name="share" color="#ffffff" size="28"></u-icon>
        <text class="rate-share-hint__button-text">分享给好友</text>
      </button>
    </view>
  </view>
</template>

<script>
import { submitReview } from '@/common/api.js'

export default {
  name: 'RatePage',
  data() {
    return {
      orderId: '', // 订单ID（从订单详情页传入）
      score: 0,
      tagOptions: ['味道赞', '送餐快', '包装好', '性价比高', '服务热情'],
      selectedTags: [],
      showHighScoreModal: false,
      showLowScoreModal: false,
      showShareButton: false,
      submitting: false
    }
  },
  onLoad(options) {
    // 接收订单ID参数（如果有）
    if (options.orderId) {
      this.orderId = options.orderId;
    }
  },
  computed: {
    mascotIcon() {
      if (this.score <= 1) return 'cry'
      if (this.score === 2) return 'tired'
      if (this.score === 3) return 'smile'
      return 'laugh'
    },
    mascotColor() {
      if (this.score <= 2) return '#90A4AE'
      if (this.score === 3) return '#FFB74D'
      return '#FF7043'
    },
    mascotText() {
      if (this.score <= 1) return '好失望...'
      if (this.score === 2) return '一般般'
      if (this.score === 3) return '还可以'
      if (this.score === 4) return '挺满意！'
      if (this.score === 5) return '太棒了！'
      return '给个评分吧～'
    }
  },
  methods: {
    setScore(value) {
      this.score = value
    },
    toggleTag(tag) {
      const index = this.selectedTags.indexOf(tag)
      if (index > -1) {
        this.selectedTags.splice(index, 1)
      } else {
        this.selectedTags.push(tag)
      }
    },
    async handleSubmit() {
      if (this.submitting) return
      if (!this.score) {
        uni.showToast({
          title: '请先选择评分',
          icon: 'none'
        })
        return
      }

      this.submitting = true
      try {
        if (this.orderId) {
          const selectedTags = [...this.selectedTags]
          await submitReview(this.orderId, {
            rating: this.score,
            tags: selectedTags,
            content: selectedTags.join('、') || (this.score >= 4 ? '好评' : '待改进'),
            images: []
          })
        }

        if (this.score >= 4) {
          this.showHighScoreModal = true
        } else {
          this.showLowScoreModal = true
        }
      } catch (e) {
        uni.showToast({
          title: e.message || '提交失败，请稍后重试',
          icon: 'none'
        })
      } finally {
        this.submitting = false
      }
    },
    goFeedback() {
      uni.navigateTo({
        url: '/pages/my/feedback'
      })
    },
    enableShareHint() {
      this.showShareButton = true
    }
  },
  onShareAppMessage() {
    return {
      title: '我在七云菜馆吃得很开心，推荐给你！',
      path: '/pages/index/index'
    }
  }
}
</script>

<style scoped lang="scss">
.rate-page {
  min-height: 100vh;
  background-color: #f5f7fa;
  padding: 24rpx 24rpx 180rpx;
  box-sizing: border-box;
}

.rate-card {
  background-color: #ffffff;
  border-radius: 20rpx;
  padding: 30rpx 24rpx 20rpx;
  box-shadow: 0 8rpx 20rpx rgba(0, 0, 0, 0.03);
}

.rate-mascot {
  align-items: center;
  justify-content: center;
  display: flex;
  flex-direction: column;
  margin-bottom: 24rpx;

  &__text {
    margin-top: 8rpx;
    font-size: 26rpx;
    color: #555555;
  }
}

.rate-section {
  margin-top: 10rpx;

  &__title {
    font-size: 28rpx;
    font-weight: 600;
    color: #333333;
    margin-bottom: 18rpx;
    text-align: center;
  }
}

.rate-stars {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12rpx;
}

.rate-star {
  cursor: pointer;
}

.rate-tags {
  flex-wrap: wrap;
  justify-content: center;
  display: flex;
}

.rate-tag {
  padding: 8rpx 18rpx;
  border-radius: 999rpx;
  border: 1rpx solid #e0e0e0;
  font-size: 24rpx;
  color: #666666;
  margin: 0 8rpx 10rpx;
}

.rate-tag--active {
  background-color: #e3f2fd;
  border-color: #1976d2;
  color: #1976d2;
}

.rate-footer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 16rpx 30rpx 32rpx;
  background: linear-gradient(180deg, rgba(245, 247, 250, 0), #f5f7fa);
}

.rate-modal__content {
  padding: 10rpx 0 0;
  font-size: 24rpx;
  color: #555555;
}

.rate-share-hint {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 160rpx;
  padding: 0 30rpx;
  box-sizing: border-box;

  &__text {
    font-size: 22rpx;
    color: #666666;
    margin-bottom: 8rpx;
    text-align: center;
  }

  &__button {
    height: 80rpx;
    border-radius: 999rpx;
    background: linear-gradient(135deg, #ff7043, #ff5252);
    align-items: center;
    justify-content: center;
    display: flex;
  }

  &__button-text {
    margin-left: 8rpx;
    font-size: 26rpx;
    color: #ffffff;
  }
}
</style>

