import request from "./request"

export const emailApi = {
    sendCode(email: string) {
        return request.post('/api/email/sendCode', { email })
    }
}
