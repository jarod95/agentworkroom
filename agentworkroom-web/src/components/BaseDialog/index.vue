<template>
  <el-dialog
    :model-value="visible"
    :title="title"
    :width="width"
    :close-on-click-modal="false"
    :close-on-press-escape="true"
    destroy-on-close
    draggable
    @update:model-value="$emit('update:visible', $event)"
    @closed="$emit('closed')"
  >
    <template #header>
      <slot name="header">
        <span class="base-dialog__title">{{ title }}</span>
      </slot>
    </template>
    <slot />
    <template #footer>
      <slot name="footer" />
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
withDefaults(
  defineProps<{
    visible: boolean
    title: string
    width?: string
  }>(),
  {
    width: '600px',
  }
)

defineEmits<{
  'update:visible': [val: boolean]
  closed: []
}>()
</script>

<style lang="scss" scoped>
.base-dialog {
  &__title {
    font-size: $font-size-md;
    font-weight: 600;
    color: $color-text-primary;
  }
}
</style>
