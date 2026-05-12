<script setup lang="ts">
import GreetingHeader from '../components/home/GreetingHeader.vue'
import MonthlyBar from '../components/home/MonthlyBar.vue'
import KpiCardGrid from '../components/home/KpiCardGrid.vue'
import RankingList from '../components/home/RankingList.vue'
</script>

<template>
  <div class="home-page">
    <GreetingHeader>
      <MonthlyBar />
    </GreetingHeader>
    <KpiCardGrid />
    <div class="section">
      <RankingList />
    </div>
    <div class="safe-bottom"></div>
  </div>
</template>

<style scoped>
.home-page { background: #f0f2f5; min-height: 100vh; }
.section { padding: 14px 16px; }
.safe-bottom { height: 60px; }
</style>
