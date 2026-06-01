<script setup lang="ts">
defineProps<{
  icon: string; iconBg: string; title: string
  desc: string; time: string; tag: string; tagColor: string
}>()
</script>

<template>
  <div class="msg-item">
    <div class="msg-icon" :style="{ background: iconBg }">{{ icon }}</div>
    <div class="msg-body">
      <div class="msg-title">{{ title }}</div>
      <div class="msg-desc">{{ desc }}</div>
      <div class="msg-time">{{ time }}</div>
    </div>
    <span class="msg-tag" :style="{ background: tagColor }">{{ tag }}</span>
  </div>
</template>

<style scoped>
.msg-item {
  background: #fff; border-radius: 10px; padding: 14px; margin-bottom: 8px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.03); display: flex; align-items: flex-start; gap: 12px;
}
.msg-icon {
  width: 36px; height: 36px; border-radius: 10px; display: flex;
  align-items: center; justify-content: center; font-size: 16px; flex-shrink: 0;
}
.msg-body { flex: 1; min-width: 0; }
.msg-title { font-size: 13px; color: #333; font-weight: 500; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.msg-desc { font-size: 11px; color: #bbb; margin-top: 4px; }
.msg-time { font-size: 10px; color: #ccc; margin-top: 4px; }
.msg-tag { color: #fff; font-size: 10px; padding: 3px 8px; border-radius: 10px; flex-shrink: 0; }
</style>
