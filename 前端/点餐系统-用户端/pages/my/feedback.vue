<template>
  <view class="feedback-page">
    <view class="feedback-card">
      <view class="feedback-section">
        <view class="feedback-section__title">反馈类型</view>
        <view class="feedback-tags">
          <view
            v-for="item in typeOptions"
            :key="item.value"
            class="feedback-tag"
            :class="{ 'feedback-tag--active': form.type === item.value }"
            @click="selectType(item.value)"
          >
            {{ item.label }}
          </view>
        </view>
      </view>

      <view class="feedback-section">
        <view class="feedback-section__title">问题描述</view>
        <view class="feedback-textarea-wrap">
          <textarea
            class="feedback-textarea"
            :maxlength="maxContentLength"
            :placeholder="placeholder"
            :value="form.content"
            @input="onContentInput"
          />
          <view class="feedback-textarea__counter">
            {{ contentLength }}/{{ maxContentLength }}
          </view>
        </view>
      </view>

      <view class="feedback-section">
        <view class="feedback-section__title">上传截图（选填）</view>
        <view class="feedback-section__desc">
          提供截图或照片能帮助我们更快定位问题，最多可上传 {{ maxImages }} 张。
        </view>
        <view class="feedback-images">
          <view
            v-for="(img, index) in form.images"
            :key="img"
            class="feedback-images__item"
          >
            <image
              class="feedback-images__img"
              :src="img"
              mode="aspectFill"
            />
            <view
              class="feedback-images__remove"
              @click="removeImage(index)"
            >
              ×
            </view>
          </view>
          <view
            v-if="form.images.length < maxImages"
            class="feedback-images__item feedback-images__item--add"
            @click="chooseImages"
          >
            <u-icon name="plus" color="#CCCCCC" size="40"></u-icon>
            <text class="feedback-images__add-text">添加图片</text>
          </view>
        </view>
      </view>

      <view class="feedback-section">
        <view class="feedback-section__title">联系方式</view>
        <view class="feedback-section__desc">便于我们与您取得联系（手机号）</view>
        <view class="feedback-input-wrap">
          <input
            class="feedback-input"
            type="number"
            maxlength="11"
            placeholder="请输入手机号"
            :value="form.contact"
            @input="onContactInput"
          />
        </view>
      </view>
    </view>

    <view class="feedback-footer">
      <view class="feedback-footer__tip">
        有效反馈经采纳将获得
        <text class="feedback-footer__tip-strong"> 50-100 积分 </text>
        奖励
      </view>
      <u-button
        type="primary"
        shape="circle"
        :loading="submitting"
        @click="submit"
      >
        提交反馈
      </u-button>
    </view>
  </view>
</template>

<script>
export default {
  name: 'FeedbackPage',
  data() {
    return {
      typeOptions: [
        { label: '菜品问题', value: 'food' },
        { label: '配送问题', value: 'delivery' },
        { label: '系统Bug', value: 'bug' },
        { label: '功能建议', value: 'feature' },
        { label: '其他', value: 'other' }
      ],
      form: {
        type: 'food',
        content: '',
        images: [],
        contact: ''
      },
      placeholder:
        '请详细描述您遇到的问题，我们会认真聆听...（最少10个字）',
      maxContentLength: 200,
      maxImages: 4,
      submitting: false
    }
  },
  computed: {
    contentLength() {
      return this.form.content.length
    }
  },
  onLoad() {
    const userInfo = uni.getStorageSync('userInfo') || {}
    const phone = userInfo.mobile || userInfo.phone || ''
    if (phone) {
      this.form.contact = phone
    }
  },
  methods: {
    selectType(value) {
      this.form.type = value
    },
    onContentInput(e) {
      this.form.content = e.detail.value || ''
    },
    onContactInput(e) {
      this.form.contact = e.detail.value || ''
    },
    chooseImages() {
      const remain = this.maxImages - this.form.images.length
      if (remain <= 0) return
      uni.chooseImage({
        count: remain,
        success: (res) => {
          const paths = res.tempFilePaths || []
          this.form.images = this.form.images.concat(paths)
        }
      })
    },
    removeImage(index) {
      this.form.images.splice(index, 1)
    },
    async submit() {
      if (this.form.content.trim().length < 10) {
        uni.showToast({ title: '请至少填写10个字的描述', icon: 'none' })
        return
      }
      this.submitting = true
      uni.showLoading({ title: '提交中...' })
      try {
        const submitFeedback = (await import('@/common/api.js')).submitFeedback
        const typeMap = { food: 1, delivery: 2, bug: 3, feature: 4, other: 5 }
        await submitFeedback({
          type: typeMap[this.form.type] || 5,
          content: this.form.content.trim(),
          images: this.form.images.length ? this.form.images.join(',') : undefined,
          contact: this.form.contact.trim() || undefined
        })
        uni.hideLoading()
        uni.showToast({ title: '反馈已收到，积分审核后发放', icon: 'none' })
        uni.switchTab({ url: '/pages/index/index' })
      } catch (e) {
        uni.hideLoading()
        uni.showToast({ title: e.message || '提交失败', icon: 'none' })
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>

<style scoped lang="scss">
.feedback-page {
  min-height: 100vh;
  background-color: #f5f7fa;
  padding: 20rpx 24rpx 160rpx;
  box-sizing: border-box;
}

.feedback-card {
  background-color: #ffffff;
  border-radius: 20rpx;
  padding: 24rpx 24rpx 10rpx;
  box-shadow: 0 8rpx 20rpx rgba(0, 0, 0, 0.03);
}

.feedback-section {
  margin-bottom: 20rpx;

  &__title {
    font-size: 28rpx;
    font-weight: 600;
    color: #333333;
    margin-bottom: 10rpx;
  }

  &__desc {
    font-size: 22rpx;
    color: #999999;
    margin-bottom: 8rpx;
  }
}

.feedback-tags {
  display: flex;
  flex-wrap: wrap;
}

.feedback-tag {
  padding: 8rpx 18rpx;
  border-radius: 999rpx;
  border: 1rpx solid #e0e0e0;
  font-size: 24rpx;
  color: #666666;
  margin-right: 12rpx;
  margin-bottom: 10rpx;
}

.feedback-tag--active {
  background-color: #e3f2fd;
  border-color: #1976d2;
  color: #1976d2;
}

.feedback-textarea-wrap {
  position: relative;
  border-radius: 16rpx;
  background-color: #f5f7fa;
  padding: 16rpx 16rpx 40rpx;
}

.feedback-textarea {
  width: 100%;
  min-height: 180rpx;
  font-size: 26rpx;
  color: #333333;
}

.feedback-textarea__counter {
  position: absolute;
  right: 16rpx;
  bottom: 10rpx;
  font-size: 22rpx;
  color: #999999;
}

.feedback-images {
  margin-top: 8rpx;
  display: flex;
  flex-wrap: wrap;
}

.feedback-images__item {
  width: 150rpx;
  height: 150rpx;
  border-radius: 12rpx;
  background-color: #f5f7fa;
  margin-right: 12rpx;
  margin-bottom: 12rpx;
  position: relative;
  overflow: hidden;
  align-items: center;
  justify-content: center;
  display: flex;
}

.feedback-images__img {
  width: 100%;
  height: 100%;
}

.feedback-images__remove {
  position: absolute;
  top: 4rpx;
  right: 4rpx;
  width: 32rpx;
  height: 32rpx;
  border-radius: 50%;
  background-color: rgba(0, 0, 0, 0.45);
  color: #ffffff;
  font-size: 24rpx;
  text-align: center;
  line-height: 32rpx;
}

.feedback-images__item--add {
  flex-direction: column;
}

.feedback-images__add-text {
  font-size: 22rpx;
  color: #999999;
  margin-top: 4rpx;
}

.feedback-input-wrap {
  margin-top: 8rpx;
  border-radius: 14rpx;
  background-color: #f5f7fa;
  padding: 10rpx 16rpx;
}

.feedback-input {
  font-size: 26rpx;
}

.feedback-footer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 16rpx 30rpx 32rpx;
  background: linear-gradient(180deg, rgba(245, 247, 250, 0), #f5f7fa);
}

.feedback-footer__tip {
  font-size: 22rpx;
  color: #999999;
  margin-bottom: 10rpx;
}

.feedback-footer__tip-strong {
  color: #ee2f37;
  font-weight: 600;
}
</style>

