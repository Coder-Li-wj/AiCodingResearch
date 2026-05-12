<script setup lang="ts">
import { useUserStore } from '../stores/user'
import EntryGrid from '../components/store/EntryGrid.vue'
import QuickActions from '../components/store/QuickActions.vue'

const user = useUserStore()
</script>

<template>
  <div class="store-page">
    <div class="store-header">
      <span class="store-title">门店管理</span>
      <span class="store-name">{{ user.storeName }}</span>
    </div>
    <EntryGrid />
    <div class="section">
      <QuickActions />
    </div>
    <div class="safe-bottom"></div>
  </div>
</template>

<style scoped>
.store-page { background: #f0f2f5; min-height: 100vh; padding: 16px; }
.store-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.store-title { font-size: 18px; font-weight: 700; color: #333; }
.store-name { font-size: 11px; color: #999; }
.section { margin-top: 16px; }
.safe-bottom { height: 60px; }
</style>
