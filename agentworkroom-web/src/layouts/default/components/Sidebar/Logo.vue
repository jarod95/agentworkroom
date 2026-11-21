<template>
  <div class="logo">
    <div class="logo__icon">
      <el-icon :size="28"><Cpu /></el-icon>
    </div>
    <div class="logo__text">
      <div class="logo__title">智能体工作平台</div>
      <div class="logo__subtitle">Agent Workroom</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Cpu } from '@element-plus/icons-vue'
</script>

<style lang="scss" scoped>
.logo {
  @include flex-center;
  gap: $spacing-sm;

  &__icon {
    @include flex-center;
    width: 40px;
    height: 40px;
    border-radius: $border-radius-lg;
    background: linear-gradient(135deg, $color-primary, #66b1ff);
    color: #fff;
  }

  &__text {
    display: flex;
    flex-direction: column;
  }

  &__title {
    font-size: $font-size-md;
    font-weight: 600;
    color: $color-text-primary;
  }

  &__subtitle {
    font-size: $font-size-xs;
    color: $color-text-secondary;
  }
}
</style>
