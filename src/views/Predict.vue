<template>
  <div class="predict-page">
    <TheNavbar />
    
    <div class="predict-container">
      <!-- 头部 -->
      <div class="page-header">
        <div class="header-icon">⚽</div>
        <h1>智能预测系统</h1>
        <p>基于历史数据的比赛结果预测 - 仅限同一联赛内球队</p>
      </div>
      
      <!-- 联赛选择 -->
      <div class="league-selector-card">
        <div class="selector-label">
          <span class="label-icon">🏆</span>
          <span>选择联赛</span>
        </div>
        <select v-model="selectedLeague" @change="onLeagueChange" class="league-select">
          <option value="">请选择联赛</option>
          <option v-for="league in leagues" :key="league" :value="league">{{ league }}</option>
        </select>
      </div>
      
      <!-- 预测卡片 -->
      <div class="predict-card">
        <div class="select-area">
          <div class="team-select">
            <label>主队</label>
            <select v-model="team1" @change="onTeamChange" :disabled="!selectedLeague">
              <option value="">请选择球队</option>
              <option v-for="team in availableTeams" :key="team" :value="team">{{ team }}</option>
            </select>
          </div>
          
          <div class="vs-circle">VS</div>
          
          <div class="team-select">
            <label>客队</label>
            <select v-model="team2" @change="onTeamChange" :disabled="!selectedLeague">
              <option value="">请选择球队</option>
              <option v-for="team in availableTeams" :key="team" :value="team">{{ team }}</option>
            </select>
          </div>
        </div>
        
        <div v-if="leagueWarning" class="warning-message">
          <span class="warning-icon">⚠️</span>
          <span>{{ leagueWarning }}</span>
        </div>
        
        <button class="predict-btn" @click="doPredict" :disabled="!canPredict">
          <span v-if="loading" class="btn-loading"></span>
          <span>{{ loading ? '预测中...' : '开始预测' }}</span>
        </button>
      </div>
      
      <!-- 预测结果 -->
      <transition name="fade">
        <div v-if="result" class="result-card">
          <div class="result-header">
            <h2>{{ result.team1 }} <span class="vs-small">VS</span> {{ result.team2 }}</h2>
            <div class="result-badge">
              <span>预测结果</span>
            </div>
          </div>
          
          <div class="probability-section">
            <div class="probability-item">
              <div class="prob-header">
                <span class="team-name">{{ result.team1 }}</span>
                <span class="prob-value">{{ result.homeWinProbability }}%</span>
              </div>
              <div class="progress-bar">
                <div class="progress-fill home" :style="{ width: result.homeWinProbability + '%' }"></div>
              </div>
            </div>
            
            <div class="probability-item">
              <div class="prob-header">
                <span class="team-name">平局</span>
                <span class="prob-value">{{ result.drawProbability }}%</span>
              </div>
              <div class="progress-bar">
                <div class="progress-fill draw" :style="{ width: result.drawProbability + '%' }"></div>
              </div>
            </div>
            
            <div class="probability-item">
              <div class="prob-header">
                <span class="team-name">{{ result.team2 }}</span>
                <span class="prob-value">{{ result.awayWinProbability }}%</span>
              </div>
              <div class="progress-bar">
                <div class="progress-fill away" :style="{ width: result.awayWinProbability + '%' }"></div>
              </div>
            </div>
          </div>
          
          <div class="result-footer">
            <div class="prediction-box">
              <span class="prediction-label">📊 预测结果</span>
              <span class="prediction-value">{{ result.predictedResult }}</span>
            </div>
            <div class="score-box">
              <span class="score-label">🎯 预期比分</span>
              <span class="score-value">{{ result.expectedScore }}</span>
            </div>
          </div>
        </div>
      </transition>
      
      <!-- 联赛推荐比赛 -->
      <div class="recommended-section" v-if="recommendedMatches.length > 0">
        <div class="section-header">
          <span class="section-icon">🔥</span>
          <h2>联赛近期对决推荐</h2>
        </div>
        <div class="recommended-grid">
          <div v-for="match in recommendedMatches" :key="match.matchId" class="recommended-card" @click="quickPredict(match)">
            <div class="rec-league">{{ match.league || '未知联赛' }}</div>
            <div class="rec-teams">
              <div class="rec-team">{{ match.team1 }}</div>
              <div class="rec-vs">VS</div>
              <div class="rec-team">{{ match.team2 }}</div>
            </div>
            <div class="rec-date">
              <span>📅 {{ match.matchDate }}</span>
              <span>⏰ {{ match.timeStart }}</span>
            </div>
            <div class="rec-predict-btn">
              <button>预测这场</button>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 积分榜 -->
      <div class="standings-section">
        <div class="section-header">
          <span class="section-icon">🏆</span>
          <h2>联赛积分榜</h2>
        </div>
        <div class="standings-tabs" v-if="leagues.length > 0">
          <button 
            v-for="league in leagues.slice(0, 6)" 
            :key="league" 
            class="standings-tab"
            :class="{ active: activeStandingsLeague === league }" 
            @click="loadStandings(league)"
          >
            {{ league }}
          </button>
        </div>
        
        <div v-if="standingsLoading" class="loading-state">
          <div class="loading-spinner"></div>
          <span>加载积分榜...</span>
        </div>
        
        <div v-else-if="standings.length > 0" class="standings-table-wrapper">
          <table class="standings-table">
            <thead>
              <tr>
                <th>排名</th>
                <th>球队</th>
                <th>场次</th>
                <th>胜</th>
                <th>平</th>
                <th>负</th>
                <th>净胜球</th>
                <th>积分</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(team, idx) in standings" :key="team.team_name">
                <td class="rank">{{ idx + 1 }}</td>
                <td class="team-name-cell">{{ team.team_name }}</td>
                <td>{{ team.matches_played }}</td>
                <td>{{ team.wins }}</td>
                <td>{{ team.draws }}</td>
                <td>{{ team.losses }}</td>
                <td :class="{ positive: team.goal_difference > 0, negative: team.goal_difference < 0 }">
                  {{ team.goal_difference }}
                </td>
                <td class="points">{{ team.points }}</td>
              </tr>
            </tbody>
          </table>
        </div>
        
        <div v-else-if="!standingsLoading && activeStandingsLeague" class="empty-standings">
          <span>📊</span>
          <p>暂无{{ activeStandingsLeague }}积分榜数据</p>
        </div>
        
        <div v-else-if="!standingsLoading" class="empty-standings">
          <span>🏆</span>
          <p>点击上方联赛查看积分榜</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import TheNavbar from '@/components/TheNavbar.vue'
import { predictApi } from '@/api/predict'

interface PredictionResult {
  team1: string
  team2: string
  homeWinProbability: number
  drawProbability: number
  awayWinProbability: number
  predictedResult: string
  expectedScore: string
}

interface StandingTeam {
  team_name: string
  matches_played: number
  wins: number
  draws: number
  losses: number
  goal_difference: number
  points: number
}

interface RecommendedMatch {
  league?: string
  team1: string
  team2: string
  matchDate: string
  timeStart: string
  team1Score: string
  team2Score: string
  status: number
  statusText: string
  matchId: number
}

// 状态
const team1 = ref('')
const team2 = ref('')
const availableTeams = ref<string[]>([])
const leagues = ref<string[]>([])
const selectedLeague = ref('')
const leagueWarning = ref('')
const result = ref<PredictionResult | null>(null)
const standings = ref<StandingTeam[]>([])
const standingsLoading = ref(false)
const loading = ref(false)
const recommendedMatches = ref<RecommendedMatch[]>([])
const activeStandingsLeague = ref('')

// 计算属性
const canPredict = computed(() => {
  return !!team1.value && !!team2.value && 
         team1.value !== team2.value && 
         !!selectedLeague.value && 
         !leagueWarning.value && 
         !loading.value
})

// 联赛切换
const onLeagueChange = async () => {
  team1.value = ''
  team2.value = ''
  result.value = null
  leagueWarning.value = ''
  
  if (selectedLeague.value) {
    try {
      const res = await predictApi.getTeamsByLeague(selectedLeague.value)
      if (res.data.code === 200) {
        availableTeams.value = res.data.data || []
      }
      await loadRecommendedMatches()
    } catch (error) {
      console.error('获取球队失败:', error)
      availableTeams.value = []
    }
  } else {
    availableTeams.value = []
  }
}

// 球队切换时检查
const onTeamChange = () => {
  leagueWarning.value = ''
  result.value = null
  
  if (team1.value && team2.value && team1.value === team2.value) {
    leagueWarning.value = '主队和客队不能相同'
  }
}

// 加载联赛列表
const loadLeagues = async () => {
  try {
    const res = await predictApi.getLeagues()
    if (res.data.code === 200) {
      leagues.value = res.data.data || []
      if (leagues.value.length > 0 && !selectedLeague.value) {
        selectedLeague.value = leagues.value[0] || ''  // 加 || ''
        await onLeagueChange()
      }
    }
  } catch (error) {
    console.error('加载联赛失败:', error)
  }
}

// 加载推荐比赛
const loadRecommendedMatches = async () => {
  try {
    const res = await predictApi.getRecommendedMatches(2)
    if (res.data.code === 200) {
      recommendedMatches.value = res.data.data || []
    }
  } catch (error) {
    console.error('加载推荐比赛失败:', error)
  }
}

// 快速预测推荐比赛
const quickPredict = (match: RecommendedMatch) => {
  if (match.league) {
    selectedLeague.value = match.league
  }
  team1.value = match.team1
  team2.value = match.team2
  leagueWarning.value = ''
  result.value = null
  // 直接预测，不调用 onLeagueChange
  setTimeout(() => {
    doPredict()
  }, 100)
}

// 执行预测
const doPredict = async () => {
  if (!canPredict.value) return
  
  loading.value = true
  leagueWarning.value = ''
  result.value = null
  
  try {
    const res = await predictApi.predictMatch(team1.value, team2.value)
    if (res.data.code === 200) {
      result.value = res.data.data
    } else {
      leagueWarning.value = res.data.msg || '预测失败'
    }
  } catch (error: any) {
    console.error('预测失败', error)
    leagueWarning.value = error.response?.data?.msg || '预测失败，请稍后重试'
    result.value = null
  } finally {
    loading.value = false
  }
}

// 加载积分榜
const loadStandings = async (league: string) => {
  activeStandingsLeague.value = league
  standingsLoading.value = true
  standings.value = []
  
  try {
    const res = await predictApi.getStandings()
    if (res.data.code === 200) {
      standings.value = res.data.data || []
    }
  } catch (error) {
    console.error('加载积分榜失败:', error)
  } finally {
    standingsLoading.value = false
  }
}

// 初始化
onMounted(() => {
  loadLeagues()
  loadRecommendedMatches()
})
</script>

<style scoped>
.predict-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f0f2f8 0%, #e8edf5 100%);
  padding-top: 70px;
}

.predict-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 30px 20px 60px;
}

/* 头部样式 */
.page-header {
  text-align: center;
  margin-bottom: 32px;
}

.header-icon {
  font-size: 3rem;
  margin-bottom: 12px;
}

.page-header h1 {
  font-size: 2rem;
  font-weight: 700;
  background: linear-gradient(135deg, #1e3a5f 0%, #2d5a87 100%);
  background-clip: text;
  -webkit-background-clip: text;
  color: transparent;
  margin-bottom: 8px;
}

.page-header p {
  color: #7a8b9f;
  font-size: 0.9rem;
}

/* 联赛选择卡片 */
.league-selector-card {
  background: #fff;
  border-radius: 20px;
  padding: 16px 24px;
  margin-bottom: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  flex-wrap: wrap;
}

.selector-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #1a2a3a;
}

.label-icon {
  font-size: 1.2rem;
}

.league-select {
  flex: 1;
  min-width: 200px;
  padding: 12px 16px;
  border: 1px solid #e0e6ed;
  border-radius: 12px;
  font-size: 0.95rem;
  background: #fff;
  cursor: pointer;
  transition: all 0.2s;
}

.league-select:focus {
  outline: none;
  border-color: #2d5a87;
  box-shadow: 0 0 0 2px rgba(45, 90, 135, 0.1);
}

/* 预测卡片 */
.predict-card {
  background: #fff;
  border-radius: 28px;
  padding: 32px;
  margin-bottom: 24px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
}

.select-area {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.team-select {
  flex: 1;
  text-align: center;
}

.team-select label {
  display: block;
  margin-bottom: 12px;
  font-weight: 600;
  color: #5a6b7e;
  font-size: 0.9rem;
}

.team-select select {
  width: 100%;
  padding: 14px;
  border: 1px solid #e0e6ed;
  border-radius: 16px;
  font-size: 1rem;
  background: #fff;
  cursor: pointer;
  transition: all 0.2s;
}

.team-select select:focus {
  outline: none;
  border-color: #2d5a87;
  box-shadow: 0 0 0 2px rgba(45, 90, 135, 0.1);
}

.team-select select:disabled {
  background: #f5f7fa;
  cursor: not-allowed;
}

.vs-circle {
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, #1e3a5f, #2d5a87);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1rem;
  font-weight: 700;
  color: #fff;
  box-shadow: 0 4px 12px rgba(30, 58, 95, 0.3);
}

.warning-message {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-top: 20px;
  padding: 12px;
  background: #fef3c7;
  border-radius: 12px;
  color: #d97706;
  font-size: 0.85rem;
}

.predict-btn {
  width: 100%;
  margin-top: 28px;
  padding: 14px;
  background: linear-gradient(135deg, #1e3a5f, #2d5a87);
  color: #fff;
  border: none;
  border-radius: 40px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.predict-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(30, 58, 95, 0.3);
}

.predict-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-loading {
  width: 18px;
  height: 18px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 结果卡片 */
.result-card {
  background: #fff;
  border-radius: 28px;
  padding: 28px;
  margin-bottom: 24px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
  animation: fadeInUp 0.4s ease;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.result-header {
  text-align: center;
  margin-bottom: 24px;
}

.result-header h2 {
  font-size: 1.4rem;
  font-weight: 700;
  color: #1a2a3a;
  margin-bottom: 8px;
}

.vs-small {
  font-size: 0.9rem;
  color: #9aaebf;
  font-weight: 400;
}

.result-badge {
  display: inline-block;
  padding: 4px 16px;
  background: linear-gradient(135deg, #ffd700, #ffb347);
  border-radius: 30px;
}

.result-badge span {
  color: #fff;
  font-size: 0.7rem;
  font-weight: 600;
}

.probability-section {
  margin-bottom: 24px;
}

.probability-item {
  margin-bottom: 16px;
}

.prob-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 0.85rem;
}

.team-name {
  font-weight: 500;
  color: #5a6b7e;
}

.prob-value {
  font-weight: 700;
  color: #1a2a3a;
}

.progress-bar {
  height: 8px;
  background: #eef2f6;
  border-radius: 10px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 10px;
  transition: width 0.6s ease;
}

.progress-fill.home {
  background: linear-gradient(90deg, #10b981, #059669);
}

.progress-fill.draw {
  background: linear-gradient(90deg, #f59e0b, #d97706);
}

.progress-fill.away {
  background: linear-gradient(90deg, #ef4444, #dc2626);
}

.result-footer {
  display: flex;
  gap: 16px;
  padding-top: 20px;
  border-top: 1px solid #eef2f6;
}

.prediction-box,
.score-box {
  flex: 1;
  text-align: center;
  padding: 12px;
  background: #f8fafd;
  border-radius: 16px;
}

.prediction-label,
.score-label {
  display: block;
  font-size: 0.7rem;
  color: #9aaebf;
  margin-bottom: 6px;
}

.prediction-value {
  font-size: 1rem;
  font-weight: 700;
  color: #1e3a5f;
}

.score-value {
  font-size: 1.2rem;
  font-weight: 800;
  color: #2d5a87;
}

/* 推荐比赛 */
.recommended-section {
  margin-bottom: 32px;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.section-icon {
  font-size: 1.6rem;
}

.section-header h2 {
  font-size: 1.3rem;
  font-weight: 600;
  color: #1a2a3a;
}

.recommended-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.recommended-card {
  background: #fff;
  border-radius: 20px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid #eef2f6;
}

.recommended-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
  border-color: #2d5a87;
}

.rec-league {
  display: inline-block;
  padding: 4px 12px;
  background: linear-gradient(135deg, #1e3a5f, #2d5a87);
  border-radius: 20px;
  color: #fff;
  font-size: 0.7rem;
  font-weight: 600;
  margin-bottom: 12px;
}

.rec-teams {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.rec-team {
  font-weight: 600;
  color: #1a2a3a;
  font-size: 0.9rem;
}

.rec-vs {
  font-size: 0.7rem;
  color: #9aaebf;
}

.rec-date {
  display: flex;
  gap: 16px;
  font-size: 0.7rem;
  color: #9aaebf;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #eef2f6;
}

.rec-predict-btn button {
  width: 100%;
  padding: 8px;
  background: #f0f2f5;
  border: none;
  border-radius: 30px;
  font-size: 0.75rem;
  font-weight: 500;
  color: #5a6b7e;
  cursor: pointer;
  transition: all 0.2s;
}

.rec-predict-btn button:hover {
  background: linear-gradient(135deg, #1e3a5f, #2d5a87);
  color: #fff;
}

/* 积分榜 */
.standings-section {
  background: #fff;
  border-radius: 28px;
  padding: 24px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
}

.standings-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #eef2f6;
}

.standings-tab {
  padding: 8px 20px;
  background: #f0f2f5;
  border: none;
  border-radius: 30px;
  font-size: 0.85rem;
  font-weight: 500;
  color: #7a8b9f;
  cursor: pointer;
  transition: all 0.2s;
}

.standings-tab:hover {
  background: #e4e8ef;
}

.standings-tab.active {
  background: linear-gradient(135deg, #1e3a5f, #2d5a87);
  color: #fff;
}

.standings-table-wrapper {
  overflow-x: auto;
}

.standings-table {
  width: 100%;
  border-collapse: collapse;
}

.standings-table th,
.standings-table td {
  padding: 12px 8px;
  text-align: center;
  border-bottom: 1px solid #eef2f6;
}

.standings-table th {
  background: #f8fafd;
  font-weight: 600;
  color: #5a6b7e;
  font-size: 0.8rem;
}

.standings-table .rank {
  font-weight: 700;
  color: #1e3a5f;
}

.standings-table .team-name-cell {
  text-align: left;
  font-weight: 500;
}

.standings-table .points {
  font-weight: 700;
  color: #2d5a87;
}

.standings-table .positive {
  color: #10b981;
}

.standings-table .negative {
  color: #ef4444;
}

/* 加载状态 */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 40px;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #eef2f6;
  border-top-color: #2d5a87;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

/* 空状态 */
.empty-standings {
  text-align: center;
  padding: 40px;
}

.empty-standings span {
  font-size: 3rem;
  opacity: 0.5;
  display: block;
  margin-bottom: 12px;
}

.empty-standings p {
  color: #9aaebf;
}

/* 动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 响应式 */
@media (max-width: 600px) {
  .predict-container {
    padding: 20px 16px 40px;
  }
  
  .select-area {
    flex-direction: column;
  }
  
  .vs-circle {
    transform: rotate(90deg);
  }
  
  .result-footer {
    flex-direction: column;
  }
  
  .recommended-grid {
    grid-template-columns: 1fr;
  }
  
  .standings-tabs {
    overflow-x: auto;
    flex-wrap: nowrap;
  }
  
  .standings-tab {
    white-space: nowrap;
  }
}
</style>
