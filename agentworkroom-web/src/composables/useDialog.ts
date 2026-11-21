import { ref, shallowRef } from 'vue'

export function useDialog<T = any>() {
  const visible = ref(false)
  const currentRow = shallowRef<T>()

  const open = (row?: T) => {
    currentRow.value = row
    visible.value = true
  }

  const close = () => {
    visible.value = false
    currentRow.value = undefined
  }

  return { visible, currentRow, open, close }
}
