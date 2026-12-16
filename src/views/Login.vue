<template>
  <div class="login-container">
    <!-- 装饰背景元素 -->
    <div class="bg-orb orb-1"></div>
    <div class="bg-orb orb-2"></div>
    <div class="bg-orb orb-3"></div>
    
    <div class="login-card-wrapper">
      <div class="login-card">
        <!-- 装饰线条 -->
        <div class="accent-line"></div>
        
        <div class="card-header">
          <div class="logo-area">
            <div class="logo-icon">
              <svg width="32" height="32" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M12 2L2 7L12 12L22 7L12 2Z" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M2 17L12 22L22 17" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M2 12L12 17L22 12" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </div>
            <h2>足球竞技平台</h2>
          </div>
          <p class="subtitle">欢迎回来，请登录您的账户</p>
        </div>

        <el-form :model="form" ref="formRef" class="login-form">
          <el-form-item>
            <el-input 
              v-model="form.email" 
              placeholder="电子邮箱" 
              prefix-icon="Message" 
              size="large"
              class="custom-input"
            />
          </el-form-item>
          
          <el-form-item>
            <el-input 
              v-model="form.password" 
              type="password" 
              placeholder="密码" 
              prefix-icon="Lock" 
              size="large"
              class="custom-input"
              show-password
            />
          </el-form-item>
          
          <el-form-item>
            <el-button 
              type="primary" 
              @click="handleLogin" 
              :loading="loading" 
              size="large" 
              class="login-btn"
            >
              {{ loading ? '登录中...' : '登录' }}
            </el-button>
          </el-form-item>
          
          <div class="form-footer">
            <el-link type="info" @click="goRegister" class="register-link">还没有账号？ 立即注册</el-link>
          </div>
        </el-form>
        
        <!-- 底部装饰文字 -->
        <div class="card-footer">
          <span>⚽ 享受每一场比赛</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

const form = reactive({
    email: '',
    password: ''
})

const handleLogin = async () => {
    if (!form.email || !form.password) {
        ElMessage.warning('请填写邮箱和密码')
        return
    }
    
    loading.value = true
    const result = await userStore.login(form)
    loading.value = false
    
    if (result.success) {
        ElMessage.success(result.msg)
        router.push('/')
    } else {
        ElMessage.error(result.msg)
    }
}

const goRegister = () => {
    router.push('/register')
}
</script>

<style scoped>
.login-container {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: #0a0c10;
  overflow: hidden;
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
}

/* 动态背景光晕 */
.bg-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.5;
  pointer-events: none;
}

.orb-1 {
  width: 500px;
  height: 500px;
  background: #3b82f6;
  top: -200px;
  left: -200px;
}

.orb-2 {
  width: 600px;
  height: 600px;
  background: #8b5cf6;
  bottom: -250px;
  right: -200px;
}

.orb-3 {
  width: 400px;
  height: 400px;
  background: #10b981;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  opacity: 0.15;
  filter: blur(100px);
}

/* 卡片容器 */
.login-card-wrapper {
  width: 100%;
  max-width: 460px;
  padding: 20px;
  z-index: 2;
}

.login-card {
  position: relative;
  background: rgba(18, 22, 28, 0.85);
  backdrop-filter: blur(12px);
  border-radius: 32px;
  padding: 40px 32px 32px;
  box-shadow: 0 25px 45px rgba(0, 0, 0, 0.3), 0 0 0 1px rgba(255, 255, 255, 0.05);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.login-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 30px 55px rgba(0, 0, 0, 0.4), 0 0 0 1px rgba(255, 255, 255, 0.08);
}

/* 装饰性强调线条 */
.accent-line {
  position: absolute;
  top: 0;
  left: 32px;
  right: 32px;
  height: 3px;
  background: linear-gradient(90deg, #3b82f6, #8b5cf6, #3b82f6);
  border-radius: 3px;
}

/* 头部区域 */
.card-header {
  text-align: center;
  margin-bottom: 36px;
}

.logo-area {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 12px;
}

.logo-icon {
  color: #3b82f6;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(59, 130, 246, 0.15);
  padding: 10px;
  border-radius: 20px;
  transition: all 0.2s ease;
}

.login-card:hover .logo-icon {
  background: rgba(59, 130, 246, 0.25);
}

h2 {
  font-size: 1.8rem;
  font-weight: 600;
  margin: 0;
  background: linear-gradient(135deg, #ffffff, #94a3b8);
  background-clip: text;
  -webkit-background-clip: text;
  color: transparent;
  letter-spacing: -0.3px;
}

.subtitle {
  color: #94a3b8;
  font-size: 0.9rem;
  margin: 0;
  font-weight: 450;
}

/* 表单样式 */
.login-form {
  margin-top: 8px;
}

:deep(.custom-input .el-input__wrapper) {
  background: rgba(30, 35, 41, 0.8);
  border-radius: 16px;
  box-shadow: none;
  border: 1px solid rgba(255, 255, 255, 0.08);
  transition: all 0.2s ease;
}

:deep(.custom-input .el-input__wrapper:hover) {
  border-color: rgba(59, 130, 246, 0.5);
  background: rgba(30, 35, 41, 0.95);
}

:deep(.custom-input .el-input__wrapper.is-focus) {
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.2);
}

:deep(.custom-input .el-input__inner) {
  color: #e2e8f0;
  font-size: 0.95rem;
}

:deep(.custom-input .el-input__prefix) {
  color: #64748b;
}

/* 登录按钮 */
.login-btn {
  width: 100%;
  background: linear-gradient(105deg, #3b82f6, #2563eb);
  border: none;
  border-radius: 16px;
  height: 48px;
  font-weight: 600;
  font-size: 1rem;
  letter-spacing: 0.5px;
  margin-top: 8px;
  transition: all 0.25s ease;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(59, 130, 246, 0.4);
  background: linear-gradient(105deg, #2563eb, #1d4ed8);
}

.login-btn:active {
  transform: translateY(1px);
}

/* 底部链接区域 */
.form-footer {
  text-align: center;
  margin-top: 20px;
}

.register-link {
  font-size: 0.9rem;
  color: #94a3b8 !important;
  transition: color 0.2s ease;
  text-decoration: none;
}

.register-link:hover {
  color: #3b82f6 !important;
}

/* 卡片底部装饰 */
.card-footer {
  margin-top: 32px;
  text-align: center;
  font-size: 0.75rem;
  color: #475569;
  letter-spacing: 0.3px;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
  padding-top: 20px;
}

/* 调整表单项间距 */
:deep(.el-form-item) {
  margin-bottom: 24px;
}

/* 响应式调整 */
@media (max-width: 520px) {
  .login-card-wrapper {
    padding: 16px;
  }
  
  .login-card {
    padding: 32px 24px 28px;
  }
  
  h2 {
    font-size: 1.5rem;
  }
}
</style>
