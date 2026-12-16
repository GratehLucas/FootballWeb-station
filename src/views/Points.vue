<template>
  <div class="points-page">
    <TheNavbar />

    <div class="points-content">
      <div class="container">
        <!-- Header -->
        <div class="page-header">
          <h1>🏆 积分管理</h1>
          <p>查看和管理您的积分</p>
        </div>

        <!-- Current Points -->
        <div class="points-card">
          <div class="points-display">
            <span class="points-value">{{ userPoints }}</span>
            <span class="points-label">当前积分</span>
          </div>
          <div class="points-badge">
            <span>{{ getLevel() }}</span>
          </div>
        </div>

        <!-- Points History -->
        <div class="history-section">
          <h2>📜 积分记录</h2>
          <div class="history-list" v-if="!historyLoading">
            <div
              v-for="record in pointsHistory"
              :key="record.id"
              class="history-item"
            >
              <div class="history-icon" :class="{ positive: record.points > 0 }">
                {{ record.points > 0 ? '+' : '' }}{{ record.points }}
              </div>
              <div class="history-info">
                <span class="history-title">{{ record.description || getTypeName(record.type) }}</span>
                <span class="history-date">{{ formatTime(record.createdTime) }}</span>
              </div>
            </div>
          </div>
          <div v-if="historyLoading" class="loading-state">加载中...</div>
          <div class="empty-state" v-if="!historyLoading && pointsHistory.length === 0">
            <span>📊</span>
            <p>暂无积分记录</p>
          </div>
        </div>

        <!-- Ways to Earn Points -->
        <div class="earn-section">
          <h2>✨ 获取积分</h2>
          <div class="earn-list">
            <div
              v-for="way in earnWays"
              :key="way.id"
              class="earn-item"
            >
              <div class="earn-icon">{{ way.icon }}</div>
              <div class="earn-info">
                <span class="earn-title">{{ way.title }}</span>
                <span class="earn-desc">{{ way.description }}</span>
              </div>
              <div class="earn-points">+{{ way.points }}</div>
            </div>
          </div>
        </div>

        <!-- Exchange Section -->
        <div class="exchange-section">
          <h2>🎁 积分兑换</h2>
          <div class="exchange-list" v-if="!exchangeLoading">
            <div
              v-for="item in exchangeItems"
              :key="item.id"
              class="exchange-item"
            >
              <div class="exchange-icon">💰</div>
              <div class="exchange-info">
                <span class="exchange-title">{{ item.title }}</span>
                <span class="exchange-desc">{{ item.description }}</span>
              </div>
              <button
                class="exchange-btn"
                :class="{ disabled: userPoints < item.cost }"
                :disabled="userPoints < item.cost"
                @click="exchange(item)"
              >
                {{ item.cost }}积分
              </button>
            </div>
          </div>
          <div v-if="exchangeLoading" class="loading-state">加载中...</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import TheNavbar from '@/components/TheNavbar.vue'
import { useUserStore } from '@/stores/user'
import { pointsApi } from '@/api/points'
import { exchangeApi } from '@/api/exchange'

const userStore = useUserStore()

// ========== 积分数据 ==========
const userPoints = ref(0)
const pointsHistory = ref<any[]>([])
const historyLoading = ref(true)

// ========== 兑换商品 ==========
const exchangeItems = ref<any[]>([])
const exchangeLoading = ref(true)

// ========== 写死的规则说明（不需要后端） ==========
const earnWays = ref([
  { id: 1, title: '每日签到', description: '每天签到获取积分', points: 10, icon: '📅' },
  { id: 2, title: '发布帖子', description: '发布优质帖子', points: 5, icon: '✍️' },
  { id: 3, title: '评论互动', description: '评论他人帖子', points: 2, icon: '💬' },
  { id: 4, title: '获得点赞', description: '帖子被点赞', points: 1, icon: '❤️' },
  { id: 5, title: '赛事助威', description: '为赛事助威投票', points: 3, icon: '⚽' },
  { id: 6, title: '邀请好友', description: '邀请好友注册', points: 50, icon: '👥' }
])

// ========== 辅助函数 ==========
const formatTime = (time: string) => {
  if (!time) return '未知时间'
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const hours = Math.floor(diff / (1000 * 60 * 60))
  if (hours < 1) return '刚刚'
  if (hours < 24) return `${hours}小时前`
  return `${Math.floor(hours / 24)}天前`
}

const getTypeName = (type: string) => {
  const typeMap: Record<string, string> = {
    'CHECKIN': '每日签到',
    'POST': '发布帖子',
    'COMMENT': '评论帖子',
    'LIKE': '点赞帖子',
    'VOTE': '赛事投票',
    'MANUAL': '管理员赠送'
  }
  return typeMap[type] || type || '积分变动'
}

const getLevel = () => {
  const points = userPoints.value
  if (points >= 1000) return '传奇球迷'
  if (points >= 500) return '资深球迷'
  if (points >= 200) return '狂热球迷'
  if (points >= 100) return '普通球迷'
  return '新球迷'
}

// ========== 加载积分数据 ==========
const loadUserPoints = async () => {
  if (!userStore.userId) return
  try {
    const res = await pointsApi.getUserPoints(userStore.userId)
    if (res.data.code === 200) {
      userPoints.value = res.data.data.points || 0
      userStore.updatePoints(userPoints.value)
    }
  } catch (error) {
    console.error('获取积分失败:', error)
  }
}

const loadPointsHistory = async () => {
  if (!userStore.userId) return
  historyLoading.value = true
  try {
    const res = await pointsApi.getHistory(userStore.userId)
    if (res.data.code === 200) {
      pointsHistory.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取积分历史失败:', error)
  } finally {
    historyLoading.value = false
  }
}

// ========== 加载兑换商品 ==========
const loadExchangeItems = async () => {
  exchangeLoading.value = true
  try {
    const res = await exchangeApi.getList()
    if (res.data.code === 200) {
      exchangeItems.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取兑换商品失败:', error)
  } finally {
    exchangeLoading.value = false
  }
}

// ========== 兑换 ==========
const exchange = async (item: any) => {
  if (userPoints.value < item.cost) {
    ElMessage.warning(`积分不足，需要 ${item.cost} 积分`)
    return
  }
  if (confirm(`确定花费 ${item.cost} 积分兑换 ${item.title} 吗？`)) {
    try {
      const res = await exchangeApi.redeem(item.id)
      if (res.data.code === 200) {
        ElMessage.success(`🎉 兑换成功！获得 ${item.title}`)
        await Promise.all([loadUserPoints(), loadPointsHistory()])
      } else {
        ElMessage.error(res.data.msg || '兑换失败')
      }
    } catch (error: any) {
      ElMessage.error(error.response?.data?.msg || '兑换失败')
    }
  }
}

// ========== 初始化 ==========
onMounted(() => {
  loadUserPoints()
  loadPointsHistory()
  loadExchangeItems()
})
</script>

<style scoped>
.points-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f0f2f8 0%, #e8edf5 100%);
}

.points-content {
  margin-top: 72px;
  padding: 32px 0 64px;
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 20px;
}

/* ========== 头部 ========== */
.page-header {
  text-align: center;
  margin-bottom: 32px;
}

.page-header h1 {
  font-size: 2.2rem;
  font-weight: 700;
  background: linear-gradient(135deg, #1e3a5f 0%, #2d5a87 100%);
  background-clip: text;
  -webkit-background-clip: text;
  color: transparent;
  margin-bottom: 8px;
}

.page-header p {
  color: #7a8b9f;
  font-size: 0.95rem;
}

/* ========== 积分卡片 ========== */
.points-card {
  background: linear-gradient(135deg, #1e3a5f 0%, #2d5a87 100%);
  border-radius: 32px;
  padding: 32px 28px;
  margin-bottom: 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 12px 28px rgba(30, 58, 95, 0.25);
  transition: transform 0.3s ease;
}

.points-card:hover {
  transform: translateY(-2px);
}

.points-display {
  color: #fff;
}

.points-value {
  display: block;
  font-size: 3.5rem;
  font-weight: 800;
  letter-spacing: -1px;
  line-height: 1;
  margin-bottom: 6px;
}

.points-label {
  font-size: 0.9rem;
  opacity: 0.8;
  letter-spacing: 0.5px;
}

.points-badge {
  background: linear-gradient(135deg, #ffd700 0%, #ffb347 100%);
  padding: 10px 20px;
  border-radius: 40px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.points-badge span {
  font-weight: 700;
  color: #fff;
  font-size: 1rem;
}

/* ========== 通用区块样式 ========== */
.history-section,
.earn-section,
.exchange-section {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 28px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.5);
}

.history-section h2,
.earn-section h2,
.exchange-section h2 {
  font-size: 1.3rem;
  font-weight: 600;
  color: #1a2a3a;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 2px solid rgba(30, 58, 95, 0.1);
}

/* ========== 积分记录列表 ========== */
.history-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 400px;
  overflow-y: auto;
}

.history-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 18px;
  background: #f8fafd;
  border-radius: 20px;
  transition: all 0.2s ease;
}

.history-item:hover {
  background: #ffffff;
  transform: translateX(4px);
}

.history-icon {
  font-weight: 700;
  font-size: 1.3rem;
  min-width: 70px;
  color: #dc2626;
}

.history-icon.positive {
  color: #10b981;
}

.history-info {
  flex: 1;
}

.history-title {
  display: block;
  color: #1a2a3a;
  font-weight: 500;
  margin-bottom: 4px;
}

.history-date {
  color: #9aaebf;
  font-size: 0.8rem;
}

/* ========== 获取积分列表 ========== */
.earn-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 12px;
}

.earn-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 18px;
  background: #f8fafd;
  border-radius: 20px;
  transition: all 0.2s ease;
}

.earn-item:hover {
  background: #ffffff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.04);
}

.earn-icon {
  font-size: 2rem;
}

.earn-info {
  flex: 1;
}

.earn-title {
  display: block;
  font-weight: 600;
  color: #1a2a3a;
  margin-bottom: 2px;
}

.earn-desc {
  color: #7a8b9f;
  font-size: 0.8rem;
}

.earn-points {
  font-weight: 700;
  color: #10b981;
  font-size: 1.1rem;
}

/* ========== 兑换商品列表 ========== */
.exchange-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.exchange-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  background: #f8fafd;
  border-radius: 20px;
  transition: all 0.2s ease;
}

.exchange-item:hover {
  background: #ffffff;
  transform: translateX(4px);
}

.exchange-icon {
  font-size: 2rem;
}

.exchange-info {
  flex: 1;
}

.exchange-title {
  display: block;
  font-weight: 600;
  color: #1a2a3a;
  margin-bottom: 4px;
}

.exchange-desc {
  color: #7a8b9f;
  font-size: 0.8rem;
}

.exchange-btn {
  padding: 10px 24px;
  background: linear-gradient(135deg, #ffd700 0%, #ffb347 100%);
  border: none;
  border-radius: 40px;
  color: #fff;
  font-weight: 700;
  font-size: 0.9rem;
  cursor: pointer;
  transition: all 0.2s ease;
}

.exchange-btn:hover:not(.disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 179, 71, 0.4);
}

.exchange-btn.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* ========== 加载和空状态 ========== */
.loading-state {
  text-align: center;
  padding: 40px;
  color: #9aaebf;
}

.empty-state {
  text-align: center;
  padding: 40px;
}

.empty-state span {
  font-size: 3rem;
  display: block;
  margin-bottom: 12px;
  opacity: 0.6;
}

.empty-state p {
  color: #9aaebf;
  font-size: 0.9rem;
}

/* ========== 响应式 ========== */
@media (max-width: 576px) {
  .points-content {
    margin-top: 60px;
    padding: 20px 0 40px;
  }

  .points-card {
    flex-direction: column;
    text-align: center;
    gap: 16px;
    padding: 24px;
  }

  .points-value {
    font-size: 2.5rem;
  }

  .earn-list {
    grid-template-columns: 1fr;
  }

  .exchange-item {
    flex-wrap: wrap;
    justify-content: center;
    text-align: center;
  }

  .history-item {
    flex-direction: column;
    text-align: center;
  }

  .history-icon {
    min-width: auto;
  }
}
</style>
