import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useTabbarStore = defineStore('tabbar', () => {
  const active = ref(0)

  function setActive(index: number) {
    active.value = index
  }

  return { active, setActive }
})
