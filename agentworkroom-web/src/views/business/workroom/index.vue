<template>
  <div class="chat-detail">
    <!-- 顶部：标题 + 工作室名称 + 删除按钮 -->
    <div class="chat-detail__header">
      <div class="chat-detail__header-left">
        <el-button text @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        <el-switch
            v-model="appStore.showAllContent"
            inline-prompt
            active-text="详情"
            inactive-text="文本"
            @change="appStore.setShowAllContent"
          />
      </div>
      <div class="chat-detail__header-center">
        <el-icon><Briefcase /></el-icon>
        <span class="chat-detail__title">{{ chatTitle }}</span>
        <el-tag v-if="workroomName" size="small" type="success" class="chat-detail__model-tag">
          {{ workroomName }}
        </el-tag>
      </div>
      <div class="chat-detail__header-right">
        <el-button-group v-if="currentChatId">
          <el-button
            @click="handleDownload"
            title="下载"
          >
            <el-icon><Document /></el-icon>
          </el-button>
          <el-button
            @click="handleDelete"
            title="删除"
          >
            <el-icon><Delete /></el-icon>
          </el-button>
        </el-button-group>
      </div>
    </div>

    <!-- 中部：聊天内容 -->
    <div ref="messagesRef" class="chat-detail__messages" v-loading="loading">
      <div
        v-for="msg in messages"
        :key="msg.id"
        class="chat-detail__msg"
        :class="`chat-detail__msg--${msg.role}`"
      >
        <!-- 用户消息（右侧） -->
        <template v-if="msg.role === 'user'">
          <div class="chat-detail__msg-avatar chat-detail__msg-avatar--user">
            <el-icon :size="18"><User /></el-icon>
          </div>
          <div class="chat-detail__msg-bubble chat-detail__msg-bubble--user">
            <div class="chat-detail__msg-content">{{ msg.textContent }}</div>
          </div>
        </template>

        <!-- 助手消息（左侧） -->
        <template v-else>
          <div class="chat-detail__msg-avatar chat-detail__msg-avatar--assistant">
            <el-icon :size="18"><Cpu /></el-icon>
          </div>
          <div class="chat-detail__msg-bubble chat-detail__msg-bubble--assistant">
            <div class="chat-detail__msg-content">
              <AssistantMessage :message="msg"></AssistantMessage>
            </div>
          </div>
        </template>
      </div>

      <SseMessage v-if="currentChatId && sending" type="work-chat" :agent-id="currentChatId" @updated="scrollToBottom"></SseMessage>

      <!-- 空状态 -->
      <div v-if="!loading && messages.length === 0" class="chat-detail__empty">
        <el-icon :size="48" color="#c0c4cc"><Briefcase /></el-icon>
        <p>输入任务开始工作</p>
      </div>
    </div>

    <!-- 底部：输入区域 -->
    <div class="chat-detail__input-area">
      <div class="chat-detail__input-wrapper">
        <el-input
          ref="inputRef"
          v-model="inputText"
          type="textarea"
          :rows="3"
          resize="none"
          placeholder="输入任务..."
          @keydown="handleKeydown"
        />
      </div>
      <div class="chat-detail__input-actions">
        <div class="chat-detail__input-actions-enter" v-show="canSend">Ctrl + Enter 发送</div>
        <div class="chat-detail__input-actions-send">
          <el-button
            type="primary"
            :disabled="!canSend"
            :loading="sending"
            @click="handleSend"
          >
            <el-icon><Promotion /></el-icon>
            <span>发送</span>
          </el-button>
        </div>
      </div>
    </div>

    <!-- 工作室选择弹窗 -->
    <el-dialog
      v-model="workroomDialogVisible"
      title="新建工作"
      width="640px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div class="workroom-select" v-loading="workroomLoading">
        <div class="workroom-select__label">
          选择项目
          <span class="workroom-select__hint">（工作将由所选项目的智能体执行）</span>
        </div>
        <el-select
          v-model="selectedWorkroomId"
          placeholder="请选择项目"
          style="width: 100%"
        >
          <el-option
            v-for="workroom in workroomList"
            :key="workroom.id"
            :label="workroom.name"
            :value="workroom.id"
          >
            <span>{{ workroom.name }}</span>
            <span v-if="workroom.descript" class="workroom-select__option-descript">{{ workroom.descript }}</span>
          </el-option>
        </el-select>
        <el-empty v-if="!workroomLoading && workroomList.length === 0" description="暂无可用工作室，请先在设置中添加" :image-size="80" />
      </div>

      <template #footer>
        <el-button @click="workroomDialogVisible = false">取消</el-button>
        <el-button type="primary" :disabled="!selectedWorkroomId" :loading="sending" @click="handleConfirmWorkroom">
          确认发送
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, nextTick, onMounted, watch, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useDebounceFn } from '@vueuse/core'

import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Delete, User, Cpu, Briefcase, Promotion, Document } from '@element-plus/icons-vue'
import { bus } from '@/utils/bus'
import sseRequests from '@/utils/sseRequests'
import { playChime } from '@/utils/sound'
import { MdPreview } from 'md-editor-v3'

import {
  getWorkChatById,
  getAnswerWorkChatContent,
  getWorkChatContents,
  addWorkChat,
  deleteWorkChat,
  addWorkChatContent,
} from '@/api/modules/business/work-chat'
import type { WorkChatRecord, WorkChatContentRecord } from '@/api/modules/business/work-chat'
import { getWorkroomList, getWorkroomById } from '@/api/modules/business/workroom'
import type { WorkroomRecord } from '@/api/modules/business/workroom'
import { saveAsDocx } from '@/utils/fileUtils'

import AssistantMessage from '@/components/AssistantMessage/index.vue'

import { useAppStore } from '@/store/modules/app'
const appStore = useAppStore()

const route = useRoute()
const router = useRouter()

// ─── 状态 ───
const loading = ref(false)
const sending = ref(false)
const inputText = ref('')
const inputRef = ref()
const messagesRef = ref<HTMLElement>()
const messages = ref<WorkChatContentRecord[]>([])
const chatTitle = ref('新工作')
const workroomName = ref('')
const currentChatId = ref<number | null>(null)
const currentTaskId = ref<string | undefined>('')

// 工作室选择
const workroomDialogVisible = ref(false)
const workroomLoading = ref(false)
const selectedWorkroomId = ref<number | null>(null)
const lastSelectedWorkroomId = ref<number | null>(null)
const workroomList = ref<WorkroomRecord[]>([])
const pendingMessage = ref('')

// ─── 计算属性 ───
const canSend = computed(() => inputText.value.trim().length > 0 && !sending.value)

// ─── 路由参数 ───
const routeWorkChatId = computed(() => {
  const id = route.params.workChatId
  if (id && id !== 'new') {
    return Number(id)
  }
  return null
})

// ─── 加载工作 ───
const loadChat = async (chatId: number) => {
  loading.value = true
  try {
    const [chatRes, contentsRes]: any[] = await Promise.all([
      getWorkChatById(chatId),
      getWorkChatContents(chatId),
    ])

    const chat: WorkChatRecord = chatRes.data ?? chatRes
    const contents: WorkChatContentRecord[] = contentsRes.data ?? contentsRes ?? []

    contents.forEach(el => {
      el.content = JSON.parse(el.content)
    })

    currentChatId.value = chat.id
    chatTitle.value = chat.name
    messages.value = contents
    if (contents && contents.length>0) {
      currentTaskId.value=contents[0].taskId
    }

    if (chat.workroomId) {
      const workroomRes: any = await getWorkroomById(chat.workroomId)
      const workroom = workroomRes.data ?? workroomRes
      if (workroom) {
        workroomName.value = workroom.name
      }
    }
    scrollToBottom()

    if (sseRequests.isSending('work-chat', currentChatId.value)) {
      sending.value = true
    }
  } finally {
    loading.value = false
  }
}

// ─── 发送消息 ───
const handleSend = async () => {
  const text = inputText.value.trim()
  if (!text) return

  if (currentChatId.value) {
    await doSend(text)
    return
  }

  pendingMessage.value = text
  await openWorkroomDialog()
}

const doSend = async (text: string) => {
  if (!currentChatId.value) return
  sending.value = true
  try {
    const addWorkChatContentRes = await addWorkChatContent({
      workChatId: currentChatId.value,
      role: 'user',
      textContent: text,
      userId: '0',
      taskId: currentTaskId.value
    })
    const userMsg: WorkChatContentRecord = addWorkChatContentRes.data ?? addWorkChatContentRes
    userMsg.content = JSON.parse(userMsg.content)
    messages.value.push(userMsg)
    inputText.value = ''
    scrollToBottom()

    if (userMsg.id) {
      sseRequests.request('work-chat', currentChatId.value, userMsg.id, '/api/work-chat-content/reply/' + userMsg.id)
    }
  } finally {
    //sending.value = false
  }
}

// ─── 工作室选择 ───
const openWorkroomDialog = async () => {
  workroomDialogVisible.value = true
  workroomLoading.value = true
  selectedWorkroomId.value = null
  try {
    const workroomRes: any = await getWorkroomList()
    const list: WorkroomRecord[] = workroomRes.data ?? workroomRes ?? []
    workroomList.value = list
    if (list.length > 0) {
      selectedWorkroomId.value = lastSelectedWorkroomId.value
    }
  } finally {
    workroomLoading.value = false
  }
}

const handleConfirmWorkroom = async () => {
  if (!selectedWorkroomId.value) return
  const text = pendingMessage.value
  if (!text) return

  sending.value = true
  try {
    const chatRes: any = await addWorkChat({
      name: text,
      workroomId: selectedWorkroomId.value,
    })
    const chat: WorkChatRecord = chatRes.data ?? chatRes

    lastSelectedWorkroomId.value = selectedWorkroomId.value
    currentChatId.value = chat.id
    chatTitle.value = chat.name
    workroomName.value = workroomList.value.find(el => el.id === selectedWorkroomId.value)?.name ?? ''

    const contentsRes: any = await getWorkChatContents(chat.id)
    const contents: WorkChatContentRecord[] = contentsRes.data ?? contentsRes ?? []
    contents.forEach(el => {
      el.content = JSON.parse(el.content)
    })
    messages.value = contents
    currentTaskId.value = contents[0].taskId

    inputText.value = ''
    workroomDialogVisible.value = false
    scrollToBottom()

    bus.emit('work-chat:add')
    router.replace(`/work-chat/${chat.id}`)

    if (contents && contents.length > 0 && contents[0].id) {
      sseRequests.request('work-chat', currentChatId.value, contents[0].id, '/api/work-chat-content/reply/' + contents[0].id)
    }
  } finally {
    //sending.value = false
  }
}

// ─── 删除工作 ───
const handleDelete = async () => {
  if (!currentChatId.value) return
  await ElMessageBox.confirm('确定删除该工作吗？删除后不可恢复。', '提示', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消',
  })
  await deleteWorkChat(currentChatId.value)
  ElMessage.success('删除成功')
  bus.emit('work-chat:delete')
  router.push('/welcome')
}

// ─── 下载工作 ───
const handleDownload = async () => {
  saveAsDocx(messagesRef.value.outerHTML, chatTitle.value + '.docx')
}

// ─── 返回 ───
const handleBack = () => {
  router.push('/welcome')
}

// ─── 键盘事件 ───
const handleKeydown = (e: Event | KeyboardEvent) => {
  const ke = e as KeyboardEvent
  if (ke.key === 'Enter' && (ke.ctrlKey || ke.metaKey)) {
    ke.preventDefault()
    if (!sending.value) {
      handleSend()
    }
  }
}

// ─── 滚动到底部 ───
const scrollToBottom = useDebounceFn(async () => {
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
    }
  })
}, 100)

// ─── 监听 params 变化 ───
watch(() => route.params.workChatId, (newId, oldId) => {
  if (newId !== oldId) {
    sending.value = false
    const id = Number(newId)
    if (id) {
      loadChat(id)
    } else {
      currentChatId.value = 0
      chatTitle.value = '新工作'
      workroomName.value = ''
      messages.value = []
    }
  }
}, { immediate: true })

// ─── 加载回复 ───
const loadAnswerChat = async (sse: any) => {
  playChime()
  if (sse.id != currentChatId.value) return
  bus.emit("work-chat:finish", sse)
  try {
    const contentRes = await getAnswerWorkChatContent(sse.key)
    const contents: WorkChatContentRecord[] = contentRes.data ?? contentRes ?? []
    contents.forEach(el => {
      el.content = JSON.parse(el.content)
    })
    for (let i=messages.value.length-1;i>0;i--) {
      if (messages.value[i].role === 'assistant') {
        messages.value.splice(i, 1)
      } else {
        break
      }
    }
    messages.value.push(...contents)
    scrollToBottom()
  } finally {
    sending.value = false
  }
}

// ─── 初始化 ───
onMounted(() => {
  const chatId = routeWorkChatId.value
  if (chatId) {
    loadChat(chatId)
  }
  bus.on('work-chat:end', (sse) => loadAnswerChat(sse))
  bus.on('work-chat:confirm', () => sending.value=true )
})

onUnmounted(() => {
  bus.off('work-chat:end')
  bus.off('work-chat:confirm')
})
</script>

<style lang="scss" scoped>
.chat-detail {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: $color-bg-page;

  // ─── 顶部 ───
  &__header {
    @include flex-between;
    flex-shrink: 0;
    height: 56px;
    padding: 0 $spacing-lg;
    background: $color-bg-container;
    border-bottom: 1px solid $color-border-lighter;
    box-shadow: $shadow-sm;
    z-index: 10;
  }

  &__header-left,
  &__header-right {
    display: flex;
    align-items: center;
    min-width: 80px;
  }

  &__header-right {
    justify-content: flex-end;
  }

  &__header-center {
    display: flex;
    align-items: center;
    gap: $spacing-sm;
    min-width: 0;
  }

  &__title {
    font-size: $font-size-md;
    font-weight: 600;
    color: $color-text-primary;
    @include text-ellipsis;
    max-width: 320px;
  }

  &__model-tag {
    flex-shrink: 0;
  }

  // ─── 消息区域 ───
  &__messages {
    flex: 1;
    min-height: 0;
    overflow-y: auto;
    padding: $spacing-lg $spacing-lg $spacing-xl $spacing-lg;
    @include custom-scrollbar;
  }

  &__empty {
    @include flex-center;
    flex-direction: column;
    gap: $spacing-md;
    height: 100%;
    color: $color-text-secondary;
    font-size: $font-size-base;
  }

  // ─── 消息气泡 ───
  &__msg {
    display: flex;
    align-items: flex-start;
    gap: $spacing-md;
    margin-bottom: $spacing-lg;

    &--user {
      flex-direction: row-reverse;
    }
  }

  &__msg-avatar {
    @include flex-center;
    width: 36px;
    height: 36px;
    flex-shrink: 0;
    border-radius: 50%;

    &--user {
      background: $color-primary;
      color: #fff;
    }

    &--assistant {
      background: linear-gradient(135deg, #667eea, #764ba2);
      color: #fff;
    }
  }

  &__msg-bubble {
    max-width: 80%;
    padding: $spacing-md $spacing-lg;
    border-radius: $border-radius-lg;
    line-height: 1.6;
    word-break: break-word;
    white-space: pre-wrap;

    &--user {
      background: $color-primary;
      color: #fff;
      border-top-right-radius: $border-radius-sm;
    }

    &--assistant {
      background: $color-bg-container;
      color: $color-text-primary;
      border: 1px solid $color-border-lighter;
      border-top-left-radius: $border-radius-sm;
      box-shadow: $shadow-sm;
    }
  }

  &__msg-content {
    font-size: $font-size-base;
    line-height: 1.7;
  }

  // ─── 输入区域 ───
  &__input-area {
    position: relative;
    bottom: 0;
    right: 0;
    width: 100%;
    height: 110px;
    padding: $spacing-md $spacing-lg $spacing-lg;
    background: $color-bg-container;
    border-top: 1px solid $color-border-lighter;
  }

  &__input-wrapper {
    position: absolute;
    left: 0;
    right: 0;
    top: 0;
    bottom: 0;
    max-width: 90%;
    margin: 0 auto;
  }

  &__input-actions {
    position: absolute;
    bottom: 20px;
    left: 5%;
    right: 5%;

    &-enter {
      position: absolute;
      left: $spacing-xs;
      bottom: 0;
      font-size: $font-size-xs;
      color: $color-text-placeholder;
    }
    &-send {
      position: absolute;
      right: $spacing-xs;
      bottom: 0;
    }
  }

  :deep(.el-textarea) {
    height: 100%;
    padding: $spacing-md 0;
  }
  :deep(.el-textarea__inner) {
    border-radius: $border-radius-lg;
    font-size: $font-size-base;
    min-height: 80px;
    height: 100%;
    @include custom-scrollbar;
  }
  :deep(.el-button) {
    border: none;
  }
  :deep(.el-button.is-disabled, .el-button.is-disabled:hover) {
    background-color: $color-bg-disabled;
  }
}

// ─── 工作室选择弹窗 ───
.workroom-select {
  &__label {
    font-size: $font-size-sm;
    font-weight: 600;
    color: $color-text-primary;
    margin-bottom: $spacing-sm;
  }

  &__hint {
    font-size: $font-size-xs;
    font-weight: 400;
    color: $color-text-placeholder;
    margin-left: $spacing-xs;
  }

  &__option-descript {
    float: right;
    font-size: $font-size-xs;
    color: $color-text-secondary;
    margin-left: $spacing-md;
  }
}
</style>
