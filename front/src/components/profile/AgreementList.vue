<script setup lang="ts">
import { useUserStore } from '../../stores/user'
const user = useUserStore()

function statusStyle(status: string) {
  return status === 'signed'
    ? { text: '已签署', bg: '#f6ffed', color: '#52c41a' }
    : { text: '待签署', bg: '#fff7e6', color: '#fa8c16' }
}
</script>

<template>
  <div class="agreement-card">
    <div class="agreement-title">📄 我的协议</div>
    <div v-for="a in user.agreements" :key="a.name" class="agreement-item">
      <span class="agreement-name">{{ a.name }}</span>
      <span class="agreement-status" :style="{ background: statusStyle(a.status).bg, color: statusStyle(a.status).color }">
        {{ statusStyle(a.status).text }}
      </span>
    </div>
  </div>
</template>

<style scoped>
.agreement-card {
  background: #fff; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.04); margin: 0 16px 12px;
}
.agreement-title {
  padding: 14px 16px; font-size: 14px; font-weight: 600;
  color: #333; border-bottom: 1px solid #f5f5f5;
}
.agreement-item {
  padding: 13px 16px; display: flex; justify-content: space-between;
  align-items: center; border-bottom: 1px solid #f5f5f5;
}
.agreement-item:last-child { border-bottom: none; }
.agreement-name { font-size: 13px; color: #333; }
.agreement-status { font-size: 10px; padding: 2px 8px; border-radius: 4px; }
</style>
