<script setup lang="ts">
defineProps<{ icon: string; label: string; color: string }>()
</script>

<template>
  <div class="entry-icon">
    <div class="entry-icon-bg" :style="{ background: 'linear-gradient(135deg, ' + color + ', ' + color + '99)' }">
      {{ icon }}
    </div>
    <span class="entry-label">{{ label }}</span>
  </div>
</template>

<style scoped>
.entry-icon { text-align: center; }
.entry-icon-bg {
  width: 48px; height: 48px; border-radius: 14px; display: flex;
  align-items: center; justify-content: center; margin: 0 auto 10px; font-size: 22px;
}
.entry-label { font-size: 12px; color: #333; font-weight: 500; }
</style>
