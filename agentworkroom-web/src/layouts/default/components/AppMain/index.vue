<template>
  <div class="app-main">
    <router-view v-slot="{ Component }">
      <transition name="fade-slide" mode="out-in">
        <component :is="Component" />
      </transition>
    </router-view>
  </div>
</template>

<script setup lang="ts">
</script>

<style lang="scss" scoped>
.app-main {
  height: 100%;
  overflow-y: auto;
  @include custom-scrollbar;
}
</style>
