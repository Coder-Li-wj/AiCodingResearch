<script setup lang="ts">
import { watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useTabbarStore } from './stores/tabbar'

const router = useRouter()
const route = useRoute()
const tabbar = useTabbarStore()

watch(() => route.meta.tabIndex, (val) => {
  if (typeof val === 'number') tabbar.setActive(val)
}, { immediate: true })

function onTabChange(index: number) {
  tabbar.setActive(index)
  const paths = ['/home', '/store', '/messages', '/profile']
  router.push(paths[index])
}
</script>

<template>
  <div class="app-container">
    <router-view />
    <van-tabbar
      v-if="route.meta.tabIndex !== undefined"
      :model-value="tabbar.active"
      @change="onTabChange"
      safe-area-inset-bottom
    >
      <van-tabbar-item icon="home-o">首页</van-tabbar-item>
      <van-tabbar-item icon="shop-o">门店</van-tabbar-item>
      <van-tabbar-item icon="chat-o">消息</van-tabbar-item>
      <van-tabbar-item icon="user-o">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; }
.app-container { min-height: 100vh; background: #f0f2f5; }
</style>
