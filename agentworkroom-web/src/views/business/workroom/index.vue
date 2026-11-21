<template>
  <div class="workroom-page">
    <div class="workroom-page__header">
      <h2 class="workroom-page__title">
        <el-icon><Briefcase /></el-icon>
        <span>工作管理</span>
      </h2>
      <el-button type="primary" @click="handleNewWork">
        <el-icon><Plus /></el-icon>
        <span>新建工作</span>
      </el-button>
    </div>

    <div class="workroom-page__body">
      <el-empty description="暂无工作记录，点击「新建工作」开始创建" :image-size="120" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { Briefcase, Plus } from '@element-plus/icons-vue'

const handleNewWork = () => {
  ElMessage.info('新建工作功能开发中')
}
</script>

<style lang="scss" scoped>
.workroom-page {
  padding: $spacing-lg;

  &__header {
    @include flex-between;
    margin-bottom: $spacing-lg;
  }

  &__title {
    display: flex;
    gap: $spacing-sm;
    align-items: center;
    font-size: $font-size-xl;
    font-weight: 600;
    color: $color-text-primary;
  }

  &__body {
    min-height: 400px;
    background: $color-bg-container;
    border-radius: $border-radius-lg;
    box-shadow: $shadow-sm;
  }
}
</style>
