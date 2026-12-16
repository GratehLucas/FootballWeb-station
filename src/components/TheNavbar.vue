<template>
  <nav class="navbar">
    <div class="navbar-container">
      <!-- Logo -->
      <div class="navbar-logo" @click="$router.push('/')">
        <el-icon :size="24" color="#ffd700"><football /></el-icon>
        <span class="logo-text">FOOTBALLER</span>
      </div>

      <!-- Desktop Menu -->
      <div class="navbar-menu" :class="{ active: isMenuOpen }">
        <!-- 主要导航菜单 -->
        <router-link to="/" class="nav-item" :class="{ active: $route.path === '/' }">首页</router-link>
        <router-link to="/forum" class="nav-item" :class="{ active: $route.path === '/forum' }">论坛</router-link>
        <router-link to="/matches" class="nav-item" :class="{ active: $route.path === '/matches' }">赛事</router-link>
        <router-link to="/ai" class="nav-item" :class="{ active: $route.path === '/ai' }">AI对话</router-link>
        <router-link to="/cards" class="nav-item" :class="{ active: $route.path === '/cards' }">卡册</router-link>
        <router-link to="/predict" class="nav-item" :class="{ active: $route.path === '/predict' }">预测</router-link>

        <!-- 用户区域（登录后显示） -->
        <div class="user-area" v-if="userStore.isLoggedIn()">
          <div class="user-avatar" @click="goToProfile">
            <img v-if="userStore.avatar && userStore.avatar !== ''" :src="'' + userStore.avatar"
              alt="头像" />
            <span v-else>{{ userStore.username?.charAt(0) || 'U' }}</span>
          </div>

          <!-- 用户名 -->
          <span class="user-name">
            {{ userStore.username }}
          </span>

          <!-- 下拉菜单图标 -->
          <el-dropdown trigger="click" @command="handleMenuCommand">
            <div class="user-dropdown-trigger">
              <el-icon :size="20">
                <ArrowDown />
              </el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon>
                    <User />
                  </el-icon>
                  <span>个人中心</span>
                </el-dropdown-item>
                <el-dropdown-item command="points">
                  <el-icon>
                    <Coin />
                  </el-icon>
                  <span>积分管理</span>
                </el-dropdown-item>
                <el-dropdown-item v-if="userStore.role === 'admin'" command="admin">
                  <el-icon>
                    <Setting />
                  </el-icon>
                  <span>后台管理</span>
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon>
                    <SwitchButton />
                  </el-icon>
                  <span>退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>

        <!-- 未登录显示登录按钮 -->
        <router-link to="/login" class="login-btn" v-else>登录/注册</router-link>
      </div>

      <!-- Mobile Menu Toggle -->
      <button class="mobile-menu-btn" @click="toggleMobileMenu">
        <span></span>
        <span></span>
        <span></span>
      </button>
    </div>

    <!-- Mobile Menu -->
    <div class="mobile-menu" v-show="isMenuOpen">
      <router-link to="/" class="mobile-nav-item" @click="closeMobileMenu">首页</router-link>
      <router-link to="/forum" class="mobile-nav-item" @click="closeMobileMenu">论坛</router-link>
      <router-link to="/matches" class="mobile-nav-item" @click="closeMobileMenu">赛事</router-link>
      <router-link to="/ai" class="mobile-nav-item" @click="closeMobileMenu">AI对话</router-link>
      <router-link to="/cards" class="mobile-nav-item" @click="closeMobileMenu">卡册</router-link>
      <router-link to="/predict" class="mobile-nav-item" @click="closeMobileMenu">预测</router-link>

      <div v-if="userStore.isLoggedIn()" class="mobile-user-section">
        <div class="mobile-user-info">
          <span class="mobile-username">{{ userStore.username }}</span>
        </div>
        <div class="mobile-menu-divider"></div>
        <div class="mobile-menu-item" @click="goToProfile">
          <el-icon>
            <User />
          </el-icon>
          <span>个人中心</span>
        </div>
        <div class="mobile-menu-item" @click="goToPoints">
          <el-icon>
            <Coin />
          </el-icon>
          <span>积分管理</span>
        </div>
        <div v-if="userStore.role === 'admin'" class="mobile-menu-item" @click="goToAdmin">
          <el-icon>
            <Setting />
          </el-icon>
          <span>后台管理</span>
        </div>
        <div class="mobile-menu-item logout" @click="handleLogout">
          <el-icon>
            <SwitchButton />
          </el-icon>
          <span>退出登录</span>
        </div>
      </div>
      <router-link to="/login" class="mobile-login-btn" v-else @click="closeMobileMenu">登录/注册</router-link>
    </div>
  </nav>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowDown, User, Coin, Setting, SwitchButton, Football } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const isMenuOpen = ref(false)

// 处理下拉菜单命令
const handleMenuCommand = (command: string) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'points':
      router.push('/points')
      break
    case 'admin':
      router.push('/admin')
      break
    case 'logout':
      handleLogout()
      break
  }
}

// 进入个人中心
const goToProfile = () => {
  router.push('/profile')
  closeMobileMenu()
}

// 进入积分管理
const goToPoints = () => {
  router.push('/points')
  closeMobileMenu()
}

// 进入后台管理
const goToAdmin = () => {
  router.push('/admin')
  closeMobileMenu()
}

// 退出登录
const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出登录')
  closeMobileMenu()
}

const toggleMobileMenu = () => {
  isMenuOpen.value = !isMenuOpen.value
}

const closeMobileMenu = () => {
  isMenuOpen.value = false
}

const handleClickOutside = (event: MouseEvent) => {
  const target = event.target as HTMLElement
  if (!target.closest('.user-dropdown-trigger') && !target.closest('.el-dropdown-menu')) {
    // element-plus 会自动处理
  }
}



onMounted(() => {
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<style scoped>
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  background: linear-gradient(135deg, #012049 10%, #000000 90%);
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.navbar-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 70px;
}

.navbar-logo {
  display: flex;
  align-items: center;
  color: #fff;
  font-size: 1.5rem;
  font-weight: bold;
  cursor: pointer;
}

.logo-icon {
  font-size: 1.8rem;
  margin-right: 8px;
}

.logo-text {
  background: linear-gradient(90deg, #ffd700, #ff8c00);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.navbar-menu {
  display: flex;
  align-items: center;
  gap: 16px;
}

.nav-item {
  color: #fff;
  text-decoration: none;
  padding: 8px 16px;
  border-radius: 20px;
  transition: all 0.3s ease;
  font-size: 0.95rem;
}

.nav-item:hover,
.nav-item.active {
  background: rgba(255, 255, 255, 0.2);
}

/* 用户区域 */
.user-area {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: 12px;
  padding-left: 12px;
  border-left: 1px solid rgba(255, 255, 255, 0.2);
}

.user-name {
  color: #ffd700;
  font-size: 0.95rem;
  font-weight: 500;
  padding: 6px 0;
}

.user-dropdown-trigger {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  cursor: pointer;
  background: rgba(255, 255, 255, 0.1);
  transition: all 0.2s;
  color: #fff;
}

.user-dropdown-trigger:hover {
  background: rgba(255, 255, 255, 0.2);
}

/* Element Plus Dropdown 样式 */
:deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 20px;
}

:deep(.el-dropdown-menu__item .el-icon) {
  font-size: 16px;
}

.login-btn {
  background: linear-gradient(90deg, #ff6b6b, #ee5a5a);
  color: #fff;
  border: none;
  padding: 8px 20px;
  border-radius: 20px;
  cursor: pointer;
  text-decoration: none;
  font-size: 0.9rem;
  transition: transform 0.3s ease;
  margin-left: 12px;
}

.login-btn:hover {
  transform: translateY(-2px);
}

/* 移动端样式 */
.mobile-menu-btn {
  display: none;
  flex-direction: column;
  gap: 5px;
  background: none;
  border: none;
  cursor: pointer;
  padding: 8px;
}

.mobile-menu-btn span {
  width: 25px;
  height: 3px;
  background: #fff;
  border-radius: 2px;
  transition: all 0.3s ease;
}

.mobile-menu {
  display: none;
  background: #012049;
  padding: 20px;
}

.mobile-nav-item {
  display: block;
  color: #fff;
  text-decoration: none;
  padding: 12px 16px;
  border-radius: 8px;
  margin-bottom: 8px;
  transition: background 0.3s ease;
}

.mobile-nav-item:hover {
  background: rgba(255, 255, 255, 0.1);
}

.mobile-user-section {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.mobile-user-info {
  padding: 12px 16px;
  background: rgba(255, 215, 0, 0.1);
  border-radius: 12px;
  margin-bottom: 12px;
}

.mobile-username {
  display: block;
  color: #ffd700;
  font-weight: 600;
}

.mobile-menu-divider {
  height: 1px;
  background: rgba(255, 255, 255, 0.1);
  margin: 12px 0;
}

.mobile-menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  color: #fff;
  cursor: pointer;
  border-radius: 8px;
  transition: background 0.2s;
}

.mobile-menu-item:hover {
  background: rgba(255, 255, 255, 0.1);
}

.mobile-menu-item.logout {
  color: #ff6b6b;
}

.mobile-login-btn {
  display: block;
  background: linear-gradient(90deg, #ff6b6b, #ee5a5a);
  color: #fff;
  text-decoration: none;
  padding: 12px 16px;
  border-radius: 20px;
  text-align: center;
  margin-top: 10px;
}

@media (max-width: 992px) {
  .navbar-menu {
    display: none;
  }

  .mobile-menu-btn {
    display: flex;
  }

  .mobile-menu {
    display: block;
  }
}

@media (max-width: 576px) {
  .navbar-container {
    padding: 0 15px;
  }

  .navbar-logo {
    font-size: 1.2rem;
  }

  .logo-icon {
    font-size: 1.5rem;
  }
}

.user-avatar {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #ffd700, #ff8c00);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  overflow: hidden;
  transition: transform 0.2s;
}

.user-avatar:hover {
  transform: scale(1.05);
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-avatar span {
  font-size: 1rem;
  font-weight: 600;
  color: #1a2a3a;
}
</style>
