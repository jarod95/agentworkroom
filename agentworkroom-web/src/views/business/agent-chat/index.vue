<template>
  <div class="chat-detail">
    <!-- 顶部：标题 + 模型名称 + 删除按钮 -->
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
        <el-icon><ChatDotRound /></el-icon>
        <span class="chat-detail__title">{{ chatTitle }}</span>
        <el-tag v-if="modelName" size="small" type="success" class="chat-detail__model-tag">
          {{ modelName }}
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

      <SseMessage v-if="currentChatId && sending" type="agent-chat" :agent-id="currentChatId" @updated="scrollToBottom"></SseMessage>

      <!-- 空状态 -->
      <div v-if="!loading && messages.length === 0" class="chat-detail__empty">
        <el-icon :size="48" color="#c0c4cc"><ChatDotRound /></el-icon>
        <p>输入消息开始对话</p>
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
          placeholder="输入消息..."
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

    <!-- 模型选择弹窗 -->
    <el-dialog
      v-model="modelDialogVisible"
      title="新建对话"
      width="640px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div class="model-select" v-loading="modelLoading">
        <div
          v-for="provider in providerList"
          :key="provider.id"
          class="model-select__group"
        >
          <div class="model-select__group-title">{{ provider.name }}</div>
          <div class="model-select__group-list">
            <div
              v-for="model in provider.models"
              :key="model.id"
              class="model-select__item"
              :class="{ 'model-select__item--active': selectedModelId === model.id }"
              @click="selectedModelId = model.id"
            >
              <div class="model-select__item-name">{{ model.modelId }}</div>
              <div class="model-select__item-meta">
                <span v-if="model.contextWindow">{{ formatTokens(model.contextWindow) }} 上下文</span>
                <el-tag v-if="model.thinkingSupported" size="small" type="warning">思考</el-tag>
                <el-tag v-if="model.visionSupported" size="small" type="success">视觉</el-tag>
              </div>
            </div>
          </div>
        </div>
        <el-empty v-if="!modelLoading && providerList.length === 0" description="暂无可用模型，请先在设置中添加" :image-size="80" />
      </div>

      <!-- 角色提示词（Markdown） -->
      <div class="prompt-editor">
        <div class="prompt-editor__label">
          智能体角色提示词
          <span class="prompt-editor__hint">（可选，支持 Markdown）</span>
        </div>
        <MdEditor
          v-model="promptText"
          :style="{ height: '220px' }"
          :preview="false"
          placeholder="请输入智能体角色提示词，例如：你是一位初中数学老师……"
        />
      </div>

      <template #footer>
        <el-button @click="modelDialogVisible = false">取消</el-button>
        <el-button type="primary" :disabled="!selectedModelId" :loading="sending" @click="handleConfirmModel">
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
import { ArrowLeft, Delete, User, Cpu, ChatDotRound, Promotion } from '@element-plus/icons-vue'
import { bus } from '@/utils/bus'
import sseRequests from '@/utils/sseRequests'
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'

import {
  getAgentChatById,
  getAnswerAgentChatContent,
  getAgentChatContents,
  addAgentChat,
  deleteAgentChat,
  addAgentChatContent,
} from '@/api/modules/business/agent-chat'
import type { AgentChatRecord, AgentChatContentRecord } from '@/api/modules/business/agent-chat'
import { getLlmList, getLlmModelById, getLlmModelListByLlmId } from '@/api/modules/business/llm'
import type { LlmRecord, LlmModelRecord } from '@/api/modules/business/llm'
import { MdPreview } from 'md-editor-v3';
import { saveAsDocx } from '@/utils/fileUtils';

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
const messages = ref<AgentChatContentRecord[]>([])
const chatTitle = ref('新对话')
const modelName = ref('')
const currentChatId = ref<number | null>(null)

// 模型选择
const modelDialogVisible = ref(false)
const modelLoading = ref(false)
const selectedModelId = ref<number | null>(null)
const lastSelectedModelId = ref<number | null>(null)
const providerList = ref<(LlmRecord & { models: LlmModelRecord[] })[]>([])
const pendingMessage = ref('')
const promptText = ref('')

// ─── 计算属性 ───
const canSend = computed(() => inputText.value.trim().length > 0 && !sending.value)

// ─── 路由参数 ───
const routeAgentChatId = computed(() => {
  const id = route.params.agentChatId
  if (id && id !== 'new') {
    return Number(id)
  }
  return null
})

// ─── 加载对话 ───
const loadChat = async (chatId: number) => {
  loading.value = true
  try {
    const [chatRes, contentsRes]: any[] = await Promise.all([
      getAgentChatById(chatId),
      getAgentChatContents(chatId),
    ])

    const chat: AgentChatRecord = chatRes.data ?? chatRes
    const contents: AgentChatContentRecord[] = contentsRes.data ?? contentsRes ?? []

    contents.forEach(el=>{
      el.content=JSON.parse(el.content)
    })

    currentChatId.value = chat.id
    chatTitle.value = chat.name
    messages.value = contents

    if (chat.llmModelId) {
      const modelRes: any = await getLlmModelById(chat.llmModelId)
      const model = modelRes.data ?? modelRes
      if (model) {
        modelName.value = model.modelId
      }
    }

    scrollToBottom()

    if (sseRequests.isSending('agent-chat',currentChatId.value)) {
      sending.value=true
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
  await openModelDialog()
}

const doSend = async (text: string) => {
  if (!currentChatId.value) return
  sending.value = true
  try {
    const addAgentChatContentRes= await addAgentChatContent({
      agentChatId: currentChatId.value,
      role: 'user',
      textContent: text,
      userId: '0',
    })
    const userMsg:AgentChatContentRecord = addAgentChatContentRes.data ?? addAgentChatContentRes
    userMsg.content=JSON.parse(userMsg.content)
    messages.value.push(userMsg)
    inputText.value = ''

    scrollToBottom()

    if (userMsg.id) {
      sseRequests.request('agent-chat', currentChatId.value, userMsg.id)
    }
  } finally {
    //sending.value = false
  }
}

// ─── 模型选择 ───
const openModelDialog = async () => {
  modelDialogVisible.value = true
  modelLoading.value = true
  selectedModelId.value = null
  promptText.value = ''
  try {
    const llmRes: any = await getLlmList()
    const llms: LlmRecord[] = llmRes.data ?? llmRes ?? []

    const list: (LlmRecord & { models: LlmModelRecord[] })[] = []
    for (const llm of llms) {
      const modelsRes: any = await getLlmModelListByLlmId(llm.id)
      const models: LlmModelRecord[] = modelsRes.data ?? modelsRes ?? []
      const fmodels: LlmModelRecord[] = models.filter(el => !el.embeddingSupported)
      if (fmodels.length > 0) {
        selectedModelId.value = lastSelectedModelId.value
        list.push({ ...llm, models:fmodels })
      }
    }
    providerList.value = list
  } finally {
    modelLoading.value = false
  }
}

const findModelName = (id: number | null): string => {
  if (!id) return ''
  for (const p of providerList.value) {
    for (const m of p.models) {
      if (m.id === id) return m.modelId
    }
  }
  return ''
}

const handleConfirmModel = async () => {
  if (!selectedModelId.value) return
  const text = pendingMessage.value
  if (!text) return

  sending.value = true
  try {
    const chatRes: any = await addAgentChat({
      name: text,
      llmModelId: selectedModelId.value,
      prompt: promptText.value || undefined,
    })
    const chat: AgentChatRecord = chatRes.data ?? chatRes

    lastSelectedModelId.value = selectedModelId.value
    currentChatId.value = chat.id
    chatTitle.value = chat.name
    modelName.value = findModelName(selectedModelId.value)

    const contentsRes: any = await getAgentChatContents(chat.id)
    const contents: AgentChatContentRecord[] = contentsRes.data ?? contentsRes ?? []
    contents.forEach(el => {
      el.content = JSON.parse(el.content)
    })
    messages.value = contents

    inputText.value = ''
    modelDialogVisible.value = false
    scrollToBottom()

    bus.emit('agent-chat:add')
    router.replace(`/agent-chat/${chat.id}`)

    if (contents && contents.length>0 && contents[0].id) {
      sseRequests.request('agent-chat', currentChatId.value, contents[0].id)
    }
  } finally {
    //sending.value = false
  }
}

// ─── 删除对话 ───
const handleDelete = async () => {
  if (!currentChatId.value) return
  await ElMessageBox.confirm('确定删除该对话吗？删除后不可恢复。', '提示', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消',
  })
  await deleteAgentChat(currentChatId.value)
  ElMessage.success('删除成功')
  bus.emit('agent-chat:delete')
  router.push('/welcome')
}

// ─── 下载对话 ───
const handleDownload = async () => {
  saveAsDocx(messagesRef.value.outerHTML, chatTitle.value+'.docx')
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
}, 200)

// ─── 工具方法 ───
const formatTokens = (val: number): string => {
  if (val >= 1000000) return `${(val / 1000000).toFixed(1)}M`
  if (val >= 1000) return `${(val / 1000).toFixed(0)}K`
  return String(val)
}


// ─── 监听 params 变化 ───
watch(() => route.params.agentChatId, (newId, oldId) => {
  if (newId !== oldId) {
    sending.value = false
    const id = Number(newId)
    if (id) {
      loadChat(id)
    } else {
      currentChatId.value = 0
      chatTitle.value = '新对话'
      modelName.value = ''
      messages.value = []
    }
  }
}, { immediate: true })




// ─── 加载对话 ───
const loadAnswerChat = async (sse:any) => {
  if (sse.id != currentChatId.value) return
  try {
    const contentRes = await getAnswerAgentChatContent(sse.key)
    const content: AgentChatContentRecord = contentRes.data ?? contentRes ?? []
    const exists = messages.value.some(item => item.id === content.id)
    if (!exists)  {
      content.content=JSON.parse(content.content)
      messages.value.push(content)
      scrollToBottom()
    }
  } finally {
    sending.value = false
  }
}

// ─── 初始化 ───
onMounted(() => {
  const chatId = routeAgentChatId.value
  if (chatId) {
    loadChat(chatId)
  }
  bus.on("agent-chat:end", (sse) => loadAnswerChat(sse))
})

onUnmounted(() => {
  bus.off("agent-chat:end")
})
</script>

<style lang="scss" scoped>
@use '@/assets/styles/variables' as *;

.chat-detail {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: $color-bg-page;

  // ─── 顶部：材质效果 ───
  &__header {
    @include flex-between;
    flex-shrink: 0;
    height: $navbar-height;
    padding: 0 $spacing-lg;
    background: $color-bg-material;
    backdrop-filter: $material-blur-md;
    -webkit-backdrop-filter: $material-blur-md;
    border-bottom: 1px solid $color-border-separator;
    box-shadow: $shadow-xs;
    z-index: $z-index-sticky;
  }

  &__header-left,
  &__header-right {
    display: flex;
    align-items: center;
    min-width: 80px;
    gap: $spacing-sm;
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
    font-weight: $font-weight-semibold;
    color: $color-text-primary;
    letter-spacing: $letter-spacing-normal;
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
    
    .el-icon {
      opacity: 0.5;
    }
  }

  // ─── 消息气泡：Apple 风格 ───
  &__msg {
    display: flex;
    align-items: flex-start;
    gap: $spacing-md;
    margin-bottom: $spacing-lg;
    animation: messageEnter $duration-normal $ease-default;

    &--user {
      flex-direction: row-reverse;
    }
  }

  &__msg-avatar {
    @include flex-center;
    width: 36px;
    height: 36px;
    flex-shrink: 0;
    border-radius: $border-radius-full;
    font-size: $font-size-md;
    transition: transform $duration-fast $ease-default;

    &:hover {
      transform: scale(1.05);
    }

    &--user {
      background: $color-primary;
      color: #fff;
      box-shadow: 0 2px 8px rgba($color-primary, 0.3);
    }

    &--assistant {
      background: linear-gradient(135deg, #5856d6, #af52de);
      color: #fff;
      box-shadow: 0 2px 8px rgba(88, 86, 214, 0.3);
    }
  }

  &__msg-bubble {
    max-width: 75%;
    padding: $spacing-md $spacing-lg;
    border-radius: $border-radius-lg;
    line-height: $line-height-relaxed;
    word-break: break-word;
    white-space: pre-wrap;
    transition: all $duration-fast $ease-default;

    &--user {
      background: $color-primary;
      color: #fff;
      border-top-right-radius: $border-radius-xs;
      box-shadow: 0 2px 12px rgba($color-primary, 0.25);
    }

    &--assistant {
      background: $color-bg-container;
      color: $color-text-primary;
      border: 1px solid $color-border-lighter;
      border-top-left-radius: $border-radius-xs;
      box-shadow: $shadow-sm;
    }
  }

  &__msg-content {
    font-size: $font-size-base;
    line-height: $line-height-relaxed;
    letter-spacing: $letter-spacing-normal;
  }

  // ─── 输入区域：材质效果 ───
  &__input-area {
    position: relative;
    bottom: 0;
    right: 0;
    width: 100%;
    height: 110px;
    padding: $spacing-md $spacing-lg $spacing-lg;
    background: $color-bg-material;
    backdrop-filter: $material-blur-md;
    -webkit-backdrop-filter: $material-blur-md;
    border-top: 1px solid $color-border-separator;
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
      letter-spacing: $letter-spacing-wide;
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
    border-radius: $border-radius-md;
    font-size: $font-size-base;
    min-height: 80px;
    height: 100%;
    line-height: $line-height-relaxed;
    @include custom-scrollbar;
    transition: all $duration-fast $ease-default;
    
    &:focus {
      box-shadow: 0 0 0 3px rgba($color-primary, 0.15);
    }
  }
  
  :deep(.el-button) {
    border: none;
    border-radius: $border-radius-sm;
    font-weight: $font-weight-medium;
    transition: all $duration-fast $ease-default;
    
    &:active {
      transform: scale(0.97);
    }
  }
  
  :deep(.el-button.is-disabled, .el-button.is-disabled:hover) {
    background-color: $color-bg-disabled;
    opacity: 0.6;
  }
}

// ─── 消息进入动画 ───
@keyframes messageEnter {
  from {
    opacity: 0;
    transform: translateY(10px) scale(0.98);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

// ─── 模型选择弹窗 ───
.model-select {
  max-height: 300px;
  overflow-y: auto;
  @include custom-scrollbar;

  &__group {
    margin-bottom: $spacing-lg;

    &:last-child {
      margin-bottom: 0;
    }
  }

  &__group-title {
    font-size: $font-size-sm;
    font-weight: $font-weight-semibold;
    color: $color-text-secondary;
    margin-bottom: $spacing-sm;
    padding-bottom: $spacing-xs;
    border-bottom: 1px solid $color-border-lighter;
    letter-spacing: $letter-spacing-wide;
    text-transform: uppercase;
  }

  &__group-list {
    display: flex;
    flex-direction: column;
    gap: $spacing-xs;
  }

  &__item {
    padding: $spacing-sm $spacing-md;
    border-radius: $border-radius-sm;
    cursor: pointer;
    border: 1px solid transparent;
    transition: all $duration-fast $ease-default;

    &:hover {
      background: $color-bg-hover;
      transform: translateX(4px);
    }

    &:active {
      transform: scale(0.98) translateX(0);
    }

    &--active {
      background: rgba($color-primary, 0.08);
      border-color: $color-primary;
      box-shadow: 0 0 0 3px rgba($color-primary, 0.1);
    }
  }

  &__item-name {
    font-size: $font-size-base;
    font-weight: $font-weight-medium;
    color: $color-text-primary;
    letter-spacing: $letter-spacing-normal;
  }

  &__item-meta {
    display: flex;
    align-items: center;
    gap: $spacing-xs;
    margin-top: 2px;
    font-size: $font-size-xs;
    color: $color-text-secondary;
    letter-spacing: $letter-spacing-wide;
  }
}

// ─── 提示词编辑器 ───
.prompt-editor {
  margin-top: $spacing-lg;

  &__label {
    font-size: $font-size-sm;
    font-weight: $font-weight-semibold;
    color: $color-text-primary;
    margin-bottom: $spacing-sm;
    letter-spacing: $letter-spacing-normal;
  }

  &__hint {
    font-size: $font-size-xs;
    font-weight: $font-weight-regular;
    color: $color-text-placeholder;
    margin-left: $spacing-xs;
    letter-spacing: $letter-spacing-wide;
  }
}

// ─── 减少动画偏好 ───
@media (prefers-reduced-motion: reduce) {
  .chat-detail__msg {
    animation: none;
  }
  
  .chat-detail__msg-avatar,
  .chat-detail__msg-bubble,
  .model-select__item {
    transition: none;
  }
}
</style>
