import axios from 'axios'

const request = axios.create({
    baseURL: import.meta.env.VITE_API_HOST || '',
    timeout: 10000
})

// 公开接口列表（不需要登录）
const publicApis = [
    '/api/match/upcoming',
    '/api/match/list',
    '/api/post/hot',
    '/api/post/list',
    '/api/highlight/list',
    '/api/activity/list',
    '/api/vote/upcoming'
]

// 请求拦截器
request.interceptors.request.use(config => {
    const token = localStorage.getItem('token')
    if (token) {
        config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
})

// 响应拦截器
request.interceptors.response.use(
    res => {
        return res
    },
    error => {
        // 检查是否是公开接口
        const isPublicApi = publicApis.some(api => error.config?.url?.includes(api))
        
        if (error.response?.data?.code === 401 && !isPublicApi) {
            localStorage.removeItem('token')
            window.location.href = '/login'
        }
        
        return Promise.reject(error)
    }
)

export default request
