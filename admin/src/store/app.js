import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAppStore = defineStore('app', () => {
  const sidebarCollapsed = ref(false)
  const activeMenu = ref('dashboard')

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function setActiveMenu(menu) {
    activeMenu.value = menu
  }

  return {
    sidebarCollapsed,
    activeMenu,
    toggleSidebar,
    setActiveMenu
  }
})
