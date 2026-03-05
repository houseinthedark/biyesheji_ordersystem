<template>
  <el-upload
    action="#"
    :show-file-list="false"
    :before-upload="beforeUpload"
    accept="image/*"
  >
    <div v-if="modelValue" class="image-preview">
      <el-image :src="previewUrl" fit="cover" class="preview-img" />
      <div class="mask">
        <el-icon><Plus /></el-icon>
      </div>
    </div>
    <div v-else class="upload-placeholder">
      <el-icon><Plus /></el-icon>
      <span>上传图片</span>
    </div>
  </el-upload>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getAssetUrl } from '@/utils/assetUrl'

const props = defineProps<{
  modelValue: string
  maxSize?: number
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void
}>()

const previewUrl = computed(() => getAssetUrl(props.modelValue))

function fileToBase64(file: File): Promise<string> {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => resolve(String(reader.result || ''))
    reader.onerror = reject
    reader.readAsDataURL(file)
  })
}

async function beforeUpload(file: File) {
  const limit = props.maxSize || 2
  if (file.size / 1024 / 1024 > limit) {
    ElMessage.error(`图片大小不能超过 ${limit}MB`)
    return false
  }
  try {
    const base64 = await fileToBase64(file)
    if (!base64) {
      ElMessage.error('图片转换失败')
      return false
    }
    emit('update:modelValue', base64)
  } catch (e) {
    ElMessage.error('图片转换失败')
  }
  // 阻止 el-upload 发起网络请求，采用前端直接转 base64
  return false
}
</script>

<style scoped>
.image-preview {
  position: relative;
  width: 120px;
  height: 120px;
  border-radius: 6px;
  overflow: hidden;
}

.preview-img {
  width: 100%;
  height: 100%;
}

.mask {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
  color: #fff;
  font-size: 24px;
}

.image-preview:hover .mask {
  opacity: 1;
}

.upload-placeholder {
  width: 120px;
  height: 120px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #8c939d;
  gap: 4px;
  font-size: 13px;
  cursor: pointer;
  transition: border-color 0.3s;
}

.upload-placeholder:hover {
  border-color: #409eff;
  color: #409eff;
}
</style>
