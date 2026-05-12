<script setup lang="ts">
import { computed } from 'vue'
import { useUserStore } from '../../stores/user'

const user = useUserStore()
const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 12) return '早上好'
  if (hour < 18) return '下午好'
  return '晚上好'
})
const today = computed(() => {
  const d = new Date()
  return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0')
})
</script>

<template>
  <div class="greeting-header">
    <div class="greeting-top">
      <div>
        <h2 class="greeting-text">{{ greeting }}，{{ user.name }} 👋</h2>
        <p class="greeting-date">{{ today }} · {{ user.storeName }}</p>
      </div>
      <div class="avatar">👤</div>
    </div>
    <slot />
  </div>
</template>

<style scoped>
.greeting-header {
  background: linear-gradient(135deg, #1677ff, #4096ff, #69b1ff);
  padding: 20px 16px 32px;
  border-radius: 0 0 20px 20px;
}
.greeting-top { display: flex; align-items: center; justify-content: space-between; }
.greeting-text { font-size: 18px; color: #fff; font-weight: 700; margin: 0; }
.greeting-date { font-size: 12px; color: rgba(255,255,255,0.7); margin: 6px 0 0; }
.avatar {
  width: 44px; height: 44px; border-radius: 50%;
  background: rgba(255,255,255,0.25); display: flex; align-items: center;
  justify-content: center; font-size: 22px; border: 2px solid rgba(255,255,255,0.4);
}
</style>
