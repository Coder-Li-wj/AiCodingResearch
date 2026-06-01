import { defineStore } from 'pinia'
import { ref } from 'vue'
import { request } from '../utils/request'

export interface RankingItem {
  rank: number
  storeName: string
  revenue: number
}

interface KpiData {
  todayRevenue: number
  revenueChange: number
  todayOrders: number
  ordersChange: number
  todayCustomers: number
  customersChange: number
  storeRank: number
  rankChange: number
  monthRevenue: number
  monthOrders: number
  monthRank: number
}

export const useHomeStore = defineStore('home', () => {
  const todayRevenue = ref(0)
  const todayOrders = ref(0)
  const todayCustomers = ref(0)
  const storeRank = ref(0)
  const revenueChange = ref(0)
  const ordersChange = ref(0)
  const customersChange = ref(0)
  const rankChange = ref(0)
  const monthRevenue = ref(0)
  const monthOrders = ref(0)
  const monthRank = ref(0)
  const loading = ref(false)

  const rankings = ref<RankingItem[]>([])
  const allRankings = ref<RankingItem[]>([])

  async function fetchKpi() {
    const data = await request<KpiData>('/home/kpi')
    todayRevenue.value = data.todayRevenue
    revenueChange.value = data.revenueChange
    todayOrders.value = data.todayOrders
    ordersChange.value = data.ordersChange
    todayCustomers.value = data.todayCustomers
    customersChange.value = data.customersChange
    storeRank.value = data.storeRank
    rankChange.value = data.rankChange
    monthRevenue.value = data.monthRevenue
    monthOrders.value = data.monthOrders
    monthRank.value = data.monthRank
    return data
  }

  async function fetchRanking() {
    const data = await request<{ rankings: RankingItem[] }>('/home/ranking')
    allRankings.value = data.rankings
    rankings.value = data.rankings.slice(0, 5)
  }

  async function fetchAll() {
    loading.value = true
    try {
      await Promise.all([fetchKpi(), fetchRanking()])
    } finally {
      loading.value = false
    }
  }

  return {
    todayRevenue, todayOrders, todayCustomers, storeRank,
    revenueChange, ordersChange, customersChange, rankChange,
    monthRevenue, monthOrders, monthRank, loading,
    rankings, allRankings,
    fetchKpi, fetchRanking, fetchAll
  }
})
