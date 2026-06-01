import { defineStore } from 'pinia'
import { ref } from 'vue'
import { request } from '../utils/request'

interface LoginResponse {
  token: string
  userName: string
  storeName: string
}

interface UserInfo {
  name: string
  storeName: string
  storeId: number
}

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userName = ref(localStorage.getItem('userName') || '')
  const storeName = ref(localStorage.getItem('storeName') || '')
  const isLoggedIn = ref(!!token.value)

  async function login(username: string, password: string) {
    const data = await request<LoginResponse>('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password })
    })

    token.value = data.token
    userName.value = data.userName
    storeName.value = data.storeName
    isLoggedIn.value = true

    localStorage.setItem('token', data.token)
    localStorage.setItem('userName', data.userName)
    localStorage.setItem('storeName', data.storeName)
  }

  function logout() {
    token.value = ''
    userName.value = ''
    storeName.value = ''
    isLoggedIn.value = false

    localStorage.removeItem('token')
    localStorage.removeItem('userName')
    localStorage.removeItem('storeName')
  }

  return { token, userName, storeName, isLoggedIn, login, logout }
})
