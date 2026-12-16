import request from "./request"

export const matchApi = {
    // 获取即将开始的比赛（首页用）
    getUpcoming() {
        return request.get('/api/match/upcoming')
    },
    
    // 获取比赛列表（赛事中心）
    getList(params?: { league?: string, status?: string }) {
        return request.get('/api/match/list', { params })
    },
    
    // 获取比赛详情
    getDetail(id: number) {
        return request.get(`/api/match/${id}`)
    }
}
