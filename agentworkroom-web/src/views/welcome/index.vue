<template>
  <div class="welcome-page">
    <div class="welcome-page__content">
      <!-- 图标 -->
      <div class="welcome-page__icon">
        <el-icon :size="64"><Cpu /></el-icon>
      </div>

      <!-- 标题 -->
      <h1 class="welcome-page__title">欢迎使用智能体工作平台</h1>

      <!-- 简介 -->
      <p class="welcome-page__desc">
        智能体工作平台是一个集对话与工作于一体的智能协作空间。
        您可以创建对话与智能体交流，也可以创建工作来管理复杂任务。
        选择左侧的工作模式，开始您的智能协作之旅。
      </p>

      <!-- 操作按钮 -->
      <div class="welcome-page__actions">
        <el-button type="primary" size="large" @click="handleCreateChat">
          <el-icon><ChatDotRound /></el-icon>
          <span>创建对话</span>
        </el-button>
        <el-button type="success" size="large" @click="handleCreateWork">
          <el-icon><Briefcase /></el-icon>
          <span>创建工作</span>
        </el-button>
      </div>

      <!-- 功能特性 -->
      <div class="welcome-page__features">
        <div class="welcome-page__feature-item">
          <el-icon color="#409eff"><ChatLineRound /></el-icon>
          <div class="welcome-page__feature-text">
            <div class="welcome-page__feature-title">智能对话</div>
            <div class="welcome-page__feature-desc">与 AI 智能体实时对话，获取专业建议</div>
          </div>
        </div>
        <div class="welcome-page__feature-item">
          <el-icon color="#67c23a"><Briefcase /></el-icon>
          <div class="welcome-page__feature-text">
            <div class="welcome-page__feature-title">工作管理</div>
            <div class="welcome-page__feature-desc">创建并管理工作，高效完成复杂任务</div>
          </div>
        </div>
        <div class="welcome-page__feature-item">
          <el-icon color="#e6a23c"><Setting /></el-icon>
          <div class="welcome-page__feature-text">
            <div class="welcome-page__feature-title">灵活配置</div>
            <div class="welcome-page__feature-desc">自定义工作模式，适配不同场景需求</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { Cpu, ChatDotRound, Briefcase, ChatLineRound, Setting } from '@element-plus/icons-vue'
import { useAppStore, WorkMode } from '@/store/modules/app'

const router = useRouter()
const appStore = useAppStore()

const handleCreateChat = () => {
  appStore.setMode(WorkMode.CHAT)
  router.push('/agent-chat/_')
}

const handleCreateWork = () => {
  appStore.setMode(WorkMode.WORK)
  router.push('/workroom')
}
</script>

<style lang="scss" scoped>
.welcome-page {
  @include flex-center;
  min-height: 100%;
  padding: $spacing-xl;

  &__content {
    max-width: 640px;
    text-align: center;
  }

  &__icon {
    @include flex-center;
    width: 96px;
    height: 96px;
    margin: 0 auto $spacing-lg;
    border-radius: 50%;
    background: linear-gradient(135deg, rgba(64, 158, 255, 0.1), rgba(102, 177, 255, 0.1));
    color: $color-primary;
  }

  &__title {
    margin-bottom: $spacing-md;
    font-size: $font-size-xxl;
    font-weight: 700;
    color: $color-text-primary;
  }

  &__desc {
    margin-bottom: $spacing-xl;
    font-size: $font-size-md;
    line-height: 1.8;
    color: $color-text-regular;
  }

  &__actions {
    display: flex;
    gap: $spacing-md;
    justify-content: center;
    margin-bottom: $spacing-xl;

    .el-button {
      padding: $spacing-md $spacing-xl;
      font-size: $font-size-md;
    }
  }

  &__features {
    display: flex;
    gap: $spacing-lg;
    justify-content: center;
    text-align: left;
  }

  &__feature-item {
    display: flex;
    gap: $spacing-sm;
    align-items: flex-start;
    max-width: 180px;

    .el-icon {
      flex-shrink: 0;
      margin-top: 2px;
      font-size: $font-size-lg;
    }
  }

  &__feature-text {
    display: flex;
    flex-direction: column;
    gap: $spacing-xs;
  }

  &__feature-title {
    font-size: $font-size-sm;
    font-weight: 600;
    color: $color-text-primary;
  }

  &__feature-desc {
    font-size: $font-size-xs;
    line-height: 1.5;
    color: $color-text-secondary;
  }
}
</style>
