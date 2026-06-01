import { defineStore } from 'pinia'
import { ref } from 'vue'
import { request } from '../utils/request'

export interface Benefit {
  name: string
  enabled: boolean
  requiredScore?: number
}

export interface Agreement {
  name: string
  status: 'signed' | 'pending'
}

interface UserInfoResponse {
  name: string
  storeName: string
  storeId: number
}

export const useUserStore = defineStore('user', () => {
  const name = ref('')
  const avatar = ref('')
  const storeName = ref('')
  const role = ref('店长')
  const phone = ref('')
  const idCard = ref('')
  const creditScore = ref(720)
  const creditRank = ref(156)
  const creditChange = ref(15)
  const balance = ref(52380.50)
  const loading = ref(false)

  const benefits = ref<Benefit[]>([
    { name: '优先发货', enabled: true },
    { name: '免保证金', enabled: true },
    { name: '低息贷款', enabled: false, requiredScore: 720 },
    { name: '广告扶持', enabled: false, requiredScore: 750 }
  ])

  const agreements = ref<Agreement[]>([
    { name: '加盟合作协议', status: 'signed' },
    { name: '品牌授权协议', status: 'signed' },
    { name: '年度补充协议', status: 'pending' }
  ])

  async function fetchUserInfo() {
    const data = await request<UserInfoResponse>('/home/user-info')
    name.value = data.name
    storeName.value = data.storeName
    return data
  }

  return {
    name, avatar, storeName, role, phone, idCard,
    creditScore, creditRank, creditChange, balance,
    benefits, agreements, loading,
    fetchUserInfo
  }
})
