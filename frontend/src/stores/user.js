import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref(null)
  const token = ref(localStorage.getItem('token') || '')

  const isLoggedIn = computed(() => !!token.value && !!userInfo.value)
  const userId = computed(() => userInfo.value?.id || null)

  const setToken = (newToken) => {
    token.value = newToken
    if (newToken) {
      localStorage.setItem('token', newToken)
    } else {
      localStorage.removeItem('token')
    }
  }

  const setUserInfo = (info) => {
    userInfo.value = info
    if (info) {
      localStorage.setItem('userInfo', JSON.stringify(info))
    } else {
      localStorage.removeItem('userInfo')
    }
  }

  const initFromStorage = () => {
    const storedUserInfo = localStorage.getItem('userInfo')
    if (storedUserInfo) {
      try {
        userInfo.value = JSON.parse(storedUserInfo)
      } catch (e) {
        console.error('解析用户信息失败:', e)
      }
    }
  }

  const login = async (loginData) => {
    setToken('mock-token-' + Date.now())
    setUserInfo({
      id: loginData.userId || 1,
      username: loginData.username || 'user',
      nickname: loginData.nickname || '用户',
      avatar: loginData.avatar || '',
      phone: loginData.phone || '',
      points: loginData.points || 0,
      role: loginData.role || 0
    })
    return true
  }

  const logout = () => {
    setToken('')
    setUserInfo(null)
  }

  return {
    userInfo,
    token,
    isLoggedIn,
    userId,
    setToken,
    setUserInfo,
    initFromStorage,
    login,
    logout
  }
})
