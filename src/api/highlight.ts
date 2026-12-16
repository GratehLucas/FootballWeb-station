// src/api/highlight.ts
import request from './request'

export const highlightApi = {
    // 前台获取看点列表（只显示启用的）
    getList() {
        return request.get('/api/highlight/list')
    },
    
    // 后台获取所有看点（需要管理员权限）
    getAdminList() {
        return request.get('/api/admin/highlight/list')
    },
    
    // 后台添加看点
    add(data: any) {
        return request.post('/api/admin/highlight/add', data)
    },
    
    // 后台更新看点
    update(data: any) {
        return request.post('/api/admin/highlight/update', data)
    },
    
    // 后台删除看点
    delete(id: number) {
        return request.delete(`/api/admin/highlight/${id}`)
    },
    
    // 批量删除
    batchDelete(ids: number[]) {
        return request.delete('/api/admin/highlight/batch', { data: ids })
    },
    
    // 更新状态
    updateStatus(id: number, status: number) {
        return request.put(`/api/admin/highlight/status/${id}?status=${status}`)
    }
}
