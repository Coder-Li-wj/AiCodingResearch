<script setup lang="ts">
import { useHomeStore } from '../stores/home'
import { useRouter } from 'vue-router'

const home = useHomeStore()
const router = useRouter()

const medalColors = ['#ffd700', '#c0c0c0', '#cd7f32']

function medalStyle(i: number) {
  if (i < 3) return { background: 'linear-gradient(135deg, ' + medalColors[i] + ', ' + medalColors[i] + 'cc)' }
  return { background: '#f0f0f0', color: '#999' }
}

function goBack() {
  router.back()
}
</script>

<template>
  <div class="leaderboard-page">
    <div class="leaderboard-header">
      <span class="back-btn" @click="goBack">&lt; 返回</span>
      <span class="leaderboard-title">完整榜单</span>
      <span class="placeholder"></span>
    </div>
    <div class="leaderboard-list">
      <div v-for="(item, index) in home.allRankings" :key="item.rank"
        class="ranking-item" :class="{ 'last-item': index === home.allRankings.length - 1 }">
        <span class="rank-badge" :style="medalStyle(index)">{{ item.rank }}</span>
        <span class="rank-name">{{ item.name }}</span>
        <span class="rank-revenue">¥{{ item.revenue.toLocaleString() }}</span>
      </div>
    </div>
    <div class="safe-bottom"></div>
  </div>
</template>

<style scoped>
.leaderboard-page { background: #fff; min-height: 100vh; }
.leaderboard-header {
  position: sticky; top: 0; z-index: 10;
  display: flex; align-items: center; justify-content: space-between;
  height: 44px; padding: 0 16px;
  background: #fff; border-bottom: 1px solid #f0f0f0;
}
.back-btn { font-size: 14px; color: #1677ff; cursor: pointer; }
.leaderboard-title { font-size: 16px; font-weight: 600; color: #333; }
.placeholder { width: 44px; }
.leaderboard-list { padding: 0 16px; }
.ranking-item {
  display: flex; align-items: center; padding: 12px 0;
  border-bottom: 1px solid #f5f5f5;
}
.ranking-item.last-item { border-bottom: none; }
.rank-badge {
  width: 24px; height: 24px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 11px; color: #fff; font-weight: 700; flex-shrink: 0;
}
.rank-name { flex: 1; margin-left: 12px; font-size: 14px; color: #333; }
.rank-revenue { font-size: 14px; font-weight: 600; color: #1677ff; }
.safe-bottom { height: 20px; }
</style>
