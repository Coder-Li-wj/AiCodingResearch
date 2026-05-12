<script setup lang="ts">
import { useUserStore } from '../../stores/user'
const user = useUserStore()
</script>

<template>
  <div class="profile-header">
    <div class="profile-info">
      <div class="profile-avatar">👤</div>
      <div class="profile-text">
        <div class="profile-name">{{ user.name }}</div>
        <div class="profile-store">{{ user.storeName }} · {{ user.role }}</div>
      </div>
      <span class="edit-btn">编辑资料 →</span>
    </div>
    <div class="profile-details">
      <span>📱 {{ user.phone }}</span>
      <span>🆔 {{ user.idCard }}</span>
    </div>
  </div>
</template>

<style scoped>
.profile-header {
  background: linear-gradient(135deg, #1677ff, #4096ff, #69b1ff);
  padding: 24px 16px 28px; border-radius: 0 0 20px 20px;
}
.profile-info { display: flex; align-items: center; gap: 14px; }
.profile-avatar {
  width: 56px; height: 56px; border-radius: 50%; background: rgba(255,255,255,0.25);
  display: flex; align-items: center; justify-content: center; font-size: 28px;
  border: 2px solid rgba(255,255,255,0.4); flex-shrink: 0;
}
.profile-text { flex: 1; }
.profile-name { font-size: 18px; color: #fff; font-weight: 700; }
.profile-store { font-size: 12px; color: rgba(255,255,255,0.7); margin-top: 4px; }
.edit-btn {
  background: rgba(255,255,255,0.2); border-radius: 16px;
  padding: 6px 14px; color: #fff; font-size: 11px;
}
.profile-details { display: flex; gap: 16px; margin-top: 16px; font-size: 11px; color: rgba(255,255,255,0.7); }
</style>
