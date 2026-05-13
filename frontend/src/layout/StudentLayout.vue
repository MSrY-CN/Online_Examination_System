<template>
  <el-container style="height: 100vh">
    <el-header style="background-color: #409EFF; display: flex; align-items: center; padding: 0 20px">
      <h2 class="logo-text" @click="$router.push('/student/home')">在线考试系统</h2>
      <el-menu
        :default-active="activeMenu"
        mode="horizontal"
        background-color="#409EFF"
        text-color="#fff"
        active-text-color="#ffd04b"
        router
        style="flex: 1; border-bottom: none; margin-left: 40px"
      >
        <el-menu-item index="/student/home">我的考试</el-menu-item>
        <el-menu-item index="/student/score">我的成绩</el-menu-item>
      </el-menu>
      <el-dropdown>
        <span class="user-dropdown">
          <el-icon><UserFilled /></el-icon>
          {{ userStore.userInfo.realName || userStore.userInfo.username || '学生' }}
          <el-icon><ArrowDown /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </el-header>
    <el-main style="background-color: #f0f2f5; padding: 20px">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'

const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const handleLogout = () => {
  userStore.logoutAction()
}
</script>

<style scoped>
.logo-text {
  color: #fff;
  font-size: 20px;
  cursor: pointer;
  margin: 0;
}
.user-dropdown {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  color: #fff;
  font-size: 14px;
}
</style>