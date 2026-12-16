<template>
  <div class="register-container">
    <!-- 装饰背景元素 -->
    <div class="bg-orb orb-1"></div>
    <div class="bg-orb orb-2"></div>
    <div class="bg-orb orb-3"></div>
    
    <div class="register-card-wrapper">
      <div class="register-card">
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
            <h2>加入足球竞技</h2>
          </div>
          <p class="subtitle">创建新账户，开启您的足球之旅</p>
        </div>

        <el-form :model="form" ref="formRef" class="register-form">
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
              v-model="form.username" 
              placeholder="昵称" 
              prefix-icon="User" 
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
          
          <!-- 验证码输入框 -->
          <el-form-item>
            <div style="display: flex; gap: 10px; width: 100%;">
              <el-input 
                v-model="form.verifyCode" 
                placeholder="验证码" 
                prefix-icon="Key" 
                size="large"
                class="custom-input"
                style="flex: 1;"
              />
              <el-button 
                @click="sendCode" 
                :disabled="countdown > 0 || !form.email"
                size="large"
                style="width: 120px; background: #1e3a5f; color: #fff; border: none;"
              >
                {{ countdown > 0 ? `${countdown}秒` : '获取验证码' }}
              </el-button>
            </div>
          </el-form-item>
          
          <el-form-item>
            <el-button 
              type="primary" 
              @click="handleRegister" 
              :loading="loading" 
              size="large" 
              class="register-btn"
            >
              {{ loading ? '注册中...' : '创建账户' }}
            </el-button>
          </el-form-item>
          
          <div class="form-footer">
            <el-link type="info" @click="goLogin" class="login-link">已有账号？ 立即登录</el-link>
          </div>
        </el-form>
        
        <!-- 底部装饰文字 -->
        <div class="card-footer">
          <span>⚡ 注册即表示同意我们的服务条款</span>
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
const countdown = ref(0)

const form = reactive({
    email: '',
    username: '',
    password: '',
    verifyCode: ''
})

// 发送验证码
const sendCode = async () => {
    if (!form.email) {
        ElMessage.warning('请先填写邮箱')
        return
    }
    
    // 简单的邮箱格式验证
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
    if (!emailRegex.test(form.email)) {
        ElMessage.warning('请输入正确的邮箱格式')
        return
    }
    
    try {
        const result = await userStore.sendVerifyCode(form.email)
        if (result && result.code === 200) {
            ElMessage.success('验证码已发送')
            // 开始倒计时
            countdown.value = 60
            const timer = setInterval(() => {
                countdown.value--
                if (countdown.value <= 0) {
                    clearInterval(timer)
                }
            }, 1000)
        } else {
            ElMessage.error(result?.msg || '发送失败，请稍后重试')
        }
    } catch (error) {
        ElMessage.error('发送失败，请检查网络')
    }
}

// 注册
const handleRegister = async () => {
    // 表单验证
    if (!form.email) {
        ElMessage.warning('请填写邮箱')
        return
    }
    
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
    if (!emailRegex.test(form.email)) {
        ElMessage.warning('请输入正确的邮箱格式')
        return
    }
    
    if (!form.username) {
        ElMessage.warning('请填写昵称')
        return
    }
    
    if (form.username.length < 2 || form.username.length > 20) {
        ElMessage.warning('昵称长度应为2-20个字符')
        return
    }
    
    if (!form.password) {
        ElMessage.warning('请填写密码')
        return
    }
    
    if (form.password.length < 6) {
        ElMessage.warning('密码长度不能少于6位')
        return
    }
    
    if (!form.verifyCode) {
        ElMessage.warning('请输入验证码')
        return
    }
    
    loading.value = true
    try {
        const result = await userStore.register({
            email: form.email,
            username: form.username,
            password: form.password,
            verifyCode: form.verifyCode
        })
        
        if (result && result.code === 200) {
            ElMessage.success(result.msg || '注册成功，请登录')
            // 跳转到登录页
            setTimeout(() => {
                router.push('/login')
            }, 1000)
        } else {
            ElMessage.error(result?.msg || '注册失败，请稍后重试')
        }
    } catch (error) {
        ElMessage.error('注册失败，请检查网络')
    } finally {
        loading.value = false
    }
}

// 跳转登录
const goLogin = () => {
    router.push('/login')
}
</script>

<style scoped>
.register-container {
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
  background: #10b981;
  top: -200px;
  left: -200px;
}

.orb-2 {
  width: 600px;
  height: 600px;
  background: #3b82f6;
  bottom: -250px;
  right: -200px;
}

.orb-3 {
  width: 400px;
  height: 400px;
  background: #8b5cf6;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  opacity: 0.15;
  filter: blur(100px);
}

/* 卡片容器 */
.register-card-wrapper {
  width: 100%;
  max-width: 460px;
  padding: 20px;
  z-index: 2;
}

.register-card {
  position: relative;
  background: rgba(18, 22, 28, 0.85);
  backdrop-filter: blur(12px);
  border-radius: 32px;
  padding: 40px 32px 32px;
  box-shadow: 0 25px 45px rgba(0, 0, 0, 0.3), 0 0 0 1px rgba(255, 255, 255, 0.05);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.register-card:hover {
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
  background: linear-gradient(90deg, #10b981, #3b82f6, #10b981);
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
  color: #10b981;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(16, 185, 129, 0.15);
  padding: 10px;
  border-radius: 20px;
  transition: all 0.2s ease;
}

.register-card:hover .logo-icon {
  background: rgba(16, 185, 129, 0.25);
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
.register-form {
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
  border-color: rgba(16, 185, 129, 0.5);
  background: rgba(30, 35, 41, 0.95);
}

:deep(.custom-input .el-input__wrapper.is-focus) {
  border-color: #10b981;
  box-shadow: 0 0 0 3px rgba(16, 185, 129, 0.2);
}

:deep(.custom-input .el-input__inner) {
  color: #e2e8f0;
  font-size: 0.95rem;
}

:deep(.custom-input .el-input__prefix) {
  color: #64748b;
}

/* 注册按钮 */
.register-btn {
  width: 100%;
  background: linear-gradient(105deg, #10b981, #059669);
  border: none;
  border-radius: 16px;
  height: 48px;
  font-weight: 600;
  font-size: 1rem;
  letter-spacing: 0.5px;
  margin-top: 8px;
  transition: all 0.25s ease;
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.3);
}

.register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(16, 185, 129, 0.4);
  background: linear-gradient(105deg, #059669, #047857);
}

.register-btn:active {
  transform: translateY(1px);
}

/* 底部链接区域 */
.form-footer {
  text-align: center;
  margin-top: 20px;
}

.login-link {
  font-size: 0.9rem;
  color: #94a3b8 !important;
  transition: color 0.2s ease;
  text-decoration: none;
}

.login-link:hover {
  color: #10b981 !important;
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
  .register-card-wrapper {
    padding: 16px;
  }
  
  .register-card {
    padding: 32px 24px 28px;
  }
  
  h2 {
    font-size: 1.5rem;
  }
}
</style>
