import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getToken, setToken, removeToken } from '@/utils/auth'

export const useUserStore = defineStore('user', () => {
  // ─── State ───
  const token = ref<string>(getToken() || '')
  const userInfo = ref<Record<string, any> | null>(null)

  // ─── Getters ───
  const isLoggedIn = computed(() => !!token.value)

  // ─── Actions ───
  const setTokenAction = (newToken: string) => {
    token.value = newToken
    setToken(newToken)
  }

  const setUserInfo = (info: Record<string, any>) => {
    userInfo.value = info
  }

  const resetState = () => {
    token.value = ''
    userInfo.value = null
    removeToken()
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    setTokenAction,
    setUserInfo,
    resetState,
  }
})
