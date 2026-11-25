<template>
  <div class="layout-container">
    <!-- 侧边栏 -->
    <div class="sidebar" :style="{ width: isCollapse ? '64px' : '220px' }">
      <div class="logo-container">
        <span v-if="!isCollapse">车辆管理信息系统</span>
        <span v-else>车</span>
      </div>
      <el-menu
        :default-active="currentPath"
        :collapse="isCollapse"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <template v-for="menu in sideMenus" :key="menu.id">
          <!-- 没有子菜单的一级菜单 -->
          <el-menu-item v-if="!menu.children || menu.children.length === 0" :index="menu.path">
            <el-icon><component :is="getIcon(menu.icon)" /></el-icon>
            <template #title>{{ menu.menuName }}</template>
          </el-menu-item>
          <!-- 有子菜单的目录 -->
          <el-sub-menu v-else :index="'sub-' + menu.id">
            <template #title>
              <el-icon><component :is="getIcon(menu.icon)" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </template>
            <template v-for="child in menu.children" :key="child.id">
              <el-menu-item v-if="child.visible === 1" :index="child.path">
                {{ child.menuName }}
              </el-menu-item>
            </template>
          </el-sub-menu>
        </template>
      </el-menu>
    </div>

    <!-- 右侧主区域 -->
    <div class="main-content">
      <!-- 头部 -->
      <div class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse" :size="20" style="cursor:pointer">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/" style="margin-left: 16px">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="$route.meta.title && $route.path !== '/dashboard'">{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <div class="avatar-container">
              <el-avatar :size="36" :src="avatarUrl">
                <el-icon><UserFilled /></el-icon>
              </el-avatar>
              <span class="user-name">{{ userStore.userInfo.realName || userStore.userInfo.username || '用户' }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <!-- 内容区 -->
      <div class="content-wrapper">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { ElMessageBox } from 'element-plus'
import {
  Odometer, Van, User, Document, SetUp, Setting, Fold, Expand, UserFilled,
  WarningFilled, Warning, Calendar, DataAnalysis, Bell, Lock, Menu as MenuIcon,
  Collection, Tickets, Avatar, Checked, Umbrella, House, DocumentChecked
} from '@element-plus/icons-vue'

const iconMap = {
  Odometer, Van, User, Document, SetUp, Setting, UserFilled,
  WarningFilled, Warning, Calendar, DataAnalysis, Bell, Lock, Menu: MenuIcon,
  Collection, Tickets, Avatar, Checked, Umbrella, House, DocumentChecked
}

function getIcon(name) {
  return iconMap[name] || Document
}

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const isCollapse = ref(false)

const currentPath = computed(() => route.path)

const avatarUrl = computed(() => {
  const avatar = userStore.userInfo.avatar
  if (avatar) {
    if (avatar.startsWith('/')) {
      return '/api' + avatar
    }
    return avatar
  }
  return ''
})

const sideMenus = computed(() => {
  const menus = userStore.menus
  if (!menus || menus.length === 0) return []
  return menus.filter(m => m.visible === 1 && m.menuType !== 'F')
})

onMounted(async () => {
  if (userStore.token && (!userStore.menus || userStore.menus.length === 0)) {
    await userStore.getUserMenus()
  }
})

function handleCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
    }).catch(() => {})
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
  display: flex;
}
.sidebar {
  background-color: #304156;
  transition: width 0.3s;
  overflow-x: hidden;
  overflow-y: auto;
}
.logo-container {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #263445;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  white-space: nowrap;
  overflow: hidden;
}
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background-color: #f0f2f5;
}
.header {
  height: 60px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}
.header-left {
  display: flex;
  align-items: center;
}
.header-right {
  display: flex;
  align-items: center;
}
.avatar-container {
  display: flex;
  align-items: center;
  cursor: pointer;
}
.user-name {
  margin-left: 8px;
  font-size: 14px;
  color: #606266;
}
.content-wrapper {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
}
.el-menu {
  border-right: none;
}
</style>
