import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useSseStore = defineStore('chatSse', () => {
  // ─── State ───
  const key = ref<string>('')
  const thinking = ref<string>('')
  const tools = ref<string>('')
  const message = ref<string>('')
  const error = ref<string>('')

// ─── Actions ───
  const setKey = (value: string) => {
    key.value = value
  }
  const setThinking = (value: string) => {
    thinking.value = value
  }
  const setTools = (value: string) => {
    tools.value = value
  }
  const setMessage = (value: string) => {
    message.value = value
  }
  const setError = (value: string) => {
    error.value = value
  }

  return {
    key,
    thinking,
    tools,
    message,
    setKey,
    setThinking,
    setTools,
    setMessage,
    setError
  }
})
