import request from './request'

export const exchangeApi = {
    getList() {
        return request.get('/api/exchange/list')
    },
    redeem(itemId: number) {
        return request.post(`/api/exchange/redeem/${itemId}`)
    }
}
