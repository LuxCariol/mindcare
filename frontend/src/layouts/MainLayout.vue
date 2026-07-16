<template>
  <el-container class="main-layout">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
      <div class="logo" @click="router.push('/dashboard')">
        <el-icon :size="28" color="#6C63FF"><MagicStick /></el-icon>
        <span v-show="!isCollapse" class="logo-text">MindCare</span>
      </div>
      <el-menu
        :default-active="route.path"
        :collapse="isCollapse"
        background-color="#1a1a2e"
        text-color="#a0a0b8"
        active-text-color="#6C63FF"
        router
      >
        <el-menu-item index="/dashboard">
          <el-icon><Odometer /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/chat">
          <el-icon><ChatLineSquare /></el-icon>
          <span>AI咨询</span>
        </el-menu-item>
        <el-menu-item index="/diary">
          <el-icon><EditPen /></el-icon>
          <span>心情日记</span>
        </el-menu-item>
        <el-menu-item index="/assessment">
          <el-icon><List /></el-icon>
          <span>心理测评</span>
        </el-menu-item>
        <el-menu-item index="/article">
          <el-icon><Reading /></el-icon>
          <span>心理知识</span>
        </el-menu-item>
        <el-menu-item index="/relaxation">
          <el-icon><CoffeeCup /></el-icon>
          <span>放松训练</span>
        </el-menu-item>
        <el-menu-item v-if="userStore.isAdmin" index="/admin">
          <el-icon><Setting /></el-icon>
          <span>管理中心</span>
        </el-menu-item>
        <el-menu-item index="/profile">
          <el-icon><User /></el-icon>
          <span>个人中心</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <span class="header-title">{{ currentTitle }}</span>
        </div>
        <div class="header-right">
          <el-badge :is-dot="hasUnread" class="notification-badge">
            <el-icon class="notification-btn" :size="20" @click="router.push('/notification')">
              <Bell />
            </el-icon>
          </el-badge>
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userStore.userInfo?.avatar">
                {{ userStore.nickname?.charAt(0) }}
              </el-avatar>
              <span class="username">{{ userStore.nickname }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { notificationApi } from '@/api'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)
const hasUnread = ref(false)

let pollingTimer = null

const currentTitle = computed(() => route.meta?.title || '')

const fetchUnreadCount = async () => {
  try {
    const res = await notificationApi.getUnreadCount()
    hasUnread.value = (res.data || res.count || 0) > 0
  } catch {
    hasUnread.value = false
  }
}

onMounted(() => {
  fetchUnreadCount()
  pollingTimer = setInterval(fetchUnreadCount, 30000)
})

onBeforeUnmount(() => {
  if (pollingTimer) {
    clearInterval(pollingTimer)
  }
})

const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}
</script>

<style lang="scss" scoped>
.main-layout {
  height: 100vh;
}
.sidebar {
  background: #1a1a2e;
  transition: width 0.3s;
  overflow: hidden;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  cursor: pointer;
  border-bottom: 1px solid rgba(255,255,255,0.05);
  .logo-text {
    color: #fff;
    font-size: 20px;
    font-weight: 700;
    background: linear-gradient(135deg, #6C63FF, #8B85FF);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
  }
}
.header {
  background: #fff;
  border-bottom: 1px solid #eee;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 60px;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
  .collapse-btn {
    font-size: 20px;
    cursor: pointer;
    color: #606266;
  }
  .header-title {
    font-size: 16px;
    font-weight: 500;
  }
}
.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
  .notification-badge {
    display: flex;
    align-items: center;
  }
  .notification-btn {
    cursor: pointer;
    color: #606266;
    &:hover {
      color: #6C63FF;
    }
  }
  .user-info {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
    .username {
      font-size: 14px;
      color: #303133;
    }
  }
}
.main-content {
  background: #f5f7fa;
  padding: 24px;
  overflow-y: auto;
}
</style>
