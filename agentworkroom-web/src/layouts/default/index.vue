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
.default-layout {
  display: flex;
  height: 100vh;
  overflow: hidden;

  &__sidebar {
    flex-shrink: 0;
    width: v-bind(sidebarWidth);
    border-right: 1px solid $color-border-lighter;
    background: $color-bg-container;
    overflow: visible;
    transition: width 0.25s ease;
  }

  &__main {
    flex: 1;
    overflow-y: auto;
    background: $color-bg-page;
  }
}
</style>
