import request from "./request"

export const checkinApi = {
    // 签到
    doCheckin(userId: number) {
        return request.post('/api/checkin/do', { userId })
    },
    
    // 获取今日签到状态
    getStatus(userId: number) {
        return request.get(`/api/checkin/status/${userId}`)
    }
}
