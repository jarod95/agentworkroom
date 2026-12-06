<template>
  <div class="sidebar">
    <div v-show="!appStore.sidebarCollapsed" class="sidebar__content">
    <!-- 上部固定区域 -->
    <div class="sidebar__header">
      <!-- 标题区域 -->
      <Logo class="sidebar__header-logo" />

      <div class="sidebar__header__work">
        <!-- 模式切换 -->
        <!-- div class="sidebar__header__work-label">工作模式</div -->
        <el-radio-group
          v-model="appStore.currentMode"
          class="sidebar__header__work-group"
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
          type="success"
          size="small"
          plain
          @click="handleNewChat"
        >
          <el-icon><Plus /></el-icon>
          <span>新增对话</span>
        </el-button>

        <!-- 新增工作按钮 -->
        <el-button
          v-if="appStore.currentMode === WorkMode.WORK"
          class="sidebar__new-chat-btn"
          type="success"
          size="small"
          plain
          @click="handleNewWork"
        >
          <el-icon><Plus /></el-icon>
          <span>新增工作</span>
        </el-button>
      </div>
    </div>
    <!-- 内容区域 -->
    <div class="sidebar__mode">
      <!-- 对话列表 -->
      <div v-if="appStore.currentMode === WorkMode.CHAT" class="sidebar__chat-list">
        <!-- div class="sidebar__chat-list-label">历史对话</div -->
        <div v-loading="chatListLoading" class="sidebar__chat-list-body">
          <div
            v-for="item in chatList"
            :key="item.id"
            class="sidebar__chat-item"
            :class="{ 'sidebar__chat-item--active': isActiveChat(item.id) }"
            @click="handleChatClick(item)"
          >
            <el-icon class="sidebar__chat-item-icon"><ChatLineRound /></el-icon>
            <span class="sidebar__chat-item-name">{{ item.name }}</span>
          </div>
          <div v-if="!chatListLoading && chatList.length === 0" class="sidebar__chat-empty">
            暂无对话
          </div>
        </div>
        <el-button
          v-if="showLoadAllChat"
          class="sidebar__load-all-btn"
          text
          :loading="loadAllChatLoading"
          @click="handleLoadAllChat"
        >
          加载所有
        </el-button>
      </div>

      <!-- 工作列表 -->
      <div v-if="appStore.currentMode === WorkMode.WORK" class="sidebar__chat-list">
        <!-- div class="sidebar__chat-list-label">工作列表</div -->
        <div v-loading="workListLoading" class="sidebar__chat-list-body">
          <div
            v-for="item in workList"
            :key="item.id"
            class="sidebar__chat-item"
            :class="{ 'sidebar__chat-item--active': isActiveWork(item.id) }"
            @click="handleWorkClick(item)"
          >
            <el-icon class="sidebar__chat-item-icon"><Briefcase /></el-icon>
            <span class="sidebar__chat-item-name">{{ item.name }}</span>
          </div>
          <div v-if="!workListLoading && workList.length === 0" class="sidebar__chat-empty">
            暂无工作
          </div>
        </div>
        <el-button
          v-if="showLoadAllWork"
          class="sidebar__load-all-btn"
          text
          :loading="loadAllWorkLoading"
          @click="handleLoadAllWork"
        >
          加载所有
        </el-button>
      </div>
    </div>

    <!-- 底部设置 -->
    <div class="sidebar__footer">
      <el-button text class="sidebar__settings-btn" @click="handleSettings">
        <el-icon><Setting /></el-icon>
        <span>设置</span>
      </el-button>
      <el-button text class="sidebar__settings-btn" @click="handleHelp">
        <el-icon><Document /></el-icon>
        <span>帮助</span>
      </el-button>
    </div>
    <div class="sidebar__copyright">
       © 2026 jarodZG All Rights Reserved.
    </div>
    </div>
    <!-- 收起/展开按钮 -->
    <el-button
      class="sidebar__collapse-btn"
      :icon="appStore.sidebarCollapsed ? ArrowRight : ArrowLeft"
      circle
      size="small"
      @click="appStore.toggleSidebar()"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ChatDotRound, Briefcase, Setting, Plus, ChatLineRound, ArrowLeft, ArrowRight, Document } from '@element-plus/icons-vue'
import { bus } from '@/utils/bus'
import { useAppStore, WorkMode } from '@/store/modules/app'
import { getAgentChatTop10, getAgentChatList } from '@/api/modules/business/agent-chat'
import type { AgentChatRecord } from '@/api/modules/business/agent-chat'
import { getWorkChatTop10, getWorkChatList } from '@/api/modules/business/work-chat'
import type { WorkChatRecord } from '@/api/modules/business/work-chat'
import Logo from './Logo.vue'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()

// ─── 对话列表 ───
const chatList = ref<AgentChatRecord[]>([])
const chatListLoading = ref(false)
const loadAllChatLoading = ref(false)
/** 是否已加载全部对话 */
const loadedAllChat = ref(false)

/** 返回数据数量 >= 10 时显示"加载所有"按钮 */
const showLoadAllChat = computed(() => !loadedAllChat.value && chatList.value.length >= 10)

const fetchTop10 = async () => {
  chatListLoading.value = true
  try {
    const res: any = await getAgentChatTop10()
    chatList.value = res.data ?? res ?? []
  } finally {
    chatListLoading.value = false
  }
}

const handleLoadAllChat = async () => {
  loadAllChatLoading.value = true
  try {
    const res: any = await getAgentChatList()
    chatList.value = res.data ?? res ?? []
    loadedAllChat.value = true
  } finally {
    loadAllChatLoading.value = false
  }
}

const reloadChat = () => {
  if (loadedAllChat.value == true) {
    handleLoadAllChat()
  } else {
    fetchTop10()
  }
}

const isActiveChat = (id: number) => {
  const currentId = Number(route.params.agentChatId)
  return !Number.isNaN(currentId) && currentId === id
}

const handleChatClick = (item: AgentChatRecord) => {
  router.push(`/agent-chat/${item.id}`)
}

const handleNewChat = () => {
  router.push('/agent-chat/_')
}

// ─── 工作列表 ───
const workList = ref<WorkChatRecord[]>([])
const workListLoading = ref(false)
const loadAllWorkLoading = ref(false)
/** 是否已加载全部工作 */
const loadedAllWork = ref(false)

/** 返回数据数量 >= 10 时显示"加载所有"按钮 */
const showLoadAllWork = computed(() => !loadedAllWork.value && workList.value.length >= 10)

const fetchWorkTop10 = async () => {
  workListLoading.value = true
  try {
    const res: any = await getWorkChatTop10()
    workList.value = res.data ?? res ?? []
  } finally {
    workListLoading.value = false
  }
}

const handleLoadAllWork = async () => {
  loadAllWorkLoading.value = true
  try {
    const res: any = await getWorkChatList()
    workList.value = res.data ?? res ?? []
    loadedAllWork.value = true
  } finally {
    loadAllWorkLoading.value = false
  }
}

const reloadWork = () => {
  if (loadedAllWork.value == true) {
    handleLoadAllWork()
  } else {
    fetchWorkTop10()
  }
}

const isActiveWork = (id: number) => {
  const currentId = Number(route.params.workChatId)
  return !Number.isNaN(currentId) && currentId === id
}

const handleWorkClick = (item: WorkChatRecord) => {
  router.push(`/work-chat/${item.id}`)
}

const handleNewWork = () => {
  router.push('/work-chat/_')
}

const handleSettings = () => {
  router.push('/settings')
}

const handleHelp = () => {
  router.push('/help')
}

onMounted(() => {
  fetchTop10()
  fetchWorkTop10()
  bus.on('agent-chat:delete', reloadChat)
  bus.on('agent-chat:add', reloadChat)
  bus.on('work-chat:delete', reloadWork)
  bus.on('work-chat:add', reloadWork)
})
</script>

<style lang="scss" scoped>
@use '@/assets/styles/variables' as *;

.sidebar {
  position: relative;
  display: flex;
  flex-direction: column;
  height: 100%;

  &__content {
    display: flex;
    flex-direction: column;
    height: 100%;
  }

  // ─── 折叠按钮：即时反馈 ───
  &__collapse-btn {
    position: absolute;
    left: 100%;
    top: 50%;
    transform: translateY(-50%);
    margin-left: -14px;
    z-index: $z-index-sticky;
    width: 28px;
    height: 28px;
    padding: 0;
    border-radius: $border-radius-full;
    box-shadow: $shadow-md;
    transition: all $duration-fast $ease-default;

    &:hover {
      transform: translateY(-50%) scale(1.1);
      box-shadow: $shadow-lg;
    }

    &:active {
      transform: translateY(-50%) scale(0.95);
    }
  }

  &__header {
    &-logo {
      padding: $spacing-lg $spacing-md;
      border-bottom: 1px solid $color-border-separator;
    }

    &__work {
      padding: $spacing-md;

      &-label {
        margin-bottom: $spacing-sm;
        font-size: $font-size-xs;
        font-weight: $font-weight-medium;
        color: $color-text-secondary;
        text-transform: uppercase;
        letter-spacing: $letter-spacing-wide;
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
            border-radius: $border-radius-sm;
            font-weight: $font-weight-medium;
            transition: all $duration-fast $ease-default;

            &:hover {
              color: $color-primary;
            }
          }
        }
      }
    }
  }

  &__mode {
    flex: 1;
    overflow-y: auto;
    overflow-x: hidden;
    @include custom-scrollbar;
  }

  &__new-chat-btn {
    width: 100%;
    margin-top: $spacing-md;
    border-radius: $border-radius-sm;
    font-weight: $font-weight-medium;
    transition: all $duration-fast $ease-default;

    &:active {
      transform: scale(0.98);
    }
  }

  &__chat-list {
    &-label {
      margin-bottom: $spacing-sm;
      font-size: $font-size-xs;
      font-weight: $font-weight-medium;
      color: $color-text-secondary;
      text-transform: uppercase;
      letter-spacing: $letter-spacing-wide;
    }

    &-body {
      min-height: 40px;
    }
  }

  // ─── 聊天项：即时反馈 ───
  &__chat-item {
    display: flex;
    align-items: center;
    gap: $spacing-sm;
    padding: $spacing-sm $spacing-md;
    margin-bottom: 2px;
    border-radius: $border-radius-sm;
    cursor: pointer;
    color: $color-text-regular;
    font-size: $font-size-base;
    font-weight: $font-weight-medium;
    letter-spacing: $letter-spacing-normal;
    transition: all $duration-fast $ease-default;

    &:hover {
      background-color: $color-bg-hover;
      transform: translateX(4px);
    }

    &:active {
      transform: scale(0.98) translateX(0);
    }

    &--active {
      background-color: rgba($color-primary, 0.12);
      color: $color-primary;
      font-weight: $font-weight-semibold;
      box-shadow: inset 3px 0 0 $color-primary;
    }

    &-icon {
      flex-shrink: 0;
      font-size: $font-size-sm;
      opacity: 0.7;
    }

    &-name {
      @include text-ellipsis;
    }
  }

  &__chat-empty {
    padding: $spacing-lg;
    font-size: $font-size-sm;
    color: $color-text-placeholder;
    text-align: center;
    letter-spacing: $letter-spacing-wide;
  }

  &__load-all-btn {
    width: 100%;
    margin-top: $spacing-xs;
    color: $color-primary;
    font-weight: $font-weight-medium;
    transition: all $duration-fast $ease-default;

    &:hover {
      background: rgba($color-primary, 0.08);
    }

    &:active {
      transform: scale(0.98);
    }
  }

  &__footer {
    display: flex;
    padding: $spacing-md $spacing-md $spacing-xs $spacing-md;
    border-top: 1px solid $color-border-separator;
    gap: $spacing-xs;
  }

  &__settings-btn {
    flex: 1;
    justify-content: center;
    color: $color-text-regular;
    font-weight: $font-weight-medium;
    transition: all $duration-fast $ease-default;

    .el-icon {
      margin-right: $spacing-xs;
    }

    &:hover {
      background: $color-bg-hover;
      color: $color-primary;
    }

    &:active {
      transform: scale(0.98);
    }
  }

  &__copyright {
    padding: $spacing-xs $spacing-xs $spacing-md $spacing-xs;
    color: $color-text-placeholder;
    font-size: $font-size-xs;
    text-align: center;
    letter-spacing: $letter-spacing-wide;
  }
}

// ─── 减少动画偏好 ───
@media (prefers-reduced-motion: reduce) {
  .sidebar__chat-item,
  .sidebar__collapse-btn,
  .sidebar__new-chat-btn,
  .sidebar__load-all-btn,
  .sidebar__settings-btn {
    transition: none;

    &:hover,
    &:active {
      transform: none;
    }
  }
}
</style>
