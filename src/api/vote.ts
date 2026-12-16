import request from "./request"

export const voteApi = {
    // 投票
    doVote(userId: number, matchId: number, voteTeam: string) {
        return request.post('/api/vote/do', { userId, matchId, voteTeam })
    },
    
    // 获取投票状态
    getStatus(userId: number, matchId: number) {
        return request.get('/api/vote/status', { params: { userId, matchId } })
    },
    
    // 获取投票统计
    getStats(matchId: number) {
        return request.get(`/api/vote/stats/${matchId}`)
    },
    getMyVotes() {
        return request.get('/api/vote/my')
    }
}
