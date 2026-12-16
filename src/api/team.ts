import request from './request'

export const teamApi = {
    // 获取所有球队
    getList() {
        return request.get('/api/team/list')
    },
    
    // 根据ID获取球队
    getById(id: number) {
        return request.get(`/api/team/${id}`)
    },
    
    // 根据联赛获取球队
    getByLeague(league: string) {
        return request.get(`/api/team/league/${league}`)
    }
}
