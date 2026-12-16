<template>
  <div class="cards-page">
    <TheNavbar />

    <div class="cards-content">
      <div class="container">
        <!-- Header with Pack Button - 头部直接集成抽卡按钮 -->
        <div class="page-header">
          <div class="header-left">
            <div class="header-icon">
              <span class="pulse-ring"></span>
              <span class="icon">🃏</span>
            </div>
            <div class="header-text">
              <h1>球星卡册</h1>
              <p>收集您喜爱的球星卡</p>
            </div>
          </div>
          <button class="draw-pack-btn" @click="drawPack" :disabled="drawLoading">
            <span class="btn-icon">🎁</span>
            <span class="btn-text">{{ drawLoading ? '抽取中...' : '抽取卡包' }}</span>
            <span class="btn-cost">100 积分</span>
          </button>
        </div>

        <!-- Stats Cards - 增强视觉效果 -->
        <div class="stats-section">
          <div class="stat-card" v-for="stat in statsData" :key="stat.label">
            <div class="stat-glow" :style="{ background: stat.color }"></div>
            <div class="stat-icon">{{ stat.icon }}</div>
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>

        <!-- Filter Tabs - 滑动效果 -->
        <div class="filter-wrapper">
          <div class="filter-tabs">
            <button v-for="tab in filterTabs" :key="tab.id" class="tab-btn" :class="{ active: activeTab === tab.id }"
              @click="activeTab = tab.id">
              <span class="tab-icon">{{ tab.icon || getTabIcon(tab.id) }}</span>
              <span class="tab-name">{{ tab.name }}</span>
            </button>
          </div>
          <div class="collection-badge" v-if="!loading">
            <span class="badge-dot"></span>
            {{ collectionProgress }}% 收集完成
          </div>
        </div>

        <!-- Cards Grid - 增强卡片效果 -->
        <div class="cards-grid" v-if="!loading">
          <div v-for="card in filteredCards" :key="card.id" class="card-item"
            :class="{ collected: isCardCollected(card.id), rarity: card.rarity }" @click="showCardDetail(card)">
            <div class="card-glow-layer"></div>
            <div class="card-rarity-badge" :class="card.rarity">
              {{ getRarityLabel(card.rarity) }}
            </div>
            <div class="card-image">
              <div class="player-number">{{ card.num || '?' }}</div>
              <div class="card-shine"></div>
            </div>
            <div class="card-info">
              <span class="card-name">{{ card.name }}</span>
              <span class="card-team">{{ card.team }}</span>
              <span class="card-position">{{ card.position }}</span>
            </div>
            <div class="card-stats">
              <div class="stat" v-for="s in statItems" :key="s.key">
                <span class="stat-icon">{{ s.icon }}</span>
                <span class="stat-value">{{ card[s.key] }}</span>
                <div class="stat-bar-mini">
                  <div class="stat-fill-mini" :style="{ width: (Number((card as any)[s.key]) / 100) * 100 + '%' }">
                  </div>
                </div>
              </div>
            </div>
            <div v-if="card.quantity && card.quantity > 1" class="card-quantity">
              <span>✕{{ card.quantity }}</span>
            </div>
            <div v-if="card.quantity === 1" class="card-owned">
              <span>已拥有</span>
            </div>
          </div>
        </div>
        <div v-else class="loading-state">
          <div class="loading-spinner"></div>
          <p>加载卡牌中...</p>
        </div>

        <!-- 空状态 -->
        <div v-if="!loading && filteredCards.length === 0" class="empty-state">
          <div class="empty-icon">🃏</div>
          <h3>暂无卡牌</h3>
          <p>点击右上角抽卡按钮获取你的第一张球星卡</p>
        </div>
      </div>
    </div>

    <!-- Card Detail Modal - 增强弹窗效果 -->
    <Transition name="modal">
      <div class="modal-overlay" v-if="selectedCard" @click="selectedCard = null">
        <div class="card-detail-modal" @click.stop :class="selectedCard.rarity">
          <div class="modal-glow"></div>
          <div class="card-detail-header">
            <span class="detail-rarity" :class="selectedCard.rarity">
              {{ getRarityLabel(selectedCard.rarity) }}
            </span>
            <button class="close-btn" @click="selectedCard = null">✕</button>
          </div>
          <div class="card-detail-image">
            <span class="detail-number">{{ selectedCard.num || '?' }}</span>
          </div>
          <div class="card-detail-info">
            <h2>{{ selectedCard.name }}</h2>
            <p>{{ selectedCard.team }} · {{ selectedCard.position }}</p>
          </div>
          <div class="card-detail-stats">
            <div class="detail-stat" v-for="s in statItems" :key="s.key">
              <span class="stat-icon">{{ s.icon }}</span>
              <span class="stat-name">{{ s.name }}</span>
              <div class="stat-bar">
                <div class="stat-fill" :style="{ width: selectedCard[s.key] + '%' }"></div>
              </div>
              <span class="stat-value">{{ selectedCard[s.key] }}</span>
            </div>
          </div>
          <div v-if="selectedCard.quantity" class="card-detail-footer">
            <span>拥有数量：{{ selectedCard.quantity }}</span>
          </div>
        </div>
      </div>
    </Transition>

    <!-- 抽卡结果弹窗 -->
    <Transition name="modal">
      <div class="draw-result-overlay" v-if="drawResult" @click="drawResult = null">
        <div class="draw-result-modal" @click.stop>
          <div class="draw-result-header">
            <span class="draw-celebrate">🎉</span>
            <h3>抽卡成功！</h3>
            <button class="close-btn" @click="drawResult = null">✕</button>
          </div>
          <div class="draw-result-cards">
            <div v-for="(card, idx) in drawResultCards" :key="idx" class="draw-card" :class="card.rarity">
              <div class="draw-card-number">{{ card.num || '?' }}</div>
              <div class="draw-card-info">
                <strong>{{ card.name }}</strong>
                <span>{{ getRarityLabel(card.rarity) }}</span>
              </div>
            </div>
          </div>
          <div class="draw-result-footer">
            <button class="draw-close-btn" @click="drawResult = null">继续收集</button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import TheNavbar from '@/components/TheNavbar.vue'
import { useUserStore } from '@/stores/user'
import { cardApi } from '@/api/card'

const userStore = useUserStore()

interface Card {
  id: number
  name: string
  team: string
  position: string
  num: string
  rarity: string
  speed: number
  shooting: number
  defense: number
  dribbling: number
  passing: number
  quantity?: number
}

const activeTab = ref('all')
const selectedCard = ref<Card | null>(null)
const cards = ref<Card[]>([])
const loading = ref(true)
const drawLoading = ref(false)
const drawResult = ref<any>(null)
const drawResultCards = ref<any[]>([])

// 修改 statItems 的定义，添加类型约束
const statItems: Array<{ key: keyof Card; name: string; icon: string }> = [
  { key: 'speed', name: '速度', icon: '⚡' },
  { key: 'shooting', name: '射门', icon: '🎯' },
  { key: 'defense', name: '防守', icon: '🛡️' },
  { key: 'dribbling', name: '盘带', icon: '⚽' },
  { key: 'passing', name: '传球', icon: '🎮' }
]

const filterTabs = [
  { id: 'all', name: '全部', icon: '🎴' },
  { id: 'common', name: '普通', icon: '🟢' },
  { id: 'rare', name: '稀有', icon: '🔵' },
  { id: 'legendary', name: '传奇', icon: '🟣' }
]

const getTabIcon = (id: string) => {
  const icons: Record<string, string> = {
    all: '🎴', common: '🟢', rare: '🔵', legendary: '🟣'
  }
  return icons[id] || '📋'
}

// 用户拥有的卡牌数量映射
const userCardMap = ref<Map<number, number>>(new Map())

// 统计数据
const totalCards = computed(() => userCardMap.value.size)
const rareCards = computed(() => {
  let count = 0
  userCardMap.value.forEach((_, cardId) => {
    const card = cards.value.find(c => c.id === cardId)
    if (card?.rarity === 'rare') count++
  })
  return count
})
const legendaryCards = computed(() => {
  let count = 0
  userCardMap.value.forEach((_, cardId) => {
    const card = cards.value.find(c => c.id === cardId)
    if (card?.rarity === 'legendary') count++
  })
  return count
})
const collectionProgress = computed(() => {
  if (cards.value.length === 0) return 0
  return Math.round((totalCards.value / cards.value.length) * 100)
})

const statsData = computed(() => [
  { icon: '📊', value: totalCards.value, label: '已收集', color: '#3b82f6' },
  { icon: '⭐', value: rareCards.value, label: '稀有卡', color: '#8b5cf6' },
  { icon: '🏆', value: legendaryCards.value, label: '传奇卡', color: '#f59e0b' },
  { icon: '🎯', value: collectionProgress.value + '%', label: '收集进度', color: '#10b981' }
])

// 筛选后的卡牌
const filteredCards = computed(() => {
  let result = cards.value
  if (activeTab.value !== 'all') {
    result = result.filter(c => c.rarity === activeTab.value)
  }
  return result.map(card => ({
    ...card,
    quantity: userCardMap.value.get(card.id) || 0
  }))
})

const getRarityLabel = (rarity: string) => {
  switch (rarity) {
    case 'common': return '普通'
    case 'rare': return '稀有'
    case 'legendary': return '传奇'
    default: return rarity
  }
}

const isCardCollected = (cardId: number) => {
  return userCardMap.value.has(cardId)
}

// 加载所有卡牌
const loadCards = async () => {
  loading.value = true
  try {
    const res = await cardApi.getAllCards()
    if (res.data.code === 200) {
      cards.value = res.data.data || []
    }
  } catch (error) {
    console.error('加载卡牌失败:', error)
    ElMessage.error('加载卡牌失败')
  } finally {
    loading.value = false
  }
}

// 加载用户卡册
const loadUserCards = async () => {
  if (!userStore.userId) return
  try {
    const res = await cardApi.getMyCards(userStore.userId)
    if (res.data.code === 200) {
      const userCards = res.data.data || []
      userCardMap.value.clear()
      userCards.forEach((card: any) => {
        userCardMap.value.set(card.id, card.quantity || 1)
      })
    }
  } catch (error) {
    console.error('加载用户卡册失败:', error)
  }
}

// 抽卡包
const drawPack = async () => {
  if (!userStore.isLoggedIn()) {
    ElMessage.warning('请先登录')
    return
  }

  if (userStore.points < 100) {
    ElMessage.warning('积分不足，需要100积分')
    return
  }

  drawLoading.value = true
  try {
    const res = await cardApi.drawPack(userStore.userId)
    if (res.data.code === 200) {
      const drawnCards = res.data.data
      drawResultCards.value = Array.isArray(drawnCards) ? drawnCards : [drawnCards]
      drawResult.value = true
      // 刷新数据
      await loadUserCards()
      await loadCards()
      // 刷新用户积分
      await userStore.fetchUserInfo()

      setTimeout(() => {
        ElMessage.success('卡包抽取成功！')
      }, 300)
    } else {
      ElMessage.error(res.data.msg || '抽卡失败')
    }
  } catch (error) {
    console.error('抽卡失败:', error)
    ElMessage.error('抽卡失败，请稍后重试')
  } finally {
    drawLoading.value = false
  }
}

const showCardDetail = (card: Card) => {
  selectedCard.value = card
}

onMounted(() => {
  loadCards()
  loadUserCards()
})
</script>

<style scoped>
.cards-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #0f0c29 0%, #302b63 50%, #24243e 100%);
}

.cards-content {
  margin-top: 60px;
  padding: 30px 0 60px;
}

.container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}

/* ========== Header ========== */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 40px;
  flex-wrap: wrap;
  gap: 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-icon {
  position: relative;
  width: 64px;
  height: 64px;
  background: linear-gradient(135deg, rgba(255, 215, 0, 0.2), rgba(255, 140, 0, 0.2));
  border-radius: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2rem;
}

.pulse-ring {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 24px;
  background: linear-gradient(135deg, #ffd700, #ff8c00);
  opacity: 0.4;
  animation: pulse-ring 2s infinite;
}

@keyframes pulse-ring {
  0% {
    transform: scale(1);
    opacity: 0.4;
  }

  50% {
    transform: scale(1.1);
    opacity: 0.2;
  }

  100% {
    transform: scale(1);
    opacity: 0.4;
  }
}

.header-text h1 {
  font-size: 2rem;
  font-weight: 700;
  background: linear-gradient(135deg, #ffd700, #ff8c00);
  background-clip: text;
  -webkit-background-clip: text;
  color: transparent;
  margin-bottom: 4px;
}

.header-text p {
  color: rgba(255, 255, 255, 0.6);
  font-size: 0.9rem;
}

.draw-pack-btn {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 28px;
  background: linear-gradient(135deg, #ffd700, #ff8c00);
  border: none;
  border-radius: 60px;
  cursor: pointer;
  font-weight: bold;
  transition: all 0.3s ease;
  box-shadow: 0 4px 20px rgba(255, 140, 0, 0.4);
}

.draw-pack-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(255, 140, 0, 0.6);
}

.draw-pack-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-icon {
  font-size: 1.3rem;
}

.btn-text {
  font-size: 1rem;
}

.btn-cost {
  padding: 4px 10px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 30px;
  font-size: 0.8rem;
}

/* ========== Stats Cards ========== */
.stats-section {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 40px;
}

.stat-card {
  position: relative;
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(10px);
  border-radius: 24px;
  padding: 20px;
  text-align: center;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.1);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  border-color: rgba(255, 215, 0, 0.3);
}

.stat-glow {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 3px;
}

.stat-icon {
  font-size: 2rem;
  margin-bottom: 8px;
}

.stat-value {
  display: block;
  font-size: 2rem;
  font-weight: 800;
  background: linear-gradient(135deg, #fff, #ffd700);
  background-clip: text;
  -webkit-background-clip: text;
  color: transparent;
}

.stat-label {
  color: rgba(255, 255, 255, 0.6);
  font-size: 0.85rem;
  margin-top: 4px;
}

/* ========== Filter Wrapper ========== */
.filter-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  flex-wrap: wrap;
  gap: 16px;
}

.filter-tabs {
  display: flex;
  gap: 12px;
  background: rgba(255, 255, 255, 0.05);
  padding: 6px;
  border-radius: 60px;
}

.tab-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 24px;
  background: transparent;
  border: none;
  border-radius: 50px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.7);
  transition: all 0.3s ease;
}

.tab-btn:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.1);
}

.tab-btn.active {
  background: linear-gradient(135deg, #ffd700, #ff8c00);
  color: #1a1a2e;
  box-shadow: 0 4px 15px rgba(255, 140, 0, 0.3);
}

.collection-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 20px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 40px;
  color: #ffd700;
  font-size: 0.85rem;
  font-weight: 500;
}

.badge-dot {
  width: 8px;
  height: 8px;
  background: #10b981;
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
    opacity: 0.4;
    transform: scale(1.2);
  }
}

/* ========== Cards Grid ========== */
.cards-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
  margin-bottom: 40px;
}

.card-item {
  position: relative;
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(12px);
  border-radius: 20px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.2, 0.8, 0.4, 1);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.card-item:hover {
  transform: translateY(-8px) scale(1.02);
  border-color: rgba(255, 215, 0, 0.4);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.3);
}

.card-item.rarity-legendary {
  border-color: rgba(255, 215, 0, 0.4);
}

.card-item.collected {
  border: 2px solid #ffd700;
}

.card-glow-layer {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle at 30% 20%, rgba(255, 215, 0, 0.15), transparent);
  opacity: 0;
  transition: opacity 0.4s ease;
}

.card-item:hover .card-glow-layer {
  opacity: 1;
}

.card-rarity-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 0.7rem;
  font-weight: 600;
  z-index: 2;
}

.card-rarity-badge.common {
  background: rgba(100, 116, 139, 0.8);
  color: #cbd5e1;
}

.card-rarity-badge.rare {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
}

.card-rarity-badge.legendary {
  background: linear-gradient(135deg, #f093fb, #f5576c);
  color: #fff;
}

.card-image {
  padding: 30px 20px 20px;
  text-align: center;
  position: relative;
}

.player-number {
  font-size: 3.5rem;
  font-weight: 800;
  background: linear-gradient(135deg, #ffd700, #ff8c00);
  background-clip: text;
  -webkit-background-clip: text;
  color: transparent;
  text-shadow: 0 2px 10px rgba(255, 215, 0, 0.3);
}

.card-shine {
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.6s ease;
}

.card-item:hover .card-shine {
  left: 100%;
}

.card-info {
  padding: 0 16px 12px;
  text-align: center;
}

.card-name {
  display: block;
  font-weight: 700;
  color: #fff;
  margin-bottom: 4px;
}

.card-team {
  display: block;
  color: rgba(255, 255, 255, 0.6);
  font-size: 0.8rem;
}

.card-position {
  display: inline-block;
  padding: 2px 8px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  font-size: 0.7rem;
  color: rgba(255, 255, 255, 0.7);
  margin-top: 6px;
}

.card-stats {
  display: flex;
  justify-content: space-between;
  padding: 12px 16px;
  background: rgba(0, 0, 0, 0.3);
  gap: 8px;
}

.card-stats .stat {
  flex: 1;
  text-align: center;
}

.stat-icon {
  font-size: 0.9rem;
  display: block;
  margin-bottom: 2px;
}

.stat-value {
  font-size: 0.8rem;
  font-weight: 600;
  color: #ffd700;
}

.stat-bar-mini {
  height: 2px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 1px;
  margin-top: 4px;
  overflow: hidden;
}

.stat-fill-mini {
  height: 100%;
  background: linear-gradient(90deg, #ffd700, #ff8c00);
  border-radius: 1px;
}

.card-quantity {
  position: absolute;
  bottom: 8px;
  right: 12px;
  background: linear-gradient(135deg, #ffd700, #ff8c00);
  padding: 2px 8px;
  border-radius: 20px;
  font-size: 0.7rem;
  font-weight: 600;
  color: #1a1a2e;
}

.card-owned {
  position: absolute;
  bottom: 8px;
  right: 12px;
  background: rgba(16, 185, 129, 0.8);
  padding: 2px 8px;
  border-radius: 20px;
  font-size: 0.65rem;
  font-weight: 500;
  color: #fff;
}

/* ========== Loading State ========== */
.loading-state {
  text-align: center;
  padding: 80px;
  color: rgba(255, 255, 255, 0.6);
}

.loading-spinner {
  width: 48px;
  height: 48px;
  border: 3px solid rgba(255, 255, 255, 0.1);
  border-top-color: #ffd700;
  border-radius: 50%;
  margin: 0 auto 16px;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

/* ========== Empty State ========== */
.empty-state {
  text-align: center;
  padding: 80px 20px;
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-state h3 {
  color: #fff;
  margin-bottom: 8px;
}

.empty-state p {
  color: rgba(255, 255, 255, 0.5);
}

/* ========== Modal ========== */
.modal-enter-active,
.modal-leave-active {
  transition: all 0.3s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
  transform: scale(0.96);
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.8);
  backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2000;
}

.card-detail-modal {
  position: relative;
  background: linear-gradient(135deg, #1a1a2e, #16213e);
  border-radius: 28px;
  width: 90%;
  max-width: 420px;
  overflow: hidden;
  border: 1px solid rgba(255, 215, 0, 0.2);
}

.card-detail-modal.legendary {
  border-color: rgba(255, 215, 0, 0.5);
  box-shadow: 0 0 30px rgba(255, 215, 0, 0.2);
}

.modal-glow {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle at 30% 20%, rgba(255, 215, 0, 0.1), transparent);
  pointer-events: none;
}

.card-detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.detail-rarity {
  padding: 4px 14px;
  border-radius: 20px;
  font-weight: 600;
  font-size: 0.8rem;
}

.detail-rarity.common {
  background: #475569;
  color: #cbd5e1;
}

.detail-rarity.rare {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
}

.detail-rarity.legendary {
  background: linear-gradient(135deg, #f093fb, #f5576c);
  color: #fff;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: rgba(255, 255, 255, 0.6);
  transition: all 0.2s;
}

.close-btn:hover {
  color: #ffd700;
}

.card-detail-image {
  padding: 40px;
  text-align: center;
}

.detail-number {
  font-size: 5rem;
  font-weight: 800;
  background: linear-gradient(135deg, #ffd700, #ff8c00);
  background-clip: text;
  -webkit-background-clip: text;
  color: transparent;
}

.card-detail-info {
  text-align: center;
  padding: 0 20px 20px;
}

.card-detail-info h2 {
  color: #fff;
  margin-bottom: 6px;
}

.card-detail-info p {
  color: rgba(255, 255, 255, 0.6);
}

.card-detail-stats {
  padding: 0 20px 20px;
}

.detail-stat {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.detail-stat .stat-icon {
  font-size: 1.1rem;
  width: 28px;
}

.detail-stat .stat-name {
  width: 40px;
  font-size: 0.8rem;
  color: rgba(255, 255, 255, 0.6);
}

.stat-bar {
  flex: 1;
  height: 6px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 3px;
  overflow: hidden;
}

.stat-fill {
  height: 100%;
  background: linear-gradient(90deg, #ffd700, #ff8c00);
  border-radius: 3px;
}

.detail-stat .stat-value {
  width: 35px;
  text-align: right;
  font-weight: 600;
  color: #ffd700;
}

.card-detail-footer {
  padding: 16px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  text-align: center;
  color: rgba(255, 255, 255, 0.6);
}

/* ========== Draw Result Modal ========== */
.draw-result-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.85);
  backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2100;
}

.draw-result-modal {
  background: linear-gradient(135deg, #1a1a2e, #16213e);
  border-radius: 28px;
  width: 90%;
  max-width: 500px;
  overflow: hidden;
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.draw-result-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  background: linear-gradient(135deg, rgba(255, 215, 0, 0.1), transparent);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.draw-celebrate {
  font-size: 1.8rem;
}

.draw-result-header h3 {
  color: #ffd700;
  margin: 0;
}

.draw-result-cards {
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.draw-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  border-left: 4px solid;
  transition: all 0.3s;
}

.draw-card.common {
  border-left-color: #64748b;
}

.draw-card.rare {
  border-left-color: #8b5cf6;
}

.draw-card.legendary {
  border-left-color: #f59e0b;
}

.draw-card-number {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, rgba(255, 215, 0, 0.2), rgba(255, 140, 0, 0.2));
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.3rem;
  font-weight: bold;
  color: #ffd700;
}

.draw-card-info {
  flex: 1;
}

.draw-card-info strong {
  display: block;
  color: #fff;
  margin-bottom: 4px;
}

.draw-card-info span {
  font-size: 0.7rem;
  color: rgba(255, 255, 255, 0.5);
}

.draw-result-footer {
  padding: 20px 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  text-align: center;
}

.draw-close-btn {
  padding: 12px 32px;
  background: linear-gradient(135deg, #ffd700, #ff8c00);
  border: none;
  border-radius: 40px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.draw-close-btn:hover {
  transform: scale(1.02);
  box-shadow: 0 4px 15px rgba(255, 140, 0, 0.4);
}

/* ========== Responsive ========== */
@media (max-width: 768px) {
  .stats-section {
    grid-template-columns: repeat(2, 1fr);
  }

  .page-header {
    flex-direction: column;
    text-align: center;
  }

  .filter-wrapper {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-tabs {
    justify-content: center;
  }

  .draw-pack-btn {
    width: 100%;
    justify-content: center;
  }

  .cards-grid {
    grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  }
}

@media (max-width: 576px) {
  .stats-section {
    grid-template-columns: 1fr;
  }

  .cards-grid {
    grid-template-columns: 1fr;
  }
}
</style>
