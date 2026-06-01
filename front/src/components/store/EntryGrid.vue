<script setup lang="ts">
import EntryIcon from './EntryIcon.vue'

const entries = [
  { icon: '📦', label: '商品管理', color: '#1677ff' },
  { icon: '📋', label: '订单管理', color: '#52c41a' },
  { icon: '👥', label: '员工管理', color: '#fa8c16' },
  { icon: '📜', label: '资质管理', color: '#722ed1' },
  { icon: '📝', label: '合同管理', color: '#eb2f96' },
  { icon: '🔄', label: '异动管理', color: '#13c2c2' }
]
</script>

<template>
  <div class="entry-grid">
    <EntryIcon v-for="e in entries" :key="e.label" v-bind="e" />
  </div>
</template>

<style scoped>
.entry-grid {
  display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 12px;
}
</style>
