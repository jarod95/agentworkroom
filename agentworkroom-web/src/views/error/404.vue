<template>
  <div class="error-page">
    <div class="error-page__code">404</div>
    <div class="error-page__message">抱歉，您访问的页面不存在</div>
    <el-button type="primary" @click="handleBack">返回首页</el-button>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const handleBack = () => {
  router.push('/')
}
</script>

<style lang="scss" scoped>
.error-page {
  @include flex-center;
  flex-direction: column;
  min-height: 100vh;
  gap: $spacing-md;

  &__code {
    font-size: 96px;
    font-weight: 700;
    color: $color-primary;
  }

  &__message {
    margin-bottom: $spacing-md;
    font-size: $font-size-lg;
    color: $color-text-regular;
  }
}
</style>
