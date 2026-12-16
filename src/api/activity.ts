import request from './request'

export const activityApi = {
    getList() {
        return request.get('/api/activity/list')
    },
    add(data: any) {
        return request.post('/api/activity/add', data)
    },
    update(data: any) {
        return request.put('/api/activity/update', data)
    },
    delete(id: number) {
        return request.delete(`/api/activity/${id}`)
    }
}
