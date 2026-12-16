// src/api/predict.ts
import request from './request'

export const predictApi = {
    // 获取所有球队
    getAllTeams() {
        return request.get('/api/predict/teams')
    },
    
    // 按联赛获取球队
    getTeamsByLeague(league: string) {
        return request.get('/api/predict/teams/byLeague', { params: { league } })
    },
    
    // 获取所有联赛
    getLeagues() {
        return request.get('/api/predict/leagues')
    },
    
    // 获取推荐比赛
    getRecommendedMatches(perLeague: number = 2) {
        return request.get('/api/predict/recommended', { params: { perLeague } })
    },
    
    // 预测比赛
    predictMatch(team1: string, team2: string) {
        return request.get('/api/predict/match', { params: { team1, team2 } })
    },
    
    // 获取积分榜
    getStandings() {
        return request.get('/api/predict/standings')
    },
    
    // 获取球队统计
    getTeamStats(teamName: string) {
        return request.get(`/api/predict/team/${encodeURIComponent(teamName)}`)
    }
}
