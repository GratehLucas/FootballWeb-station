import request from './request'

export const cardApi = {
    // 获取所有卡牌
    getAllCards() {
        return request.get('/api/card/list')
    },
    
    // 按稀有度获取
    getByRarity(rarity: string) {
        return request.get(`/api/card/list/${rarity}`)
    },
    
    // 获取我的卡册
    getMyCards(userId: number) {
        return request.get('/api/card/my', { params: { userId } })
    },
    
    // 抽取卡包
    drawPack(userId: number) {
        return request.post('/api/card/draw', { userId })
    }
}
