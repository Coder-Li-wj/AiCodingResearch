<script setup lang="ts">
defineProps<{
  icon: string; label: string; value: string | number
  change: number; color: string
}>()
</script>

<template>
  <div class="kpi-card" :style="{ borderTopColor: color }">
    <div class="kpi-header">
      <span class="kpi-icon" :style="{ background: 'linear-gradient(135deg, ' + color + ', ' + color + '99)' }">{{ icon }}</span>
      <span class="kpi-label">{{ label }}</span>
    </div>
    <div class="kpi-value" :style="{ color }">{{ value }}</div>
    <span class="kpi-change" :class="change >= 0 ? 'up' : 'down'">
      {{ change >= 0 ? '↑' : '↓' }} {{ Math.abs(change) }}% 较昨日
    </span>
  </div>
</template>

<style scoped>
.kpi-card {
  background: #fff; border-radius: 12px; padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); border-top: 3px solid;
}
.kpi-header { display: flex; align-items: center; gap: 8px; }
.kpi-icon {
  width: 32px; height: 32px; border-radius: 8px;
  display: flex; align-items: center; justify-content: center; font-size: 14px;
}
.kpi-label { font-size: 11px; color: #999; }
.kpi-value { font-size: 24px; font-weight: 700; margin: 10px 0 4px; }
.kpi-change { font-size: 10px; padding: 2px 6px; border-radius: 4px; }
.kpi-change.up { background: #f6ffed; color: #52c41a; }
.kpi-change.down { background: #fff2e8; color: #fa8c16; }
</style>
