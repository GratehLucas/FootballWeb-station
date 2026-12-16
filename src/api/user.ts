import request from './request'

export const userApi = {
    // 注册
    register(data: any) {
        return request.post('/api/user/register', data)
    },
    // 登录
    login(data: any) {
        return request.post('/api/user/login', data)
    },
    // 获取用户信息
    getUserInfo(id: number) {
        return request.get(`/api/user/info/${id}`)
    },
    // 更新用户信息
    updateUser(data: any) {
        return request.put('/api/user/update', data)
    },
    // 修改密码
    resetPassword(data: any) {
        return request.put('/api/user/resetPassword', data)
    },
    // 获取用户列表（管理员）
    getUserList(pageNum: number, pageSize: number) {
        return request.get('/api/user/list', { params: { pageNum, pageSize } })
    },
    // 修改用户状态（管理员）
    updateUserStatus(id: number, status: number) {
        return request.put(`/api/user/status/${id}`, null, { params: { status } })
    },
    // 添加积分（管理员）
    addPoints(id: number, points: number) {
        return request.put(`/api/user/points/${id}`, null, { params: { points } })
    },
    // 更新喜爱球队
    updateFavoriteTeam(userId: number, favoriteTeam: string) {
        return request.put('/api/user/favoriteTeam', { userId, favoriteTeam })
    },
    // 上传头像
    uploadAvatar(userId: number, file: File) {
        const formData = new FormData()
        formData.append('file', file)
        formData.append('userId', userId.toString())
        return request.post('/api/user/avatar/upload', formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        })
    }
}
