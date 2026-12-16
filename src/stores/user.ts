import { defineStore } from 'pinia'
import { ref } from 'vue'
import { userApi } from '@/api/user'
import { emailApi } from '@/api/email'

export const useUserStore = defineStore('user', () => {
    // ========== state ==========
    const token = ref(localStorage.getItem('token') || '')
    const userId = ref(Number(localStorage.getItem('userId')) || 0)
    const username = ref(localStorage.getItem('username') || '')
    const email = ref(localStorage.getItem('email') || '')
    const role = ref(localStorage.getItem('role') || '')
    const points = ref(Number(localStorage.getItem('points')) || 0)
    const avatar = ref(localStorage.getItem('avatar') || '')
    const signature = ref(localStorage.getItem('signature') || '')  // 添加 signature
    const favoriteTeam = ref(localStorage.getItem('favoriteTeam') || '')


    // ========== 基础方法 ==========

    const setToken = (t: string) => {
        token.value = t
        localStorage.setItem('token', t)
    }

    const setUserInfo = (data: any) => {
        userId.value = data.id
        username.value = data.username || ''
        email.value = data.email || ''
        role.value = data.role || 'user'
        points.value = data.points || 0
        avatar.value = data.avatar || ''
        signature.value = data.signature || ''  // 添加 signature
        favoriteTeam.value = data.favoriteTeam || ''


        localStorage.setItem('userId', String(data.id))
        localStorage.setItem('username', data.username || '')
        localStorage.setItem('email', data.email || '')
        localStorage.setItem('role', data.role || 'user')
        localStorage.setItem('points', String(data.points || 0))
        localStorage.setItem('avatar', data.avatar || '')
        localStorage.setItem('signature', data.signature || '')  // 添加 signature
        localStorage.setItem('favoriteTeam', data.favoriteTeam || '')

    }

    const clearUserInfo = () => {
        token.value = ''
        userId.value = 0
        username.value = ''
        email.value = ''
        role.value = ''
        points.value = 0
        avatar.value = ''
        signature.value = ''  // 添加 signature
        favoriteTeam.value = ''


        localStorage.removeItem('token')
        localStorage.removeItem('userId')
        localStorage.removeItem('username')
        localStorage.removeItem('email')
        localStorage.removeItem('role')
        localStorage.removeItem('points')
        localStorage.removeItem('avatar')
        localStorage.removeItem('signature')  // 添加 signature
        localStorage.removeItem('favoriteTeam')

    }

    // ========== API 方法 ==========

    const sendVerifyCode = async (emailAddr: string) => {
        try {
            const res = await emailApi.sendCode(emailAddr)
            return res.data
        } catch (error) {
            return { code: 500, msg: '发送失败' }
        }
    }

    const login = async (loginData: { email: string; password: string }) => {
        try {
            const res = await userApi.login(loginData)
            if (res.data.code === 200) {
                const data = res.data.data
                setToken(data.token)
                setUserInfo(data)
                return { success: true, msg: '登录成功' }
            }
            return { success: false, msg: res.data.msg }
        } catch (error) {
            console.error('登录失败:', error)
            return { success: false, msg: '请求失败' }
        }
    }

    const register = async (registerData: {
        email: string
        username: string
        password: string
        verifyCode: string
    }) => {
        try {
            const res = await userApi.register(registerData)
            return res.data
        } catch (error) {
            console.error('注册失败:', error)
            return { code: 500, msg: '请求失败' }
        }
    }

    const fetchUserInfo = async (id?: number) => {
        try {
            const targetId = id || userId.value
            if (!targetId) return null
            const res = await userApi.getUserInfo(targetId)
            if (res.data.code === 200) {
                const data = res.data.data
                if (targetId === userId.value) {
                    setUserInfo(data)
                }
                return data
            }
            return null
        } catch (error) {
            console.error('获取用户信息失败:', error)
            return null
        }
    }

    const updateUserInfo = async (updateData: {
        id?: number
        username?: string
        signature?: string
        avatar?: string
        tags?: string
    }) => {
        try {
            const data = {
                id: updateData.id || userId.value,
                username: updateData.username,
                signature: updateData.signature,
                avatar: updateData.avatar,
                tags: updateData.tags
            }
            const res = await userApi.updateUser(data)
            if (res.data.code === 200) {
                if (updateData.username) username.value = updateData.username
                if (updateData.avatar) avatar.value = updateData.avatar
                if (updateData.signature) signature.value = updateData.signature
                if (updateData.tags) localStorage.setItem('tags', updateData.tags)
                return { success: true, msg: res.data.msg }
            }
            return { success: false, msg: res.data.msg }
        } catch (error) {
            console.error('更新用户信息失败:', error)
            return { success: false, msg: '请求失败' }
        }
    }

    const changePassword = async (oldPassword: string, newPassword: string) => {
        try {
            const res = await userApi.resetPassword({
                id: userId.value,
                oldPassword,
                newPassword
            })
            return res.data
        } catch (error) {
            console.error('修改密码失败:', error)
            return { code: 500, msg: '请求失败' }
        }
    }

    const updatePoints = (newPoints: number) => {
        points.value = newPoints
        localStorage.setItem('points', String(newPoints))
    }

    const addPoints = (delta: number) => {
        points.value += delta
        localStorage.setItem('points', String(points.value))
    }

    const logout = () => {
        clearUserInfo()
        window.location.href = '/login'
    }

    const isLoggedIn = () => {
        return !!token.value
    }

    const isAdmin = () => {
        return role.value === 'admin'
    }

    const updateFavoriteTeam = async (team: string) => {
        try {
            const res = await userApi.updateFavoriteTeam(userId.value, team)
            if (res.data.code === 200) {
                favoriteTeam.value = team
                localStorage.setItem('favoriteTeam', team)
                return { success: true, msg: res.data.msg }
            }
            return { success: false, msg: res.data.msg }
        } catch (error) {
            return { success: false, msg: '请求失败' }
        }
    }


    return {
        // state
        token,
        userId,
        username,
        email,
        role,
        points,
        avatar,
        signature,
        favoriteTeam,


        // methods
        setToken,
        setUserInfo,
        clearUserInfo,
        sendVerifyCode,
        login,
        register,
        fetchUserInfo,
        updateUserInfo,
        changePassword,
        updatePoints,
        addPoints,
        logout,
        isLoggedIn,
        isAdmin,
        updateFavoriteTeam,

    }
})
