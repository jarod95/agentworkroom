<template>
  <div class="agent-chat-page">
    <div class="agent-chat-page__header">
      <h2 class="agent-chat-page__title">
        <el-icon><ChatDotRound /></el-icon>
        <span>智能对话</span>
      </h2>
      <el-button type="primary" @click="handleNewChat">
        <el-icon><Plus /></el-icon>
        <span>新建对话</span>
      </el-button>
    </div>

    <div class="agent-chat-page__body">
      <el-empty description="暂无对话记录，点击「新建对话」开始交流" :image-size="120" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { ChatDotRound, Plus } from '@element-plus/icons-vue'

const handleNewChat = () => {
  ElMessage.info('新建对话功能开发中')
}
</script>

<style lang="scss" scoped>
.agent-chat-page {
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
