<script setup lang="ts">
defineProps<{ active: number }>()
const emit = defineEmits<{ (e: 'update:active', v: number): void }>()

const tabs = [
  { name: '待办', count: 3 },
  { name: '通知', count: 12 },
  { name: '任务', count: 5 }
]

const badgeColors = ['#ff4d4f', '#fa8c16', '#1677ff']
</script>

<template>
  <div class="msg-tabs">
    <div
      v-for="(tab, i) in tabs" :key="tab.name"
      class="msg-tab" :class="{ active: active === i }"
      @click="emit('update:active', i)"
    >
      {{ tab.name }}
      <span class="tab-badge" :style="{ background: badgeColors[i] }">{{ tab.count }}</span>
    </div>
  </div>
</template>

<style scoped>
.msg-tabs {
  display: flex; background: #fff; border-bottom: 1px solid #f0f0f0;
  position: sticky; top: 0; z-index: 10;
}
.msg-tab {
  flex: 1; text-align: center; padding: 14px 0; font-size: 14px; color: #999;
  cursor: pointer;
}
.msg-tab.active { color: #1677ff; border-bottom: 2px solid #1677ff; font-weight: 600; }
.tab-badge {
  color: #fff; font-size: 10px; padding: 1px 6px; border-radius: 8px; margin-left: 4px;
}
</style>
