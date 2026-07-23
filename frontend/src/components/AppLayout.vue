<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="logo">
        <div class="logo-icon">
          <el-icon :size="22"><Monitor /></el-icon>
        </div>
        <span class="logo-text">医疗评审工作台</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#001529"
        text-color="#ffffffb3"
        active-text-color="#ffffff"
        class="sidebar-menu"
      >
        <el-menu-item index="/">
          <el-icon><FolderOpened /></el-icon>
          <span>项目列表</span>
        </el-menu-item>
        <el-menu-item v-if="showBack" @click="router.back()">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回上级</span>
        </el-menu-item>
      </el-menu>
      <div class="sidebar-footer">
        <span>v1.0 · 原型</span>
      </div>
    </aside>
    <main class="main-area">
      <router-view />
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Monitor, FolderOpened, ArrowLeft } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => {
  if (route.path === '/') return '/'
  return ''
})

const showBack = computed(() => route.path !== '/')
</script>

<style>
/* Global reset */
* { margin: 0; padding: 0; box-sizing: border-box; }
body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif; }
#app { width: 100%; height: 100vh; }
</style>

<style scoped>
.app-shell {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  width: 220px;
  background: #001529;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.logo {
  padding: 20px 16px;
  display: flex;
  align-items: center;
  gap: 10px;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}
.logo-icon {
  width: 36px; height: 36px;
  background: #409eff;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}
.logo-text {
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  white-space: nowrap;
}

.sidebar-menu {
  flex: 1;
  border-right: none !important;
  padding-top: 8px;
}
.sidebar-menu .el-menu-item { font-size: 14px; }

.sidebar-footer {
  padding: 12px 20px;
  color: rgba(255,255,255,0.4);
  font-size: 11px;
  border-top: 1px solid rgba(255,255,255,0.08);
}

.main-area {
  flex: 1;
  overflow-y: auto;
  background: #f0f2f5;
}
</style>
