<template>
  <div class="forum-page">
    <TheNavbar />

    <div class="forum-content">
      <div class="container">
        <div class="forum-layout">
          <!-- Left Sidebar - 重新设计 -->
          <aside class="sidebar">
            <div class="sidebar-header">
              <div class="sidebar-title">
                <span class="title-icon">💬</span>
                <h3>论坛分类</h3>
              </div>
              <div class="total-posts-badge">
                <span class="badge-number">{{ totalPosts || total }}</span>
                <span class="badge-label">帖子</span>
              </div>
            </div>
            <nav class="sidebar-nav">
              <button v-for="category in categories" :key="category.id" class="nav-item"
                :class="{ active: activeCategory === category.id }" @click="switchCategory(category.id)">
                <span class="nav-icon">
                  <el-icon>
                    <component :is="category.icon" />
                  </el-icon>
                </span>
                <span class="nav-label">{{ category.name }}</span>
                <span class="nav-count" :class="{ hot: category.postCount > 50 }">
                  {{ category.postCount || 0 }}
                </span>
              </button>
            </nav>
            <div class="sidebar-footer">
              <div class="tip-card">
                <el-icon class="tip-icon">
                  <ChatLineSquare />
                </el-icon>
                <div class="tip-content">
                  <p>文明发言</p>
                  <span>友善交流</span>
                </div>
              </div>
            </div>
          </aside>

          <!-- Main Content - 重新设计 -->
          <main class="main-area">
            <div class="main-header">
              <div class="header-left">
                <div class="category-banner">
                  <span class="banner-icon">
                    <el-icon>
                      <component :is="currentCategoryIcon" />
                    </el-icon>
                  </span>
                  <h2>{{ currentCategoryName }}</h2>
                </div>
                <div class="stats-info">
                  <span class="stats-badge">
                    <span class="stats-dot"></span>
                    {{ total }} 篇帖子
                  </span>
                </div>
              </div>
              <div class="filter-bar">
                <div class="sort-switch">
                  <button class="sort-option" :class="{ active: sortBy === 'latest' }" @click="sortBy = 'latest'">
                    <el-icon class="sort-icon">
                      <Clock />
                    </el-icon>
                    <span>最新</span>
                  </button>
                  <button class="sort-option" :class="{ active: sortBy === 'hot' }" @click="sortBy = 'hot'">
                    <el-icon class="sort-icon">
                      <TrendCharts />
                    </el-icon>
                    <span>最热</span>
                  </button>
                </div>
              </div>
            </div>

            <!-- Posts List - 重新设计卡片样式 -->
            <div class="posts-list" ref="postsContainer" v-if="!loading">
              <!-- 骨架屏 -->
              <div v-if="skeletonLoading" class="skeleton-list">
                <div v-for="i in 3" :key="i" class="skeleton-card">
                  <div class="skeleton-avatar"></div>
                  <div class="skeleton-content">
                    <div class="skeleton-title"></div>
                    <div class="skeleton-text"></div>
                    <div class="skeleton-text short"></div>
                    <div class="skeleton-meta"></div>
                  </div>
                </div>
              </div>

              <!-- 帖子列表 -->
              <div v-else>
                <div v-for="post in posts" :key="post.id" class="post-card" @click="viewPost(post.id)">
                  <!-- 置顶/热帖标识 -->
                  <div class="post-badges">
                    <span v-if="post.isTop" class="badge top">置顶</span>
                    <span v-if="post.isHot" class="badge hot">热帖</span>
                  </div>

                  <div class="post-avatar">
                    <div class="avatar-circle">
                      <img v-if="post.authorAvatar" :src="'' + post.authorAvatar" alt="头像" />
                      <span v-else>{{ post.authorName?.charAt(0) || 'U' }}</span>
                    </div>
                  </div>

                  <div class="post-content">
                    <div class="post-title-wrapper">
                      <h3 class="post-title">{{ post.title }}</h3>
                    </div>
                    <p class="post-excerpt">{{ truncateContent(post.content) }}</p>
                    <div class="post-meta">
                      <div class="meta-left">
                        <span class="post-author">
                          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                            stroke-width="2">
                            <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2M12 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8z" />
                          </svg>
                          {{ post.authorName || '匿名用户' }}
                        </span>
                        <span class="post-time">
                          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                            stroke-width="2">
                            <circle cx="12" cy="12" r="10" />
                            <polyline points="12 6 12 12 16 14" />
                          </svg>
                          {{ formatTime(post.createdTime) }}
                        </span>
                        <span class="post-comments">
                          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                            stroke-width="2">
                            <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
                          </svg>
                          {{ post.commentCount }}
                        </span>
                      </div>
                      <div class="meta-right">
                        <span class="post-likes" @click.stop="likePost(post.id)">
                          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                            stroke-width="2">
                            <path
                              d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" />
                          </svg>
                          <span>{{ post.likeCount || 0 }}</span>
                        </span>
                        <div class="post-actions" v-if="canManagePost(post) || canDeletePost(post)">
                          <button v-if="canManagePost(post)" class="action-btn edit" @click.stop="editPost(post)">
                            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                              stroke-width="2">
                              <path d="M17 3l4 4-7 7H10v-4l7-7z" />
                              <path d="M4 20h16" />
                            </svg>
                            编辑
                          </button>
                          <button v-if="canDeletePost(post)" class="action-btn delete"
                            @click.stop="deletePost(post.id)">
                            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                              stroke-width="2">
                              <path d="M4 7h16M10 11v6M14 11v6M5 7l1 12a2 2 0 0 0 2 2h8a2 2 0 0 0 2-2l1-12" />
                            </svg>
                            删除
                          </button>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 空状态 -->
              <div v-if="posts.length === 0 && !loading && !skeletonLoading" class="empty-state">
                <div class="empty-illustration">
                  <span class="empty-emoji">📝</span>
                  <div class="empty-circle"></div>
                </div>
                <h3>暂无帖子</h3>
                <p>成为第一个发帖的人吧</p>
                <button class="empty-create-btn" @click="openCreateModal">发布第一条帖子</button>
              </div>

              <!-- 分页 -->
              <div class="pagination-wrapper" v-if="totalPages > 1">
                <button class="page-btn prev" @click="handlePageChange(pageNum - 1)" :disabled="pageNum === 1">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M15 18l-6-6 6-6" />
                  </svg>
                  上一页
                </button>

                <div class="page-numbers">
                  <button v-for="p in visiblePages" :key="p" class="page-num"
                    :class="{ active: p === pageNum, dots: p === '...' }"
                    @click="p !== '...' ? handlePageChange(p as number) : null">
                    {{ p }}
                  </button>
                </div>

                <button class="page-btn next" @click="handlePageChange(pageNum + 1)" :disabled="pageNum >= totalPages">
                  下一页
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M9 18l6-6-6-6" />
                  </svg>
                </button>
              </div>
            </div>

            <div v-if="loading && !skeletonLoading" class="loading-state">
              <div class="loading-spinner"></div>
              <span>加载中...</span>
            </div>
          </main>
        </div>
      </div>
    </div>

    <!-- Float Button -->
    <button class="float-btn" @click="openCreateModal">
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="white" stroke-width="2">
        <path d="M12 5v14M5 12h14" />
      </svg>
    </button>

    <!-- Post Modal -->
    <el-dialog v-model="showPostModal" :title="isEditing ? '编辑帖子' : '发布新帖'" width="600px" :close-on-click-modal="false"
      @close="closeModal" class="post-modal">
      <el-form :model="postForm" label-width="80px" @submit.prevent>
        <el-form-item label="标题" required>
          <el-input v-model="postForm.title" placeholder="请输入帖子标题（建议20字以内）" maxlength="100" show-word-limit clearable />
        </el-form-item>
        <el-form-item label="分类" required>
          <el-select v-model="postForm.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option :value="1" label="广场">
              <span style="display: flex; align-items: center; gap: 8px;">
                <el-icon>
                  <HomeFilled />
                </el-icon>
                <span>广场</span>
              </span>
            </el-option>
            <el-option :value="2" label="球星">
              <span style="display: flex; align-items: center; gap: 8px;">
                <el-icon>
                  <Star />
                </el-icon>
                <span>球星</span>
              </span>
            </el-option>
            <el-option :value="3" label="球队">
              <span style="display: flex; align-items: center; gap: 8px;">
                <el-icon>
                  <Soccer />
                </el-icon>
                <span>球队</span>
              </span>
            </el-option>
            <el-option :value="4" label="游戏">
              <span style="display: flex; align-items: center; gap: 8px;">
                <el-icon>
                  <Monitor />
                </el-icon>
                <span>游戏</span>
              </span>
            </el-option>
            <el-option :value="5" label="世界杯">
              <span style="display: flex; align-items: center; gap: 8px;">
                <el-icon>
                  <Trophy />
                </el-icon>
                <span>世界杯</span>
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input v-model="postForm.content" type="textarea" :rows="8" placeholder="请输入帖子内容（支持换行，建议详细描述）"
            maxlength="5000" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="closeModal">取消</el-button>
          <el-button type="primary" @click="submitPost" :loading="submitting">
            {{ isEditing ? '保存修改' : '发布' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
  <nav class="sidebar-nav">
  <button v-for="category in categories" :key="category.id" class="nav-item"
    :class="{ active: activeCategory === category.id }" @click="switchCategory(category.id)">
    <span class="nav-icon">
      <el-icon v-if="category.id === 1"><HomeFilled /></el-icon>
      <el-icon v-else-if="category.id === 2"><Star /></el-icon>
      <el-icon v-else-if="category.id === 3"><Soccer /></el-icon>
      <el-icon v-else-if="category.id === 4"><Monitor /></el-icon>
      <el-icon v-else-if="category.id === 5"><Trophy /></el-icon>
    </span>
    <span class="nav-label">{{ category.name }}</span>
    <span class="nav-count" :class="{ hot: category.postCount > 50 }">
      {{ category.postCount || 0 }}
    </span>
  </button>
</nav>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import TheNavbar from '@/components/TheNavbar.vue'
import { useUserStore } from '@/stores/user'
import { postApi } from '@/api/post'
import { HomeFilled, Star, Soccer, Monitor, Trophy, ChatDotRound, Clock, TrendCharts, ChatLineSquare } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// ========== 状态 ==========
const posts = ref<any[]>([])
const loading = ref(false)
const skeletonLoading = ref(false)
const submitting = ref(false)
const activeCategory = ref<number | null>(null)
const sortBy = ref('latest')
const pageNum = ref(1)
const pageSize = ref(5)
const total = ref(0)
const totalPosts = ref(0)

const showPostModal = ref(false)
const isEditing = ref(false)
const editingPost = ref<any>(null)

const postForm = ref({
  title: '',
  content: '',
  categoryId: 1
})

// 分类列表
const categories = ref([
  { id: 1, name: '广场', icon: 'HomeFilled', postCount: 0 },
  { id: 2, name: '球星', icon: 'Star', postCount: 0 },
  { id: 3, name: '球队', icon: 'Soccer', postCount: 0 },
  { id: 4, name: '游戏', icon: 'Monitor', postCount: 0 },
  { id: 5, name: '世界杯', icon: 'Trophy', postCount: 0 }
])

const currentCategoryName = computed(() => {
  const cat = categories.value.find(c => c.id === activeCategory.value)
  return cat ? cat.name : '全部'
})

const currentCategoryIcon = computed(() => {
  const cat = categories.value.find(c => c.id === activeCategory.value)
  if (!cat) return 'ChatDotRound'
  return cat.icon
})

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

const visiblePages = computed<(number | string)[]>(() => {
  const current = pageNum.value
  const total = totalPages.value
  if (total <= 7) {
    return Array.from({ length: total }, (_, i) => i + 1)
  }

  const pages: (number | string)[] = [1]

  if (current > 3) pages.push('...')

  const start = Math.max(2, current - 1)
  const end = Math.min(total - 1, current + 1)
  for (let i = start; i <= end; i++) {
    if (!pages.includes(i)) pages.push(i)
  }

  if (current < total - 2) pages.push('...')
  pages.push(total)

  return pages
})

// ========== 辅助函数 ==========
const getInitials = (name: string) => {
  if (!name) return 'U'
  return name.slice(0, 2).toUpperCase()
}

const truncateContent = (content: string, maxLength: number = 120) => {
  if (!content) return ''
  if (content.length <= maxLength) return content
  return content.substring(0, maxLength) + '...'
}

const formatTime = (time: string) => {
  if (!time) return '未知时间'
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const minutes = Math.floor(diff / (1000 * 60))
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return date.toLocaleDateString()
}

const canManagePost = (post: any) => {
  return post.userId === userStore.userId
}

const canDeletePost = (post: any) => {
  return post.userId === userStore.userId || userStore.role === 'admin'
}

// ========== 加载帖子列表 ==========
const loadPosts = async () => {
  loading.value = true
  skeletonLoading.value = true
  try {
    const params: any = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    if (activeCategory.value) {
      params.categoryId = activeCategory.value
    }

    const res = await postApi.getList(params)
    if (res.data.code === 200) {
      const data = res.data.data
      posts.value = data.list || []
      total.value = data.total || 0
    }
  } catch (error) {
    console.error('加载帖子失败:', error)
    ElMessage.error('加载帖子失败')
  } finally {
    loading.value = false
    skeletonLoading.value = false
  }
}

// ========== 切换分类 ==========
const switchCategory = (categoryId: number) => {
  activeCategory.value = categoryId
  pageNum.value = 1
  loadPosts()
}

// ========== 切换排序 ==========
watch(sortBy, () => {
  pageNum.value = 1
  loadPosts()
})

// ========== 分页 ==========
const handlePageChange = (page: number) => {
  if (page < 1 || page > totalPages.value) return
  pageNum.value = page
  loadPosts()
  const postsContainer = document.querySelector('.posts-list')
  if (postsContainer) postsContainer.scrollTop = 0
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  pageNum.value = 1
  loadPosts()
}

// ========== 查看帖子详情 ==========
const viewPost = (id: number) => {
  router.push(`/forum/post/${id}`)
}

// ========== 发布/编辑帖子 ==========
const openCreateModal = () => {
  isEditing.value = false
  editingPost.value = null
  postForm.value = {
    title: '',
    content: '',
    categoryId: 1
  }
  showPostModal.value = true
}

const editPost = (post: any) => {
  isEditing.value = true
  editingPost.value = post
  postForm.value = {
    title: post.title,
    content: post.content,
    categoryId: post.categoryId || 1
  }
  showPostModal.value = true
}

const submitPost = async () => {
  if (!userStore.isLoggedIn()) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  if (!postForm.value.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  if (!postForm.value.content.trim()) {
    ElMessage.warning('请输入内容')
    return
  }

  submitting.value = true
  try {
    if (isEditing.value && editingPost.value) {
      const res = await postApi.update({
        id: editingPost.value.id,
        title: postForm.value.title,
        content: postForm.value.content
      })
      if (res.data.code === 200) {
        ElMessage.success('更新成功')
        closeModal()
        loadPosts()
      } else {
        ElMessage.error(res.data.msg || '更新失败')
      }
    } else {
      const res = await postApi.create({
        title: postForm.value.title,
        content: postForm.value.content,
        categoryId: postForm.value.categoryId
      })
      if (res.data.code === 200) {
        ElMessage.success(res.data.msg || '发布成功')
        closeModal()
        pageNum.value = 1
        loadPosts()
      } else {
        ElMessage.error(res.data.msg || '发布失败')
      }
    }
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

const deletePost = async (postId: number) => {
  try {
    const res = await postApi.delete(postId)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      loadPosts()
    } else {
      ElMessage.error(res.data.msg || '删除失败')
    }
  } catch (error) {
    console.error('删除失败:', error)
    ElMessage.error('删除失败，请稍后重试')
  }
}

const likePost = async (postId: number) => {
  if (!userStore.isLoggedIn()) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  try {
    const res = await postApi.like(postId, userStore.userId)
    if (res.data.code === 200) {
      const post = posts.value.find(p => p.id === postId)
      if (post) {
        const msg = res.data.msg
        if (msg === '已取消点赞') {
          post.likeCount = (post.likeCount || 0) - 1
          ElMessage.success('已取消点赞')
        } else {
          post.likeCount = (post.likeCount || 0) + 1
          ElMessage.success(msg || '点赞成功')
        }
      }
    } else {
      ElMessage.error(res.data.msg || '操作失败')
    }
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败')
  }
}

const closeModal = () => {
  showPostModal.value = false
  isEditing.value = false
  editingPost.value = null
  postForm.value = {
    title: '',
    content: '',
    categoryId: 1
  }
}

onMounted(() => {
  loadPosts()
})
</script>

<style scoped>
.forum-page {
  min-height: 100vh;
  background: linear-gradient(145deg, #f0f2f8 0%, #e8ecf5 100%);
}

.forum-content {
  padding: 100px 0 60px;
}

.container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}

.forum-layout {
  display: flex;
  gap: 28px;
}

/* ========== Sidebar 全新设计 ========== */
.sidebar {
  width: 280px;
  flex-shrink: 0;
  background: #fff;
  border-radius: 28px;
  box-shadow: 0 8px 28px rgba(0, 0, 0, 0.04);
  overflow: hidden;
  position: sticky;
  top: 100px;
  height: fit-content;
  transition: all 0.3s ease;
  border: 1px solid rgba(0, 0, 0, 0.04);
}

.sidebar-header {
  padding: 24px 20px 16px;
  background: linear-gradient(135deg, #a6b1e3 0%, #230441 100%);
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
}

.sidebar-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.title-icon {
  font-size: 1.6rem;
}

.sidebar-title h3 {
  font-size: 1.1rem;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.total-posts-badge {
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(4px);
  padding: 6px 12px;
  border-radius: 30px;
  text-align: center;
}

.badge-number {
  display: block;
  font-size: 1.2rem;
  font-weight: 700;
  color: #fff;
  line-height: 1.2;
}

.badge-label {
  font-size: 0.6rem;
  color: rgba(255, 255, 255, 0.7);
}

.sidebar-nav {
  padding: 12px 0;
}

.nav-item {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 20px;
  background: transparent;
  border: none;
  cursor: pointer;
  transition: all 0.25s ease;
  font-size: 0.95rem;
  color: #5a6b7e;
  position: relative;
}

.nav-item:hover {
  background: #f5f7fc;
  color: #667eea;
}

.nav-item.active {
  background: linear-gradient(90deg, rgba(102, 126, 234, 0.08) 0%, transparent 100%);
  color: #667eea;
  font-weight: 500;
}

.nav-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 12px;
  bottom: 12px;
  width: 3px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 0 3px 3px 0;
}

.nav-icon {
  font-size: 1.3rem;
}

.nav-label {
  flex: 1;
  text-align: left;
  font-weight: 500;
}

.nav-count {
  font-size: 0.7rem;
  color: #9aaebf;
  background: #f0f2f5;
  padding: 2px 8px;
  border-radius: 30px;
  min-width: 32px;
  text-align: center;
}

.nav-count.hot {
  background: linear-gradient(135deg, #ff6b6b, #ee5a5a);
  color: #fff;
}

.nav-item.active .nav-count {
  background: rgba(102, 126, 234, 0.15);
  color: #667eea;
}

.sidebar-footer {
  padding: 20px;
  border-top: 1px solid #eef2f6;
}

.tip-card {
  background: linear-gradient(135deg, #fef3c7, #fde68a);
  border-radius: 20px;
  padding: 14px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.tip-icon {
  font-size: 1.5rem;
}

.tip-content p {
  font-size: 0.8rem;
  font-weight: 600;
  color: #92400e;
  margin: 0;
}

.tip-content span {
  font-size: 0.65rem;
  color: #b45309;
}

/* ========== Main Header ========== */
.main-area {
  flex: 1;
  background: #fff;
  border-radius: 28px;
  box-shadow: 0 8px 28px rgba(0, 0, 0, 0.04);
  overflow: hidden;
  border: 1px solid rgba(0, 0, 0, 0.04);
}

.main-header {
  padding: 20px 28px;
  border-bottom: 1px solid #eef2f6;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  background: #fff;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.category-banner {
  display: flex;
  align-items: center;
  gap: 10px;
}

.banner-icon {
  font-size: 1.6rem;
}

.category-banner h2 {
  font-size: 1.4rem;
  font-weight: 700;
  background: linear-gradient(135deg, #1e3a5f, #2d5a87);
  background-clip: text;
  -webkit-background-clip: text;
  color: transparent;
  margin: 0;
}

.stats-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.stats-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  background: #f0f2f5;
  border-radius: 30px;
  font-size: 0.8rem;
  color: #5a6b7e;
}

.stats-dot {
  width: 6px;
  height: 6px;
  background: #10b981;
  border-radius: 50%;
}

/* ========== Sort Switch ========== */
.sort-switch {
  display: flex;
  background: #f0f2f5;
  border-radius: 50px;
  padding: 4px;
}

.sort-option {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 20px;
  background: transparent;
  border: none;
  border-radius: 40px;
  cursor: pointer;
  font-size: 0.85rem;
  font-weight: 500;
  color: #8a9bb0;
  transition: all 0.2s ease;
}

.sort-option:hover {
  color: #667eea;
}

.sort-option.active {
  background: #fff;
  color: #667eea;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.sort-icon {
  font-size: 0.9rem;
}

/* ========== Posts List ========== */
.posts-list {
  padding: 8px 0;
  min-height: 500px;
}

/* 帖子卡片 */
.post-card {
  display: flex;
  gap: 20px;
  padding: 24px 28px;
  border-bottom: 1px solid #eef2f6;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
}

.post-card:hover {
  background: linear-gradient(90deg, #f8faff, transparent);
  transform: translateX(4px);
}

.post-badges {
  position: absolute;
  top: 20px;
  right: 28px;
  display: flex;
  gap: 6px;
}

.badge {
  font-size: 0.65rem;
  padding: 2px 10px;
  border-radius: 20px;
  font-weight: 600;
}

.badge.top {
  background: linear-gradient(135deg, #ef4444, #dc2626);
  color: #fff;
}

.badge.hot {
  background: linear-gradient(135deg, #f59e0b, #d97706);
  color: #fff;
}

.post-avatar {
  flex-shrink: 0;
}

.avatar-circle {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.avatar-circle img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-circle span {
  font-size: 1rem;
  font-weight: 600;
  color: #fff;
}

.post-card:hover .avatar-circle {
  transform: scale(1.05);
}

.avatar-initials {
  font-size: 1rem;
  font-weight: 600;
  color: #fff;
}

.post-content {
  flex: 1;
}

.post-title-wrapper {
  margin-bottom: 10px;
}

.post-title {
  font-size: 1.1rem;
  font-weight: 600;
  color: #1a2a3a;
  margin: 0;
  transition: color 0.3s ease;
  line-height: 1.4;
}

.post-card:hover .post-title {
  color: #667eea;
}

.post-excerpt {
  color: #8a9bb0;
  font-size: 0.85rem;
  line-height: 1.5;
  margin-bottom: 14px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  /* 添加标准属性 */
  -webkit-box-orient: vertical;
}

.post-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.meta-left {
  display: flex;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
}

.post-author,
.post-time,
.post-comments {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 0.75rem;
  color: #9aaebf;
}

.post-author svg,
.post-time svg,
.post-comments svg {
  opacity: 0.6;
}

.meta-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.post-likes {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 0.75rem;
  color: #9aaebf;
  cursor: pointer;
  transition: all 0.2s;
  padding: 4px 10px;
  border-radius: 30px;
}

.post-likes:hover {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.post-likes svg {
  transition: all 0.2s;
}

.post-likes:hover svg {
  stroke: #ef4444;
}

.post-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 12px;
  background: transparent;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-size: 0.7rem;
  font-weight: 500;
  transition: all 0.2s;
}

.action-btn.edit {
  color: #667eea;
}

.action-btn.edit:hover {
  background: rgba(102, 126, 234, 0.1);
}

.action-btn.delete {
  color: #ef4444;
}

.action-btn.delete:hover {
  background: rgba(239, 68, 68, 0.1);
}

/* ========== 骨架屏 ========== */
.skeleton-list {
  padding: 0 28px;
}

.skeleton-card {
  display: flex;
  gap: 20px;
  padding: 24px 0;
  border-bottom: 1px solid #eef2f6;
}

.skeleton-avatar {
  width: 52px;
  height: 52px;
  background: linear-gradient(90deg, #f0f2f5 25%, #e8ecf5 50%, #f0f2f5 75%);
  background-size: 200% 100%;
  border-radius: 50%;
  animation: skeleton-loading 1.5s infinite;
}

.skeleton-content {
  flex: 1;
}

.skeleton-title {
  width: 60%;
  height: 22px;
  background: linear-gradient(90deg, #f0f2f5 25%, #e8ecf5 50%, #f0f2f5 75%);
  background-size: 200% 100%;
  border-radius: 8px;
  margin-bottom: 12px;
  animation: skeleton-loading 1.5s infinite;
}

.skeleton-text {
  width: 100%;
  height: 16px;
  background: linear-gradient(90deg, #f0f2f5 25%, #e8ecf5 50%, #f0f2f5 75%);
  background-size: 200% 100%;
  border-radius: 6px;
  margin-bottom: 8px;
  animation: skeleton-loading 1.5s infinite;
}

.skeleton-text.short {
  width: 80%;
}

.skeleton-meta {
  width: 200px;
  height: 14px;
  background: linear-gradient(90deg, #f0f2f5 25%, #e8ecf5 50%, #f0f2f5 75%);
  background-size: 200% 100%;
  border-radius: 6px;
  margin-top: 16px;
  animation: skeleton-loading 1.5s infinite;
}

@keyframes skeleton-loading {
  0% {
    background-position: 200% 0;
  }

  100% {
    background-position: -200% 0;
  }
}

/* ========== 分页 ========== */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
  padding: 28px 28px 32px;
  border-top: 1px solid #eef2f6;
}

.page-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 20px;
  background: #f0f2f5;
  border: none;
  border-radius: 40px;
  cursor: pointer;
  font-size: 0.85rem;
  font-weight: 500;
  color: #5a6b7e;
  transition: all 0.2s;
}

.page-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.page-numbers {
  display: flex;
  gap: 6px;
}

.page-num {
  width: 38px;
  height: 38px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: none;
  border-radius: 12px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: 500;
  color: #8a9bb0;
  transition: all 0.2s;
}

.page-num:hover {
  background: #f0f2f5;
  color: #667eea;
}

.page-num.active {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
}

.page-num.dots {
  cursor: default;
  background: transparent;
  color: #9aaebf;
}

.page-num.dots:hover {
  background: transparent;
  transform: none;
}

/* ========== 空状态 ========== */
.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.empty-illustration {
  position: relative;
  display: inline-block;
  margin-bottom: 20px;
}

.empty-emoji {
  font-size: 4rem;
  position: relative;
  z-index: 1;
}

.empty-circle {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 80px;
  height: 80px;
  border: 2px dashed #e0e6ed;
  border-radius: 50%;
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

.empty-state h3 {
  font-size: 1.1rem;
  color: #5a6b7e;
  margin-bottom: 8px;
}

.empty-state p {
  color: #9aaebf;
  font-size: 0.85rem;
  margin-bottom: 20px;
}

.empty-create-btn {
  padding: 10px 28px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border: none;
  border-radius: 40px;
  color: #fff;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.empty-create-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

/* ========== 加载状态 ========== */
.loading-state {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
  padding: 80px 20px;
  color: #667eea;
}

.loading-spinner {
  width: 32px;
  height: 32px;
  border: 3px solid #e8ecf5;
  border-top-color: #667eea;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

/* ========== 悬浮按钮 ========== */
.float-btn {
  position: fixed;
  bottom: 40px;
  right: 40px;
  width: 56px;
  height: 56px;
  border-radius: 28px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.4);
  transition: all 0.3s ease;
  z-index: 100;
}

.float-btn:hover {
  transform: scale(1.08);
  box-shadow: 0 6px 28px rgba(102, 126, 234, 0.5);
}

/* ========== 弹窗样式 ========== */
.post-modal :deep(.el-dialog) {
  border-radius: 28px;
  overflow: hidden;
}

.post-modal :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #667eea, #764ba2);
  padding: 20px 24px;
  margin: 0;
}

.post-modal :deep(.el-dialog__title) {
  font-size: 1.2rem;
  font-weight: 600;
  color: #fff;
}

.post-modal :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: #fff;
}

.post-modal :deep(.el-dialog__body) {
  padding: 28px;
}

.post-modal :deep(.el-form-item__label) {
  font-weight: 500;
  color: #5a6b7e;
}

.post-modal :deep(.el-input__wrapper),
.post-modal :deep(.el-textarea__wrapper) {
  border-radius: 16px;
  box-shadow: none;
  border: 1px solid #e0e6ed;
}

.post-modal :deep(.el-input__wrapper:hover),
.post-modal :deep(.el-textarea__wrapper:hover) {
  border-color: #667eea;
}

.post-modal :deep(.el-input__wrapper.is-focus),
.post-modal :deep(.el-textarea__wrapper.is-focus) {
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.1);
}

/* ========== 响应式 ========== */
@media (max-width: 1024px) {
  .sidebar {
    width: 240px;
  }

  .post-card {
    padding: 20px;
  }

  .post-badges {
    right: 20px;
  }
}

@media (max-width: 768px) {
  .forum-layout {
    flex-direction: column;
  }

  .sidebar {
    width: 100%;
    position: static;
  }

  .sidebar-nav {
    display: flex;
    overflow-x: auto;
    padding: 12px 16px;
    gap: 8px;
  }

  .nav-item {
    width: auto;
    padding: 10px 18px;
    border-radius: 40px;
  }

  .nav-item.active::before {
    display: none;
  }

  .nav-item.active {
    background: linear-gradient(135deg, #667eea, #764ba2);
    color: #fff;
  }

  .nav-item.active .nav-count {
    background: rgba(255, 255, 255, 0.2);
    color: #fff;
  }

  .post-card {
    flex-direction: column;
    gap: 12px;
  }

  .post-avatar {
    align-self: flex-start;
  }

  .post-meta {
    flex-direction: column;
    align-items: flex-start;
  }

  .meta-right {
    width: 100%;
    justify-content: flex-start;
  }

  .post-badges {
    top: 16px;
    right: 16px;
  }

  .pagination-wrapper {
    flex-wrap: wrap;
  }

  .page-numbers {
    order: 3;
    width: 100%;
    justify-content: center;
  }

  .float-btn {
    bottom: 20px;
    right: 20px;
    width: 48px;
    height: 48px;
  }
}
</style>
