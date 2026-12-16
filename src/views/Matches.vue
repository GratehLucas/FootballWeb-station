<template>
  <div class="matches-page">
    <TheNavbar />

    <main class="matches-main">
      <div class="container">
        <!-- Hero Section -->
        <div class="hero-section">
          <div class="hero-content">
            <div class="live-indicator-group">
              <span class="live-pulse"></span>
              <span class="live-text">LIVE SPORTS</span>
              <span class="live-date">{{ formattedDate }}</span>
            </div>
            <h1 class="hero-title">
              赛事<span class="title-accent">中心</span>
            </h1>
            <p class="hero-subtitle">五大联赛 · 中超 · 巅峰对决</p>
          </div>
          <div class="hero-stats">
            <div class="stat-item">
              <span class="stat-value">{{ totalMatches }}</span>
              <span class="stat-label">今日赛事</span>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <span class="stat-value">{{ liveCount }}</span>
              <span class="stat-label">进行中</span>
            </div>
          </div>
        </div>

        <!-- Filter Bar - Glassmorphism -->
        <div class="filter-bar">
          <div class="filter-scroll">
            <button v-for="league in leagues" :key="league.value" class="filter-chip"
              :class="{ active: filters.leagueType === league.value }" @click="setLeagueFilter(league.value)">
              <span class="chip-emoji">{{ league.emoji }}</span>
              <span>{{ league.label }}</span>
            </button>
          </div>
          <div class="filter-divider"></div>
          <div class="status-group">
            <button v-for="status in statuses" :key="status.value" class="status-chip"
              :class="{ active: filters.status === status.value }" @click="setStatusFilter(status.value)">
              {{ status.label }}
            </button>
          </div>
        </div>

        <!-- Loading State - Skeleton Grid -->
        <div v-if="loading" class="matches-grid">
          <div v-for="i in 8" :key="i" class="skeleton-card">
            <div class="skeleton-badge"></div>
            <div class="skeleton-league"></div>
            <div class="skeleton-teams">
              <div class="skeleton-team"></div>
              <div class="skeleton-vs"></div>
              <div class="skeleton-team"></div>
            </div>
            <div class="skeleton-footer"></div>
          </div>
        </div>

        <!-- Matches Grid -->
        <div v-else class="matches-grid">
          <TransitionGroup name="card-list" appear>
            <div v-for="match in matches" :key="match.id" class="match-card" :data-status="match.status">
              <!-- Status Badge -->
              <div class="status-badge" :class="getStatusClass(match.status)">
                <span class="badge-dot" v-if="match.status === 1"></span>
                {{ getStatusText(match.status) }}
              </div>

              <!-- League Info -->
              <div class="league-info">
                <span class="league-flag">{{ getLeagueFlag(match.leagueType || match.leagueName) }}</span>
                <span class="league-name">{{ getLeagueShortName(match.leagueType || match.leagueName) }}</span>
              </div>

              <!-- Teams -->
              <div class="teams-container">
                <div class="team team-home">
                  <div class="team-avatar">
                    <span class="avatar-emoji">{{ getTeamFlag(match.team1) }}</span>
                  </div>
                  <div class="team-details">
                    <span class="team-name">{{ match.team1 }}</span>
                    <span class="team-score" v-if="match.status !== 0">{{ match.team1Score || 0 }}</span>
                  </div>
                </div>

                <div class="match-meta">
                  <div class="vs-ring">VS</div>
                  <div class="match-time">{{ match.timeStart }}</div>
                </div>

                <div class="team team-away">
                  <div class="team-details">
                    <span class="team-name">{{ match.team2 }}</span>
                    <span class="team-score" v-if="match.status !== 0">{{ match.team2Score || 0 }}</span>
                  </div>
                  <div class="team-avatar">
                    <span class="avatar-emoji">{{ getTeamFlag(match.team2) }}</span>
                  </div>
                </div>
              </div>

              <!-- Date -->
              <div class="match-date">
                <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="3" y="4" width="18" height="18" rx="2" ry="2"></rect>
                  <line x1="8" y1="2" x2="8" y2="6"></line>
                  <line x1="16" y1="2" x2="16" y2="6"></line>
                  <line x1="3" y1="10" x2="21" y2="10"></line>
                </svg>
                {{ match.matchDate }}
              </div>

              <!-- Vote Section (Upcoming) -->
              <div class="vote-section" v-if="match.status === 0">
                <div class="vote-progress">
                  <div class="progress-bar-container">
                    <div class="progress-bar home-progress"
                      :style="{ width: getPercentage(match.team1Votes, match.team2Votes) + '%' }">
                      <div class="progress-shimmer"></div>
                    </div>
                  </div>
                  <div class="vote-stats">
                    <span class="stat-home">
                      <span class="stat-icon">⚡</span>
                      {{ match.team1Votes || 0 }}
                    </span>
                    <span class="stat-away">
                      {{ match.team2Votes || 0 }}
                      <span class="stat-icon">⚡</span>
                    </span>
                  </div>
                </div>
                <div class="vote-actions">
                  <button class="vote-button" :class="{ active: match.userVoted === 'team1' }"
                    @click="vote(match.id, 'team1')">
                    <span>{{ match.team1 }}</span>
                    <span class="vote-arrow">→</span>
                  </button>
                  <button class="vote-button" :class="{ active: match.userVoted === 'team2' }"
                    @click="vote(match.id, 'team2')">
                    <span class="vote-arrow">←</span>
                    <span>{{ match.team2 }}</span>
                  </button>
                </div>
              </div>

              <!-- Result Section (Finished/Live) -->
              <div class="result-section" v-else>
                <div class="result-card" :class="getResultCardClass(match)">
                  <div class="result-score">
                    <span>{{ match.team1Score || 0 }}</span>
                    <span class="result-sep">:</span>
                    <span>{{ match.team2Score || 0 }}</span>
                  </div>
                  <div class="result-winner">
                    <template v-if="match.status === 2">
                      <span class="winner-badge" :class="getWinnerClass(match)">
                        {{ getWinnerText(match) }}
                      </span>
                    </template>
                    <template v-else>
                      <span class="live-badge-sm">
                        <span class="live-dot"></span>
                        LIVE
                      </span>
                    </template>
                  </div>
                </div>
              </div>
            </div>
          </TransitionGroup>

          <!-- Empty State -->
          <div v-if="matches.length === 0" class="empty-state">
            <div class="empty-animation">
              <div class="empty-circle"></div>
              <div class="empty-emoji">⚽</div>
            </div>
            <h3>暂无赛事</h3>
            <p>试试调整筛选条件</p>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import TheNavbar from '@/components/TheNavbar.vue'
import { matchApi } from '@/api/match'
import { voteApi } from '@/api/vote'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const matches = ref<any[]>([])
const loading = ref(true)

const filters = reactive({
  leagueType: '',
  status: ''
})

const leagues = [
  { value: '', label: '全部', emoji: '🌍' },
  { value: 'premier', label: '英超', emoji: '🏴󠁧󠁢󠁥󠁮󠁧󠁿' },
  { value: 'la_liga', label: '西甲', emoji: '🇪🇸' },
  { value: 'serie_a', label: '意甲', emoji: '🇮🇹' },
  { value: 'bundesliga', label: '德甲', emoji: '🇩🇪' },
  { value: 'ligue_1', label: '法甲', emoji: '🇫🇷' },
  { value: 'csl', label: '中超', emoji: '🇨🇳' }
]

const statuses = [
  { value: '', label: '全部' },
  { value: '0', label: '未开始' },
  { value: '1', label: '进行中' },
  { value: '2', label: '已结束' }
]

const formattedDate = computed(() => {
  const date = new Date()
  return `${date.getMonth() + 1}/${date.getDate()}`
})

const totalMatches = computed(() => matches.value.length)
const liveCount = computed(() => matches.value.filter(m => m.status === 1).length)

const setLeagueFilter = (league: string) => {
  filters.leagueType = league
  loadMatches()
}

const setStatusFilter = (status: string) => {
  filters.status = status
  loadMatches()
}

const getTeamFlag = (teamName: string) => {
  const flags: Record<string, string> = {
    '曼联': '🔴', '利物浦': '🔴', '阿森纳': '🔴', '曼城': '🔵',
    '皇家马德里': '⚪', '巴塞罗那': '🔵', '马德里竞技': '🔴', '塞维利亚': '🔴',
    'AC米兰': '🔴', '尤文图斯': '⚫', '国际米兰': '🔵',
    '拜仁慕尼黑': '🔴', '多特蒙德': '🟡', 'RB莱比锡': '🔴', '勒沃库森': '🔴',
    '巴黎圣日耳曼': '🔵', '马赛': '🔵',
    '广州队': '🔴', '北京国安': '🟢', '上海海港': '🔵', '山东泰山': '🔴'
  }
  return flags[teamName] || '⚽'
}

const getLeagueFlag = (league: string) => {
  const flags: Record<string, string> = {
    'premier': '🏴󠁧󠁢󠁥󠁮󠁧󠁿', '英超': '🏴󠁧󠁢󠁥󠁮󠁧󠁿',
    'la_liga': '🇪🇸', '西甲': '🇪🇸',
    'serie_a': '🇮🇹', '意甲': '🇮🇹',
    'bundesliga': '🇩🇪', '德甲': '🇩🇪',
    'ligue_1': '🇫🇷', '法甲': '🇫🇷',
    'csl': '🇨🇳', '中超': '🇨🇳'
  }
  return flags[league] || '🏆'
}

const getLeagueShortName = (league: string) => {
  const names: Record<string, string> = {
    'premier': '英超', '英超': '英超',
    'la_liga': '西甲', '西甲': '西甲',
    'serie_a': '意甲', '意甲': '意甲',
    'bundesliga': '德甲', '德甲': '德甲',
    'ligue_1': '法甲', '法甲': '法甲',
    'csl': '中超', '中超': '中超'
  }
  return names[league] || league?.slice(0, 4) || '联赛'
}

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

const getPercentage = (votes1: number = 0, votes2: number = 0) => {
  const total = votes1 + votes2
  if (total === 0) return 50
  return (votes1 / total) * 100
}

const getWinnerClass = (match: any) => {
  if (match.team1Score > match.team2Score) return 'home-win'
  if (match.team1Score < match.team2Score) return 'away-win'
  return 'draw'
}

const getWinnerText = (match: any) => {
  if (match.team1Score > match.team2Score) return `${match.team1} 获胜`
  if (match.team1Score < match.team2Score) return `${match.team2} 获胜`
  return '平局'
}

const getResultCardClass = (match: any) => {
  if (match.status === 1) return 'live-result'
  if (match.team1Score > match.team2Score) return 'home-win-result'
  if (match.team1Score < match.team2Score) return 'away-win-result'
  return 'draw-result'
}

const loadMatches = async () => {
  console.log('第一场比赛数据:', matches.value[0])
  loading.value = true
  try {
    const params: any = {}
    if (filters.leagueType) params.league = filters.leagueType
    if (filters.status !== '') params.status = filters.status

    const res = await matchApi.getList(params)
    if (res.data.code === 200) {
      let matchData = res.data.data || []

      if (userStore.favoriteTeam) {
        const favorite = matchData.filter((m: any) =>
          m.team1 === userStore.favoriteTeam || m.team2 === userStore.favoriteTeam
        )
        const other = matchData.filter((m: any) =>
          m.team1 !== userStore.favoriteTeam && m.team2 !== userStore.favoriteTeam
        )
        matchData = [...favorite, ...other]
      }

      matches.value = matchData
      console.log('加载完成，比赛数量:', matches.value.length)
      console.log('第一场比赛:', matches.value[0])
      console.log('matchData 类型:', Array.isArray(matchData))
      console.log('matchData 长度:', matchData.length)
      console.log('matchData 前3条:', matchData.slice(0, 3))

      if (userStore.isLoggedIn()) {
        for (const match of matches.value) {
          if (match.status === 0) {
            try {
              const statusRes = await voteApi.getStatus(userStore.userId, match.id)
              if (statusRes.data.code === 200 && statusRes.data.data) {
                match.userVoted = statusRes.data.data === match.team1 ? 'team1' : 'team2'
              }
            } catch (e) {
              console.error('获取投票状态失败', e)
            }
          }
        }
      }
    }
  } catch (error) {
    console.error('加载比赛失败:', error)
    ElMessage.error('加载比赛数据失败')
  } finally {
    loading.value = false
  }
}

const vote = async (matchId: number, team: string) => {
  if (!userStore.isLoggedIn()) {
    ElMessage.warning('请先登录')
    return
  }

  const match = matches.value.find(m => m.id === matchId)
  if (!match) return

  const voteTeam = team === 'team1' ? match.team1 : match.team2

  try {
    const res = await voteApi.doVote(userStore.userId, matchId, voteTeam)
    if (res.data.code === 200) {
      ElMessage.success(res.data.msg || '投票成功')
      loadMatches()
    } else {
      ElMessage.error(res.data.msg || '投票失败')
    }
  } catch (error) {
    console.error('投票失败:', error)
    ElMessage.error('投票失败，请稍后重试')
  }
}

onMounted(() => {
  loadMatches()
})
</script>

<style scoped>
/* ----- Modern Reset & Variables ----- */
.matches-page {
  --bg-primary: #0a0c12;
  --bg-secondary: #11141c;
  --bg-card: #151922;
  --border-subtle: rgba(255, 255, 255, 0.06);
  --border-medium: rgba(255, 255, 255, 0.1);
  --text-primary: #f0f3fa;
  --text-secondary: #8b92a8;
  --text-muted: #5b647b;
  --accent-blue: #3b82f6;
  --accent-blue-glow: rgba(59, 130, 246, 0.3);
  --accent-red: #ef4444;
  --accent-green: #10b981;
  --accent-purple: #8b5cf6;
  --gradient-blue: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  --gradient-card: linear-gradient(135deg, #151922 0%, #11141c 100%);
  --shadow-card: 0 8px 24px rgba(0, 0, 0, 0.3);
  --shadow-hover: 0 20px 32px -12px rgba(0, 0, 0, 0.5);
}

.matches-page {
  min-height: 100vh;
  background: var(--bg-primary);
  background-image: radial-gradient(circle at 10% 20%, rgba(59, 130, 246, 0.03) 0%, transparent 50%);
}

/* Main Layout */
.matches-main {
  margin-top: 60px;
  padding: 40px 0 80px;
}

.container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 32px;
}

/* Hero Section */
.hero-section {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 48px;
  flex-wrap: wrap;
  gap: 24px;
}

.live-indicator-group {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.live-pulse {
  width: 8px;
  height: 8px;
  background: var(--accent-red);
  border-radius: 50%;
  animation: pulse-red 1.2s infinite;
}

@keyframes pulse-red {

  0%,
  100% {
    opacity: 1;
    transform: scale(1);
  }

  50% {
    opacity: 0.4;
    transform: scale(1.3);
  }
}

.live-text {
  font-size: 0.7rem;
  font-weight: 700;
  letter-spacing: 2px;
  color: var(--accent-red);
  text-transform: uppercase;
}

.live-date {
  font-size: 0.7rem;
  color: var(--text-muted);
  background: rgba(255, 255, 255, 0.05);
  padding: 2px 10px;
  border-radius: 20px;
}

.hero-title {
  font-size: 2.8rem;
  font-weight: 800;
  letter-spacing: -0.02em;
  background: linear-gradient(135deg, #fff 0%, var(--text-secondary) 100%);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  margin-bottom: 12px;
}

.title-accent {
  background: var(--gradient-blue);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.hero-subtitle {
  color: var(--text-secondary);
  font-size: 0.9rem;
}

.hero-stats {
  display: flex;
  align-items: center;
  gap: 24px;
  background: rgba(255, 255, 255, 0.03);
  backdrop-filter: blur(10px);
  padding: 12px 28px;
  border-radius: 60px;
  border: 1px solid var(--border-subtle);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 1.5rem;
  font-weight: 800;
  color: white;
}

.stat-label {
  font-size: 0.7rem;
  color: var(--text-muted);
  text-transform: uppercase;
}

.stat-divider {
  width: 1px;
  height: 30px;
  background: var(--border-subtle);
}

/* Filter Bar */
.filter-bar {
  background: var(--bg-secondary);
  border-radius: 60px;
  padding: 8px 16px;
  margin-bottom: 40px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  border: 1px solid var(--border-subtle);
  backdrop-filter: blur(10px);
}

.filter-scroll {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  flex: 1;
}

.filter-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 20px;
  background: transparent;
  border: none;
  border-radius: 40px;
  font-size: 0.85rem;
  font-weight: 500;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.2s ease;
}

.filter-chip:hover {
  background: rgba(255, 255, 255, 0.05);
  color: white;
}

.filter-chip.active {
  background: var(--gradient-blue);
  color: white;
  box-shadow: 0 4px 12px var(--accent-blue-glow);
}

.chip-emoji {
  font-size: 1rem;
}

.filter-divider {
  width: 1px;
  height: 32px;
  background: var(--border-subtle);
}

.status-group {
  display: flex;
  gap: 8px;
}

.status-chip {
  padding: 8px 20px;
  background: transparent;
  border: 1px solid var(--border-subtle);
  border-radius: 40px;
  font-size: 0.8rem;
  font-weight: 500;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.2s ease;
}

.status-chip:hover {
  border-color: var(--accent-blue);
  color: white;
}

.status-chip.active {
  background: var(--accent-blue);
  border-color: var(--accent-blue);
  color: white;
}

/* Matches Grid */
.matches-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 24px;
}

/* Card Styles */
.match-card {
  background: var(--bg-card);
  border-radius: 28px;
  padding: 24px;
  position: relative;
  transition: all 0.35s cubic-bezier(0.2, 0, 0, 1);
  border: 1px solid var(--border-subtle);
  backdrop-filter: blur(4px);
}

.match-card:hover {
  transform: translateY(-6px);
  border-color: var(--accent-blue);
  box-shadow: var(--shadow-hover);
}

/* Status Badge */
.status-badge {
  position: absolute;
  top: 20px;
  right: 20px;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 5px 14px;
  border-radius: 30px;
  font-size: 0.7rem;
  font-weight: 700;
  letter-spacing: 0.5px;
  backdrop-filter: blur(4px);
}

.status-badge.live {
  background: rgba(239, 68, 68, 0.15);
  color: var(--accent-red);
  border: 1px solid rgba(239, 68, 68, 0.3);
}

.badge-dot {
  width: 6px;
  height: 6px;
  background: var(--accent-red);
  border-radius: 50%;
  animation: pulse-red 1s infinite;
}

.status-badge.upcoming {
  background: rgba(59, 130, 246, 0.1);
  color: var(--accent-blue);
  border: 1px solid rgba(59, 130, 246, 0.2);
}

.status-badge.finished {
  background: rgba(100, 116, 139, 0.15);
  color: var(--text-muted);
  border: 1px solid var(--border-subtle);
}

/* League Info */
.league-info {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  background: rgba(255, 255, 255, 0.04);
  padding: 6px 14px;
  border-radius: 40px;
  margin-bottom: 24px;
}

.league-flag {
  font-size: 0.9rem;
}

.league-name {
  font-size: 0.75rem;
  font-weight: 600;
  color: var(--text-secondary);
}

/* Teams Container */
.teams-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.team {
  display: flex;
  align-items: center;
  gap: 14px;
  flex: 1;
}

.team-home {
  justify-content: flex-start;
}

.team-away {
  justify-content: flex-end;
}

.team-avatar {
  width: 52px;
  height: 52px;
  background: linear-gradient(135deg, #1e293b 0%, #0f172a 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.avatar-emoji {
  font-size: 1.6rem;
}

.team-details {
  display: flex;
  flex-direction: column;
}

.team-away .team-details {
  align-items: flex-end;
}

.team-name {
  font-weight: 600;
  font-size: 0.8rem;
  color: var(--text-primary);
}

.team-score {
  font-size: 1.8rem;
  font-weight: 800;
  color: var(--accent-blue);
  line-height: 1;
  margin-top: 4px;
}

/* Match Meta */
.match-meta {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 0 16px;
}

.vs-ring {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 50%;
  font-size: 0.8rem;
  font-weight: 800;
  color: var(--text-muted);
  letter-spacing: 1px;
}

.match-time {
  font-size: 0.7rem;
  color: var(--text-muted);
  background: rgb(178, 180, 181);
  padding: 3px 10px;
  border-radius: 20px;
}

/* Match Date */
.match-date {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 0.7rem;
  color: var(--text-muted);
  margin-bottom: 20px;
  padding-top: 12px;
  border-top: 1px solid var(--border-subtle);
}

/* Vote Section */
.vote-section {
  margin-top: 8px;
}

.vote-progress {
  margin-bottom: 16px;
}

.progress-bar-container {
  height: 6px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 10px;
}

.progress-bar {
  height: 100%;
  background: var(--gradient-blue);
  border-radius: 10px;
  position: relative;
  overflow: hidden;
  transition: width 0.4s cubic-bezier(0.2, 0.9, 0.4, 1.1);
}

.progress-shimmer {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  animation: shimmer 1.5s infinite;
}

@keyframes shimmer {
  0% {
    transform: translateX(-100%);
  }

  100% {
    transform: translateX(100%);
  }
}

.vote-stats {
  display: flex;
  justify-content: space-between;
  font-size: 0.7rem;
  font-weight: 600;
}

.stat-home {
  color: var(--accent-blue);
}

.stat-away {
  color: var(--accent-purple);
}

.stat-icon {
  opacity: 0.7;
}

.vote-actions {
  display: flex;
  gap: 12px;
}

.vote-button {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 16px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid var(--border-subtle);
  border-radius: 40px;
  font-size: 0.75rem;
  font-weight: 500;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.2s ease;
}

.vote-button:hover {
  background: rgba(59, 130, 246, 0.1);
  border-color: var(--accent-blue);
}

.vote-button.active {
  background: var(--gradient-blue);
  border-color: transparent;
  color: white;
  box-shadow: 0 4px 12px var(--accent-blue-glow);
}

.vote-arrow {
  font-size: 0.8rem;
  opacity: 0.7;
}

/* Result Section */
.result-section {
  margin-top: 8px;
}

.result-card {
  background: rgba(255, 255, 255, 0.04);
  border-radius: 20px;
  padding: 16px;
  text-align: center;
  border: 1px solid var(--border-subtle);
}

.result-card.live-result {
  background: rgba(239, 68, 68, 0.08);
  border-color: rgba(239, 68, 68, 0.2);
}

.result-card.home-win-result {
  background: rgba(59, 130, 246, 0.06);
  border-color: rgba(59, 130, 246, 0.15);
}

.result-card.away-win-result {
  background: rgba(139, 92, 246, 0.06);
  border-color: rgba(139, 92, 246, 0.15);
}

.result-card.draw-result {
  background: rgba(100, 116, 139, 0.06);
  border-color: var(--border-subtle);
}

.result-score {
  font-size: 2rem;
  font-weight: 800;
  color: white;
  display: flex;
  justify-content: center;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 8px;
}

.result-sep {
  color: var(--text-muted);
  font-weight: 600;
}

.result-winner {
  font-size: 0.7rem;
}

.winner-badge {
  display: inline-block;
  padding: 4px 14px;
  border-radius: 30px;
  font-weight: 600;
}

.winner-badge.home-win {
  background: rgba(59, 130, 246, 0.15);
  color: var(--accent-blue);
}

.winner-badge.away-win {
  background: rgba(139, 92, 246, 0.15);
  color: var(--accent-purple);
}

.winner-badge.draw {
  background: rgba(100, 116, 139, 0.15);
  color: var(--text-muted);
}

.live-badge-sm {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: rgba(239, 68, 68, 0.15);
  padding: 4px 14px;
  border-radius: 30px;
  color: var(--accent-red);
  font-weight: 700;
}

.live-dot {
  width: 6px;
  height: 6px;
  background: var(--accent-red);
  border-radius: 50%;
  animation: pulse-red 1s infinite;
}

/* Skeleton Loading */
.skeleton-card {
  background: var(--bg-card);
  border-radius: 28px;
  padding: 24px;
  border: 1px solid var(--border-subtle);
  animation: skeleton-pulse 1.5s ease-in-out infinite;
}

@keyframes skeleton-pulse {

  0%,
  100% {
    opacity: 1;
  }

  50% {
    opacity: 0.6;
  }
}

.skeleton-badge {
  width: 70px;
  height: 26px;
  background: rgba(255, 255, 255, 0.06);
  border-radius: 30px;
  position: absolute;
  top: 20px;
  right: 20px;
}

.skeleton-league {
  width: 80px;
  height: 28px;
  background: rgba(255, 255, 255, 0.06);
  border-radius: 40px;
  margin-bottom: 24px;
}

.skeleton-teams {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.skeleton-team {
  width: 100px;
  height: 60px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
}

.skeleton-vs {
  width: 50px;
  height: 40px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 30px;
}

.skeleton-footer {
  width: 100%;
  height: 60px;
  background: rgba(255, 255, 255, 0.04);
  border-radius: 20px;
}

/* Empty State */
.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 80px 20px;
  background: var(--bg-card);
  border-radius: 40px;
  border: 1px solid var(--border-subtle);
}

.empty-animation {
  position: relative;
  display: inline-block;
  margin-bottom: 24px;
}

.empty-circle {
  width: 100px;
  height: 100px;
  border: 2px dashed var(--border-medium);
  border-radius: 50%;
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation: spin 8s linear infinite;
}

@keyframes spin {
  from {
    transform: translate(-50%, -50%) rotate(0deg);
  }

  to {
    transform: translate(-50%, -50%) rotate(360deg);
  }
}

.empty-emoji {
  font-size: 4rem;
  position: relative;
  z-index: 1;
}

.empty-state h3 {
  color: var(--text-primary);
  font-size: 1.2rem;
  margin-bottom: 8px;
}

.empty-state p {
  color: var(--text-muted);
  font-size: 0.85rem;
}

/* Transitions */
.card-list-move,
.card-list-enter-active,
.card-list-leave-active {
  transition: all 0.4s ease;
}

.card-list-enter-from {
  opacity: 0;
  transform: translateY(30px);
}

.card-list-leave-to {
  opacity: 0;
  transform: translateY(-30px);
}

/* Responsive */
@media (max-width: 860px) {
  .container {
    padding: 0 20px;
  }

  .matches-grid {
    grid-template-columns: 1fr;
  }

  .hero-title {
    font-size: 2rem;
  }

  .filter-bar {
    border-radius: 28px;
    flex-direction: column;
    align-items: stretch;
  }

  .filter-divider {
    display: none;
  }

  .status-group {
    justify-content: center;
  }

  .filter-scroll {
    overflow-x: auto;
    flex-wrap: nowrap;
  }

  .filter-chip {
    white-space: nowrap;
  }
}

@media (max-width: 560px) {
  .teams-container {
    flex-direction: column;
    gap: 20px;
  }

  .team {
    width: 100%;
    justify-content: center !important;
  }

  .team-away {
    flex-direction: row-reverse;
  }

  .team-away .team-details {
    align-items: flex-start;
  }

  .match-meta {
    flex-direction: row;
    gap: 16px;
  }

  .hero-stats {
    width: 100%;
    justify-content: center;
  }
}
</style>
