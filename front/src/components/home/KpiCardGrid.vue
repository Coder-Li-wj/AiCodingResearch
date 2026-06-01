<script setup lang="ts">
import { useHomeStore } from '../../stores/home'
import KpiCard from './KpiCard.vue'

const home = useHomeStore()
const cards = [
  { icon: '💰', label: '今日营收', value: '¥' + home.todayRevenue.toLocaleString(), change: home.revenueChange, color: '#1677ff' },
  { icon: '📋', label: '订单数', value: home.todayOrders, change: home.ordersChange, color: '#52c41a' },
  { icon: '👥', label: '客户数', value: home.todayCustomers, change: home.customersChange, color: '#fa8c16' },
  { icon: '🏆', label: '门店排名', value: 'NO.' + home.storeRank, change: home.rankChange, color: '#722ed1' }
]
</script>

<template>
  <div class="kpi-grid">
    <KpiCard v-for="card in cards" :key="card.label" v-bind="card" />
  </div>
</template>

<style scoped>
.kpi-grid {
  display: grid; grid-template-columns: 1fr 1fr; gap: 10px;
  padding: 0 16px; margin-top: -16px; position: relative; z-index: 1;
}
</style>
