import request from './request'

export const quizApi = {
    // 获取所有题目
    getQuestions() {
        return request.get('/api/quiz/questions')
    }
}
