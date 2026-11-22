<template>
  <div class="sidebar">
    <!-- 标题区域 -->
    <Logo class="sidebar__logo" />

    <!-- 模式切换 -->
    <div class="sidebar__mode">
      <div class="sidebar__mode-label">工作模式</div>
      <el-radio-group
        v-model="appStore.currentMode"
        class="sidebar__mode-group"
      >
        <el-radio-button value="chat">
          <el-icon><ChatDotRound /></el-icon>
          <span>对话</span>
        </el-radio-button>
        <el-radio-button value="work">
          <el-icon><Briefcase /></el-icon>
          <span>工作</span>
        </el-radio-button>
      </el-radio-group>

      <!-- 新增对话按钮 -->
      <el-button
        v-if="appStore.currentMode === WorkMode.CHAT"
        class="sidebar__new-chat-btn"
        type="primary"
        plain
        @click="handleNewChat"
      >
        <el-icon><Plus /></el-icon>
        <span>新增对话</span>
      </el-button>
    </div>

    <!-- 底部设置 -->
    <div class="sidebar__footer">
      <el-button text class="sidebar__settings-btn" @click="handleSettings">
        <el-icon><Setting /></el-icon>
        <span>设置</span>
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ChatDotRound, Briefcase, Setting, Plus } from '@element-plus/icons-vue'
import { useAppStore, WorkMode } from '@/store/modules/app'
import Logo from './Logo.vue'

const router = useRouter()
const appStore = useAppStore()


const handleNewChat = () => {
  router.push('/agent-chat/')
}

const handleSettings = () => {
  router.push('/settings')
}
</script>

<style lang="scss" scoped>
.sidebar {
  display: flex;
  flex-direction: column;
  height: 100%;

  &__logo {
    padding: $spacing-lg $spacing-md;
    border-bottom: 1px solid $color-border-lighter;
  }

  &__mode {
    flex: 1;
    padding: $spacing-lg $spacing-md;

    &-label {
      margin-bottom: $spacing-sm;
      font-size: $font-size-xs;
      color: $color-text-secondary;
      text-transform: uppercase;
      letter-spacing: 1px;
    }

    &-group {
      width: 100%;
      display: flex;

      :deep(.el-radio-button) {
        flex: 1;

        .el-radio-button__inner {
          width: 100%;
          display: flex;
          align-items: center;
          justify-content: center;
          gap: $spacing-xs;
        }
      }
    }
  }

  &__new-chat-btn {
    width: 100%;
    margin-top: $spacing-md;
    border-radius: $border-radius-md;
  }

  &__footer {
    padding: $spacing-md;
    border-top: 1px solid $color-border-lighter;
  }

  &__settings-btn {
    width: 100%;
    justify-content: flex-start;
    color: $color-text-regular;

    .el-icon {
      margin-right: $spacing-xs;
    }
  }
}
</style>
