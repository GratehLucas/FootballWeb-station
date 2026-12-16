import request from './request'

export const postApi = {
    // 获取帖子列表
    getList(params: { pageNum: number, pageSize: number, categoryId?: number }) {
        return request.get('/api/post/list', { params })
    },
    
    // 获取热门帖子（首页用）
    getHotPosts(limit: number = 3) {
        return request.get('/api/post/hot', { params: { limit } })
    },
    
    // 获取我的帖子
    getMyPosts(userId: number, pageNum: number, pageSize: number) {
        return request.get('/api/post/my', { params: { userId, pageNum, pageSize } })
    },
    
    // 获取帖子详情
    getById(id: number) {
        return request.get(`/api/post/${id}`)
    },
    
    // 发布帖子
    create(data: { title: string, content: string, categoryId: number }) {
        return request.post('/api/post/create', data)
    },
    
    // 更新帖子（允许更新 status）
    update(data: { id: number, title: string, content: string, status?: number }) {
        return request.put('/api/post/update', data)
    },
    
    // 删除帖子
    delete(id: number) {
        return request.delete(`/api/post/${id}`)
    },
    
    // 点赞
    like(postId: number, userId: number) {
        return request.post(`/api/post/${postId}/like`, { userId })
    },
    
    // 收藏
    collect(postId: number, userId: number) {
        return request.post(`/api/post/${postId}/collect`, { userId })
    },
    
    // 搜索
    search(keyword: string, pageNum: number, pageSize: number) {
        return request.get('/api/post/search', { params: { keyword, pageNum, pageSize } })
    }
}
