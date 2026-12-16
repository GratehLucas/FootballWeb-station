<template>
  <div class="admin-page">
    <TheNavbar />

    <div class="admin-content">
      <div class="container">
        <!-- Header -->
        <div class="page-header">
          <div class="header-badge">
            <span class="badge-icon">🔧</span>
            <span class="badge-text">Admin Panel</span>
          </div>
          <h1>后台管理系统</h1>
          <p>管理员专属控制面板</p>
        </div>

        <!-- Stats Cards -->
        <div class="stats-cards">
          <div class="stat-card" style="--card-color: #6366f1">
            <div class="stat-icon-wrapper">
              <span class="stat-icon">👥</span>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.users }}</span>
              <span class="stat-label">用户总数</span>
            </div>
            <div class="stat-trend">
              <span>总注册用户</span>
            </div>
          </div>
          <div class="stat-card" style="--card-color: #10b981">
            <div class="stat-icon-wrapper">
              <span class="stat-icon">📝</span>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.posts }}</span>
              <span class="stat-label">帖子总数</span>
            </div>
            <div class="stat-trend">
              <span>社区内容</span>
            </div>
          </div>
          <div class="stat-card" style="--card-color: #f59e0b">
            <div class="stat-icon-wrapper">
              <span class="stat-icon">⚽</span>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.matches }}</span>
              <span class="stat-label">赛事总数</span>
            </div>
            <div class="stat-trend">
              <span>足球赛事</span>
            </div>
          </div>
          <div class="stat-card" style="--card-color: #ef4444">
            <div class="stat-icon-wrapper">
              <span class="stat-icon">🔄</span>
            </div>
            <div class="stat-info">
              <span class="stat-value sync-value" @click="syncMatches">同步</span>
              <span class="stat-label">同步赛事</span>
            </div>
            <div class="stat-trend">
              <span>点击同步数据</span>
            </div>
          </div>
        </div>

        <!-- Admin Menu -->
        <div class="admin-menu">
          <button v-for="menu in adminMenu" :key="menu.id" class="menu-btn" :class="{ active: activeMenu === menu.id }"
            @click="switchMenu(menu.id)">
            <span class="menu-icon">{{ menu.icon }}</span>
            <span class="menu-name">{{ menu.name }}</span>
          </button>
        </div>

        <!-- Content Area -->
        <div class="content-area">
          <!-- 加载状态 -->
          <div v-if="loading" class="loading-state">
            <div class="loading-spinner"></div>
            <p>加载中...</p>
          </div>

          <!-- User Management -->
          <div v-else-if="activeMenu === 'users'" class="panel fade-in">
            <div class="panel-header">
              <h2>👥 用户管理</h2>
              <div class="search-bar">
                <input type="text" placeholder="搜索用户名..." v-model="searchUser" @keyup.enter="loadUsers"
                  class="search-input" />
                <button class="search-btn" @click="loadUsers">
                  <span>🔍</span> 搜索
                </button>
                <button class="reset-btn" @click="resetUserSearch">
                  <span>🔄</span> 重置
                </button>
              </div>
            </div>
            <div class="table-wrapper">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>用户名</th>
                    <th>邮箱</th>
                    <th>角色</th>
                    <th>积分</th>
                    <th>注册时间</th>
                    <th>状态</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="user in users" :key="user.id">
                    <td data-label="ID">{{ user.id }}</td>
                    <td data-label="用户名">{{ user.username }}</td>
                    <td data-label="邮箱">{{ user.email }}</td>
                    <td data-label="角色">
                      <span class="role-tag" :class="user.role">
                        {{ user.role === 'admin' ? '管理员' : '普通用户' }}
                      </span>
                    </td>
                    <td data-label="积分">{{ user.points }}</td>
                    <td data-label="注册时间">{{ formatTime(user.createdTime) }}</td>
                    <td data-label="状态">
                      <span class="status-badge" :class="user.status === 1 ? 'active' : 'disabled'">
                        {{ user.status === 1 ? '正常' : '禁用' }}
                      </span>
                    </td>
                    <td data-label="操作">
                      <div class="action-buttons">
                        <button class="action-btn edit" @click="openEditUser(user)">编辑</button>
                        <button class="action-btn toggle" @click="toggleUserStatus(user)">
                          {{ user.status === 1 ? '禁用' : '启用' }}
                        </button>
                        <button class="action-btn points" @click="openAddPoints(user)">加积分</button>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
            <!-- 分页 -->
            <div class="pagination" v-if="userTotal > 0">
              <button class="page-btn prev" @click="changeUserPage(userPage - 1)" :disabled="userPage === 1">
                <span>←</span> 上一页
              </button>
              <span class="page-info">第 {{ userPage }} / {{ userTotalPages }} 页</span>
              <button class="page-btn next" @click="changeUserPage(userPage + 1)"
                :disabled="userPage === userTotalPages">
                下一页 <span>→</span>
              </button>
            </div>
          </div>

          <!-- Post Management -->
          <div v-else-if="activeMenu === 'posts'" class="panel fade-in">
            <div class="panel-header">
              <h2>📝 帖子管理</h2>
              <div class="search-bar">
                <input type="text" placeholder="搜索帖子标题..." v-model="searchPost" @keyup.enter="loadPosts"
                  class="search-input" />
                <button class="search-btn" @click="loadPosts">
                  <span>🔍</span> 搜索
                </button>
                <button class="reset-btn" @click="resetPostSearch">
                  <span>🔄</span> 重置
                </button>
              </div>
            </div>
            <div class="table-wrapper">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>标题</th>
                    <th>作者ID</th>
                    <th>分类</th>
                    <th>点赞</th>
                    <th>浏览</th>
                    <th>发布时间</th>
                    <th>状态</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="post in posts" :key="post.id">
                    <td data-label="ID">{{ post.id }}</td>
                    <td data-label="标题" class="post-title">{{ post.title }}</td>
                    <td data-label="作者ID">{{ post.userId }}</td>
                    <td data-label="分类">{{ post.categoryId }}</td>
                    <td data-label="点赞">❤️ {{ post.likeCount || 0 }}</td>
                    <td data-label="浏览">👁️ {{ post.viewCount || 0 }}</td>
                    <td data-label="发布时间">{{ formatTime(post.createdTime) }}</td>
                    <td data-label="状态">
                      <span class="status-badge" :class="post.status === 1 ? 'published' : 'hidden'">
                        {{ post.status === 1 ? '已发布' : '已隐藏' }}
                      </span>
                    </td>
                    <td data-label="操作">
                      <div class="action-buttons">
                        <button class="action-btn toggle" @click="togglePostStatus(post)">
                          {{ post.status === 1 ? '隐藏' : '显示' }}
                        </button>
                        <button class="action-btn delete" @click="deletePost(post.id)">删除</button>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
            <div class="pagination" v-if="postTotal > 0">
              <button class="page-btn prev" @click="changePostPage(postPage - 1)" :disabled="postPage === 1">
                <span>←</span> 上一页
              </button>
              <span class="page-info">第 {{ postPage }} / {{ postTotalPages }} 页</span>
              <button class="page-btn next" @click="changePostPage(postPage + 1)"
                :disabled="postPage === postTotalPages">
                下一页 <span>→</span>
              </button>
            </div>
          </div>

          <!-- Match Management -->
          <div v-else-if="activeMenu === 'matches'" class="panel fade-in">
            <div class="panel-header">
              <h2>⚽ 赛事管理</h2>
              <button class="sync-match-btn" @click="syncMatches">
                <span>🔄</span> 同步赛事数据
              </button>
            </div>
            <div class="table-wrapper">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>联赛</th>
                    <th>主队</th>
                    <th>客队</th>
                    <th>比分</th>
                    <th>时间</th>
                    <th>状态</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="match in matches" :key="match.id">
                    <td data-label="ID">{{ match.id }}</td>
                    <td data-label="联赛">{{ match.leagueName || match.leagueType }}</td>
                    <td data-label="主队">{{ match.team1 }}</td>
                    <td data-label="客队">{{ match.team2 }}</td>
                    <td data-label="比分">{{ match.team1Score || '-' }} - {{ match.team2Score || '-' }}</td>
                    <td data-label="时间">{{ match.matchDate }} {{ match.timeStart }}</td>
                    <td data-label="状态">
                      <span class="status-badge" :class="getMatchStatusClass(match.status)">
                        {{ getMatchStatusText(match.status) }}
                      </span>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
            <div class="pagination" v-if="matchTotal > 0">
              <button class="page-btn prev" @click="changeMatchPage(matchPage - 1)" :disabled="matchPage === 1">
                <span>←</span> 上一页
              </button>
              <span class="page-info">第 {{ matchPage }} / {{ matchTotalPages }} 页</span>
              <button class="page-btn next" @click="changeMatchPage(matchPage + 1)"
                :disabled="matchPage === matchTotalPages">
                下一页 <span>→</span>
              </button>
            </div>
          </div>


          <!-- Highlights Management -->
          <div v-else-if="activeMenu === 'highlights'" class="panel fade-in">
            <div class="panel-header">
              <h2>📺 看点管理</h2>
              <div class="header-actions">
                <button class="add-btn" @click="openAddHighlight">
                  <span>+</span> 添加看点
                </button>
                <button class="batch-delete-btn" @click="batchDeleteHighlights" v-if="selectedHighlightIds.length > 0">
                  批量删除 ({{ selectedHighlightIds.length }})
                </button>
              </div>
            </div>

            <div class="table-wrapper" v-if="!highlightLoading">
              <table class="data-table">
                <thead>
                  <tr>
                    <th width="50">
                      <input type="checkbox" @change="toggleSelectAllHighlights" :checked="isAllHighlightsSelected" />
                    </th>
                    <th>ID</th>
                    <th>标题</th>
                    <th>描述</th>
                    <th>日期</th>
                    <th>排序</th>
                    <th>状态</th>
                    <th>创建时间</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="item in highlights" :key="item.id">
                    <td>
                      <input type="checkbox" v-model="selectedHighlightIds" :value="item.id" />
                    </td>
                    <td>{{ item.id }}</td>
                    <td class="highlight-title">{{ item.title }}</td>
                    <td class="highlight-desc">{{ truncateContent(item.description, 50) }}</td>
                    <td>{{ item.date }}</td>
                    <td>{{ item.sortOrder }}</td>
                    <td>
                      <button class="status-switch" :class="item.status === 1 ? 'active' : 'disabled'"
                        @click="toggleHighlightStatus(item)">
                        {{ item.status === 1 ? '启用' : '禁用' }}
                      </button>
                    </td>
                    <td>{{ formatTime(item.createdTime) }}</td>
                    <td>
                      <div class="action-buttons">
                        <button class="action-btn edit" @click="openEditHighlight(item)">编辑</button>
                        <button class="action-btn delete" @click="deleteHighlight(item.id)">删除</button>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
            <div v-else class="loading-state">
              <div class="loading-spinner"></div>
              <p>加载中...</p>
            </div>

            <!-- 空状态 -->
            <div v-if="!highlightLoading && highlights.length === 0" class="empty-state">
              <div class="empty-icon">📺</div>
              <p>暂无看点数据</p>
              <button class="add-first-btn" @click="openAddHighlight">添加第一个看点</button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 编辑用户弹窗 -->
    <div class="modal-overlay" v-if="editUserVisible" @click="editUserVisible = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>✏️ 编辑用户</h3>
          <button class="close-btn" @click="editUserVisible = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>用户名</label>
            <input type="text" v-model="editUserForm.username" placeholder="请输入用户名" />
          </div>
          <div class="form-group">
            <label>角色</label>
            <select v-model="editUserForm.role">
              <option value="user">普通用户</option>
              <option value="admin">管理员</option>
            </select>
          </div>
        </div>
        <div class="modal-footer">
          <button class="cancel-btn" @click="editUserVisible = false">取消</button>
          <button class="submit-btn" @click="saveUserEdit">保存修改</button>
        </div>
      </div>
    </div>

    <!-- 添加积分弹窗 -->
    <div class="modal-overlay" v-if="addPointsVisible" @click="addPointsVisible = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>⭐ 添加积分</h3>
          <button class="close-btn" @click="addPointsVisible = false">×</button>
        </div>
        <div class="modal-body">
          <div class="info-row">
            <span class="info-label">用户：</span>
            <span class="info-value">{{ addPointsUser?.username }}</span>
          </div>
          <div class="form-group">
            <label>增加积分</label>
            <input type="number" v-model.number="addPointsAmount" placeholder="请输入积分数量" />
          </div>
        </div>
        <div class="modal-footer">
          <button class="cancel-btn" @click="addPointsVisible = false">取消</button>
          <button class="submit-btn" @click="submitAddPoints">确认添加</button>
        </div>
      </div>
    </div>
    <!-- 看点编辑弹窗 -->
    <div class="modal-overlay" v-if="highlightModalVisible" @click="highlightModalVisible = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ highlightModalTitle }}</h3>
          <button class="close-btn" @click="highlightModalVisible = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>标题</label>
            <input type="text" v-model="highlightForm.title" placeholder="请输入看点标题" />
          </div>
          <div class="form-group">
            <label>描述</label>
            <textarea v-model="highlightForm.description" rows="4" placeholder="请输入看点描述"></textarea>
          </div>
          <div class="form-group">
            <label>日期</label>
            <input type="date" v-model="highlightForm.date" />
          </div>
          <div class="form-group">
            <label>排序（数字越小越靠前）</label>
            <input type="number" v-model="highlightForm.sortOrder" placeholder="0" />
          </div>
          <div class="form-group">
            <label>状态</label>
            <select v-model="highlightForm.status">
              <option :value="1">启用</option>
              <option :value="0">禁用</option>
            </select>
          </div>
        </div>
        <div class="modal-footer">
          <button class="cancel-btn" @click="highlightModalVisible = false">取消</button>
          <button class="submit-btn" @click="saveHighlight">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
// 脚本内容保持不变，完全不动
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import TheNavbar from '@/components/TheNavbar.vue'
import { userApi } from '@/api/user'
import { postApi } from '@/api/post'
import { matchApi } from '@/api/match'

// ========== 状态 ==========
const activeMenu = ref('users')
const loading = ref(false)

// 统计数据
const stats = ref({
  users: 0,
  posts: 0,
  matches: 0
})

// 用户管理
const users = ref<any[]>([])
const userPage = ref(1)
const userPageSize = ref(10)
const userTotal = ref(0)
const userTotalPages = ref(0)
const searchUser = ref('')

// 帖子管理
const posts = ref<any[]>([])
const postPage = ref(1)
const postPageSize = ref(10)
const postTotal = ref(0)
const postTotalPages = ref(0)
const searchPost = ref('')

// 赛事管理
const matches = ref<any[]>([])
const matchPage = ref(1)
const matchPageSize = ref(10)
const matchTotal = ref(0)
const matchTotalPages = ref(0)

// 弹窗
const editUserVisible = ref(false)
const editUserForm = ref({ id: 0, username: '', role: '' })
const addPointsVisible = ref(false)
const addPointsUser = ref<any>(null)
const addPointsAmount = ref(0)

// ========== 看点管理 ==========
const highlights = ref<any[]>([])
const highlightLoading = ref(false)

// 看点弹窗
// 看点弹窗
const highlightModalVisible = ref(false)
const highlightModalTitle = ref('添加看点')
const highlightForm = ref({
  id: null as number | null,
  title: '',
  description: '',
  date: new Date().toISOString().split('T')[0],
  sortOrder: 0,
  status: 1
})

const adminMenu = [
  { id: 'users', name: '用户管理', icon: '👥' },
  { id: 'posts', name: '帖子管理', icon: '📝' },
  { id: 'matches', name: '赛事管理', icon: '⚽' },
  { id: 'highlights', name: '看点管理', icon: '📺' }
]

// ========== 辅助函数 ==========
const formatTime = (time: string) => {
  if (!time) return '未知'
  return new Date(time).toLocaleString()
}

const getMatchStatusClass = (status: number) => {
  if (status === 1) return 'live'
  if (status === 0) return 'upcoming'
  return 'finished'
}

const getMatchStatusText = (status: number) => {
  if (status === 1) return '进行中'
  if (status === 0) return '未开始'
  return '已结束'
}

// ========== 切换菜单 ==========
const switchMenu = (menuId: string) => {
  activeMenu.value = menuId
  if (menuId === 'users') loadUsers()
  else if (menuId === 'posts') loadPosts()
  else if (menuId === 'matches') loadMatches()
  else if (menuId === 'highlights') loadHighlights()
}

// ========== 加载统计 ==========
const loadStats = async () => {
  try {
    const userRes = await userApi.getUserList(1, 1)
    if (userRes.data.code === 200) {
      stats.value.users = userRes.data.data.total || 0
    }
    const postRes = await postApi.getList({ pageNum: 1, pageSize: 1 })
    if (postRes.data.code === 200) {
      stats.value.posts = postRes.data.data.total || 0
    }
  } catch (error) {
    console.error('加载统计失败:', error)
  }
}

// ========== 用户管理 ==========
const loadUsers = async () => {
  loading.value = true
  try {
    const res = await userApi.getUserList(userPage.value, userPageSize.value)
    if (res.data.code === 200) {
      const data = res.data.data
      users.value = data.list || []
      userTotal.value = data.total || 0
      userTotalPages.value = Math.ceil(userTotal.value / userPageSize.value)
      stats.value.users = userTotal.value
    }
  } catch (error) {
    console.error('加载用户失败:', error)
    ElMessage.error('加载用户失败')
  } finally {
    loading.value = false
  }
}

const changeUserPage = (page: number) => {
  if (page < 1 || page > userTotalPages.value) return
  userPage.value = page
  loadUsers()
}

const resetUserSearch = () => {
  searchUser.value = ''
  userPage.value = 1
  loadUsers()
}

const openEditUser = (user: any) => {
  editUserForm.value = { id: user.id, username: user.username, role: user.role }
  editUserVisible.value = true
}

const saveUserEdit = async () => {
  try {
    const res = await userApi.updateUser({
      id: editUserForm.value.id,
      username: editUserForm.value.username,
      role: editUserForm.value.role
    })
    if (res.data.code === 200) {
      ElMessage.success('更新成功')
      editUserVisible.value = false
      loadUsers()
    } else {
      ElMessage.error(res.data.msg || '更新失败')
    }
  } catch (error) {
    console.error('更新用户失败:', error)
    ElMessage.error('更新失败')
  }
}

const toggleUserStatus = async (user: any) => {
  const newStatus = user.status === 1 ? 0 : 1
  const action = newStatus === 0 ? '禁用' : '启用'
  if (!confirm(`确定要${action}用户 ${user.username} 吗？`)) return

  try {
    const res = await userApi.updateUserStatus(user.id, newStatus)
    if (res.data.code === 200) {
      ElMessage.success(`${action}成功`)
      loadUsers()
    } else {
      ElMessage.error(res.data.msg || `${action}失败`)
    }
  } catch (error) {
    console.error(`${action}用户失败:`, error)
    ElMessage.error(`${action}失败`)
  }
}

const openAddPoints = (user: any) => {
  addPointsUser.value = user
  addPointsAmount.value = 0
  addPointsVisible.value = true
}

const submitAddPoints = async () => {
  if (addPointsAmount.value <= 0) {
    ElMessage.warning('请输入大于0的积分数量')
    return
  }
  try {
    const res = await userApi.addPoints(addPointsUser.value.id, addPointsAmount.value)
    if (res.data.code === 200) {
      ElMessage.success(`成功添加 ${addPointsAmount.value} 积分`)
      addPointsVisible.value = false
      loadUsers()
    } else {
      ElMessage.error(res.data.msg || '添加失败')
    }
  } catch (error) {
    console.error('添加积分失败:', error)
    ElMessage.error('添加失败')
  }
}

// ========== 帖子管理 ==========
const loadPosts = async () => {
  loading.value = true
  try {
    const res = await postApi.getList({
      pageNum: postPage.value,
      pageSize: postPageSize.value
    })
    if (res.data.code === 200) {
      const data = res.data.data
      posts.value = data.list || []
      postTotal.value = data.total || 0
      postTotalPages.value = Math.ceil(postTotal.value / postPageSize.value)
      stats.value.posts = postTotal.value
    }
  } catch (error) {
    console.error('加载帖子失败:', error)
    ElMessage.error('加载帖子失败')
  } finally {
    loading.value = false
  }
}

const changePostPage = (page: number) => {
  if (page < 1 || page > postTotalPages.value) return
  postPage.value = page
  loadPosts()
}

const resetPostSearch = () => {
  searchPost.value = ''
  postPage.value = 1
  loadPosts()
}

const togglePostStatus = async (post: any) => {
  const newStatus = post.status === 1 ? 0 : 1
  const action = newStatus === 0 ? '隐藏' : '显示'
  try {
    const res = await postApi.update({ id: post.id, title: post.title, content: post.content, status: newStatus })
    if (res.data.code === 200) {
      ElMessage.success(`${action}成功`)
      loadPosts()
    } else {
      ElMessage.error(res.data.msg || `${action}失败`)
    }
  } catch (error) {
    console.error(`${action}帖子失败:`, error)
    ElMessage.error(`${action}失败`)
  }
}

const deletePost = async (postId: number) => {
  if (!confirm('确定要删除这篇帖子吗？')) return
  try {
    const res = await postApi.delete(postId)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      loadPosts()
    } else {
      ElMessage.error(res.data.msg || '删除失败')
    }
  } catch (error) {
    console.error('删除帖子失败:', error)
    ElMessage.error('删除失败')
  }
}

// ========== 赛事管理 ==========
const loadMatches = async () => {
  loading.value = true
  try {
    const res = await matchApi.getList({})
    if (res.data.code === 200) {
      matches.value = res.data.data || []
      matchTotal.value = matches.value.length
      matchTotalPages.value = Math.ceil(matchTotal.value / matchPageSize.value)
      stats.value.matches = matchTotal.value
    }
  } catch (error) {
    console.error('加载赛事失败:', error)
    ElMessage.error('加载赛事失败')
  } finally {
    loading.value = false
  }
}

const changeMatchPage = (page: number) => {
  if (page < 1 || page > matchTotalPages.value) return
  matchPage.value = page
  loadMatches()
}

const syncMatches = async () => {
  if (!confirm('确定要从API同步最新的赛事数据吗？')) return

  try {
    const response = await fetch('/api/match/sync', {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer ' + localStorage.getItem('token')
      }
    })
    const result = await response.json()

    if (result.code === 200) {
      ElMessage.success('同步成功！')
      loadMatches()  // 刷新赛事列表
    } else {
      ElMessage.error(result.msg || '同步失败')
    }
  } catch (error) {
    console.error('同步失败:', error)
    ElMessage.error('同步失败，请检查网络')
  }
}

// 批量删除选中的看点ID
const selectedHighlightIds = ref<number[]>([])

// 加载看点列表
const loadHighlights = async () => {
  highlightLoading.value = true
  try {
    const token = localStorage.getItem('token')
    const response = await fetch('/api/admin/highlight/list', {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })
    const res = await response.json()
    if (res.code === 200) {
      highlights.value = res.data || []
    }
  } catch (error) {
    console.error('加载看点失败:', error)
    ElMessage.error('加载看点失败')
  } finally {
    highlightLoading.value = false
  }
}

// 打开添加看点弹窗
const openAddHighlight = () => {
  highlightModalTitle.value = '添加看点'
  highlightForm.value = {
    id: null,
    title: '',
    description: '',
    date: new Date().toISOString().split('T')[0],
    sortOrder: 0,
    status: 1
  }
  highlightModalVisible.value = true
}

// 打开编辑看点弹窗
const openEditHighlight = (highlight: any) => {
  highlightModalTitle.value = '编辑看点'
  highlightForm.value = {
    id: highlight.id,
    title: highlight.title,
    description: highlight.description,
    date: highlight.date,
    sortOrder: highlight.sortOrder,
    status: highlight.status
  }
  highlightModalVisible.value = true
}

// 保存看点
const saveHighlight = async () => {
  if (!highlightForm.value.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  if (!highlightForm.value.description.trim()) {
    ElMessage.warning('请输入描述')
    return
  }
  if (!highlightForm.value.date) {
    ElMessage.warning('请选择日期')
    return
  }

  try {
    const token = localStorage.getItem('token')
    const isEdit = highlightForm.value.id !== null
    const url = isEdit
      ? '/api/admin/highlight/update'
      : '/api/admin/highlight/add'

    const response = await fetch(url, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify(highlightForm.value)
    })
    const res = await response.json()

    if (res.code === 200) {
      ElMessage.success(isEdit ? '更新成功' : '添加成功')
      highlightModalVisible.value = false
      loadHighlights()
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (error) {
    console.error('保存看点失败:', error)
    ElMessage.error('操作失败')
  }
}

// 删除看点
const deleteHighlight = async (id: number) => {
  if (!confirm('确定要删除这个看点吗？')) return

  try {
    const token = localStorage.getItem('token')
    const response = await fetch(`/api/admin/highlight/${id}`, {
      method: 'DELETE',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })
    const res = await response.json()

    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadHighlights()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error) {
    console.error('删除看点失败:', error)
    ElMessage.error('删除失败')
  }
}

// 批量删除看点
const batchDeleteHighlights = async () => {
  if (selectedHighlightIds.value.length === 0) {
    ElMessage.warning('请选择要删除的看点')
    return
  }
  if (!confirm(`确定要删除选中的 ${selectedHighlightIds.value.length} 个看点吗？`)) return

  try {
    const token = localStorage.getItem('token')
    const response = await fetch('/api/admin/highlight/batch', {
      method: 'DELETE',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify(selectedHighlightIds.value)
    })
    const res = await response.json()

    if (res.code === 200) {
      ElMessage.success(res.msg || '删除成功')
      selectedHighlightIds.value = []
      loadHighlights()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error) {
    console.error('批量删除失败:', error)
    ElMessage.error('删除失败')
  }
}

// 切换看点状态
const toggleHighlightStatus = async (highlight: any) => {
  const newStatus = highlight.status === 1 ? 0 : 1
  const action = newStatus === 0 ? '禁用' : '启用'

  try {
    const token = localStorage.getItem('token')
    const response = await fetch(`/api/admin/highlight/status/${highlight.id}?status=${newStatus}`, {
      method: 'PUT',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })
    const res = await response.json()

    if (res.code === 200) {
      ElMessage.success(`${action}成功`)
      loadHighlights()
    } else {
      ElMessage.error(res.msg || `${action}失败`)
    }
  } catch (error) {
    console.error('更新状态失败:', error)
    ElMessage.error('操作失败')
  }
}

// 辅助函数：截断文本
const truncateContent = (content: string, maxLength: number = 50) => {
  if (!content) return ''
  return content.length > maxLength ? content.slice(0, maxLength) + '...' : content
}

// 全选/取消全选
const toggleSelectAllHighlights = () => {
  if (isAllHighlightsSelected.value) {
    selectedHighlightIds.value = []
  } else {
    selectedHighlightIds.value = highlights.value.map(h => h.id)
  }
}

const isAllHighlightsSelected = computed(() => {
  return highlights.value.length > 0 && selectedHighlightIds.value.length === highlights.value.length
})

// ========== 初始化 ==========
onMounted(() => {
  loadStats()
  loadUsers()
  loadHighlights()
})
</script>

<style scoped>
/* ========== 基础样式 ========== */
.admin-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e9edf2 100%);
}

.admin-content {
  margin-top: 72px;
  padding: 32px 0 64px;
}

.container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}

/* ========== 页面头部 ========== */
.page-header {
  text-align: center;
  margin-bottom: 40px;
}

.header-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  background: linear-gradient(135deg, #1e3a5f 0%, #2d5a87 100%);
  padding: 6px 16px;
  border-radius: 40px;
  margin-bottom: 16px;
}

.badge-icon {
  font-size: 0.9rem;
}

.badge-text {
  font-size: 0.8rem;
  font-weight: 600;
  letter-spacing: 1px;
  color: #fff;
}

.page-header h1 {
  font-size: 2.5rem;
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

/* ========== 统计卡片 ========== */
.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  margin-bottom: 32px;
}

.stat-card {
  background: #fff;
  border-radius: 24px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.04);
  transition: all 0.3s ease;
  border: 1px solid rgba(0, 0, 0, 0.05);
  position: relative;
  overflow: hidden;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  background: var(--card-color);
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
}

.stat-icon-wrapper {
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.1) 0%, rgba(99, 102, 241, 0.05) 100%);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-icon {
  font-size: 1.8rem;
}

.stat-info {
  flex: 1;
}

.stat-value {
  display: block;
  font-size: 2rem;
  font-weight: 800;
  color: #1a2a3a;
  letter-spacing: -0.5px;
}

.sync-value {
  cursor: pointer;
  transition: opacity 0.2s;
}

.sync-value:hover {
  opacity: 0.7;
}

.stat-label {
  font-size: 0.85rem;
  color: #7a8b9f;
  font-weight: 500;
}

.stat-trend {
  font-size: 0.7rem;
  color: #9aaebf;
}

/* ========== 管理菜单 ========== */
.admin-menu {
  display: flex;
  gap: 12px;
  margin-bottom: 32px;
  background: #fff;
  padding: 8px;
  border-radius: 60px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.menu-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 14px 20px;
  background: transparent;
  border: none;
  border-radius: 50px;
  cursor: pointer;
  font-size: 0.95rem;
  font-weight: 500;
  color: #6b7b8e;
  transition: all 0.3s ease;
}

.menu-btn:hover {
  background: rgba(30, 58, 95, 0.08);
  color: #1e3a5f;
}

.menu-btn.active {
  background: linear-gradient(135deg, #1e3a5f 0%, #2d5a87 100%);
  color: #fff;
  box-shadow: 0 4px 12px rgba(30, 58, 95, 0.25);
}

.menu-icon {
  font-size: 1.2rem;
}

/* ========== 内容区域 ========== */
.content-area {
  background: #fff;
  border-radius: 28px;
  padding: 28px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 16px;
}

.panel-header h2 {
  font-size: 1.4rem;
  font-weight: 600;
  color: #1a2a3a;
}

/* ========== 搜索栏 ========== */
.search-bar {
  display: flex;
  gap: 10px;
}

.search-input {
  padding: 10px 16px;
  border: 1px solid #e0e6ed;
  border-radius: 40px;
  outline: none;
  font-size: 0.9rem;
  width: 220px;
  transition: all 0.2s;
}

.search-input:focus {
  border-color: #2d5a87;
  box-shadow: 0 0 0 3px rgba(45, 90, 135, 0.1);
}

.search-btn,
.reset-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  border: none;
  border-radius: 40px;
  cursor: pointer;
  font-size: 0.85rem;
  font-weight: 500;
  transition: all 0.2s;
}

.search-btn {
  background: linear-gradient(135deg, #1e3a5f 0%, #2d5a87 100%);
  color: #fff;
}

.search-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 10px rgba(30, 58, 95, 0.3);
}

.reset-btn {
  background: #f0f2f5;
  color: #6b7b8e;
}

.reset-btn:hover {
  background: #e4e8ef;
}

.sync-match-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 24px;
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border: none;
  border-radius: 40px;
  color: #fff;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.sync-match-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.3);
}

/* ========== 表格样式 ========== */
.table-wrapper {
  overflow-x: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th {
  text-align: left;
  padding: 16px 12px;
  background: #f8fafd;
  font-weight: 600;
  color: #4a5b6e;
  font-size: 0.85rem;
  border-bottom: 2px solid #eef2f6;
}

.data-table td {
  padding: 16px 12px;
  border-bottom: 1px solid #eef2f6;
  color: #3a4a5e;
  font-size: 0.9rem;
}

.data-table tr:hover {
  background: #fafbfd;
}

.post-title {
  max-width: 250px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* ========== 标签/徽章 ========== */
.role-tag {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 30px;
  font-size: 0.75rem;
  font-weight: 600;
}

.role-tag.admin {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: #fff;
}

.role-tag.user {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: #fff;
}

.status-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 30px;
  font-size: 0.75rem;
  font-weight: 600;
}

.status-badge.active {
  background: #d1fae5;
  color: #059669;
}

.status-badge.disabled {
  background: #fee2e2;
  color: #dc2626;
}

.status-badge.published {
  background: #dbeafe;
  color: #2563eb;
}

.status-badge.hidden {
  background: #fee2e2;
  color: #dc2626;
}

.status-badge.live {
  background: #fee2e2;
  color: #dc2626;
}

.status-badge.upcoming {
  background: #dbeafe;
  color: #2563eb;
}

.status-badge.finished {
  background: #e5e7eb;
  color: #6b7280;
}

/* ========== 操作按钮 ========== */
.action-buttons {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.action-btn {
  padding: 6px 14px;
  border: none;
  border-radius: 30px;
  cursor: pointer;
  font-size: 0.75rem;
  font-weight: 500;
  transition: all 0.2s;
}

.action-btn.edit {
  background: #dbeafe;
  color: #2563eb;
}

.action-btn.edit:hover {
  background: #bfdbfe;
  transform: translateY(-1px);
}

.action-btn.toggle {
  background: #fef3c7;
  color: #d97706;
}

.action-btn.toggle:hover {
  background: #fde68a;
  transform: translateY(-1px);
}

.action-btn.points {
  background: #e0e7ff;
  color: #4f46e5;
}

.action-btn.points:hover {
  background: #c7d2fe;
  transform: translateY(-1px);
}

.action-btn.delete {
  background: #fee2e2;
  color: #dc2626;
}

.action-btn.delete:hover {
  background: #fecaca;
  transform: translateY(-1px);
}

/* ========== 分页 ========== */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #eef2f6;
}

.page-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 20px;
  background: #f8fafd;
  border: 1px solid #e0e6ed;
  border-radius: 40px;
  cursor: pointer;
  font-size: 0.85rem;
  font-weight: 500;
  color: #4a5b6e;
  transition: all 0.2s;
}

.page-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #1e3a5f 0%, #2d5a87 100%);
  border-color: transparent;
  color: #fff;
  transform: translateY(-1px);
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.page-info {
  color: #7a8b9f;
  font-size: 0.85rem;
}

/* ========== 加载状态 ========== */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px;
  gap: 16px;
}

.loading-spinner {
  width: 48px;
  height: 48px;
  border: 3px solid #eef2f6;
  border-top-color: #1e3a5f;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.loading-state p {
  color: #9aaebf;
}

/* ========== TODO占位 ========== */
.todo-placeholder {
  text-align: center;
  padding: 80px 20px;
}

.todo-icon {
  font-size: 4rem;
  margin-bottom: 16px;
  opacity: 0.5;
}

.todo-placeholder h3 {
  font-size: 1.3rem;
  color: #4a5b6e;
  margin-bottom: 8px;
}

.todo-placeholder p {
  color: #9aaebf;
}

/* ========== 弹窗 ========== */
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
  z-index: 2000;
}

.modal-content {
  background: #fff;
  border-radius: 28px;
  width: 90%;
  max-width: 450px;
  overflow: hidden;
  animation: modalSlideIn 0.2s ease;
}

@keyframes modalSlideIn {
  from {
    opacity: 0;
    transform: scale(0.96);
  }

  to {
    opacity: 1;
    transform: scale(1);
  }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #eef2f6;
}

.modal-header h3 {
  font-size: 1.2rem;
  font-weight: 600;
  color: #1a2a3a;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #9aaebf;
  transition: color 0.2s;
}

.close-btn:hover {
  color: #dc2626;
}

.modal-body {
  padding: 24px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid #eef2f6;
}

.info-row {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: #f8fafd;
  border-radius: 16px;
  margin-bottom: 20px;
}

.info-label {
  font-weight: 600;
  color: #4a5b6e;
}

.info-value {
  color: #1a2a3a;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #4a5b6e;
  font-size: 0.85rem;
}

.form-group input,
.form-group select {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid #e0e6ed;
  border-radius: 16px;
  outline: none;
  font-size: 0.9rem;
  transition: all 0.2s;
}

.form-group input:focus,
.form-group select:focus {
  border-color: #2d5a87;
  box-shadow: 0 0 0 3px rgba(45, 90, 135, 0.1);
}

.cancel-btn {
  padding: 10px 24px;
  background: #f0f2f5;
  border: none;
  border-radius: 40px;
  cursor: pointer;
  font-size: 0.85rem;
  font-weight: 500;
  color: #6b7b8e;
  transition: all 0.2s;
}

.cancel-btn:hover {
  background: #e4e8ef;
}

.submit-btn {
  padding: 10px 28px;
  background: linear-gradient(135deg, #1e3a5f 0%, #2d5a87 100%);
  color: #fff;
  border: none;
  border-radius: 40px;
  cursor: pointer;
  font-size: 0.85rem;
  font-weight: 600;
  transition: all 0.2s;
}

.submit-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(30, 58, 95, 0.3);
}

/* ========== 动画 ========== */
.fade-in {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }

  to {
    opacity: 1;
  }
}

/* ========== 响应式 ========== */
@media (max-width: 992px) {
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }

  .admin-menu {
    flex-wrap: wrap;
    border-radius: 24px;
  }

  .menu-btn {
    min-width: calc(25% - 12px);
  }
}

@media (max-width: 768px) {
  .container {
    padding: 0 16px;
  }

  .content-area {
    padding: 20px;
  }

  .panel-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .search-bar {
    width: 100%;
  }

  .search-input {
    flex: 1;
  }

  .data-table th,
  .data-table td {
    padding: 12px 8px;
  }

  .action-buttons {
    flex-direction: column;
  }

  .action-btn {
    text-align: center;
  }
}

@media (max-width: 576px) {
  .stats-cards {
    grid-template-columns: 1fr;
  }

  .admin-menu {
    flex-direction: column;
  }

  .menu-btn {
    min-width: auto;
  }

  .pagination {
    flex-direction: column;
    gap: 12px;
  }

  .modal-content {
    width: 95%;
  }

  /* 看点管理额外样式 */
  .header-actions {
    display: flex;
    gap: 12px;
  }

  .add-btn {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 8px 20px;
    background: linear-gradient(135deg, #10b981, #059669);
    border: none;
    border-radius: 30px;
    color: #fff;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.2s;
  }

  .add-btn:hover {
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(16, 185, 129, 0.3);
  }

  .batch-delete-btn {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 8px 20px;
    background: #ef4444;
    border: none;
    border-radius: 30px;
    color: #fff;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.2s;
  }

  .batch-delete-btn:hover {
    background: #dc2626;
    transform: translateY(-1px);
  }

  .status-switch {
    padding: 4px 12px;
    border: none;
    border-radius: 30px;
    cursor: pointer;
    font-size: 0.7rem;
    font-weight: 600;
  }

  .status-switch.active {
    background: #d1fae5;
    color: #059669;
  }

  .status-switch.disabled {
    background: #fee2e2;
    color: #dc2626;
  }

  .highlight-title {
    max-width: 200px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .highlight-desc {
    max-width: 250px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .add-first-btn {
    margin-top: 16px;
    padding: 10px 24px;
    background: linear-gradient(135deg, #1e3a5f, #2d5a87);
    border: none;
    border-radius: 30px;
    color: #fff;
    cursor: pointer;
  }
}
</style>
