<template>
  <div class="post-detail-page">
    <TheNavbar />

    <div class="container">
      <!-- 面包屑导航 -->
      <div class="breadcrumb">
        <router-link to="/forum">论坛</router-link>
        <span>&gt;</span>
        <span>{{ post?.categoryName || '帖子详情' }}</span>
      </div>

      <!-- 帖子主体 -->
      <div class="post-card" v-if="post">
        <!-- 楼主标识 -->
        <div class="post-floor">
          <span class="floor-badge">楼主</span>
          <span class="floor-num">1楼</span>
        </div>

        <div class="post-content-wrapper">
          <!-- 左侧用户信息卡片 -->
          <div class="user-sidebar">
            <div class="user-avatar">
              <img v-if="post.authorAvatar" :src="'' + post.authorAvatar" alt="头像" />
              <span v-else>{{ post.authorName?.charAt(0) || 'U' }}</span>
            </div>
            <div class="user-name">{{ post.authorName || '用户' }}</div>
            <div class="user-badges">
              <span class="badge" v-if="post.authorRole === 'admin'">管理员</span>
              <span class="badge level">{{ getUserLevel(post.authorPoints || 0) }}</span>
            </div>
            <div class="user-stats">
              <div class="stat-item">
                <span class="stat-num">{{ post.authorPostCount || 0 }}</span>
                <span class="stat-label">帖子</span>
              </div>
              <div class="stat-item">
                <span class="stat-num">{{ post.authorPoints || 0 }}</span>
                <span class="stat-label">积分</span>
              </div>
            </div>
          </div>

          <!-- 右侧帖子内容 -->
          <div class="post-main">
            <h1 class="post-title">{{ post.title }}</h1>
            <div class="post-meta">
              <span class="post-time">发表于 {{ formatTime(post.createdTime) }}</span>
              <span class="post-edit" v-if="post.updatedTime !== post.createdTime">
                最后编辑于 {{ formatTime(post.updatedTime) }}
              </span>
            </div>
            <div class="post-content">{{ post.content }}</div>
            <div class="post-toolbar">
              <button class="tool-btn" :class="{ active: userLiked }" @click="toggleLike">
                <span class="btn-icon">👍</span>
                <span class="btn-text">点赞</span>
                <span class="btn-count">{{ post.likeCount || 0 }}</span>
              </button>
              <button class="tool-btn" @click="focusComment">
                <span class="btn-icon">💬</span>
                <span class="btn-text">回复</span>
              </button>
              <button class="tool-btn" @click="$router.back()">
                <span class="btn-icon">↩️</span>
                <span class="btn-text">返回</span>
              </button>
            </div>
          </div>
        </div>
      </div>
      <div v-else-if="loading" class="loading-state">
        <div class="loading-spinner"></div>
      </div>
      <div v-else class="empty-state">
        <span>📭</span>
        <p>帖子不存在或已被删除</p>
        <button class="back-home-btn" @click="$router.push('/forum')">返回论坛</button>
      </div>

      <!-- 评论区 - 贴吧风格楼层 -->
      <div class="comments-section" v-if="post">
        <div class="comments-header">
          <h3>全部回复</h3>
          <span class="comments-count">{{ commentTotal }}条</span>
        </div>

        <!-- 快捷回复框 -->
        <div class="quick-reply" v-if="userStore.isLoggedIn()" ref="replyInputRef">
          <div class="reply-header">
            <span class="reply-to">回复楼主：</span>
            <span class="reply-name">{{ post.authorName || '用户' }}</span>
          </div>
          <div class="reply-input-wrapper">
            <textarea v-model="commentContent" placeholder="写下你的评论..." rows="2"
              @keydown.ctrl.enter="submitComment"></textarea>
            <div class="reply-actions">
              <span class="reply-tip">Ctrl + Enter 发送</span>
              <button class="reply-submit" @click="submitComment" :disabled="submitting">
                {{ submitting ? '发送中...' : '发送' }}
              </button>
            </div>
          </div>
        </div>
        <div v-else class="login-tip">
          <span>🔒</span>
          <span>请先 <router-link to="/login">登录</router-link> 后参与讨论</span>
        </div>

        <!-- 评论列表 - 楼层样式 -->
        <div class="comments-list" v-if="!commentLoading">
          <div v-for="(comment, idx) in comments" :key="comment.id" class="comment-floor">
            <div class="floor-header">
              <span class="floor-num">{{ ((commentPage - 1) * commentPageSize) + idx + 1 }}楼</span>
              <span class="floor-time">{{ formatTime(comment.createdTime) }}</span>
            </div>
            <div class="comment-content-wrapper">
              <div class="comment-user">
                <div class="user-avatar-small">
                  <img v-if="comment.userAvatar" :src="'' + comment.userAvatar" alt="头像" />
                  <span v-else>{{ comment.userName?.charAt(0) || 'U' }}</span>
                </div>
                <div class="user-info">
                  <span class="user-name">{{ comment.userName || '用户' }}</span>
                  <span class="user-level">{{ getUserLevelByPoints(comment.userPoints || 0) }}</span>
                </div>
                <div class="comment-actions" v-if="canDeleteComment(comment)">
                  <button class="delete-btn" @click="deleteComment(comment.id)">删除</button>
                </div>
              </div>
              <div class="comment-text">{{ comment.content }}</div>
              <div class="comment-footer">
                <button class="reply-btn" @click="replyToComment(comment)">
                  <span>💬</span> 回复
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- 加载更多 -->
        <div v-if="commentLoading" class="loading-more">
          <div class="loading-spinner small"></div>
          <span>加载中...</span>
        </div>

        <!-- 空状态 -->
        <div v-if="!commentLoading && comments.length === 0" class="no-comments">
          <span>💬</span>
          <p>还没有回复，抢个沙发吧~</p>
        </div>

        <!-- 分页 -->
        <div class="pagination" v-if="commentTotalPages > 1">
          <button class="page-btn" @click="changePage(1)" :disabled="commentPage === 1">首页</button>
          <button class="page-btn" @click="changePage(commentPage - 1)" :disabled="commentPage === 1">上一页</button>
          <span class="page-current">{{ commentPage }} / {{ commentTotalPages }}</span>
          <button class="page-btn" @click="changePage(commentPage + 1)"
            :disabled="commentPage === commentTotalPages">下一页</button>
          <button class="page-btn" @click="changePage(commentTotalPages)"
            :disabled="commentPage === commentTotalPages">末页</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import TheNavbar from '@/components/TheNavbar.vue'
import { useUserStore } from '@/stores/user'
import { postApi } from '@/api/post'
import { commentApi } from '@/api/comment'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const postId = Number(route.params.id)
const post = ref<any>(null)
const loading = ref(true)
const userLiked = ref(false)
const replyInputRef = ref<HTMLElement | null>(null)

// 评论相关
const comments = ref<any[]>([])
const commentLoading = ref(false)
const commentPage = ref(1)
const commentPageSize = ref(10)
const commentTotal = ref(0)
const commentTotalPages = ref(0)
const commentContent = ref('')
const submitting = ref(false)

// 辅助函数
const getUserLevel = (points: number) => {
  if (points >= 1000) return '传奇'
  if (points >= 500) return '资深'
  if (points >= 200) return '狂热'
  if (points >= 100) return '普通'
  return '新秀'
}

const getUserLevelByPoints = (points: number) => {
  if (points >= 1000) return '🏆 传奇球迷'
  if (points >= 500) return '⭐ 资深球迷'
  if (points >= 200) return '🔥 狂热球迷'
  if (points >= 100) return '📖 普通球迷'
  return '🌱 新秀球迷'
}

// 加载帖子详情
const loadPost = async () => {
  loading.value = true
  try {
    const res = await postApi.getById(postId)
    if (res.data.code === 200) {
      post.value = res.data.data
    } else {
      ElMessage.error('帖子不存在')
      router.push('/forum')
    }
  } catch (error) {
    console.error('加载帖子失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 加载评论列表
const loadComments = async () => {
  commentLoading.value = true
  try {
    const res = await commentApi.getByPost(postId, commentPage.value, commentPageSize.value)
    if (res.data.code === 200) {
      const data = res.data.data
      comments.value = data.list || []
      commentTotal.value = data.total || 0
      commentTotalPages.value = Math.ceil(commentTotal.value / commentPageSize.value)
    }
  } catch (error) {
    console.error('加载评论失败:', error)
  } finally {
    commentLoading.value = false
  }
}

// 发表评论
const submitComment = async () => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  submitting.value = true
  try {
    const res = await commentApi.add({
      content: commentContent.value,
      userId: userStore.userId,
      postId: postId
    })
    if (res.data.code === 200) {
      ElMessage.success(res.data.msg || '评论成功')
      commentContent.value = ''
      commentPage.value = 1
      await loadComments()
      await loadPost()
    } else {
      ElMessage.error(res.data.msg || '评论失败')
    }
  } catch (error) {
    console.error('评论失败:', error)
    ElMessage.error('评论失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

// 删除评论
const deleteComment = async (commentId: number) => {
  if (!confirm('确定要删除这条评论吗？')) return
  try {
    const res = await commentApi.delete(commentId)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      loadComments()
      loadPost()
    } else {
      ElMessage.error(res.data.msg || '删除失败')
    }
  } catch (error) {
    console.error('删除失败:', error)
    ElMessage.error('删除失败')
  }
}

// 点赞切换
const toggleLike = async () => {
  if (!userStore.isLoggedIn()) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    const res = await postApi.like(postId, userStore.userId)
    if (res.data.code === 200) {
      const msg = res.data.msg
      if (msg === '已取消点赞') {
        post.value.likeCount--
        userLiked.value = false
        ElMessage.success('已取消点赞')
      } else {
        post.value.likeCount++
        userLiked.value = true
        ElMessage.success(msg || '点赞成功')
      }
    }
  } catch (error) {
    console.error('点赞失败:', error)
    ElMessage.error('操作失败')
  }
}

// 聚焦回复框
const focusComment = () => {
  if (!userStore.isLoggedIn()) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  nextTick(() => {
    const textarea = replyInputRef.value?.querySelector('textarea')
    textarea?.focus()
  })
}

// 回复某人（预留功能）
const replyToComment = (comment: any) => {
  commentContent.value = `@${comment.userName} `
  focusComment()
}

// 判断是否可以删除评论
const canDeleteComment = (comment: any) => {
  return comment.userId === userStore.userId || userStore.role === 'admin'
}

// 分页
const changePage = (page: number) => {
  if (page < 1 || page > commentTotalPages.value) return
  commentPage.value = page
  loadComments()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const formatTime = (time: string) => {
  if (!time) return '未知'
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const days = Math.floor(hours / 24)

  if (hours < 1) return '刚刚'
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return date.toLocaleDateString()
}

onMounted(() => {
  loadPost()
  loadComments()
})
</script>

<style scoped>
.post-detail-page {
  min-height: 100vh;
  background: #f0f2f6;
  padding-top: 70px;
  padding-bottom: 60px;
}

.container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 16px;
}

/* 面包屑 */
.breadcrumb {
  padding: 12px 0;
  font-size: 0.85rem;
  color: #8a9bb0;
}

.breadcrumb a {
  color: #2d5a87;
  text-decoration: none;
}

.breadcrumb a:hover {
  text-decoration: underline;
}

.breadcrumb span {
  margin: 0 6px;
}

/* 帖子卡片 - 贴吧风格 */
.post-card {
  background: #fff;
  border-radius: 12px;
  margin-bottom: 16px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
}

.post-floor {
  background: #f8f9fc;
  padding: 8px 16px;
  border-bottom: 1px solid #eef2f6;
  display: flex;
  justify-content: space-between;
  font-size: 0.75rem;
}

.floor-badge {
  color: #fff;
  background: #2d5a87;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 0.7rem;
}

.floor-num {
  color: #8a9bb0;
}

.post-content-wrapper {
  display: flex;
  padding: 20px;
  gap: 24px;
}

/* 左侧用户卡片 */
.user-sidebar {
  width: 140px;
  text-align: center;
  flex-shrink: 0;
}

.user-avatar {
  width: 80px;
  height: 80px;
  margin: 0 auto 12px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-avatar span {
  font-size: 2rem;
  font-weight: 600;
  color: #fff;
}

.user-name {
  font-weight: 600;
  color: #1a2a3a;
  margin-bottom: 6px;
}

.user-badges {
  display: flex;
  justify-content: center;
  gap: 6px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.badge {
  font-size: 0.65rem;
  padding: 2px 8px;
  border-radius: 12px;
  background: #eef2f6;
  color: #5a6b7e;
}

.badge.level {
  background: linear-gradient(135deg, #ffd700, #ff8c00);
  color: #fff;
}

.user-stats {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding-top: 8px;
  border-top: 1px solid #eef2f6;
}

.stat-item {
  text-align: center;
}

.stat-num {
  display: block;
  font-weight: 600;
  color: #1e3a5f;
  font-size: 0.9rem;
}

.stat-label {
  font-size: 0.6rem;
  color: #8a9bb0;
}

/* 右侧帖子内容 */
.post-main {
  flex: 1;
  min-width: 0;
}

.post-title {
  font-size: 1.4rem;
  font-weight: 600;
  color: #1a2a3a;
  margin: 0 0 8px 0;
  line-height: 1.4;
}

.post-meta {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  font-size: 0.75rem;
  color: #8a9bb0;
  flex-wrap: wrap;
}

.post-content {
  line-height: 1.8;
  font-size: 0.95rem;
  color: #333;
  margin-bottom: 20px;
  white-space: pre-wrap;
  word-break: break-word;
}

.post-toolbar {
  display: flex;
  gap: 16px;
  padding-top: 16px;
  border-top: 1px solid #eef2f6;
}

.tool-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 16px;
  background: #f8f9fc;
  border: 1px solid #eef2f6;
  border-radius: 30px;
  cursor: pointer;
  font-size: 0.8rem;
  color: #5a6b7e;
  transition: all 0.2s;
}

.tool-btn:hover {
  background: #eef2f6;
}

.tool-btn.active {
  background: #fee2e2;
  border-color: #fecaca;
  color: #ef4444;
}

.btn-count {
  font-weight: 600;
}

/* 评论区 */
.comments-section {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
}

.comments-header {
  padding: 16px 20px;
  background: #f8f9fc;
  border-bottom: 1px solid #eef2f6;
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.comments-header h3 {
  font-size: 1rem;
  font-weight: 600;
  color: #1a2a3a;
  margin: 0;
}

.comments-count {
  font-size: 0.8rem;
  color: #8a9bb0;
}

/* 快捷回复 */
.quick-reply {
  padding: 16px 20px;
  border-bottom: 1px solid #eef2f6;
  background: #fafbfd;
}

.reply-header {
  margin-bottom: 12px;
  font-size: 0.85rem;
}

.reply-to {
  color: #8a9bb0;
}

.reply-name {
  color: #2d5a87;
  font-weight: 500;
}

.reply-input-wrapper textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #e0e6ed;
  border-radius: 8px;
  font-size: 0.85rem;
  resize: vertical;
  font-family: inherit;
  transition: all 0.2s;
}

.reply-input-wrapper textarea:focus {
  outline: none;
  border-color: #2d5a87;
  box-shadow: 0 0 0 2px rgba(45, 90, 135, 0.1);
}

.reply-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
}

.reply-tip {
  font-size: 0.7rem;
  color: #8a9bb0;
}

.reply-submit {
  padding: 6px 24px;
  background: linear-gradient(135deg, #2d5a87, #1e3a5f);
  color: #fff;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-size: 0.8rem;
}

.reply-submit:hover {
  transform: translateY(-1px);
}

.login-tip {
  padding: 20px;
  text-align: center;
  color: #8a9bb0;
  background: #fafbfd;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.login-tip a {
  color: #2d5a87;
}

/* 评论楼层 */
.comments-list {
  padding: 0;
}

.comment-floor {
  padding: 16px 20px;
  border-bottom: 1px solid #eef2f6;
  transition: background 0.2s;
}

.comment-floor:hover {
  background: #fafbfd;
}

.floor-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 0.7rem;
}

.floor-num {
  color: #1e3a5f;
  font-weight: 500;
}

.floor-time {
  color: #8a9bb0;
}

.comment-content-wrapper {
  display: flex;
  gap: 16px;
}

.comment-user {
  width: 100px;
  flex-shrink: 0;
  text-align: center;
}

.user-avatar-small {
  width: 44px;
  height: 44px;
  margin: 0 auto 8px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.user-avatar-small img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-avatar-small span {
  font-size: 1rem;
  font-weight: 600;
  color: #fff;
}

.comment-user .user-name {
  font-size: 0.85rem;
  margin-bottom: 4px;
  display: block;
}

.user-level {
  font-size: 0.6rem;
  color: #8a9bb0;
}

.comment-actions {
  margin-top: 8px;
}

.delete-btn {
  background: none;
  border: none;
  color: #8a9bb0;
  font-size: 0.7rem;
  cursor: pointer;
}

.delete-btn:hover {
  color: #ef4444;
}

.comment-text {
  flex: 1;
  font-size: 0.9rem;
  line-height: 1.6;
  color: #333;
  margin-bottom: 8px;
}

.comment-footer {
  display: flex;
  justify-content: flex-end;
}

.reply-btn {
  background: none;
  border: none;
  color: #8a9bb0;
  font-size: 0.7rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
}

.reply-btn:hover {
  color: #2d5a87;
}

/* 加载状态 */
.loading-state {
  text-align: center;
  padding: 60px;
  background: #fff;
  border-radius: 12px;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #eef2f6;
  border-top-color: #2d5a87;
  border-radius: 50%;
  margin: 0 auto;
  animation: spin 0.8s linear infinite;
}

.loading-spinner.small {
  width: 24px;
  height: 24px;
}

.loading-more {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
  padding: 20px;
  color: #8a9bb0;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.empty-state {
  text-align: center;
  padding: 60px;
  background: #fff;
  border-radius: 12px;
}

.empty-state span {
  font-size: 3rem;
  opacity: 0.5;
}

.empty-state p {
  color: #8a9bb0;
  margin: 16px 0;
}

.back-home-btn {
  padding: 8px 24px;
  background: #2d5a87;
  color: #fff;
  border: none;
  border-radius: 20px;
  cursor: pointer;
}

.no-comments {
  text-align: center;
  padding: 40px;
  color: #8a9bb0;
}

.no-comments span {
  font-size: 2rem;
  display: block;
  margin-bottom: 12px;
  opacity: 0.5;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  padding: 20px;
  border-top: 1px solid #eef2f6;
  flex-wrap: wrap;
}

.page-btn {
  padding: 6px 14px;
  background: #f8f9fc;
  border: 1px solid #eef2f6;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.8rem;
  color: #5a6b7e;
  transition: all 0.2s;
}

.page-btn:hover:not(:disabled) {
  background: #2d5a87;
  border-color: #2d5a87;
  color: #fff;
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.page-current {
  padding: 0 12px;
  font-size: 0.85rem;
  color: #1a2a3a;
  font-weight: 500;
}

/* 响应式 */
@media (max-width: 768px) {
  .post-content-wrapper {
    flex-direction: column;
  }

  .user-sidebar {
    width: 100%;
    display: flex;
    align-items: center;
    gap: 16px;
    text-align: left;
    padding-bottom: 12px;
    border-bottom: 1px solid #eef2f6;
  }

  .user-avatar {
    width: 48px;
    height: 48px;
    margin: 0;
  }

  .user-avatar span {
    font-size: 1.2rem;
  }

  .user-stats {
    margin-left: auto;
    border-top: none;
  }

  .comment-content-wrapper {
    flex-direction: column;
  }

  .comment-user {
    width: 100%;
    display: flex;
    align-items: center;
    gap: 12px;
    text-align: left;
  }

  .user-avatar-small {
    margin: 0;
  }

  .comment-actions {
    margin-left: auto;
  }

  .pagination {
    gap: 4px;
  }

  .page-btn {
    padding: 4px 10px;
  }
}
</style>
