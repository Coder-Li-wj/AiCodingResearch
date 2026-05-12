import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface Benefit {
  name: string
  enabled: boolean
  requiredScore?: number
}

export interface Agreement {
  name: string
  status: 'signed' | 'pending'
}

export const useUserStore = defineStore('user', () => {
  const name = ref('张建国')
  const avatar = ref('')
  const storeName = ref('朝阳旗舰店')
  const role = ref('店长')
  const phone = ref('138****6789')
  const idCard = ref('310***********1234')
  const creditScore = ref(720)
  const creditRank = ref(156)
  const creditChange = ref(15)
  const balance = ref(52380.50)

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

  return {
    name, avatar, storeName, role, phone, idCard,
    creditScore, creditRank, creditChange, balance,
    benefits, agreements
  }
})
