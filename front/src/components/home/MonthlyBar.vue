<script setup lang="ts">
import { useHomeStore } from '../../stores/home'
const home = useHomeStore()
</script>

<template>
  <div class="monthly-bar">
    <div class="monthly-item">
      <span class="monthly-label">本月营收</span>
      <span class="monthly-value">¥{{ (home.monthRevenue / 10000).toFixed(1) }}万</span>
    </div>
    <div class="monthly-item">
      <span class="monthly-label">本月订单</span>
      <span class="monthly-value">{{ home.monthOrders.toLocaleString() }}</span>
    </div>
    <div class="monthly-item">
      <span class="monthly-label">本月排名</span>
      <span class="monthly-value">TOP {{ home.monthRank }}</span>
    </div>
  </div>
</template>

<style scoped>
.monthly-bar {
  display: flex; justify-content: space-between;
  margin-top: 20px; background: rgba(255,255,255,0.15);
  border-radius: 10px; padding: 10px 16px;
}
.monthly-item { text-align: center; }
.monthly-label { font-size: 11px; color: rgba(255,255,255,0.7); }
.monthly-value { display: block; font-size: 16px; color: #fff; font-weight: 700; }
</style>
