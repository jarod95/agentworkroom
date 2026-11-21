<template>
  <div class="default-layout">
    <Sidebar class="default-layout__sidebar" />
    <AppMain class="default-layout__main" />
  </div>
</template>

<script setup lang="ts">
import Sidebar from './components/Sidebar/index.vue'
import AppMain from './components/AppMain/index.vue'
</script>

<style lang="scss" scoped>
.default-layout {
  display: flex;
  height: 100vh;
  overflow: hidden;

  &__sidebar {
    flex-shrink: 0;
    width: $sidebar-width;
    border-right: 1px solid $color-border-lighter;
    background: $color-bg-container;
  }

  &__main {
    flex: 1;
    overflow-y: auto;
    background: $color-bg-page;
  }
}
</style>
