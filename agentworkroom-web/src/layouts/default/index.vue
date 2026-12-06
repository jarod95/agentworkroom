<template>
  <div class="default-layout">
    <Sidebar class="default-layout__sidebar" />
    <AppMain class="default-layout__main" />
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import Sidebar from './components/Sidebar/index.vue'
import AppMain from './components/AppMain/index.vue'
import { useAppStore } from '@/store/modules/app'

const appStore = useAppStore()
const sidebarWidth = computed(() => (appStore.sidebarCollapsed ? '0px' : '210px'))
</script>

<style lang="scss" scoped>
@use '@/assets/styles/variables' as *;

.default-layout {
  display: flex;
  height: 100vh;
  overflow: hidden;

  // ─── 侧边栏：材质效果 + 弹簧动画 ───
  &__sidebar {
    flex-shrink: 0;
    width: v-bind(sidebarWidth);
    border-right: 1px solid $color-border-separator;
    background: $color-bg-material;
    backdrop-filter: $material-blur-md;
    -webkit-backdrop-filter: $material-blur-md;
    overflow: visible;
    transition: width $duration-normal $ease-default;
  }

  &__main {
    flex: 1;
    overflow-y: auto;
    background: $color-bg-page;
  }
}

// ─── 减少动画偏好 ───
@media (prefers-reduced-motion: reduce) {
  .default-layout__sidebar {
    transition: none;
  }
}
</style>
