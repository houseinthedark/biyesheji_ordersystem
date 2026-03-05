<template>
  <el-container class="layout-container">
    <Sidebar />
    <el-container class="main-container" :class="{ 'is-collapsed': appStore.sidebarCollapsed }">
      <el-header class="layout-header" :height="`${50}px`">
        <Navbar />
      </el-header>
      <TagsView />
      <AppMain />
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import Sidebar from './Sidebar.vue'
import Navbar from './Navbar.vue'
import TagsView from './TagsView.vue'
import AppMain from './AppMain.vue'
import { useAppStore } from '@/stores/app'

const appStore = useAppStore()
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
}

.main-container {
  margin-left: $sidebar-width;
  transition: margin-left 0.3s;
  flex-direction: column;

  &.is-collapsed {
    margin-left: $sidebar-collapsed-width;
  }
}

.layout-header {
  padding: 0;
  border-bottom: 1px solid #eee;
  background: #fff;
}
</style>
