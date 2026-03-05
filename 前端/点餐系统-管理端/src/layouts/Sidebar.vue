<template>
  <el-aside :width="appStore.sidebarCollapsed ? '64px' : '220px'" class="sidebar-container">
    <div class="logo-wrap">
      <img src="/vite.svg" alt="logo" class="logo" />
      <span v-show="!appStore.sidebarCollapsed" class="logo-title">餐饮管理后台</span>
    </div>
    <el-scrollbar>
      <el-menu
        :default-active="activeMenu"
        :collapse="appStore.sidebarCollapsed"
        :collapse-transition="false"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
        router
      >
        <template v-for="route in menuRoutes" :key="route.path">
          <!-- single child -->
          <template v-if="route.children && route.children.length === 1">
            <el-menu-item :index="route.children[0].path ? (route.path + '/' + route.children[0].path).replace('//', '/') : route.path">
              <el-icon><component :is="route.meta?.icon || route.children[0].meta?.icon || 'Menu'" /></el-icon>
              <template #title>{{ route.children[0].meta?.title }}</template>
            </el-menu-item>
          </template>
          <!-- multiple children -->
          <template v-else-if="route.children && route.children.length > 1">
            <el-sub-menu :index="route.path">
              <template #title>
                <el-icon><component :is="route.meta?.icon || 'Menu'" /></el-icon>
                <span>{{ route.meta?.title }}</span>
              </template>
              <el-menu-item
                v-for="child in route.children"
                :key="child.path"
                :index="(route.path + '/' + child.path).replace('//', '/')"
              >
                {{ child.meta?.title }}
              </el-menu-item>
            </el-sub-menu>
          </template>
        </template>
      </el-menu>
    </el-scrollbar>
  </el-aside>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import routes from '@/router/routes'

const route = useRoute()
const appStore = useAppStore()

const menuRoutes = computed(() =>
  routes.filter((r) => !r.meta?.hidden && r.children),
)

const activeMenu = computed(() => route.path)
</script>

<style lang="scss" scoped>
.sidebar-container {
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 1001;
  overflow: hidden;
  background: #304156;
  transition: width 0.3s;

  :deep(.el-menu) {
    border-right: none;
  }
}

.logo-wrap {
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  background: #2b3649;

  .logo {
    width: 28px;
    height: 28px;
  }

  .logo-title {
    color: #fff;
    font-size: 16px;
    font-weight: 600;
    white-space: nowrap;
  }
}
</style>
