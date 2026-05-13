import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface RankingItem {
  rank: number
  name: string
  revenue: number
}

export const useHomeStore = defineStore('home', () => {
  const todayRevenue = ref(12580)
  const todayOrders = ref(86)
  const todayCustomers = ref(62)
  const storeRank = ref(12)
  const revenueChange = ref(12.5)
  const ordersChange = ref(8.3)
  const customersChange = ref(-3.1)
  const rankChange = ref(2)
  const monthRevenue = ref(386000)
  const monthOrders = ref(2486)
  const monthRank = ref(12)

  const rankings = ref<RankingItem[]>([
    { rank: 1, name: '朝阳旗舰店', revenue: 68420 },
    { rank: 2, name: '海淀中心店', revenue: 52300 },
    { rank: 3, name: '西城主力店', revenue: 38900 },
    { rank: 4, name: '东城社区店', revenue: 35200 },
    { rank: 5, name: '南苑新店', revenue: 28150 }
  ])

  const allRankings = ref<RankingItem[]>([
    { rank: 1, name: '朝阳旗舰店', revenue: 68420 },
    { rank: 2, name: '海淀中心店', revenue: 52300 },
    { rank: 3, name: '西城主力店', revenue: 38900 },
    { rank: 4, name: '东城社区店', revenue: 35200 },
    { rank: 5, name: '南苑新店', revenue: 28150 },
    { rank: 6, name: '丰台万达店', revenue: 25600 },
    { rank: 7, name: '通州新城店', revenue: 23800 },
    { rank: 8, name: '昌平回龙观店', revenue: 21200 },
    { rank: 9, name: '大兴天宫院店', revenue: 18900 },
    { rank: 10, name: '石景山万达店', revenue: 16500 },
    { rank: 11, name: '顺义中央店', revenue: 14200 },
    { rank: 12, name: '房山长阳店', revenue: 12100 }
  ])

  return {
    todayRevenue, todayOrders, todayCustomers, storeRank,
    revenueChange, ordersChange, customersChange, rankChange,
    monthRevenue, monthOrders, monthRank, rankings, allRankings
  }
})
