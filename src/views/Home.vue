<template>
  <div class="home-page">
    <TheNavbar />

    <div class="main-content">
      <!-- Hero Banner -->
      <section class="hero-banner">
        <div class="hero-bg">
          <div class="particles"></div>
          <div class="glow-orb orb-1"></div>
          <div class="glow-orb orb-2"></div>
          <div class="glow-orb orb-3"></div>
        </div>
        <div class="hero-content">
          <div class="hero-badge">
            <span class="badge-pulse"></span>
            <span>⚡ 即时更新</span>
          </div>
          <h1 class="hero-title">
            <span class="title-line">FOOTBALL</span>
            <span class="title-line gradient">WORLD</span>
          </h1>
          <p class="hero-subtitle">探索五大联赛精彩赛事，与全球球迷一起畅聊足球</p>
          <div class="hero-cta">
            <button class="cta-primary" @click="scrollToMatches">
              <span>探索赛事</span>
              <svg class="arrow-icon" viewBox="0 0 24 24" fill="none">
                <path d="M5 12h14M12 5l7 7-7 7" stroke="currentColor" stroke-width="2" stroke-linecap="round" />
              </svg>
            </button>
            <button class="cta-secondary" @click="goToForumList">
              <span>球迷社区</span>
            </button>
          </div>
          <div class="hero-stats">
            <div class="stat-card">
              <div class="stat-value">24/7</div>
              <div class="stat-label">实时资讯</div>
            </div>
            <div class="stat-card">
              <div class="stat-value">10K+</div>
              <div class="stat-label">活跃球迷</div>
            </div>
            <div class="stat-card">
              <div class="stat-value">500+</div>
              <div class="stat-label">赛事直播</div>
            </div>
          </div>
        </div>
      </section>

      <!-- Matches Grid -->
      <section class="matches-section" ref="matchesSection">
        <div class="container">
          <div class="section-header">
            <div class="header-left">
              <div class="section-icon-wrapper">
                <span class="section-icon">⚡</span>
              </div>
              <h2 class="section-title">近期赛事</h2>
            </div>
            <div class="header-decoration"></div>
          </div>

          <div class="matches-grid" v-if="!matchesLoading">
            <div v-for="match in matches" :key="match.id" class="match-card" @click="goToMatch(match.id)">
              <div class="card-glow"></div>
              <div class="match-league">
                <span class="league-badge">{{ match.leagueName || match.leagueType }}</span>
                <span class="match-time-small">{{ match.matchDate }}</span>
              </div>
              <div class="match-teams">
                <div class="team home">
                  <div class="team-avatar">{{ match.team1?.charAt(0) || '⚽' }}</div>
                  <span class="team-name">{{ match.team1 }}</span>
                  <span class="team-score">{{ match.team1Score || '?' }}</span>
                </div>
                <div class="vs-circle">VS</div>
                <div class="team away">
                  <div class="team-avatar">{{ match.team2?.charAt(0) || '⚽' }}</div>
                  <span class="team-name">{{ match.team2 }}</span>
                  <span class="team-score">{{ match.team2Score || '?' }}</span>
                </div>
              </div>
              <div class="match-footer">
                <div class="match-time">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                    <path d="M12 6v6l4 2M12 22c5.523 0 10-4.477 10-10S17.523 2 12 2 2 6.477 2 12s4.477 10 10 10z"
                      stroke="currentColor" stroke-width="1.5" stroke-linecap="round" />
                  </svg>
                  {{ match.matchDate }} {{ match.timeStart }}
                </div>
                <div class="match-status" :class="getStatusClass(match.status)">
                  {{ getStatusText(match.status) }}
                </div>
              </div>
            </div>
          </div>
          <div v-else class="loading-wrapper">
            <div class="loading-spinner"></div>
            <span>加载赛事中...</span>
          </div>
        </div>
      </section>

      <!-- AI Chat & Forum Hot Posts -->
      <section class="content-section">
        <div class="container">
          <div class="content-row">
            <!-- AI Chat Module -->
            <div class="ai-chat-wrapper">
              <div class="ai-chat-header">
                <div class="header-glow"></div>
                <div class="ai-status">
                  <span class="status-dot"></span>
                  <span>AI 在线</span>
                </div>
                <div class="ai-icon-wrapper">
                  <span class="ai-icon">^-^</span>
                </div>
                <h3 class="ai-title">足球AI助手</h3>
              </div>
              <div class="ai-chat-box">
                <div class="chat-messages">
                  <div v-for="msg in aiMessages" :key="msg.id" class="message" :class="{ user: msg.isUser }">
                    <div class="message-avatar">
                      <el-icon v-if="!msg.isUser" :size="20">
                        <Service />
                      </el-icon>
                      <el-icon v-else :size="20">
                        <User />
                      </el-icon>
                    </div>
                    <div class="message-bubble">
                      <div class="message-content">{{ msg.content }}</div>
                    </div>
                  </div>
                </div>
                <div class="chat-input-area">
                  <div class="input-wrapper">
                    <input v-model="aiInput" type="text" placeholder="输入您的问题..." @keyup.enter="sendMessage" />
                    <button class="send-btn" @click="sendMessage">
                      <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                        <path d="M22 2L11 13M22 2l-7 20-4-9-9-4 20-7z" stroke="currentColor" stroke-width="2"
                          stroke-linecap="round" stroke-linejoin="round" />
                      </svg>
                    </button>
                  </div>
                  <div class="ai-features">
                    <button class="feature-btn" @click="startGame">
                      <span>🎮</span> 对话游戏
                    </button>
                    <button class="feature-btn" @click="askFootball">
                      <span>⚽</span> 足球AI
                    </button>
                  </div>
                </div>
              </div>
            </div>

            <!-- Forum Hot Posts -->
            <div class="forum-wrapper">
              <div class="forum-header">
                <div class="fire-icon">🔥</div>
                <h3 class="forum-title">热门讨论</h3>
                <div class="header-spark"></div>
              </div>
              <div class="forum-posts" v-if="!hotPostsLoading">
                <div v-for="(post, index) in hotPosts" :key="post.id" class="forum-post" @click="goToForum(post.id)">
                  <div class="post-rank" :data-rank="index + 1">
                    <span>{{ index + 1 }}</span>
                  </div>
                  <div class="post-info">
                    <h4 class="post-title">{{ post.title }}</h4>
                    <div class="post-meta">
                      <span class="post-author">
                        <svg width="12" height="12" viewBox="0 0 24 24" fill="none">
                          <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2M12 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8z"
                            stroke="currentColor" stroke-width="1.5" />
                        </svg>
                        {{ post.author || '用户' }}
                      </span>
                      <span class="post-comments">
                        <svg width="12" height="12" viewBox="0 0 24 24" fill="none">
                          <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" stroke="currentColor"
                            stroke-width="1.5" />
                        </svg>
                        {{ post.commentCount || 0 }}
                      </span>
                      <span class="post-likes">
                        <svg width="12" height="12" viewBox="0 0 24 24" fill="none">
                          <path
                            d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"
                            stroke="currentColor" stroke-width="1.5" />
                        </svg>
                        {{ post.likeCount || 0 }}
                      </span>
                    </div>
                  </div>
                  <div class="post-hover"></div>
                </div>
              </div>
              <div v-else class="loading-small">
                <div class="loading-spinner small"></div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- Highlights & Activities -->
      <section class="highlights-section">
        <div class="container">
          <div class="dual-grid">
            <!-- 赛事看点 -->
            <div class="highlights-card">
              <div class="card-header">
                <div class="card-icon">📺</div>
                <h3>赛事看点</h3>
                <div class="card-decoration"></div>
              </div>
              <div class="highlights-list" v-if="!highlightsLoading">
                <div v-for="highlight in highlights" :key="highlight.id" class="highlight-item">
                  <div class="highlight-timeline"></div>
                  <div class="highlight-content">
                    <h4>{{ highlight.title }}</h4>
                    <p>{{ highlight.description }}</p>
                    <span class="highlight-date">{{ highlight.date }}</span>
                  </div>
                </div>
              </div>
              <div v-else class="loading-small">
                <div class="loading-spinner small"></div>
              </div>
            </div>

            <!-- 平台活动 -->
            <div class="activities-card">
              <div class="card-header">
                <div class="card-icon">🎯</div>
                <h3>精彩活动</h3>
                <div class="card-tag">限时</div>
              </div>
              <div class="activities-scroll" v-if="!activitiesLoading">
                <div class="activities-list">
                  <div v-for="activity in activities" :key="activity.id" class="activity-card"
                    @click="goToActivity(activity.id)">
                    <div class="activity-icon">{{ activity.icon || '🎁' }}</div>
                    <h4>{{ activity.title }}</h4>
                    <p>{{ activity.description }}</p>
                    <div class="activity-footer">
                      <span class="activity-tag">{{ activity.tag || '热门' }}</span>
                    </div>
                  </div>
                </div>
              </div>
              <div v-else class="loading-small">
                <div class="loading-spinner small"></div>
              </div>
            </div>
          </div>
        </div>
      </section>
    </div>

    <!-- Footer -->
    <footer class="footer">
      <div class="container">
        <div class="footer-content">
          <div class="footer-brand">
            <div class="brand-icon">⚽</div>
            <span class="brand-name">Football World</span>
          </div>
          <p class="footer-copyright">© 2026 足球平台 - 热爱足球，享受生活</p>
          <div class="footer-wave">
            <svg viewBox="0 0 1200 120" preserveAspectRatio="none">
              <path
                d="M321.39,56.44c58-10.79,114.16-30.13,172-41.86,82.39-16.72,168.19-17.73,250.45-.39C823.78,31,906.67,72,985.66,92.83c70.05,18.48,146.53,26.09,214.34,3V120H0V95.8C59.71,118.11,144.54,130.5,321.39,56.44Z">
              </path>
            </svg>
          </div>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
// @ts-nocheck
import { ref, onMounted,nextTick } from 'vue'
import { useRouter } from 'vue-router'
import TheNavbar from '@/components/TheNavbar.vue'
import { matchApi } from '@/api/match'
import { postApi } from '@/api/post'
import { highlightApi } from '@/api/highlight'
import { activityApi } from '@/api/activity'
import { User, Service } from '@element-plus/icons-vue'
import { aiApi } from '@/api/ai'

const router = useRouter()

// ========== 赛事数据 ==========
const matches = ref<any[]>([])
const matchesLoading = ref(true)

// ========== 热帖数据 ==========
const hotPosts = ref<any[]>([])
const hotPostsLoading = ref(true)

// ========== 看点数据 ==========
const highlights = ref<any[]>([])
const highlightsLoading = ref(true)

// ========== 活动数据 ==========
const activities = ref<any[]>([])
const activitiesLoading = ref(true)

// ========== AI对话 ==========
const aiMessages = ref([
  { id: 1, content: '您好！我是足球AI，请问有什么可以帮助您的？', isUser: false },
])
const aiInput = ref('')

const matchesSection = ref<HTMLElement>()

// ========== 辅助函数 ==========
const getStatusClass = (status: number) => {
  if (status === 1) return 'live'
  if (status === 0) return 'upcoming'
  return 'finished'
}

const getStatusText = (status: number) => {
  if (status === 1) return 'LIVE'
  if (status === 0) return '即将开始'
  return '已结束'
}

// ========== 导航方法 ==========
const goToMatch = (id: number) => {
  router.push(`/matches/${id}`)
}

const goToForum = (id: number) => {
  router.push(`/forum/post/${id}`)
}

const goToForumList = () => {
  router.push('/forum')
}

const goToActivity = (id: number) => {
  router.push(`/activity/${id}`)
}

const scrollToMatches = () => {
  matchesSection.value?.scrollIntoView({ behavior: 'smooth' })
}

// ========== 加载数据 ==========
const loadMatches = async () => {
  matchesLoading.value = true
  try {
    const res = await matchApi.getUpcoming()
    if (res.data.code === 200) {
      matches.value = res.data.data || []
    }
  } catch (error) {
    console.error('加载赛事失败:', error)
  } finally {
    matchesLoading.value = false
  }
}

const loadHotPosts = async () => {
  hotPostsLoading.value = true
  try {
    const res = await postApi.getHotPosts(3)
    if (res.data.code === 200) {
      hotPosts.value = res.data.data || []
    }
  } catch (error) {
    console.error('加载热帖失败:', error)
  } finally {
    hotPostsLoading.value = false
  }
}

const loadHighlights = async () => {
  highlightsLoading.value = true
  try {
    const res = await highlightApi.getList()
    if (res.data.code === 200) {
      highlights.value = res.data.data || []
    }
  } catch (error) {
    console.error('加载看点失败:', error)
  } finally {
    highlightsLoading.value = false
  }
}

const loadActivities = async () => {
  activitiesLoading.value = true
  try {
    const res = await activityApi.getList()
    if (res.data.code === 200) {
      activities.value = res.data.data || []
    }
  } catch (error) {
    console.error('加载活动失败:', error)
  } finally {
    activitiesLoading.value = false
  }
}

// ========== AI对话方法 ==========
const sendMessage = async () => {
  if (!aiInput.value.trim()) return

  // 添加用户消息
  aiMessages.value.push({
    id: Date.now(),
    content: aiInput.value,
    isUser: true
  })
  const question = aiInput.value
  aiInput.value = ''

  // 滚动到底部
  await nextTick()
  scrollToBottom()

  // 添加临时"思考中"消息
  const tempId = Date.now()
  aiMessages.value.push({
    id: tempId,
    content: '🤔 思考中...',
    isUser: false
  })

  try {
    const res = await aiApi.chat(question)
    const index = aiMessages.value.findIndex(m => m.id === tempId)
    if (index !== -1) {
      if (res.data.code === 200) {
        aiMessages.value[index] = {
          id: tempId,
          content: res.data.data,
          isUser: false
        }
      } else {
        aiMessages.value[index].content = '❌ ' + (res.data.msg || 'AI服务暂时不可用，请稍后再试。')
      }
    }
  } catch (error) {
    const index = aiMessages.value.findIndex(m => m.id === tempId)
    if (index !== -1) {
      aiMessages.value[index].content = '❌ 网络错误，请检查网络连接后重试。'
    }
  }

  await nextTick()
  scrollToBottom()
}

// 滚动到底部
const scrollToBottom = () => {
  const messagesContainer = document.querySelector('.chat-messages')
  if (messagesContainer) {
    messagesContainer.scrollTop = messagesContainer.scrollHeight
  }
}

// 开始游戏
const startGame = async () => {
  const tempId = Date.now()
  aiMessages.value.push({
    id: tempId,
    content: '🤔 思考中...',
    isUser: false
  })

  try {
    const res = await aiApi.chat('我想玩足球知识问答游戏，请出一道选择题')
    const index = aiMessages.value.findIndex(m => m.id === tempId)
    if (index !== -1) {
      if (res.data.code === 200) {
        aiMessages.value[index] = {
          id: tempId,
          content: res.data.data,
          isUser: false
        }
      } else {
        aiMessages.value[index].content = '❌ 游戏功能暂时不可用，请稍后再试。'
      }
    }
  } catch (error) {
    const index = aiMessages.value.findIndex(m => m.id === tempId)
    if (index !== -1) {
      aiMessages.value[index].content = '❌ 网络错误，请稍后再试。'
    }
  }

  await nextTick()
  scrollToBottom()
}

// 足球AI
const askFootball = async () => {
  const tempId = Date.now()
  aiMessages.value.push({
    id: tempId,
    content: '🤔 思考中...',
    isUser: false
  })

  try {
    const res = await aiApi.chat('介绍一下足球运动')
    const index = aiMessages.value.findIndex(m => m.id === tempId)
    if (index !== -1) {
      if (res.data.code === 200) {
        aiMessages.value[index] = {
          id: tempId,
          content: res.data.data,
          isUser: false
        }
      } else {
        aiMessages.value[index].content = '❌ 足球AI暂时不可用，请稍后再试。'
      }
    }
  } catch (error) {
    const index = aiMessages.value.findIndex(m => m.id === tempId)
    if (index !== -1) {
      aiMessages.value[index].content = '❌ 网络错误，请稍后再试。'
    }
  }

  await nextTick()
  scrollToBottom()
}

// ========== 初始化 ==========
onMounted(() => {
  loadMatches()
  loadHotPosts()
  loadHighlights()
  loadActivities()
})
</script>


<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.home-page {
  min-height: 100vh;
  background: radial-gradient(ellipse at 20% 30%, #02000a 10%, #152148 90%);
  position: relative;
  overflow-x: hidden;
}

/* 给整个页面加动态光晕 */
.home-page::before {
  content: '';
  position: fixed;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle at 30% 40%, rgba(120, 90, 220, 0.12), transparent 50%);
  pointer-events: none;
  z-index: 0;
}

.main-content {
  margin-top: 70px;
  position: relative;
  z-index: 1;
}

/* ========== Hero Banner ========== */
.hero-banner {
  position: relative;
  height: 85vh;
  min-height: 600px;
  overflow: hidden;
}

.hero-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(ellipse at 20% 30%, #121c31 0%, #020617 100%);
}

.glow-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.5;
  animation: float 20s ease-in-out infinite;
}

.orb-1 {
  width: 400px;
  height: 400px;
  background: #3B82F6;
  top: -100px;
  left: -100px;
  animation-delay: 0s;
}

.orb-2 {
  width: 350px;
  height: 350px;
  background: #8B5CF6;
  bottom: -80px;
  right: -80px;
  animation-delay: -5s;
}

.orb-3 {
  width: 250px;
  height: 250px;
  background: #EC4899;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: -10s;
}

@keyframes float {

  0%,
  100% {
    transform: translate(0, 0);
  }

  50% {
    transform: translate(30px, 30px);
  }
}

.particles {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image:
    radial-gradient(2px 2px at 20px 30px, #fff, rgba(0, 0, 0, 0)),
    radial-gradient(1px 1px at 40px 70px, #3B82F6, rgba(0, 0, 0, 0)),
    radial-gradient(1.5px 1.5px at 120px 50px, #8B5CF6, rgba(0, 0, 0, 0)),
    radial-gradient(1px 1px at 90px 150px, #fff, rgba(0, 0, 0, 0));
  background-size: 200px 200px;
  background-repeat: no-repeat;
  opacity: 0.3;
  animation: particleMove 30s linear infinite;
}

@keyframes particleMove {
  from {
    background-position: 0 0;
  }

  to {
    background-position: 200px 200px;
  }
}

.hero-content {
  position: relative;
  z-index: 2;
  text-align: center;
  padding-top: 120px;
  color: #fff;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 16px;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  border-radius: 40px;
  margin-bottom: 32px;
  font-size: 0.85rem;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.badge-pulse {
  width: 8px;
  height: 8px;
  background: #10B981;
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

.hero-title {
  font-size: 5rem;
  font-weight: 900;
  letter-spacing: -0.02em;
  margin-bottom: 24px;
  line-height: 1.1;
}

.title-line {
  display: block;
}

.gradient {
  background: linear-gradient(135deg, #3B82F6 0%, #8B5CF6 50%, #EC4899 100%);
  background-clip: text;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.hero-subtitle {
  font-size: 1.1rem;
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 40px;
  max-width: 600px;
  margin-left: auto;
  margin-right: auto;
}

.hero-cta {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 60px;
}

.cta-primary,
.cta-secondary {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  padding: 14px 32px;
  font-size: 1rem;
  font-weight: 600;
  border-radius: 50px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.cta-primary {
  background: linear-gradient(135deg, #3B82F6, #2563EB);
  color: #fff;
  border: none;
  box-shadow: 0 4px 20px rgba(59, 130, 246, 0.4);
}

.cta-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(59, 130, 246, 0.6);
}

.arrow-icon {
  width: 20px;
  height: 20px;
}

.cta-secondary {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.cta-secondary:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
}

.hero-stats {
  display: flex;
  justify-content: center;
  gap: 60px;
}

.stat-card {
  text-align: center;
}

.stat-value {
  font-size: 1.8rem;
  font-weight: 800;
  background: linear-gradient(135deg, #fff, #94A3B8);
  background-clip: text;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.stat-label {
  font-size: 0.8rem;
  color: rgba(255, 255, 255, 0.5);
  margin-top: 4px;
}

/* ========== Container ========== */
.container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 40px 24px;
}

/* ========== Section Header ========== */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.section-icon-wrapper {
  width: 48px;
  height: 48px;
  background: rgba(30, 41, 59, 0.7);
  backdrop-filter: blur(8px);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(59, 130, 246, 0.3);
}

.section-icon {
  font-size: 1.4rem;
}

.section-title {
  font-size: 1.8rem;
  font-weight: 700;
  background: linear-gradient(135deg, #f9f9f4, #efeaea);
  background-clip: text;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.header-decoration {
  width: 900px;
  height: 7px;
  background: linear-gradient(90deg, #ebeef1, transparent);
}

/* ========== Matches Grid ========== */
.matches-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.match-card {
  position: relative;
  background: rgba(24, 24, 24, 0.5);
  backdrop-filter: blur(12px);
  border-radius: 24px;
  padding: 24px;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.2, 0.8, 0.4, 1);
  border: 1px solid rgb(195, 207, 208);
  overflow: hidden;
}

.card-glow {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 100%;
  background: radial-gradient(circle at 50% 50%, rgba(251, 253, 254, 0.2), transparent);
  opacity: 0;
  transition: opacity 0.4s ease;
}

.match-card:hover {
  transform: translateY(-8px);
  border-color: rgba(59, 130, 246, 0.5);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.4);
  background: rgba(15, 23, 42, 0.7);
}

.match-card:hover .card-glow {
  opacity: 1;
}

.match-league {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.league-badge {
  padding: 4px 12px;
  background: rgba(59, 130, 246, 0.2);
  border-radius: 20px;
  font-size: 0.7rem;
  color: #60A5FA;
  font-weight: 500;
}

.match-time-small {
  font-size: 0.7rem;
  color: #94A3B8;
}

.match-teams {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.team {
  text-align: center;
  flex: 1;
}

.team-avatar {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #9ff2f7, #f3f3f3);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.4rem;
  margin: 0 auto 10px;
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.3);
}

.team-name {
  display: block;
  font-size: 0.9rem;
  font-weight: 600;
  color: #F1F5F9;
  margin-bottom: 6px;
}

.team-score {
  font-size: 1.6rem;
  font-weight: 800;
  color: #fff;
}

.vs-circle {
  width: 44px;
  height: 44px;
  background: linear-gradient(135deg, #fac467, #5dffef);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  color: #000000;
  box-shadow: 0 4px 15px rgba(245, 158, 11, 0.3);
}

.match-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.match-time {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 0.75rem;
  color: #94A3B8;
}

.match-status {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 0.7rem;
  font-weight: 600;
}

.match-status.live {
  background: linear-gradient(135deg, #EF4444, #DC2626);
  color: #fff;
  animation: statusPulse 1.5s infinite;
}

@keyframes statusPulse {

  0%,
  100% {
    opacity: 1;
  }

  50% {
    opacity: 0.7;
  }
}

.match-status.upcoming {
  background: rgba(59, 130, 246, 0.2);
  color: #60A5FA;
}

.match-status.finished {
  background: rgba(16, 185, 129, 0.2);
  color: #34D399;
}

/* ========== Content Section ========== */
.content-section {
  padding: 20px 0;
}

.content-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 32px;
}

/* AI Chat Wrapper */
.ai-chat-wrapper {
  background: rgba(27, 27, 27, 0.721);
  backdrop-filter: blur(12px);
  border-radius: 28px;
  overflow: hidden;
  border: 1px solid rgba(254, 254, 254, 0.2);
}

.ai-chat-header {
  position: relative;
  padding: 24px 28px;
  background: rgba(179, 195, 222, 0.1);
  text-align: center;
}

.header-glow {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, #3B82F6, #8B5CF6, #EC4899);
}

.ai-status {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  background: rgba(16, 185, 129, 0.2);
  border-radius: 20px;
  font-size: 0.7rem;
  color: #34D399;
  margin-bottom: 16px;
}

.status-dot {
  width: 6px;
  height: 6px;
  background: #10B981;
  border-radius: 50%;
}

.ai-icon-wrapper {
  width: 64px;
  height: 64px;
  background: linear-gradient(135deg, #bac2cf, #a888f4);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 12px;
  box-shadow: 0 8px 25px rgba(59, 130, 246, 0.3);
}

.ai-icon {
  font-size: 2rem;
}

.ai-title {
  font-size: 1.2rem;
  font-weight: 600;
  color: #ffffff;
}

.ai-chat-box {
  display: flex;
  flex-direction: column;
  height: 400px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #475569, #334155);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1rem;
  flex-shrink: 0;
}

.message.user .message-avatar {
  background: linear-gradient(135deg, #3B82F6, #2563EB);
}

.message-bubble {
  max-width: 70%;
  background: rgba(51, 65, 85, 0.8);
  backdrop-filter: blur(4px);
  border-radius: 18px;
  padding: 12px 16px;
}

.message.user .message-bubble {
  background: linear-gradient(135deg, #3B82F6, #2563EB);
}

.message-content {
  font-size: 0.85rem;
  color: #F1F5F9;
  line-height: 1.5;
}

.chat-input-area {
  padding: 16px 20px 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.input-wrapper {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.input-wrapper input {
  flex: 1;
  padding: 14px 18px;
  background: rgba(51, 65, 85, 0.8);
  border: 1px solid rgba(71, 85, 105, 0.8);
  border-radius: 50px;
  color: #F1F5F9;
  font-size: 0.85rem;
  outline: none;
  transition: all 0.3s ease;
}

.input-wrapper input:focus {
  border-color: #3B82F6;
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.2);
}

.input-wrapper input::placeholder {
  color: #94A3B8;
}

.send-btn {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #3B82F6, #2563EB);
  border: none;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.send-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.4);
}

.send-btn svg {
  width: 18px;
  height: 18px;
  color: #fff;
}

.ai-features {
  display: flex;
  gap: 12px;
}

.feature-btn {
  flex: 1;
  padding: 12px;
  background: rgba(51, 65, 85, 0.8);
  border: 1px solid rgba(71, 85, 105, 0.8);
  border-radius: 50px;
  cursor: pointer;
  font-size: 0.8rem;
  color: #94A3B8;
  transition: all 0.3s ease;
}

.feature-btn:hover {
  background: linear-gradient(135deg, #3B82F6, #2563EB);
  color: #fff;
  border-color: transparent;
}

/* Forum Wrapper */
.forum-wrapper {
  background: rgba(15, 23, 42, 0.5);
  backdrop-filter: blur(12px);
  border-radius: 28px;
  overflow: hidden;
  border: 1px solid rgba(245, 158, 11, 0.2);
}

.forum-header {
  padding: 24px 28px;
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.15), rgba(217, 119, 6, 0.05));
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-spark {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, #F59E0B, #D97706);
}

.fire-icon {
  font-size: 1.8rem;
}

.forum-title {
  font-size: 1.3rem;
  font-weight: 700;
  color: #F59E0B;
}

.forum-posts {
  padding: 8px 0;
}

.forum-post {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  cursor: pointer;
  position: relative;
  transition: all 0.3s ease;
}

.forum-post:hover {
  background: rgba(245, 158, 11, 0.1);
}

.post-hover {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: rgba(245, 158, 11, 0.2);
}

.post-rank {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  font-size: 1rem;
  color: #94A3B8;
}

.post-rank[data-rank="1"] span {
  color: #F59E0B;
  font-size: 1.3rem;
}

.post-rank[data-rank="2"] span {
  color: #94A3B8;
  font-size: 1.2rem;
}

.post-rank[data-rank="3"] span {
  color: #D4A574;
  font-size: 1.1rem;
}

.post-info {
  flex: 1;
}

.post-title {
  font-size: 1rem;
  font-weight: 600;
  color: #F1F5F9;
  margin-bottom: 8px;
  transition: color 0.3s ease;
}

.forum-post:hover .post-title {
  color: #F59E0B;
}

.post-meta {
  display: flex;
  gap: 16px;
  font-size: 0.7rem;
  color: #94A3B8;
}

.post-meta span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

/* Dual Grid */
.dual-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 32px;
}

.highlights-card,
.activities-card {
  background: rgba(15, 23, 42, 0.5);
  backdrop-filter: blur(12px);
  border-radius: 28px;
  overflow: hidden;
  border: 1px solid rgba(59, 130, 246, 0.2);
}

.highlights-card .card-header,
.activities-card .card-header {
  padding: 20px 24px;
  display: flex;
  align-items: center;
  gap: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.card-icon {
  font-size: 1.6rem;
}

.card-header h3 {
  font-size: 1.2rem;
  font-weight: 600;
  color: #F1F5F9;
  flex: 1;
}

.card-decoration {
  width: 50px;
  height: 2px;
  background: linear-gradient(90deg, #3B82F6, transparent);
}

.card-tag {
  padding: 4px 12px;
  background: rgba(239, 68, 68, 0.2);
  border-radius: 20px;
  font-size: 0.7rem;
  color: #F87171;
}

.highlights-list {
  padding: 8px 0;
}

.highlight-item {
  display: flex;
  gap: 16px;
  padding: 16px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  transition: all 0.3s ease;
}

.highlight-item:hover {
  background: rgba(59, 130, 246, 0.1);
}

.highlight-timeline {
  width: 2px;
  background: linear-gradient(180deg, #3B82F6, #8B5CF6);
  border-radius: 1px;
}

.highlight-content {
  flex: 1;
}

.highlight-content h4 {
  font-size: 0.95rem;
  font-weight: 600;
  color: #F1F5F9;
  margin-bottom: 6px;
}

.highlight-content p {
  font-size: 0.8rem;
  color: #94A3B8;
  margin-bottom: 8px;
  line-height: 1.4;
}

.highlight-date {
  font-size: 0.7rem;
  color: #94A3B8;
}

.activities-scroll {
  overflow-x: auto;
  padding: 20px 24px;
}

.activities-list {
  display: flex;
  gap: 20px;
}

.activity-card {
  min-width: 210px;
  background: rgba(51, 65, 85, 0.8);
  backdrop-filter: blur(4px);
  border-radius: 20px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid rgba(59, 130, 246, 0.2);
}

.activity-card:hover {
  transform: translateY(-4px);
  border-color: rgba(59, 130, 246, 0.5);
  box-shadow: 0 12px 25px rgba(0, 0, 0, 0.3);
  background: rgba(51, 65, 85, 0.9);
}

.activity-icon {
  font-size: 2rem;
  margin-bottom: 12px;
}

.activity-card h4 {
  font-size: 1rem;
  font-weight: 600;
  color: #F1F5F9;
  margin-bottom: 6px;
}

.activity-card p {
  font-size: 0.75rem;
  color: #94A3B8;
  margin-bottom: 12px;
  line-height: 1.4;
}

.activity-tag {
  display: inline-block;
  padding: 4px 10px;
  background: rgba(239, 68, 68, 0.2);
  border-radius: 20px;
  font-size: 0.65rem;
  color: #F87171;
}

/* Loading States */
.loading-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  padding: 60px;
  color: #94A3B8;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #334155;
  border-top-color: #3B82F6;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

.loading-spinner.small {
  width: 30px;
  height: 30px;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.loading-small {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px;
}

/* Footer */
.footer {
  background: rgba(10, 12, 16, 0.8);
  backdrop-filter: blur(12px);
  margin-top: 60px;
  position: relative;
  overflow: hidden;
  border-top: 1px solid rgba(59, 130, 246, 0.2);
}

.footer-wave {
  position: absolute;
  top: -2px;
  left: 0;
  width: 100%;
  height: 50px;
  opacity: 0.3;
}

.footer-wave svg {
  width: 100%;
  height: 100%;
  fill: #3B82F6;
}

.footer-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
  padding: 50px 0 40px;
  position: relative;
  z-index: 1;
}

.footer-brand {
  display: flex;
  align-items: center;
  gap: 10px;
}

.brand-icon {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #3B82F6, #8B5CF6);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.4rem;
}

.brand-name {
  font-size: 1.3rem;
  font-weight: 700;
  background: linear-gradient(135deg, #fff, #94A3B8);
  background-clip: text;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.footer-copyright {
  color: #94A3B8;
  font-size: 0.8rem;
}

/* Responsive */
@media (max-width: 1024px) {
  .matches-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .content-row,
  .dual-grid {
    grid-template-columns: 1fr;
  }

  .hero-title {
    font-size: 3rem;
  }

  .hero-stats {
    gap: 30px;
  }
}

@media (max-width: 768px) {
  .hero-banner {
    height: 70vh;
    min-height: 500px;
  }

  .hero-content {
    padding-top: 80px;
  }

  .hero-title {
    font-size: 2rem;
  }

  .hero-subtitle {
    font-size: 0.9rem;
    padding: 0 20px;
  }

  .hero-cta {
    flex-direction: column;
    align-items: center;
    gap: 12px;
  }

  .hero-stats {
    gap: 20px;
  }

  .stat-value {
    font-size: 1.2rem;
  }

  .matches-grid {
    grid-template-columns: 1fr;
  }

  .container {
    padding: 24px 16px;
  }

  .team-avatar {
    width: 36px;
    height: 36px;
    font-size: 1rem;
  }

  .team-name {
    font-size: 0.75rem;
  }

  .team-score {
    font-size: 1.2rem;
  }

  .vs-circle {
    width: 34px;
    height: 34px;
    font-size: 10px;
  }
}
</style>
