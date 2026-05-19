<template>
  <div class="layout-container">
    <el-container>
      <el-aside width="220px" class="sidebar">
        <div class="sidebar-logo">
          <span class="logo-icon">📊</span>
          <span class="logo-text">QuantPro</span>
          <span class="logo-badge">ADMIN</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          :collapse="false"
          background-color="#0f1728"
          text-color="rgba(255,255,255,0.65)"
          active-text-color="#ffffff"
          router
          class="sidebar-menu"
        >
          <template v-for="route in menuRoutes" :key="route.path">
            <el-sub-menu v-if="route.children && route.children.length > 0" :index="route.path">
              <template #title>
                <el-icon><component :is="route.meta.icon" /></el-icon>
                <span>{{ route.meta.title }}</span>
              </template>
              <el-menu-item
                v-for="child in route.children"
                :key="child.path"
                :index="resolvePath(route.path, child.path)"
              >
                <el-icon><component :is="child.meta.icon" /></el-icon>
                <span>{{ child.meta.title }}</span>
              </el-menu-item>
            </el-sub-menu>
            <el-menu-item v-else-if="!route.hidden" :index="route.path">
              <el-icon><component :is="route.meta.icon" /></el-icon>
              <template #title>{{ route.meta.title }}</template>
            </el-menu-item>
          </template>
        </el-menu>
        <div class="sidebar-footer">
          <div class="admin-info">
            <div class="admin-avatar">A</div>
            <div>
              <div class="admin-name">超级管理员</div>
              <div class="admin-role">Super Admin</div>
            </div>
            <el-icon class="btn-logout" @click="handleLogout" title="退出登录"><SwitchButton /></el-icon>
          </div>
        </div>
      </el-aside>
      <el-container class="main-wrap">
        <el-header class="topbar">
          <div class="topbar-breadcrumb">
            <span>QuantPro 后台</span>
            <span class="sep">/</span>
            <span class="current">{{ currentPageTitle }}</span>
          </div>
          <div class="topbar-right">
            <el-tooltip content="通知">
              <el-icon class="topbar-icon" :size="18"><Bell /></el-icon>
            </el-tooltip>
            <el-tooltip content="刷新">
              <el-icon class="topbar-icon" :size="18" @click="handleRefresh"><Refresh /></el-icon>
            </el-tooltip>
            <el-tooltip content="全屏">
              <el-icon class="topbar-icon" :size="18" @click="toggleFullscreen"><FullScreen /></el-icon>
            </el-tooltip>
          </div>
        </el-header>
        <el-main class="page-content">
          <router-view v-slot="{ Component }">
            <transition name="fade" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Bell, Refresh, FullScreen, SwitchButton } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const menuRoutes = computed(() => {
  return router.options.routes.filter(r => !r.hidden && r.path !== '/login')
})

const activeMenu = computed(() => route.path)

const currentPageTitle = computed(() => route.meta?.title || '主控台')

const resolvePath = (parent, child) => {
  if (child.startsWith('/')) return child
  return `${parent}/${child}`.replace(/\/+/g, '/')
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  }).catch(() => {})
}

const handleRefresh = () => {
  window.location.reload()
}

const toggleFullscreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
  } else {
    document.exitFullscreen()
  }
}
</script>

<style scoped lang="scss">
.layout-container {
  height: 100%;
  width: 100%;
}

.sidebar {
  background: var(--sidebar-bg);
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
  overflow-y: auto;
}

.sidebar-logo {
  height: var(--header-h);
  display: flex;
  align-items: center;
  padding: 0 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.logo-icon {
  font-size: 22px;
  margin-right: 10px;
}

.logo-text {
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 1px;
}

.logo-badge {
  margin-left: auto;
  font-size: 10px;
  background: var(--primary);
  color: #fff;
  padding: 2px 6px;
  border-radius: 4px;
}

.sidebar-menu {
  flex: 1;
  border-right: none;
  :deep(.el-menu) {
    border-right: none;
  }
  :deep(.el-menu-item),
  :deep(.el-sub-menu__title) {
    height: 44px;
    line-height: 44px;
    padding: 0 20px !important;
  }
  :deep(.el-menu-item:hover),
  :deep(.el-sub-menu__title:hover) {
    background: var(--sidebar-hover) !important;
  }
  :deep(.el-menu-item.is-active) {
    background: rgba(24, 144, 255, 0.15) !important;
    border-left: 3px solid var(--primary);
    color: #fff !important;
  }
  :deep(.el-sub-menu .el-menu-item) {
    padding-left: 48px !important;
    background: rgba(0, 0, 0, 0.1);
  }
}

.sidebar-footer {
  padding: 16px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}

.admin-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.admin-avatar {
  width: 32px;
  height: 32px;
  background: var(--primary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 700;
  font-size: 14px;
}

.admin-name {
  color: rgba(255, 255, 255, 0.8);
  font-size: 13px;
}

.admin-role {
  color: rgba(255, 255, 255, 0.4);
  font-size: 11px;
}

.btn-logout {
  margin-left: auto;
  color: rgba(255, 255, 255, 0.4);
  cursor: pointer;
  font-size: 18px;
  transition: color 0.15s;
  &:hover {
    color: var(--danger);
  }
}

.main-wrap {
  margin-left: 220px;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.topbar {
  height: var(--header-h);
  background: var(--bg-card);
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  padding: 0 24px;
  position: sticky;
  top: 0;
  z-index: 50;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.topbar-breadcrumb {
  color: var(--text-secondary);
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.sep {
  color: var(--border);
}

.current {
  color: var(--text-primary);
  font-weight: 600;
}

.topbar-right {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 16px;
}

.topbar-icon {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: var(--text-secondary);
  transition: background 0.15s;
  &:hover {
    background: var(--bg-page);
  }
}

.page-content {
  flex: 1;
  padding: 20px;
  background: var(--bg-page);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 768px) {
  .sidebar {
    transform: translateX(-100%);
  }
  .main-wrap {
    margin-left: 0;
  }
}
</style>
