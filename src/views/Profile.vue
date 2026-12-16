<template>
  <div class="profile-page">
    <TheNavbar />

    <div class="profile-content">
      <div class="container">
        <div class="profile-hero">
          <div class="hero-left">
            <div class="avatar-large" @click="triggerUpload">
              <img v-if="userStore.avatar && userStore.avatar !== ''" :src="'' + userStore.avatar"
                alt="头像" />
              <span v-else>{{ userStore.username?.charAt(0) || '👤' }}</span>
              <div class="avatar-upload-overlay">
                <el-icon>
                  <Camera />
                </el-icon>
              </div>
            </div>
            <input type="file" ref="avatarInput" style="display: none"
              accept="image/jpeg,image/png,image/gif,image/webp" @change="handleAvatarChange" />
            <div class="hero-info">
              <div class="name-section">
                <h1>{{ userStore.username }}</h1>
                <span v-if="userStore.role === 'admin'" class="admin-badge">管理员</span>
              </div>
              <p v-if="userStore.signature" class="signature">{{ userStore.signature }}</p>
              <div class="hero-stats">
                <div class="hero-stat">
                  <span class="stat-num">{{ userStore.points }}</span>
                  <span class="stat-name">积分</span>
                </div>
                <div class="hero-stat">
                  <span class="stat-num">{{ userStats.posts }}</span>
                  <span class="stat-name">帖子</span>
                </div>
                <div class="hero-stat">
                  <span class="stat-num">{{ userStats.comments }}</span>
                  <span class="stat-name">评论</span>
                </div>
                <div class="hero-stat">
                  <span class="stat-num">{{ userStats.likes }}</span>
                  <span class="stat-name">获赞</span>
                </div>
              </div>
            </div>
          </div>
          <button class="edit-profile-btn" @click="showEditModal = true">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M17 3l4 4-7 7H10v-4l7-7z" />
              <path d="M4 20h16" />
            </svg>
            编辑资料
          </button>
        </div>

        <!-- Tab 导航 -->
        <div class="tabs-nav">
          <button v-for="tab in tabs" :key="tab.id" class="tab-item" :class="{ active: activeTab === tab.id }"
            @click="switchTab(tab.id)">
            <span class="tab-icon">{{ tab.icon }}</span>
            <span>{{ tab.name }}</span>
          </button>
        </div>

        <!-- Tab 内容 -->
        <div class="tab-panel">
          <!-- 我的帖子 -->
          <div v-if="activeTab === 'posts'" class="posts-panel">
            <div v-if="postsLoading" class="loading-wrap">
              <div class="loading-spinner"></div>
            </div>
            <template v-else>
              <div class="posts-grid">
                <div v-for="post in myPosts" :key="post.id" class="post-card-compact">
                  <div class="post-card-header">
                    <h4 @click="goToPost(post.id)">{{ post.title }}</h4>
                    <div class="post-actions-compact">
                      <button class="icon-btn edit" @click="editPost(post)">
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                          stroke-width="2">
                          <path d="M17 3l4 4-7 7H10v-4l7-7z" />
                        </svg>
                      </button>
                      <button class="icon-btn delete" @click="deletePost(post.id)">
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                          stroke-width="2">
                          <path d="M4 7h16M10 11v6M14 11v6M5 7l1 12a2 2 0 0 0 2 2h8a2 2 0 0 0 2-2l1-12" />
                        </svg>
                      </button>
                    </div>
                  </div>
                  <p class="post-excerpt">{{ truncateContent(post.content, 80) }}</p>
                  <div class="post-footer">
                    <span>{{ formatTime(post.createdTime) }}</span>
                    <div class="post-stats">
                      <span>💬 {{ post.commentCount || 0 }}</span>
                      <span>❤️ {{ post.likeCount || 0 }}</span>
                      <span>👁️ {{ post.viewCount || 0 }}</span>
                    </div>
                  </div>
                </div>
              </div>
              <div class="pagination-bar" v-if="postsTotal > 0">
                <button @click="changePostsPage(postsPage - 1)" :disabled="postsPage === 1">上一页</button>
                <span>{{ postsPage }} / {{ postsTotalPages }}</span>
                <button @click="changePostsPage(postsPage + 1)" :disabled="postsPage === postsTotalPages">下一页</button>
              </div>
              <div v-if="myPosts.length === 0" class="empty-wrap">
                <span>📭</span>
                <p>暂无发帖记录</p>
                <button class="action-link" @click="goToForum">去发帖</button>
              </div>
            </template>
          </div>

          <!-- 我的卡册 -->
          <div v-if="activeTab === 'cards'" class="cards-panel">
            <div v-if="cardsLoading" class="loading-wrap">
              <div class="loading-spinner"></div>
            </div>
            <div v-else class="cards-grid-compact">
              <div v-for="card in myCards" :key="card.id" class="card-item-compact">
                <div class="card-number">{{ card.num || '?' }}</div>
                <div class="card-info-compact">
                  <span class="card-name">{{ card.name }}</span>
                  <span class="card-team">{{ card.team }}</span>
                </div>
                <span v-if="card.quantity > 1" class="card-qty">x{{ card.quantity }}</span>
              </div>
            </div>
            <div v-if="myCards.length === 0 && !cardsLoading" class="empty-wrap">
              <span>🃏</span>
              <p>暂无球星卡</p>
              <button class="action-link" @click="goToCards">去抽卡</button>
            </div>
          </div>

          <!-- 我的助威 -->
          <div v-if="activeTab === 'votes'" class="votes-panel">
            <div v-if="votesLoading" class="loading-wrap">
              <div class="loading-spinner"></div>
            </div>
            <div v-else class="votes-list-compact">
              <div v-for="vote in myVotes" :key="vote.id" class="vote-item-compact">
                <div class="vote-match">{{ vote.team1Name || vote.homeTeam }} vs {{ vote.team2Name || vote.awayTeam }}
                </div>
                <div class="vote-detail">
                  <span class="vote-team">支持：{{ vote.voteTeam }}</span>
                  <span class="vote-time">{{ formatTime(vote.createdTime) }}</span>
                </div>
              </div>
            </div>
            <div v-if="myVotes.length === 0 && !votesLoading" class="empty-wrap">
              <span>⚽</span>
              <p>暂无助威记录</p>
              <button class="action-link" @click="goToMatches">去助威</button>
            </div>
          </div>

          <!-- 设置 -->
          <div v-if="activeTab === 'settings'" class="settings-panel">
            <div class="settings-grid">
              <div class="setting-group">
                <h3>账户信息</h3>
                <div class="setting-field">
                  <label>用户名</label>
                  <input type="text" v-model="editForm.username" />
                </div>
                <div class="setting-field">
                  <label>邮箱</label>
                  <input type="email" :value="userStore.email || '未绑定'" disabled />
                </div>
                <div class="setting-field">
                  <label>个人签名</label>
                  <input type="text" v-model="editForm.signature" placeholder="写下你的签名" />
                </div>
                <div class="setting-field">
                  <label>喜爱的球队</label>
                  <select v-model="editForm.favoriteTeam" v-if="teams.length > 0">
                    <option value="">请选择喜爱的球队</option>
                    <option v-for="team in teams" :key="team.id" :value="team.name">{{ team.name }}</option>
                  </select>
                  <div v-else class="loading-text">加载球队列表中...</div>
                </div>
              </div>
              <div class="setting-group">
                <h3>安全设置</h3>
                <div class="setting-field">
                  <label>原密码</label>
                  <input type="password" v-model="passwordForm.oldPassword" placeholder="请输入原密码" />
                </div>
                <div class="setting-field">
                  <label>新密码</label>
                  <input type="password" v-model="passwordForm.newPassword" placeholder="请输入新密码" />
                </div>
                <div class="setting-field">
                  <label>确认新密码</label>
                  <input type="password" v-model="passwordForm.confirmPassword" placeholder="请再次输入新密码" />
                </div>
              </div>
            </div>
            <button class="save-settings-btn" @click="saveSettings">保存修改</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 编辑资料弹窗 -->
    <div class="modal-overlay" v-if="showEditModal" @click="showEditModal = false">
      <div class="modal-card" @click.stop>
        <div class="modal-card-header">
          <h3>编辑资料</h3>
          <button class="modal-close" @click="showEditModal = false">×</button>
        </div>
        <div class="modal-card-body">
          <div class="field">
            <label>用户名</label>
            <input type="text" v-model="editForm.username" />
          </div>
          <div class="field">
            <label>个人签名</label>
            <textarea v-model="editForm.signature" rows="3" placeholder="写下你的签名"></textarea>
          </div>
          <div class="field">
            <label>喜爱的球队</label>
            <select v-model="editForm.favoriteTeam">
              <option value="">请选择喜爱的球队</option>
              <option v-for="team in teams" :key="team.id" :value="team.name">{{ team.name }}</option>
            </select>
          </div>
        </div>
        <div class="modal-card-footer">
          <button class="btn-cancel" @click="showEditModal = false">取消</button>
          <button class="btn-save" @click="updateProfile">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import TheNavbar from '@/components/TheNavbar.vue'
import { useUserStore } from '@/stores/user'
import { postApi } from '@/api/post'
import { userApi } from '@/api/user'
import { cardApi } from '@/api/card'
import { teamApi } from '@/api/team'
import { voteApi } from '@/api/vote'
import { Camera } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// Tab 配置（添加图标）
const tabs = [
  { id: 'posts', name: '我的帖子', icon: '📝' },
  { id: 'cards', name: '我的卡册', icon: '🃏' },
  { id: 'votes', name: '我的助威', icon: '⚽' },
  { id: 'settings', name: '设置', icon: '⚙️' }
]

const activeTab = ref('posts')

// 统计数据
const userStats = ref({ posts: 0, comments: 0, likes: 0 })

// 帖子
const myPosts = ref<any[]>([])
const postsLoading = ref(false)
const postsPage = ref(1)
const postsPageSize = ref(6)
const postsTotal = ref(0)
const postsTotalPages = ref(0)

// 卡册
const myCards = ref<any[]>([])
const cardsLoading = ref(false)

// 助威
const myVotes = ref<any[]>([])
const votesLoading = ref(false)

// 球队
const teams = ref<any[]>([])

// 头像上传
const avatarInput = ref<HTMLInputElement | null>(null)
const uploading = ref(false)

// 编辑表单
const showEditModal = ref(false)
const editForm = ref({ username: '', signature: '', favoriteTeam: '' })
const passwordForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

// 辅助函数
const truncateContent = (content: string, max = 80) => {
  if (!content) return ''
  return content.length > max ? content.slice(0, max) + '...' : content
}

const formatTime = (time: string) => {
  if (!time) return '未知'
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const hours = Math.floor(diff / (1000 * 60 * 60))
  if (hours < 1) return '刚刚'
  if (hours < 24) return `${hours}小时前`
  return `${Math.floor(hours / 24)}天前`
}

// 导航
const goToPost = (id: number) => router.push(`/forum/post/${id}`)
const goToForum = () => router.push('/forum')
const goToCards = () => router.push('/cards')
const goToMatches = () => router.push('/matches')

// 切换 Tab
const switchTab = (tabId: string) => {
  activeTab.value = tabId
  if (tabId === 'posts') loadMyPosts()
  else if (tabId === 'cards') loadMyCards()
  else if (tabId === 'votes') loadMyVotes()
}

// 加载帖子
const loadMyPosts = async () => {
  if (!userStore.userId) return
  postsLoading.value = true
  try {
    const res = await postApi.getMyPosts(userStore.userId, postsPage.value, postsPageSize.value)
    if (res.data.code === 200) {
      const data = res.data.data
      myPosts.value = data.list || []
      postsTotal.value = data.total || 0
      postsTotalPages.value = Math.ceil(postsTotal.value / postsPageSize.value)
      userStats.value.posts = postsTotal.value
    }
  } catch (error) {
    console.error('加载帖子失败:', error)
  } finally {
    postsLoading.value = false
  }
}

const changePostsPage = (page: number) => {
  if (page < 1 || page > postsTotalPages.value) return
  postsPage.value = page
  loadMyPosts()
}

const editPost = (post: any) => router.push('/forum')
const deletePost = async (postId: number) => {
  if (!confirm('确定删除？')) return
  try {
    const res = await postApi.delete(postId)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      loadMyPosts()
    }
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

// 加载卡册
const loadMyCards = async () => {
  if (!userStore.userId) return
  cardsLoading.value = true
  try {
    const res = await cardApi.getMyCards(userStore.userId)
    if (res.data.code === 200) myCards.value = res.data.data || []
  } catch (error) {
    console.error('加载卡册失败:', error)
  } finally {
    cardsLoading.value = false
  }
}

// 加载助威
const loadMyVotes = async () => {
  if (!userStore.userId) return
  votesLoading.value = true
  try {
    const res = await voteApi.getMyVotes()
    if (res.data.code === 200) myVotes.value = res.data.data || []
  } catch (error) {
    console.error('加载助威失败:', error)
  } finally {
    votesLoading.value = false
  }
}

// 加载球队
const loadTeams = async () => {
  try {
    const res = await teamApi.getList()
    if (res.data.code === 200) teams.value = res.data.data || []
  } catch (error) {
    console.error('加载球队失败:', error)
  }
}

// 更新资料
const updateProfile = async () => {
  if (!editForm.value.username.trim()) {
    ElMessage.warning('用户名不能为空')
    return
  }
  try {
    const res = await userApi.updateUser({
      id: userStore.userId,
      username: editForm.value.username,
      signature: editForm.value.signature
    })
    if (res.data.code === 200) {
      const teamRes = await userApi.updateFavoriteTeam(userStore.userId, editForm.value.favoriteTeam)
      if (teamRes.data.code === 200) {
        userStore.favoriteTeam = editForm.value.favoriteTeam
        localStorage.setItem('favoriteTeam', editForm.value.favoriteTeam)
        ElMessage.success('更新成功')
        showEditModal.value = false
      }
    }
  } catch (error) {
    ElMessage.error('更新失败')
  }
}

// 保存设置
const saveSettings = async () => {
  if (passwordForm.value.newPassword) {
    if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
      ElMessage.warning('密码不一致')
      return
    }
    if (passwordForm.value.newPassword.length < 6) {
      ElMessage.warning('密码至少6位')
      return
    }
    try {
      const res = await userApi.resetPassword({
        id: userStore.userId,
        oldPassword: passwordForm.value.oldPassword,
        newPassword: passwordForm.value.newPassword
      })
      if (res.data.code === 200) {
        ElMessage.success('密码已修改，请重新登录')
        setTimeout(() => userStore.logout(), 1500)
      }
    } catch (error) {
      ElMessage.error('修改失败')
    }
  } else {
    try {
      const res = await userApi.updateUser({
        id: userStore.userId,
        username: editForm.value.username,
        signature: editForm.value.signature
      })
      if (res.data.code === 200) {
        await userApi.updateFavoriteTeam(userStore.userId, editForm.value.favoriteTeam)
        userStore.favoriteTeam = editForm.value.favoriteTeam
        localStorage.setItem('favoriteTeam', editForm.value.favoriteTeam)
        ElMessage.success('更新成功')
      }
    } catch (error) {
      ElMessage.error('更新失败')
    }
  }
}

const triggerUpload = () => {
  avatarInput.value?.click()
}

//头像
const handleAvatarChange = async (event: Event) => {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return

  const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
  if (!allowedTypes.includes(file.type)) {
    ElMessage.warning('只支持 jpg、png、gif、webp 格式')
    return
  }

  if (file.size > 2 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过 2MB')
    return
  }

  try {
    const res = await userApi.uploadAvatar(userStore.userId, file)
    if (res.data.code === 200) {
      const avatarUrl = res.data.data
      // 更新 store 和 localStorage
      userStore.avatar = avatarUrl
      localStorage.setItem('avatar', avatarUrl)
      ElMessage.success('头像更新成功')
      // 强制刷新头像显示（重新加载页面）
      setTimeout(() => {
        window.location.reload()
      }, 500)
    } else {
      ElMessage.error(res.data.msg || '上传失败')
    }
  } catch (error) {
    console.error('上传失败:', error)
    ElMessage.error('上传失败，请稍后重试')
  } finally {
    input.value = ''
  }
}




onMounted(() => {
  editForm.value.username = userStore.username
  editForm.value.signature = userStore.signature || ''
  editForm.value.favoriteTeam = userStore.favoriteTeam || ''
  loadMyPosts()
  loadTeams()
})
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: #f0f2f8;
}

.profile-content {
  padding-top: 80px;
  padding-bottom: 48px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 8px;
}

/* 顶部信息卡片 - 横向 */
.profile-hero {
  background: linear-gradient(135deg, #fff 0%, #f8f9ff 100%);
  border-radius: 28px;
  padding: 24px 32px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
}

.hero-left {
  display: flex;
  align-items: center;
  gap: 28px;
}

.avatar-large {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #1e3a5f, #2d5a87);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2.8rem;
  box-shadow: 0 8px 20px rgba(30, 58, 95, 0.2);
}

.name-section {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.name-section h1 {
  font-size: 1.8rem;
  font-weight: 700;
  color: #1a2a3a;
  margin: 0;
}

.admin-badge {
  background: linear-gradient(135deg, #ff6b6b, #ee5a5a);
  padding: 4px 12px;
  border-radius: 20px;
  color: #fff;
  font-size: 0.7rem;
  font-weight: 600;
}

.signature {
  color: #6c7e97;
  font-size: 0.85rem;
  margin: 6px 0 0;
}

.hero-stats {
  display: flex;
  gap: 28px;
  margin-top: 12px;
}

.hero-stat {
  display: flex;
  flex-direction: column;
}

.hero-stat .stat-num {
  font-size: 1.4rem;
  font-weight: 700;
  color: #1e3a5f;
}

.hero-stat .stat-name {
  font-size: 0.7rem;
  color: #8a9bb0;
}

.edit-profile-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 24px;
  background: #f0f2f5;
  border: none;
  border-radius: 40px;
  cursor: pointer;
  font-size: 0.85rem;
  font-weight: 500;
  color: #4a5b6e;
  transition: all 0.2s;
}

.edit-profile-btn:hover {
  background: #1e3a5f;
  color: #fff;
}

/* Tab 导航 - 横向 */
.tabs-nav {
  display: flex;
  gap: 8px;
  background: #fff;
  padding: 8px;
  border-radius: 60px;
  margin-bottom: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.tab-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 20px;
  background: transparent;
  border: none;
  border-radius: 50px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: 500;
  color: #7a8b9f;
  transition: all 0.2s;
}

.tab-item .tab-icon {
  font-size: 1.1rem;
}

.tab-item:hover {
  background: #f0f2f8;
  color: #1e3a5f;
}

.tab-item.active {
  background: linear-gradient(135deg, #1e3a5f, #2d5a87);
  color: #fff;
  box-shadow: 0 4px 12px rgba(30, 58, 95, 0.25);
}

/* Tab 内容面板 */
.tab-panel {
  background: #fff;
  border-radius: 28px;
  padding: 28px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
}

/* 帖子网格 - 横向排列 */
.posts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.post-card-compact {
  background: #f8fafd;
  border-radius: 20px;
  padding: 18px;
  transition: all 0.2s;
  border: 1px solid transparent;
}

.post-card-compact:hover {
  background: #fff;
  border-color: #e0e6ed;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.post-card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.post-card-header h4 {
  font-size: 1rem;
  font-weight: 600;
  color: #1a2a3a;
  margin: 0;
  cursor: pointer;
  flex: 1;
}

.post-card-header h4:hover {
  color: #2d5a87;
}

.post-actions-compact {
  display: flex;
  gap: 6px;
}

.icon-btn {
  width: 28px;
  height: 28px;
  border-radius: 8px;
  background: transparent;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.icon-btn.edit:hover {
  background: #dbeafe;
}

.icon-btn.edit:hover svg {
  stroke: #2563eb;
}

.icon-btn.delete:hover {
  background: #fee2e2;
}

.icon-btn.delete:hover svg {
  stroke: #dc2626;
}

.post-excerpt {
  font-size: 0.85rem;
  color: #6b7b8e;
  line-height: 1.5;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.7rem;
  color: #9aaebf;
  padding-top: 10px;
  border-top: 1px solid #eef2f6;
}

.post-stats {
  display: flex;
  gap: 12px;
}

/* 卡册网格 - 横向 */
.cards-grid-compact {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 16px;
}

.card-item-compact {
  background: #f8fafd;
  border-radius: 20px;
  padding: 16px;
  text-align: center;
  position: relative;
  transition: all 0.2s;
}

.card-item-compact:hover {
  transform: translateY(-2px);
  background: #fff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.card-number {
  font-size: 2rem;
  font-weight: 700;
  background: linear-gradient(135deg, #1e3a5f, #2d5a87);
  background-clip: text;
  -webkit-background-clip: text;
  color: transparent;
  margin-bottom: 8px;
}

.card-info-compact {
  display: flex;
  flex-direction: column;
}

.card-name {
  font-weight: 600;
  color: #1a2a3a;
  font-size: 0.9rem;
}

.card-team {
  font-size: 0.7rem;
  color: #8a9bb0;
}

.card-qty {
  position: absolute;
  top: 10px;
  right: 12px;
  background: linear-gradient(135deg, #ffd700, #ffb347);
  padding: 2px 8px;
  border-radius: 20px;
  font-size: 0.65rem;
  font-weight: 600;
  color: #fff;
}

/* 助威列表 */
.votes-list-compact {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.vote-item-compact {
  background: #f8fafd;
  border-radius: 16px;
  padding: 16px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.vote-match {
  font-weight: 600;
  color: #1a2a3a;
}

.vote-detail {
  display: flex;
  gap: 20px;
  font-size: 0.85rem;
  color: #7a8b9f;
}

.vote-team {
  color: #2d5a87;
  font-weight: 500;
}

/* 设置面板 */
.settings-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 32px;
}

.setting-group h3 {
  font-size: 1rem;
  font-weight: 600;
  color: #1a2a3a;
  margin-bottom: 20px;
  padding-bottom: 8px;
  border-bottom: 2px solid #eef2f6;
}

.setting-field {
  margin-bottom: 18px;
}

.setting-field label {
  display: block;
  margin-bottom: 6px;
  font-size: 0.8rem;
  font-weight: 500;
  color: #5a6b7e;
}

.setting-field input,
.setting-field select {
  width: 100%;
  padding: 12px 14px;
  border: 1px solid #e0e6ed;
  border-radius: 14px;
  font-size: 0.9rem;
  transition: all 0.2s;
}

.setting-field input:focus,
.setting-field select:focus {
  border-color: #2d5a87;
  outline: none;
  box-shadow: 0 0 0 3px rgba(45, 90, 135, 0.1);
}

.save-settings-btn {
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
  transition: all 0.2s;
}

.save-settings-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(30, 58, 95, 0.3);
}

/* 通用组件 */
.loading-wrap {
  display: flex;
  justify-content: center;
  padding: 48px;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #eef2f6;
  border-top-color: #1e3a5f;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.empty-wrap {
  text-align: center;
  padding: 48px 20px;
}

.empty-wrap span {
  font-size: 3rem;
  display: block;
  margin-bottom: 12px;
  opacity: 0.5;
}

.empty-wrap p {
  color: #9aaebf;
  margin-bottom: 16px;
}

.action-link {
  background: none;
  border: none;
  color: #2d5a87;
  cursor: pointer;
  font-size: 0.85rem;
  font-weight: 500;
}

.pagination-bar {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #eef2f6;
}

.pagination-bar button {
  padding: 6px 18px;
  background: #f0f2f5;
  border: none;
  border-radius: 30px;
  cursor: pointer;
  font-size: 0.85rem;
}

.pagination-bar button:hover:not(:disabled) {
  background: #1e3a5f;
  color: #fff;
}

.pagination-bar button:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

/* 弹窗 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-card {
  background: #fff;
  border-radius: 28px;
  width: 90%;
  max-width: 480px;
  overflow: hidden;
  animation: fadeIn 0.2s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: scale(0.96);
  }

  to {
    opacity: 1;
    transform: scale(1);
  }
}

.modal-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #eef2f6;
}

.modal-card-header h3 {
  font-size: 1.2rem;
  font-weight: 600;
  margin: 0;
}

.modal-close {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #9aaebf;
}

.modal-card-body {
  padding: 24px;
}

.field {
  margin-bottom: 18px;
}

.field label {
  display: block;
  margin-bottom: 6px;
  font-size: 0.85rem;
  font-weight: 500;
  color: #5a6b7e;
}

.field input,
.field textarea,
.field select {
  width: 100%;
  padding: 12px 14px;
  border: 1px solid #e0e6ed;
  border-radius: 14px;
  font-size: 0.9rem;
}

.modal-card-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid #eef2f6;
}

.btn-cancel {
  padding: 10px 24px;
  background: #f0f2f5;
  border: none;
  border-radius: 40px;
  cursor: pointer;
}

.btn-save {
  padding: 10px 28px;
  background: linear-gradient(135deg, #1e3a5f, #2d5a87);
  color: #fff;
  border: none;
  border-radius: 40px;
  cursor: pointer;
}

/* 响应式 */
@media (max-width: 768px) {
  .hero-left {
    flex-direction: column;
    text-align: center;
  }

  .profile-hero {
    flex-direction: column;
    gap: 20px;
    text-align: center;
  }

  .hero-stats {
    justify-content: center;
  }

  .settings-grid {
    grid-template-columns: 1fr;
  }

  .posts-grid {
    grid-template-columns: 1fr;
  }
}

.avatar-large {
  position: relative;
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #1e3a5f, #2d5a87);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2.5rem;
  color: #fff;
  box-shadow: 0 8px 20px rgba(30, 58, 95, 0.2);
  cursor: pointer;
  overflow: hidden;
}

.avatar-large img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-upload-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.avatar-large:hover .avatar-upload-overlay {
  opacity: 1;
}

.avatar-upload-overlay .el-icon {
  font-size: 24px;
  color: #fff;
}
</style>
