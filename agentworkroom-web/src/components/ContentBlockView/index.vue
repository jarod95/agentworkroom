<template>
  <div class="content-block-view">
    <div
      v-for="(block, index) in contentBlocks"
      :key="index"
      class="content-block-view__item"
      :class="`content-block-view__item--${block.type}`"
    >
      <!-- ─── Text：普通文本 ─── -->
      <div v-if="block.type === 'Text'" class="block-text">
        <div class="block-text__header">
          <el-icon><Document /></el-icon>
          <span>文本</span>
        </div>
        <div class="block-text__body">
          <MdPreview :modelValue="getData(block).text" />
        </div>
      </div>

      <!-- ─── Thinking：思考过程 ─── -->
      <div v-else-if="block.type === 'Thinking'" class="block-thinking">
        <div class="block-thinking__header">
          <el-icon><MagicStick /></el-icon>
          <span>思考过程</span>
        </div>
        <div class="block-thinking__body">{{ getData(block).thinking }}</div>
      </div>

      <!-- ─── ToolUse：工具调用 ─── -->
      <div v-else-if="block.type === 'ToolUse'" class="block-tool-use">
        <div class="block-tool-use__header">
          <el-icon><Tools /></el-icon>
          <span>工具调用</span>
          <el-tag
            class="block-tool-use__name"
            size="small"
            type="warning"
            effect="light"
          >
            {{ getData(block).name }}
          </el-tag>
          <el-tag
            v-if="getData(block).state"
            class="block-tool-use__state"
            size="small"
            :type="getStateTagType(getData(block).state)"
          >
            {{ getData(block).state }}
          </el-tag>
        </div>
        <el-collapse class="block-tool-use__collapse">
          <div>
            <pre class="block-tool-use__code">{{'输入: '+formatJson(getData(block).input) }}</pre>
          </div>
          <div v-if="getData(block).content">
            <pre class="block-tool-use__code">{{ '输出: '+getData(block).content }}</pre>
          </div>
        </el-collapse>
      </div>

      <!-- ─── ToolResult：工具结果 ─── -->
      <div v-else-if="block.type === 'TypeToolResult'" class="block-tool-result">
        <div class="block-tool-result__header">
          <el-icon><Finished /></el-icon>
          <span>工具结果</span>
          <el-tag
            class="block-tool-result__name"
            size="small"
            type="success"
            effect="light"
          >
            {{ getData(block).name }}
          </el-tag>
          <el-tag
            v-if="getData(block).state"
            class="block-tool-result__state"
            size="small"
            :type="getStateTagType(getData(block).state)"
          >
            {{ getData(block).state }}
          </el-tag>
        </div>
        <el-collapse class="block-tool-result__collapse">
          <el-collapse-item title="输出内容" name="output">
            <div class="block-tool-result__collapse--content">
              <ContentBlockView :content-blocks="getData(block).output"></ContentBlockView>
            </div>
          </el-collapse-item>
        </el-collapse>
      </div>

      <!-- ─── Image：图片 ─── -->
      <div v-else-if="block.type === 'Image'" class="block-image">
        <div class="block-image__header">
          <el-icon><Picture /></el-icon>
          <span>图片</span>
        </div>
        <el-image
          class="block-image__img"
          :src="getData(block).source?.url"
          fit="contain"
          :preview-src-list="[getData(block).source?.url]"
          preview-teleported
        >
          <template #error>
            <div class="block-image__error">
              <el-icon :size="24"><Picture /></el-icon>
              <span>图片加载失败</span>
            </div>
          </template>
        </el-image>
      </div>

      <!-- ─── Data：数据文件 ─── -->
      <div v-else-if="block.type === 'Data'" class="block-data">
        <div class="block-data__header">
          <el-icon><DataLine /></el-icon>
          <span>数据文件</span>
        </div>
        <div class="block-data__body">
          <el-icon class="block-data__icon"><Document /></el-icon>
          <div class="block-data__info">
            <div class="block-data__name">{{ getData(block).name || '未命名文件' }}</div>
            <div class="block-data__url">{{ getData(block).source?.url }}</div>
          </div>
          <el-button
            v-if="getData(block).source?.url"
            link
            type="primary"
            size="small"
            @click="handleDownload(getData(block).source?.url, getData(block).name)"
          >
            <el-icon><Download /></el-icon>
            下载
          </el-button>
        </div>
      </div>

      <!-- ─── Audio：音频 ─── -->
      <div v-else-if="block.type === 'Audio'" class="block-audio">
        <div class="block-audio__header">
          <el-icon><Headset /></el-icon>
          <span>音频</span>
        </div>
        <audio
          v-if="getData(block).source?.url"
          class="block-audio__player"
          controls
          :src="getData(block).source?.url"
        />
      </div>

      <!-- ─── Video：视频 ─── -->
      <div v-else-if="block.type === 'Video'" class="block-video">
        <div class="block-video__header">
          <el-icon><VideoCamera /></el-icon>
          <span>视频</span>
        </div>
        <video
          v-if="getData(block).source?.url"
          class="block-video__player"
          controls
          :src="getData(block).source?.url"
        />
      </div>

      <!-- ─── Hint：提示 ─── -->
      <div v-else-if="block.type === 'Hint'" class="block-hint">
        <div class="block-hint__header">
          <el-icon><InfoFilled /></el-icon>
          <span>提示</span>
          <el-tag
            v-if="getData(block).source"
            class="block-hint__source"
            size="small"
            type="info"
            effect="plain"
          >
            {{ getData(block).source }}
          </el-tag>
        </div>
        <div class="block-hint__body">{{ getData(block).hint }}</div>
      </div>

      <!-- ─── 未知类型：兜底展示 ─── -->
      <div v-else class="block-unknown">
        <div class="block-unknown__header">
          <el-icon><QuestionFilled /></el-icon>
          <span>{{ block.type }}</span>
        </div>
        <pre class="block-unknown__code">{{ formatJson(block.data) }}</pre>
      </div>
    </div>
  </div>
  <div v-if="running" class="dot-container">
    <div class="dot"></div>
    <div class="dot"></div>
    <div class="dot"></div>
    <div class="dot"></div>
    <div class="dot"></div>
    <div class="dot"></div>
  </div>
</template>

<script setup lang="ts">
import {
  Document,
  MagicStick,
  Tools,
  Finished,
  Picture,
  DataLine,
  Download,
  Headset,
  VideoCamera,
  InfoFilled,
  QuestionFilled,
} from '@element-plus/icons-vue'
import type { TypeContentBlock } from './types'
import { MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'

defineOptions({
  name: 'ContentBlockView'
})

const props = defineProps<{
  /** 内容块数组，格式对应后端 TypeContentBlock */
  contentBlocks: TypeContentBlock[],
  running?: boolean
}>()

/** 安全获取 block.data（避免模板中 TS 断言） */
const getData = (block: TypeContentBlock): Record<string, any> => {
  return (block.data ?? {}) as Record<string, any>
}

/** 工具状态 → el-tag 类型映射 */
const getStateTagType = (state: string): 'primary' | 'success' | 'warning' | 'danger' | 'info' => {
  const map: Record<string, 'primary' | 'success' | 'warning' | 'danger' | 'info'> = {
    PENDING: 'info',
    RUNNING: 'warning',
    COMPLETED: 'success',
    SUCCESS: 'success',
    ALLOWED: 'success',
    FAILED: 'danger',
    ERROR: 'danger',
    CANCELLED: 'info',
    DENIED: 'danger',
  }
  return map[state] ?? 'info'
}

/** JSON 格式化 */
const formatJson = (value: unknown): string => {
  if (value === null || value === undefined) return '—'
  if (typeof value === 'string') return value
  try {
    return JSON.stringify(value, null, 2)
  } catch {
    return String(value)
  }
}

/** 工具输出格式化（output 为数组） */
const formatOutput = (output: unknown): string => {
  if (output === null || output === undefined) return '—'
  if (Array.isArray(output)) {
    if (output.length === 0) return '（空）'
    return output
      .map((item) => (typeof item === 'string' ? item : formatJson(item)))
      .join('\n\n')
  }
  return formatJson(output)
}

/** 下载文件 */
const handleDownload = (url: string, name?: string) => {
  const a = document.createElement('a')
  a.href = url
  a.download = name || ''
  a.target = '_blank'
  a.rel = 'noopener'
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
}
</script>

<style lang="scss" scoped>
.content-block-view {
  display: flex;
  flex-direction: column;
  gap: 0;
  margin: -16px -25px;

  &__item {
    border-left: 3px solid $color-info;
    border-radius: $border-radius-md;
    background: $color-bg-container;
    overflow: hidden;
    transition: box-shadow 0.2s;

    // ─── 各类型主题色 ───
    &--Text {
      border-left-color: $color-primary;
    }
    &--Thinking {
      border-left-color: #7c5cff;
    }
    &--ToolUse {
      border-left-color: $color-warning;
    }
    &--ToolResult {
      border-left-color: $color-success;
    }
    &--Image {
      border-left-color: #13c2c2;
    }
    &--Data {
      border-left-color: #2f54eb;
    }
    &--Audio {
      border-left-color: #eb2f96;
    }
    &--Video {
      border-left-color: $color-danger;
    }
    &--Hint {
      border-left-color: $color-info;
    }
    &--unknown {
      border-left-color: $color-text-placeholder;
    }
  }
}

// ─── 通用 header ───
@mixin block-header($color) {
  display: flex;
  align-items: center;
  gap: $spacing-xs;
  padding: $spacing-xs $spacing-xs $spacing-xs $spacing-md;
  font-size: $font-size-sm;
  font-weight: 600;
  color: $color;
  background: $color-bg-hover;
  border-bottom: 1px solid $color-border-lighter;

  .el-icon {
    font-size: $font-size-md;
  }
}

// ─── 通用 body ───
@mixin block-body {
  padding: $spacing-md;
  font-size: $font-size-base;
  line-height: 1.7;
  color: $color-text-regular;
  word-break: break-word;
  white-space: pre-wrap;
}

// ─── 通用 code ───
@mixin block-code {
  margin: 0;
  padding: $spacing-md;
  font-family: 'JetBrains Mono', 'Fira Code', Consolas, monospace;
  font-size: $font-size-sm;
  line-height: 1.6;
  color: $color-text-regular;
  background: #fafafa;
  border-top: 1px solid $color-border-lighter;
  overflow-x: auto;
  white-space: pre-wrap;
  word-break: break-all;
}

// ─── Text ───
.block-text {
  &__header {
    @include block-header($color-primary);
  }
  &__body {
    @include block-body;
  }
}

// ─── Thinking ───
.block-thinking {
  &__header {
    @include block-header(#7c5cff);
  }
  &__body {
    @include block-body;
    color: $color-text-secondary;
    font-style: italic;
  }
}

// ─── ToolUse ───
.block-tool-use {
  &__header {
    @include block-header($color-warning);

    .el-tag {
      margin-left: $spacing-xs;
    }
  }
  &__collapse {
    padding-left: 10px;
    :deep(.el-collapse-item__header) {
      height: 36px;
      font-size: $font-size-sm;
      background: transparent;
    }
    :deep(.el-collapse-item__wrap) {
      border-bottom: none;
    }
    :deep(.el-collapse-item__content) {
      padding-bottom: 0;
    }
    pre {
      padding: 2px 16px 6px 16px;
    }
  }
  &__code {
    @include block-code;
    border-top: none;
  }
}

// ─── ToolResult ───
.block-tool-result {
  &__header {
    @include block-header($color-success);

    .el-tag {
      margin-left: $spacing-xs;
    }
  }
  &__collapse {
    padding-left: 10px;
    :deep(.el-collapse-item__header) {
      height: 36px;
      font-size: $font-size-sm;
      background: transparent;
    }
    :deep(.el-collapse-item__wrap) {
      border-bottom: none;
    }
    :deep(.el-collapse-item__content) {
      padding-bottom: 0;
    }
    &--content {
      padding: 10px;
    }
  }
  &__code {
    @include block-code;
    border-top: none;
  }
}

// ─── Image ───
.block-image {
  &__header {
    @include block-header(#13c2c2);
  }
  &__img {
    display: block;
    width: 100%;
    max-height: 360px;
    background: #fafafa;
  }
  &__error {
    @include flex-center;
    flex-direction: column;
    gap: $spacing-xs;
    height: 120px;
    color: $color-text-placeholder;
    font-size: $font-size-sm;
  }
}

// ─── Data ───
.block-data {
  &__header {
    @include block-header(#2f54eb);
  }
  &__body {
    display: flex;
    align-items: center;
    gap: $spacing-sm;
    padding: $spacing-md;
  }
  &__icon {
    font-size: 28px;
    color: #2f54eb;
    flex-shrink: 0;
  }
  &__info {
    flex: 1;
    min-width: 0;
  }
  &__name {
    font-size: $font-size-base;
    font-weight: 500;
    color: $color-text-primary;
    @include text-ellipsis;
  }
  &__url {
    font-size: $font-size-xs;
    color: $color-text-placeholder;
    @include text-ellipsis;
  }
}

// ─── Audio ───
.block-audio {
  &__header {
    @include block-header(#eb2f96);
  }
  &__player {
    display: block;
    width: 100%;
    margin: $spacing-md;
  }
}

// ─── Video ───
.block-video {
  &__header {
    @include block-header($color-danger);
  }
  &__player {
    display: block;
    width: 100%;
    max-height: 360px;
    margin: $spacing-md;
    background: #000;
    border-radius: $border-radius-sm;
  }
}

// ─── Hint ───
.block-hint {
  &__header {
    @include block-header($color-info);

    .el-tag {
      margin-left: $spacing-xs;
    }
  }
  &__body {
    @include block-body;
  }
}

// ─── Unknown ───
.block-unknown {
  &__header {
    @include block-header($color-text-placeholder);
  }
  &__code {
    @include block-code;
  }
}



  /* 容器布局：让六个点横向排列 */
.dot-container {
  margin-top: 6px;
  margin-bottom: -6px;
  margin-left: -6px;
  display: flex;
  gap: 8px; /* 点与点之间的间距 */
}

/* 点的基础样式 */
.dot {
  width: 3px;
  height: 3px;
  background-color: #bbbbbb; /* 点的颜色 */
  border-radius: 50%; /* 变成圆形 */
  opacity: 0; /* 默认隐藏 */

  /* 绑定动画：持续 1.2 秒，无限循环，平滑过渡 */
  animation: fadeInOut 1.2s infinite ease-in-out;
}

/* 为每个点设置不同的延迟时间（错开 0.2 秒） */
.dot:nth-child(1) { animation-delay: 0.0s; }
.dot:nth-child(2) { animation-delay: 0.2s; }
.dot:nth-child(3) { animation-delay: 0.4s; }
.dot:nth-child(4) { animation-delay: 0.6s; }
.dot:nth-child(5) { animation-delay: 0.8s; }
.dot:nth-child(6) { animation-delay: 1.0s; }

/* 关键帧动画：控制透明度从隐藏到显示再到隐藏 */
@keyframes fadeInOut {
  0%, 100% {
    opacity: 0; /* 开头和结尾隐藏 */
  }
  50% {
    opacity: 1; /* 中间完全显示 */
  }
}
</style>
