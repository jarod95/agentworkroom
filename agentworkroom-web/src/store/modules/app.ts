import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

/** 工作模式枚举 */
export enum WorkMode {
  /** 对话模式 */
  CHAT = 'chat',
  /** 工作模式 */
  WORK = 'work',
}

export const useAppStore = defineStore('app', () => {
  // ─── State ───
  const currentMode = ref<WorkMode>(WorkMode.CHAT)
  const sidebarCollapsed = ref(false)
  const showAllContent = ref(false)

  // ─── Getters ───
  const isChatMode = computed(() => currentMode.value === WorkMode.CHAT)
  const isWorkMode = computed(() => currentMode.value === WorkMode.WORK)



  // ─── Actions ───
  const setMode = (mode: WorkMode) => {
    currentMode.value = mode
  }
  const setShowAllContent = (show: boolean) => {
    showAllContent.value = show
    console.error('showAllContent: '+show)
  }

  const toggleSidebar = () => {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  return {
    currentMode,
    sidebarCollapsed,
    isChatMode,
    isWorkMode,
    setMode,
    toggleSidebar,
    setShowAllContent
  }
})
