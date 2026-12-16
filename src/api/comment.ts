import request from './request'

export const commentApi = {
    add(data: { content: string, userId: number, postId: number }) {
        return request.post('/api/comment/add', data)
    },
    
    getByPost(postId: number, pageNum: number, pageSize: number) {
        return request.get(`/api/comment/post/${postId}`, { params: { pageNum, pageSize } })
    },
    
    delete(id: number) {
        return request.delete(`/api/comment/${id}`)
    }
}
