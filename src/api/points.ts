import request from './request'

export const pointsApi = {
    // 获取用户积分
    getUserPoints(userId: number) {
        return request.get(`/api/points/${userId}`)
    },
    
    // 获取积分历史
    getHistory(userId: number) {
        return request.get(`/api/points/history/${userId}`)
    }
}
