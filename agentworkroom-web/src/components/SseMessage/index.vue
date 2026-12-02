<template>
  <div class="chat-detail__msg chat-detail__msg--assistant">
    <div class="chat-detail__msg-avatar chat-detail__msg-avatar--assistant">
      <el-icon :size="18"><Cpu /></el-icon>
    </div>
    <div class="chat-detail__msg-bubble chat-detail__msg-bubble--assistant">
      <div class="chat-detail__msg-content">
        <el-icon v-if="contentBlocks.length === 0" :size="18" class="el-icon-rotating"><Loading /></el-icon>
        <ContentBlockView v-else :content-blocks="contentBlocks" :running="true" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useDebounceFn } from '@vueuse/core'
import { Cpu, Loading } from '@element-plus/icons-vue'
import { bus } from '@/utils/bus'
import { eventType } from '@/enums/sseEnum'
import ContentBlockView from '@/components/ContentBlockView/index.vue'
import type { TypeContentBlock } from '@/components/ContentBlockView/types'

const props = defineProps<{
  agentId: number
  type: string
}>()

const contentBlocks = ref<TypeContentBlock[]>([])

const emit = defineEmits<{
  'updated': []
}>()

const updated = useDebounceFn(() => {
  emit('updated')
}, 20)

/**
 * 向最后一个同类型块追加增量内容；若末尾块类型不匹配则创建新块
 */
const appendDelta = (
  blockType: string,
  init: () => Record<string, any>,
  append: (data: Record<string, any>, delta: string) => void,
  delta: string,
) => {
  const last = contentBlocks.value[contentBlocks.value.length - 1]
  if (last && last.type === blockType) {
    append(last.data as Record<string, any>, delta)
  } else {
    const newBlock: TypeContentBlock = { type: blockType, data: init() }
    contentBlocks.value.push(newBlock)
    append(newBlock.data as Record<string, any>, delta)
  }
}

const handleEvent = (e: any) => {
  const event = JSON.parse(e.data)
  const delta: string = event.delta ?? ''

  switch (event.type) {
    case eventType.THINKING_BLOCK_DELTA:
      appendDelta(
        'Thinking',
        () => ({ thinking: '' }),
        (d, s) => { d.thinking += s },
        delta,
      )
      break

    case eventType.TOOL_CALL_DELTA:
      appendDelta(
        'ToolUse',
        () => ({ input: '' }),
        (d, s) => {
          d.input = (typeof d.input === 'string' ? d.input : '') + s
        },
        delta,
      )
      break

    case eventType.TOOL_RESULT_DATA_DELTA:
    case eventType.TOOL_RESULT_TEXT_DELTA:
      appendDelta(
        'ToolResult',
        () => ({ output: [] }),
        (d, s) => {
          if (!Array.isArray(d.output)) d.output = []
          const last = d.output[d.output.length - 1]
          if (last && last.type === 'Text') {
            ;(last.data as any).text += s
          } else {
            d.output.push({ type: 'Text', data: { text: s } })
          }
        },
        delta,
      )
      break

    case eventType.HINT_BLOCK:
      appendDelta(
        'Hint',
        () => ({ hint: '' }),
        (d, s) => { d.hint += s },
        delta,
      )
      break

    case eventType.TEXT_BLOCK_DELTA:
      appendDelta(
        'Text',
        () => ({ text: '' }),
        (d, s) => { d.text += s },
        delta,
      )
      break
  }

  updated()
}

onMounted(() => {
  bus.on(props.type + ':message:' + props.agentId, (e: any) => handleEvent(e))
})

onUnmounted(() => {
  bus.off(props.type + ':message:' + props.agentId)
})
</script>

<style lang="scss" scoped>
.chat-detail {
  &__msg {
    display: flex;
    align-items: flex-start;
    gap: $spacing-md;
    margin-bottom: $spacing-lg;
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
}
</style>
