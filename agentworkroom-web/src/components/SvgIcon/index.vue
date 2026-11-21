<template>
  <svg :class="svgIconClass" aria-hidden="true">
    <use :xlink:href="symbolId" />
  </svg>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(
  defineProps<{
    iconClass: string
    className?: string
    color?: string
    size?: string
  }>(),
  {
    className: '',
    color: '',
    size: '1em',
  }
)

const symbolId = computed(() => `#icon-${props.iconClass}`)

const svgIconClass = computed(() => {
  const cls = ['svg-icon']
  if (props.className) cls.push(props.className)
  return cls.join(' ')
})
</script>

<style lang="scss" scoped>
.svg-icon {
  display: inline-block;
  width: 1em;
  height: 1em;
  vertical-align: -0.15em;
  fill: currentColor;
  overflow: hidden;
}
</style>
