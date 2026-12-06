<template>
  <div class="settings-page">
    <!-- 左侧设置选项列表 -->
    <div class="settings-page__sidebar">
      <div class="settings-page__sidebar-title">
        <el-button text @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        设置
      </div>
      <div class="settings-page__menu">
        <div
          v-for="item in menuItems"
          :key="item.key"
          class="settings-page__menu-item"
          :class="{ 'settings-page__menu-item--active': activeKey === item.key }"
          @click="handleMenuClick(item)"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </div>
      </div>
    </div>

    <!-- 右侧设置内容 -->
    <div class="settings-page__content">
      <LlmSettings v-if="activeKey === 'llm'" />
      <KnowledgeSettings v-else-if="activeKey === 'knowledge'" />
      <McpSettings v-else-if="activeKey === 'mcp'" />
      <SkillSettings v-else-if="activeKey === 'skill'" />
      <WorkspaceSettings v-else-if="activeKey === 'workspace'" />
      <EmployeeSettings v-else-if="activeKey === 'employee'" />
      <WorkroomSettings v-else-if="activeKey === 'workroom'" />
      <ScheduledTaskSettings v-else-if="activeKey === 'scheduled-task'" />
      <div v-else class="settings-page__placeholder">
        <el-empty :description="`${activeLabel} 设置功能开发中`" :image-size="120" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import {
  Cpu,
  Connection,
  MagicStick,
  Folder,
  User,
  Files,
  Reading,
  Timer,
} from '@element-plus/icons-vue'
import LlmSettings from './llm/index.vue'
import KnowledgeSettings from './knowledge/index.vue'
import McpSettings from './mcp/index.vue'
import SkillSettings from './skill/index.vue'
import WorkspaceSettings from './workspace/index.vue'
import EmployeeSettings from './employee/index.vue'
import WorkroomSettings from './workroom/index.vue'
import ScheduledTaskSettings from './scheduled-task/index.vue'

const router = useRouter()

interface MenuItem {
  key: string
  label: string
  icon: any
}

const menuItems: MenuItem[] = [
  { key: 'llm', label: '大模型', icon: Cpu },
  { key: 'knowledge', label: '知识库', icon: Reading },
  { key: 'mcp', label: 'MCP', icon: Connection },
  { key: 'skill', label: '技能', icon: MagicStick },
  { key: 'workspace', label: '工作空间', icon: Folder },
  { key: 'employee', label: '员工', icon: User },
  { key: 'workroom', label: '项目', icon: Files },
  { key: 'scheduled-task', label: '定时任务', icon: Timer },
]

const activeKey = ref<string>('llm')

const activeLabel = computed(() => {
  return menuItems.find((item) => item.key === activeKey.value)?.label ?? ''
})

const handleMenuClick = (item: MenuItem) => {
  activeKey.value = item.key
}

// ─── 返回 ───
const handleBack = () => {
  router.push('/welcome')
}
</script>

<style lang="scss" scoped>
.settings-page {
  display: flex;
  height: 100%;
  background: $color-bg-page;

  &__sidebar {
    width: 200px;
    flex-shrink: 0;
    background: $color-bg-container;
    border-right: 1px solid $color-border-lighter;
    display: flex;
    flex-direction: column;
  }

  &__sidebar-title {
    padding: $spacing-lg $spacing-md;
    font-size: $font-size-lg;
    font-weight: 600;
    color: $color-text-primary;
    border-bottom: 1px solid $color-border-lighter;
  }

  &__menu {
    flex: 1;
    padding: $spacing-sm;
    overflow-y: auto;
  }

  &__menu-item {
    display: flex;
    align-items: center;
    gap: $spacing-sm;
    padding: $spacing-sm $spacing-md;
    margin-bottom: $spacing-xs;
    border-radius: $border-radius-md;
    cursor: pointer;
    color: $color-text-regular;
    font-size: $font-size-base;
    transition: all 0.2s;

    &:hover {
      background: $color-bg-hover;
      color: $color-primary;
    }

    &--active {
      background: rgba($color-primary, 0.1);
      color: $color-primary;
      font-weight: 500;
    }
  }

  &__content {
    flex: 1;
    overflow-y: auto;
    padding: $spacing-lg;
  }

  &__placeholder {
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
  }
}
</style>
