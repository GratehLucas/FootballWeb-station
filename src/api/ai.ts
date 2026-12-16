import request from './request'

export const aiApi = {
    chat(message: string) {
        return request.post('/api/ai/chat', { message })
    }
}
