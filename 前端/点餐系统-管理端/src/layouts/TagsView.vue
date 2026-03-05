<template>
  <div class="tags-view-container">
    <el-scrollbar class="tags-scrollbar">
      <router-link
        v-for="tag in tagsStore.visitedViews"
        :key="tag.path"
        :to="tag.fullPath"
        class="tag-item"
        :class="{ active: isActive(tag) }"
      >
        {{ tag.title }}
        <el-icon v-if="!tag.affix" class="tag-close" @click.prevent.stop="closeTag(tag)">
          <Close />
        </el-icon>
      </router-link>
    </el-scrollbar>
  </div>
</template>

<script setup lang="ts">
import { watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useTagsViewStore, type TagView } from '@/stores/tagsView'

const route = useRoute()
const router = useRouter()
const tagsStore = useTagsViewStore()

function isActive(tag: TagView) {
  return tag.path === route.path
}

function closeTag(tag: TagView) {
  const index = tagsStore.visitedViews.indexOf(tag)
  tagsStore.removeView(tag.path)
  if (isActive(tag)) {
    const next = tagsStore.visitedViews[index] || tagsStore.visitedViews[index - 1]
    if (next) router.push(next.fullPath)
  }
}

watch(route, () => {
  tagsStore.addView(route)
}, { immediate: true })
</script>

<style lang="scss" scoped>
.tags-view-container {
  height: 34px;
  background: #fff;
  border-bottom: 1px solid #d8dce5;
  padding: 0 8px;
  display: flex;
  align-items: center;
}

.tags-scrollbar {
  white-space: nowrap;

  :deep(.el-scrollbar__view) {
    display: flex;
    align-items: center;
    gap: 4px;
  }
}

.tag-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 0 10px;
  height: 26px;
  line-height: 26px;
  font-size: 12px;
  color: #495060;
  background: #fff;
  border: 1px solid #d8dce5;
  border-radius: 3px;
  text-decoration: none;
  cursor: pointer;
  flex-shrink: 0;

  &.active {
    background: #409eff;
    color: #fff;
    border-color: #409eff;

    .tag-close {
      color: #fff;
    }
  }
}

.tag-close {
  font-size: 12px;
  border-radius: 50%;

  &:hover {
    background: rgba(0, 0, 0, 0.15);
    color: #fff;
  }
}
</style>
