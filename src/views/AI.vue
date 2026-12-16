<template>
  <div class="ai-page">
    <TheNavbar />

    <div class="ai-content">
      <div class="container">
        <!-- Header - 全新设计 -->
        <div class="page-header">
          <div class="header-glow"></div>
          <div class="header-badge">
            <span class="badge-dot"></span>
            <span>AI Powered</span>
          </div>
          <h1 class="page-title">
            <span class="title-gradient">足球AI</span>
            <span class="title-wave">⚽</span>
          </h1>
          <p class="page-subtitle">智能对话 · 即时问答 · 足球知识库</p>
        </div>

        <!-- AI Features - 卡片式设计 -->
        <div class="features-section">
          <div v-for="feature in features" :key="feature.id" class="feature-card"
            :class="{ active: activeFeature === feature.id }" @click="switchFeature(feature.id)">
            <div class="feature-glow"></div>
            <div class="feature-icon-wrapper">
              <span class="feature-icon">{{ feature.icon }}</span>
            </div>
            <div class="feature-info">
              <span class="feature-name">{{ feature.name }}</span>
              <span class="feature-desc">{{ feature.description }}</span>
            </div>
            <div class="feature-arrow" v-if="activeFeature === feature.id">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M5 12h14M12 5l7 7-7 7" />
              </svg>
            </div>
          </div>
        </div>

        <!-- Chat Area - 全新对话界面 -->
        <div class="chat-container">
          <div class="chat-header">
            <div class="ai-info">
              <div class="ai-avatar-wrapper">
                <div class="ai-pulse"></div>
                <span class="ai-avatar">{{ currentFeature?.icon || '⚽' }}</span>
              </div>
              <div class="ai-details">
                <span class="ai-name">{{ currentFeature?.name || '足球AI' }}</span>
                <span class="ai-status">
                  <span class="status-indicator online"></span>
                  在线
                </span>
              </div>
            </div>
            <el-button class="clear-btn" @click="clearChat" plain size="small">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M3 6h18M8 6v12a2 2 0 0 0 2 2h4a2 2 0 0 0 2-2V6" />
              </svg>
              清空对话
            </el-button>
          </div>

          <div class="chat-messages" ref="messagesContainer">
            <div v-if="messages.length === 0" class="chat-welcome">
              <div class="welcome-illustration">
                <span class="welcome-emoji">🤖</span>
                <div class="welcome-circle"></div>
              </div>
              <h3>开始对话</h3>
              <p>问我任何关于足球的问题，我会尽力解答</p>
            </div>
            <div v-for="msg in messages" :key="msg.id" class="message" :class="{ user: msg.isUser }">
              <div class="message-avatar">
                <span>{{ msg.isUser ? '👤' : currentFeature?.icon || '⚽' }}</span>
              </div>
              <div class="message-bubble">
                <div class="message-content">{{ msg.content }}</div>
                <span class="message-time">{{ msg.time }}</span>
              </div>
            </div>
          </div>

          <div class="chat-input-area">
            <div class="input-wrapper">
              <el-input v-model="inputMessage" :placeholder="currentFeature?.placeholder || '输入消息...'" size="large"
                @keyup.enter="sendMessage" clearable>
                <template #prefix>
                  <span class="input-prefix">💬</span>
                </template>
              </el-input>
              <el-button type="primary" class="send-btn" @click="sendMessage" :loading="sending"
                :disabled="!inputMessage.trim()">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M22 2L11 13M22 2l-7 20-4-9-9-4 20-7z" />
                </svg>
                发送
              </el-button>
            </div>
            <div class="suggestions" v-if="activeFeature === 'football'">
              <el-tag v-for="suggestion in suggestions" :key="suggestion" class="suggestion-tag"
                @click="inputMessage = suggestion; sendMessage()">
                {{ suggestion }}
              </el-tag>
            </div>
          </div>
        </div>

        <!-- Game Section - 游戏区域美化 -->
        <el-collapse-transition>
          <div class="game-section" v-if="activeFeature === 'game' && isPlaying && gameQuestion">
            <div class="game-card">
              <div class="game-header">
                <div class="game-title">
                  <span class="game-icon">🎮</span>
                  <h3>{{ gameQuestion.category }}</h3>
                </div>
                <el-progress type="circle"
                  :percentage="Math.round((currentQuestionIndex + 1) / footballQuestions.length * 100)" :width="60"
                  :stroke-width="6" color="linear-gradient(135deg, #667eea, #764ba2)" />
              </div>
              <div class="game-question">
                <p>{{ gameQuestion.question }}</p>
              </div>
              <div class="game-options">
                <button v-for="(option, index) in currentQuestionOptions" :key="index" class="option-btn" :class="{
                  selected: selectedAnswer === index,
                  correct: showResult && index === (gameQuestion as any).correctAnswer,
                  wrong: showResult && selectedAnswer === index && index !== (gameQuestion as any).correctAnswer
                }" @click="selectAnswer(Number(index))" :disabled="showResult">
                  <span class="option-letter">{{ ['A', 'B', 'C', 'D'][Number(index)] }}</span>
                  <span class="option-text">{{ option }}</span>
                </button>
              </div>
              <div class="game-feedback" v-if="showResult">
                <div class="feedback-content"
                  :class="{ correct: selectedAnswer === (gameQuestion as any)?.correctAnswer }">
                  <span class="feedback-icon">{{ selectedAnswer === (gameQuestion as any)?.correctAnswer ? '🎉' : '❌'
                  }}</span>
                  <p>{{ selectedAnswer === (gameQuestion as any)?.correctAnswer ? '回答正确！' : `正确答案是 ${['A', 'B', 'C',
                    'D'][(gameQuestion as any)?.correctAnswer]}` }}</p>
                </div>
                <el-button type="primary" class="next-btn" @click="nextQuestion" round>
                  {{ currentQuestionIndex + 1 >= footballQuestions.length ? '查看结果' : '下一题' }}
                </el-button>
              </div>
            </div>
          </div>
        </el-collapse-transition>

        <!-- 游戏结果弹窗 -->
        <el-dialog v-model="showGameResult" :title="gameResultTitle" width="400px" center class="game-result-dialog">
          <div class="game-result-content">
            <div class="result-score">
              <span class="score-number">{{ gameScore }}</span>
              <span class="score-label">分</span>
            </div>
            <div class="result-message">{{ gameResultMessage }}</div>
          </div>
          <template #footer>
            <el-button @click="closeGameResult" round>关闭</el-button>
            <el-button type="primary" @click="restartGame" round>重新开始</el-button>
          </template>
        </el-dialog>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, nextTick, onMounted } from 'vue'  // 添加 onMounted
import { ElMessage } from 'element-plus'
import TheNavbar from '@/components/TheNavbar.vue'
import { aiApi } from '@/api/ai'
import { quizApi } from '@/api/quiz'  // 新增导入

const messagesContainer = ref<HTMLElement | null>(null)
const activeFeature = ref('football')
const inputMessage = ref('')
const messages = ref<any[]>([])
const sending = ref(false)

// Game state
const isPlaying = ref(false)
const gameScore = ref(0)
const selectedAnswer = ref(-1)
const showResult = ref(false)
const currentQuestionIndex = ref(0)
const showGameResult = ref(false)
const gameResultTitle = ref('')
const gameResultMessage = ref('')

// 题目数据 - 从数据库获取
const footballQuestions = ref<any[]>([])  // 改为 ref
const questionsLoading = ref(false)

const features = [
  { id: 'football', name: '足球AI', icon: '⚽', description: '获取足球资讯和知识', placeholder: '问我关于足球的问题...' },
  { id: 'game', name: '知识问答', icon: '🎮', description: '足球知识挑战赛', placeholder: '开始游戏' }
]

const suggestions = [
  '梅西还是C罗更强？',
  '2026世界杯在哪举办？',
  '介绍一下姆巴佩',
  '欧冠冠军最多的球队'
]

const currentFeature = computed(() => {
  return features.find(f => f.id === activeFeature.value) || features[0]
})

// 游戏题目 - 从数据库获取
const gameQuestion = computed(() => {
  if (footballQuestions.value.length === 0) return null
  return footballQuestions.value[currentQuestionIndex.value]
})

// 加载题目
const loadQuestions = async () => {
  questionsLoading.value = true
  try {
    const res = await quizApi.getQuestions()
    if (res.data.code === 200) {
      footballQuestions.value = res.data.data || []
      if (footballQuestions.value.length === 0) {
        ElMessage.warning('暂无问答题目，请联系管理员添加')
      }
    }
  } catch (error) {
    console.error('加载题目失败:', error)
    ElMessage.error('加载题目失败')
  } finally {
    questionsLoading.value = false
  }
}

const switchFeature = async (featureId: string) => {
  activeFeature.value = featureId
  messages.value = []

  if (featureId === 'game') {
    if (footballQuestions.value.length === 0) {
      await loadQuestions()
    }
    if (footballQuestions.value.length > 0) {
      isPlaying.value = true
      startGame()
    } else {
      ElMessage.warning('暂无题目，请稍后再试')
      activeFeature.value = 'football'
      switchFeature('football')
    }
  } else {
    isPlaying.value = false
    messages.value.push({
      id: 1,
      content: '您好！我是足球AI助手，专注于足球领域。请问有什么可以帮助您的？',
      isUser: false,
      time: new Date().toLocaleTimeString()
    })
  }
}

const sendMessage = async () => {
  if (!inputMessage.value.trim()) return

  console.log('当前token:', localStorage.getItem('token'))
  sending.value = true

  const userMsg = {
    id: messages.value.length + 1,
    content: inputMessage.value,
    isUser: true,
    time: new Date().toLocaleTimeString()
  }
  messages.value.push(userMsg)
  const question = inputMessage.value
  inputMessage.value = ''

  await nextTick()
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }

  const tempMsgId = Date.now()
  messages.value.push({
    id: tempMsgId,
    content: '思考中...',
    isUser: false,
    time: new Date().toLocaleTimeString()
  })

  try {
    const res = await aiApi.chat(question)
    console.log('完整响应:', res)  // 添加这行调试
    console.log('res.data:', res.data)  // 添加这行调试
    if (res.data.code === 200) {
      const index = messages.value.findIndex(m => m.id === tempMsgId)
      if (index !== -1) {
        messages.value[index] = {
          id: tempMsgId,
          content: res.data.data,
          isUser: false,
          time: new Date().toLocaleTimeString()
        }
      }
    } else {
      const index = messages.value.findIndex(m => m.id === tempMsgId)
      if (index !== -1) {
        messages.value[index].content = '抱歉，AI服务暂时不可用，请稍后再试。'
      }
    }
  } catch (error) {
    const index = messages.value.findIndex(m => m.id === tempMsgId)
    if (index !== -1) {
      messages.value[index].content = '网络连接失败，请检查网络后重试。'
    }
  } finally {
    sending.value = false
  }

  await nextTick()
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

const clearChat = () => {
  messages.value = []
  if (activeFeature.value === 'football') {
    messages.value.push({
      id: 1,
      content: '您好！我是足球AI助手，专注于足球领域。请问有什么可以帮助您的？',
      isUser: false,
      time: new Date().toLocaleTimeString()
    })
  }
  ElMessage.success('对话已清空')
}

const startGame = () => {
  gameScore.value = 0
  currentQuestionIndex.value = 0
  selectedAnswer.value = -1
  showResult.value = false
}

const selectAnswer = (index: number) => {
  if (showResult.value) return
  selectedAnswer.value = index

  setTimeout(() => {
    showResult.value = true
    const currentQuestion = gameQuestion.value
    if (currentQuestion && index === currentQuestion.correctAnswer) {
      gameScore.value += 10
    }
  }, 500)
}

const nextQuestion = () => {
  if (currentQuestionIndex.value < footballQuestions.value.length - 1) {
    currentQuestionIndex.value++
    selectedAnswer.value = -1
    showResult.value = false
  } else {
    const totalScore = gameScore.value
    const maxScore = footballQuestions.value.length * 10
    const percentage = (totalScore / maxScore) * 100

    if (percentage >= 80) {
      gameResultTitle.value = '🏆 传奇球迷'
      gameResultMessage.value = `恭喜！你答对了 ${totalScore / 10}/${footballQuestions.value.length} 题，获得 ${totalScore} 分！`
    } else if (percentage >= 60) {
      gameResultTitle.value = '⭐ 资深球迷'
      gameResultMessage.value = `不错！你答对了 ${totalScore / 10}/${footballQuestions.value.length} 题，获得 ${totalScore} 分！`
    } else {
      gameResultTitle.value = '📚 继续加油'
      gameResultMessage.value = `你答对了 ${totalScore / 10}/${footballQuestions.value.length} 题，获得 ${totalScore} 分。继续学习足球知识吧！`
    }
    showGameResult.value = true
  }
}

const closeGameResult = () => {
  showGameResult.value = false
  isPlaying.value = false
  activeFeature.value = 'football'
  switchFeature('football')
}

const restartGame = () => {
  showGameResult.value = false
  startGame()
}

// 添加这个计算属性，把数据库的 optionA/B/C/D 转换成数组
const currentQuestionOptions = computed(() => {
  const q = gameQuestion.value
  if (!q) return []
  return [q.optionA, q.optionB, q.optionC, q.optionD]
})

// 初始化 - 预加载题目
onMounted(() => {
  messages.value.push({
    id: 1,
    content: '您好！我是足球AI助手，专注于足球领域。请问有什么可以帮助您的？',
    isUser: false,
    time: new Date().toLocaleTimeString()
  })
  loadQuestions()
})
</script>

<style scoped>
.ai-page {
  min-height: 100vh;
  background: linear-gradient(145deg, #0f0c29 0%, #1a1a3e 50%, #0f0c29 100%);
}

.ai-content {
  margin-top: 70px;
  padding: 40px 0 60px;
}

.container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 24px;
}

/* ========== Header ========== */
.page-header {
  text-align: center;
  margin-bottom: 48px;
  position: relative;
}

.header-glow {
  position: absolute;
  top: -20px;
  left: 50%;
  transform: translateX(-50%);
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, rgba(102, 126, 234, 0.3), transparent);
  filter: blur(60px);
  pointer-events: none;
}

.header-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 16px;
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(10px);
  border-radius: 40px;
  margin-bottom: 20px;
  font-size: 0.8rem;
  color: rgba(255, 255, 255, 0.7);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.badge-dot {
  width: 8px;
  height: 8px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 50%;
  animation: pulse 1.5s infinite;
}

@keyframes pulse {

  0%,
  100% {
    opacity: 1;
    transform: scale(1);
  }

  50% {
    opacity: 0.5;
    transform: scale(1.2);
  }
}

.page-title {
  font-size: 3rem;
  font-weight: 800;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.title-gradient {
  background: linear-gradient(135deg, #fff, #a78bfa);
  background-clip: text;
  -webkit-background-clip: text;
  color: transparent;
}

.title-wave {
  display: inline-block;
  animation: wave 1s ease-in-out infinite;
  font-size: 2.5rem;
}

@keyframes wave {

  0%,
  100% {
    transform: rotate(0deg);
  }

  50% {
    transform: rotate(20deg);
  }
}

.page-subtitle {
  color: rgba(255, 255, 255, 0.5);
  font-size: 0.9rem;
}

/* ========== Features ========== */
.features-section {
  display: flex;
  gap: 20px;
  margin-bottom: 32px;
}

.feature-card {
  flex: 1;
  position: relative;
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(10px);
  border-radius: 24px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  cursor: pointer;
  transition: all 0.3s ease;
  overflow: hidden;
}

.feature-card:hover {
  transform: translateY(-2px);
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(102, 126, 234, 0.5);
}

.feature-card.active {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.15), rgba(118, 75, 162, 0.15));
  border-color: #667eea;
}

.feature-glow {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle at 30% 20%, rgba(102, 126, 234, 0.2), transparent);
  opacity: 0;
  transition: opacity 0.3s;
}

.feature-card:hover .feature-glow {
  opacity: 1;
}

.feature-icon-wrapper {
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.2), rgba(118, 75, 162, 0.2));
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.feature-icon {
  font-size: 2rem;
}

.feature-info {
  flex: 1;
}

.feature-name {
  display: block;
  font-weight: 600;
  color: #fff;
  margin-bottom: 4px;
}

.feature-desc {
  font-size: 0.8rem;
  color: rgba(255, 255, 255, 0.5);
}

.feature-arrow svg {
  stroke: #667eea;
}

/* ========== Chat Container ========== */
.chat-container {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(20px);
  border-radius: 32px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.2);
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background: rgba(255, 255, 255, 0.03);
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.ai-info {
  display: flex;
  align-items: center;
  gap: 14px;
}

.ai-avatar-wrapper {
  position: relative;
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.ai-pulse {
  position: absolute;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 24px;
  animation: pulse-ring 2s infinite;
}

@keyframes pulse-ring {
  0% {
    transform: scale(1);
    opacity: 0.5;
  }

  50% {
    transform: scale(1.2);
    opacity: 0.2;
  }

  100% {
    transform: scale(1);
    opacity: 0.5;
  }
}

.ai-avatar {
  font-size: 1.6rem;
  position: relative;
  z-index: 1;
}

.ai-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.ai-name {
  font-weight: 600;
  color: #fff;
}

.ai-status {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 0.7rem;
  color: rgba(255, 255, 255, 0.5);
}

.status-indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-indicator.online {
  background: #10b981;
  animation: pulse 1.5s infinite;
}

.clear-btn {
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.7);
}

.clear-btn:hover {
  background: rgba(255, 255, 255, 0.15);
  color: #fff;
}

/* ========== Chat Messages ========== */
.chat-messages {
  height: 450px;
  overflow-y: auto;
  padding: 24px;
  scroll-behavior: smooth;
}

.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 3px;
}

.chat-welcome {
  text-align: center;
  padding: 60px 20px;
}

.welcome-illustration {
  position: relative;
  display: inline-block;
  margin-bottom: 20px;
}

.welcome-emoji {
  font-size: 4rem;
  position: relative;
  z-index: 1;
}

.welcome-circle {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 90px;
  height: 90px;
  border: 2px dashed rgba(102, 126, 234, 0.5);
  border-radius: 50%;
  animation: spin 10s linear infinite;
}

@keyframes spin {
  from {
    transform: translate(-50%, -50%) rotate(0deg);
  }

  to {
    transform: translate(-50%, -50%) rotate(360deg);
  }
}

.chat-welcome h3 {
  color: #fff;
  margin-bottom: 8px;
}

.chat-welcome p {
  color: rgba(255, 255, 255, 0.5);
  font-size: 0.85rem;
}

.message {
  display: flex;
  gap: 14px;
  margin-bottom: 20px;
  animation: fadeInUp 0.3s ease;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(10px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.2rem;
  flex-shrink: 0;
}

.message.user .message-avatar {
  background: linear-gradient(135deg, #667eea, #764ba2);
}

.message-bubble {
  max-width: 70%;
}

.message-content {
  padding: 14px 18px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 20px;
  color: #fff;
  line-height: 1.5;
  font-size: 0.9rem;
  white-space: pre-wrap;
  word-break: break-word;
}

.message.user .message-content {
  background: linear-gradient(135deg, #667eea, #764ba2);
}

.message-time {
  display: block;
  font-size: 0.65rem;
  color: rgba(255, 255, 255, 0.4);
  margin-top: 6px;
  padding-left: 8px;
}

.message.user .message-time {
  text-align: right;
  padding-right: 8px;
}

/* ========== Chat Input ========== */
.chat-input-area {
  padding: 20px 24px 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.input-wrapper {
  display: flex;
  gap: 12px;
}

.input-wrapper :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 60px;
  box-shadow: none;
}

.input-wrapper :deep(.el-input__wrapper:hover) {
  border-color: rgba(102, 126, 234, 0.5);
}

.input-wrapper :deep(.el-input__wrapper.is-focus) {
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
}

.input-wrapper :deep(.el-input__inner) {
  color: #fff;
}

.input-wrapper :deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.4);
}

.input-prefix {
  color: rgba(255, 255, 255, 0.5);
}

.send-btn {
  background: linear-gradient(135deg, #667eea, #764ba2);
  border: none;
  padding: 0 28px;
  gap: 8px;
}

.send-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.suggestions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 16px;
}

.suggestion-tag {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.6);
  cursor: pointer;
  transition: all 0.2s;
}

.suggestion-tag:hover {
  background: rgba(102, 126, 234, 0.2);
  border-color: #667eea;
  color: #fff;
}

/* ========== Game Section ========== */
.game-section {
  margin-top: 32px;
}

.game-card {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(20px);
  border-radius: 32px;
  padding: 32px;
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.game-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28px;
}

.game-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.game-icon {
  font-size: 1.8rem;
}

.game-title h3 {
  color: #fff;
  font-size: 1.2rem;
  margin: 0;
}

.game-question {
  margin-bottom: 32px;
}

.game-question p {
  font-size: 1.3rem;
  color: #fff;
  text-align: center;
  line-height: 1.4;
}

.game-options {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.option-btn {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px 20px;
  background: rgba(255, 255, 255, 0.05);
  border: 2px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.option-btn:hover:not(:disabled) {
  background: rgba(102, 126, 234, 0.1);
  border-color: #667eea;
}

.option-letter {
  width: 32px;
  height: 32px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  color: #fff;
}

.option-text {
  flex: 1;
  text-align: left;
  color: rgba(255, 255, 255, 0.8);
}

.option-btn.selected {
  background: rgba(102, 126, 234, 0.2);
  border-color: #667eea;
}

.option-btn.correct {
  background: rgba(16, 185, 129, 0.2);
  border-color: #10b981;
}

.option-btn.wrong {
  background: rgba(239, 68, 68, 0.2);
  border-color: #ef4444;
}

.game-feedback {
  margin-top: 28px;
  text-align: center;
  padding-top: 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.feedback-content {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  padding: 12px 24px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 60px;
  margin-bottom: 20px;
}

.feedback-content.correct {
  background: rgba(16, 185, 129, 0.15);
}

.feedback-icon {
  font-size: 1.3rem;
}

.feedback-content p {
  color: #fff;
  margin: 0;
}

.next-btn {
  background: linear-gradient(135deg, #667eea, #764ba2);
  border: none;
  padding: 12px 48px;
}

/* ========== Game Result Dialog ========== */
.game-result-dialog :deep(.el-dialog) {
  background: linear-gradient(145deg, #1a1a3e, #0f0c29);
  border-radius: 32px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.game-result-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.game-result-dialog :deep(.el-dialog__title) {
  color: #fff;
  font-weight: 600;
}

.game-result-content {
  text-align: center;
  padding: 20px 0;
}

.result-score {
  margin-bottom: 16px;
}

.score-number {
  font-size: 4rem;
  font-weight: 800;
  background: linear-gradient(135deg, #ffd700, #ff8c00);
  background-clip: text;
  -webkit-background-clip: text;
  color: transparent;
}

.score-label {
  font-size: 1.2rem;
  color: rgba(255, 255, 255, 0.6);
}

.result-message {
  color: rgba(255, 255, 255, 0.7);
}

/* ========== Responsive ========== */
@media (max-width: 768px) {
  .features-section {
    flex-direction: column;
  }

  .game-options {
    grid-template-columns: 1fr;
  }

  .message-bubble {
    max-width: 85%;
  }

  .page-title {
    font-size: 2rem;
  }

  .chat-messages {
    height: 350px;
  }
}
</style>
