<script setup lang="ts">
import { useHomeStore } from '../../stores/home'
const home = useHomeStore()
const medalColors = ['#ffd700', '#c0c0c0', '#cd7f32']
function medalStyle(i: number) {
  if (i < 3) return { background: 'linear-gradient(135deg, ' + medalColors[i] + ', ' + medalColors[i] + 'cc)' }
  return { background: '#f0f0f0', color: '#999' }
}
</script>

<template>
  <div class="ranking-card">
    <div class="ranking-title">
      <span>门店排名详情</span>
      <span class="ranking-more">查看完整榜单 →</span>
    </div>
    <div v-for="(item, index) in home.rankings" :key="item.rank"
      class="ranking-item" :class="{ 'last-item': index === home.rankings.length - 1 }">
      <span class="rank-badge" :style="medalStyle(index)">{{ item.rank }}</span>
      <span class="rank-name">{{ item.name }}</span>
      <span class="rank-revenue">¥{{ item.revenue.toLocaleString() }}</span>
    </div>
  </div>
</template>

<style scoped>
.ranking-card { background: #fff; border-radius: 12px; padding: 16px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.ranking-title { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; font-size: 14px; font-weight: 600; color: #333; }
.ranking-more { font-size: 11px; color: #1677ff; font-weight: 400; }
.ranking-item { display: flex; align-items: center; padding: 10px 0; border-bottom: 1px solid #f5f5f5; }
.ranking-item.last-item { border-bottom: none; }
.rank-badge { width: 22px; height: 22px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 10px; color: #fff; font-weight: 700; flex-shrink: 0; }
.rank-name { flex: 1; margin-left: 10px; font-size: 13px; color: #333; }
.rank-revenue { font-size: 13px; font-weight: 600; color: #1677ff; }
</style>
