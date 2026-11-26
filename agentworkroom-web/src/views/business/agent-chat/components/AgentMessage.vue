<template>
  <div class="chat-detail__msg chat-detail__msg--assistant">
  <div class="chat-detail__msg-avatar chat-detail__msg-avatar--assistant">
    <el-icon :size="18"><Cpu /></el-icon>
  </div>
  <div class="chat-detail__msg-bubble chat-detail__msg-bubble--assistant">
    <div class="chat-detail__msg-content">
      <el-icon v-if="!thinkingMessage && !toolCallMessage && !textMessage" :size="18" class="el-icon-rotating"><Loading /></el-icon>
      <div v-else class="chat-detail__msg-content__process">
        <div class="chat-detail__msg-content__process-thinking">{{ (thinkingMessage?'Thinking: ':'') + thinkingMessage }}</div>
        <div class="chat-detail__msg-content__process-tool_call">{{ (toolCallMessage?'Tool: ':'') + toolCallMessage }}</div>
        <div class="chat-detail__msg-content__process-tool_result">{{ (toolResultMessage?'Result: ':'') + toolResultMessage }}</div>
        <div class="chat-detail__msg-content__process-thinking">{{ (hintMessage?'Hint: ':'') + toolCallMessage }}</div>
      </div>
      <MdPreview :modelValue="textMessage" />
    </div>
  </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch, onMounted, onUnmounted } from 'vue'
import { useDebounceFn } from '@vueuse/core'
import { bus } from '@/utils/bus'
import { eventType } from '@/enums/sseEnum'
import { MdPreview } from 'md-editor-v3';

const props = defineProps<{
  agentId: number,
  type: string
}>()

const thinkingMessage = ref<string>('')
const toolCallMessage = ref<string>('')
const toolResultMessage = ref<string>('')
const hintMessage = ref<string>('')
const textMessage = ref<string>('')

const emit = defineEmits<{
  'updated': []
}>()

const updated = useDebounceFn(() => {
  emit('updated')
}, 20)

const handleEvent = (e:any) => {
  e=JSON.parse(e.data)
  switch(e.type) {
    case eventType.THINKING_BLOCK_DELTA:
      thinkingMessage.value+=e.delta
      updated()
      break
    case eventType.TOOL_CALL_DELTA:
      toolCallMessage.value+=e.delta
      updated()
      break
    case eventType.TOOL_RESULT_DATA_DELTA:
      toolResultMessage.value+=e.delta
      updated()
      break
    case eventType.HINT_BLOCK:
      hintMessage.value+=e.delta
      updated()
      break
    case eventType.TEXT_BLOCK_DELTA:
      textMessage.value+=e.delta
      updated()
      break
  }
}

onMounted(()=> {
  bus.on(props.type+":message:"+props.agentId, e => handleEvent(e))
})

onUnmounted(()=> {
  bus.off(props.type+":message:"+props.agentId)
})
</script>

<style lang="scss" scoped>
.chat-detail {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: $color-bg-page;

  // ─── 消息气泡 ───
  &__msg {
    display: flex;
    align-items: flex-start;
    gap: $spacing-md;
    margin-bottom: $spacing-lg;
    min-height: 260px;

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

    &--assistant {
      background: linear-gradient(135deg, #667eea, #764ba2);
      color: #fff;
    }
  }

  &__msg-bubble {
    max-width: 70%;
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
    &__process {
      &-thinking {
        color: $color-primary;
        font-weight: bold;
      }
      &-tool_call {
        color: $color-warning;
        font-weight: bold;
      }
      &-tool_result {
        color: $color-success;
      }
    }
  }
}
</style>
