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
          type="primary"
          plain
          @click="handleNewChat"
        >
          <el-icon><Plus /></el-icon>
          <span>新增对话</span>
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
          v-if="showLoadAll"
          class="sidebar__load-all-btn"
          text
          :loading="loadAllLoading"
          @click="handleLoadAll"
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
      <el-button text class="sidebar__settings-btn" @click="handleSettings">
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
import { ChatDotRound, Briefcase, Setting, Plus, ChatLineRound, ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import { bus } from '@/utils/bus'
import { useAppStore, WorkMode } from '@/store/modules/app'
import { getAgentChatTop10, getAgentChatList } from '@/api/modules/business/agent-chat'
import type { AgentChatRecord } from '@/api/modules/business/agent-chat'
import Logo from './Logo.vue'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()

// ─── 对话列表 ───
const chatList = ref<AgentChatRecord[]>([])
const chatListLoading = ref(false)
const loadAllLoading = ref(false)
/** 是否已加载全部对话 */
const loadedAll = ref(false)

/** 返回数据数量 >= 10 时显示"加载所有"按钮 */
const showLoadAll = computed(() => !loadedAll.value && chatList.value.length >= 10)

const fetchTop10 = async () => {
  chatListLoading.value = true
  try {
    const res: any = await getAgentChatTop10()
    chatList.value = res.data ?? res ?? []
  } finally {
    chatListLoading.value = false
  }
}

const handleLoadAll = async () => {
  loadAllLoading.value = true
  try {
    const res: any = await getAgentChatList()
    chatList.value = res.data ?? res ?? []
    loadedAll.value = true
  } finally {
    loadAllLoading.value = false
  }
}

const reloadChat = () => {
  if (loadedAll.value == true) {
    handleLoadAll()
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

const handleSettings = () => {
  router.push('/settings')
}

onMounted(() => {
  fetchTop10()
  bus.on('agent-chat:delete', reloadChat)
  bus.on('agent-chat:add', reloadChat)
})
</script>

<style lang="scss" scoped>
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

  &__collapse-btn {
    position: absolute;
    left: 100%;
    top: 50%;
    transform: translateY(-50%);
    margin-left: -11px;
    z-index: 10;
    width: 28px;
    height: 28px;
    padding: 0;
    box-shadow: $shadow-sm;
  }

  &__header {
    &-logo {
      padding: $spacing-lg $spacing-md;
      border-bottom: 1px solid $color-border-lighter;
    }

    &__work {
      padding: $spacing-md;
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
  }

  &__mode {
    flex: 1;
    overflow-y: auto;
  }

  &__new-chat-btn {
    width: 100%;
    margin-top: $spacing-md;
    border-radius: $border-radius-md;
  }

  &__chat-list {
    //margin-top: $spacing-md;

    &-label {
      margin-bottom: $spacing-sm;
      font-size: $font-size-xs;
      color: $color-text-secondary;
      text-transform: uppercase;
      letter-spacing: 1px;
    }

    &-body {
      min-height: 40px;
    }
  }

  &__chat-item {
    display: flex;
    align-items: center;
    gap: $spacing-sm;
    padding: $spacing-sm;
    margin-bottom: $spacing-xs;
    border-radius: $border-radius-md;
    cursor: pointer;
    color: $color-text-regular;
    transition: background-color 0.2s;

    &:hover {
      background-color: $color-bg-hover;
    }

    &--active {
      background-color: $color-bg-hover;
      color: $color-primary;
    }

    &-icon {
      flex-shrink: 0;
      font-size: $font-size-sm;
    }

    &-name {
      @include text-ellipsis;
    }
  }

  &__chat-empty {
    padding: $spacing-sm;
    font-size: $font-size-xs;
    color: $color-text-placeholder;
    text-align: center;
  }

  &__load-all-btn {
    width: 100%;
    margin-top: $spacing-xs;
    color: $color-primary;
  }

  &__footer {
    display: flex;
    padding: $spacing-md $spacing-md $spacing-xs $spacing-md;
    border-top: 1px solid $color-border-lighter;
  }

  &__settings-btn {
    width: 100%;
    justify-content: center;
    color: $color-text-regular;

    .el-icon {
      margin-right: $spacing-xs;
    }
  }

  &__copyright {
    padding: $spacing-xs $spacing-xs $spacing-md $spacing-xs;
    color: $color-text-secondary;
    font-size: $font-size-xs;
    text-align: center;
  }
}
</style>
