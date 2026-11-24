<template>
  <BaseDialog
    :visible="visible"
    :title="title"
    width="700px"
    @update:visible="$emit('update:visible', $event)"
    @closed="$emit('closed')"
  >
    <!-- 文件列表 -->
    <div class="file-picker__list" v-loading="loading">
      <div
        v-for="item in fileList"
        :key="item.fileName"
        class="file-picker__item"
        :class="{
          'file-picker__item--selected': isSelected(item),
          'file-picker__item--disabled': isDisabled(item),
        }"
        @click="handleItemClick(item)"
        @dblclick="handleItemDblClick(item)"
      >
        <!-- 多选模式：复选框 -->
        <el-checkbox
          v-if="multiple && !isDisabled(item)"
          :model-value="isSelected(item)"
          class="file-picker__checkbox"
          @click.stop
          @change="(val:any) => handleCheckChange(item, !!val)"
        />

        <!-- 图标 -->
        <el-icon
          class="file-picker__icon"
          :class="item.fileType === 'directory' ? 'file-picker__icon--dir' : 'file-picker__icon--file'"
        >
          <Folder v-if="item.fileType === 'directory'" />
          <Document v-else />
        </el-icon>

        <!-- 文件名称-->
        <span class="file-picker__name">{{ item.fileName }}</span>

        <!-- 文件大小（仅文件显示）-->
     <span v-if="item.fileType === 'file'" class="file-picker__size">
          {{ formatFileSize(item.fileSize) }}
        </span>
      </div>

      <!-- 空状?-->
   <el-empty v-if="!loading && fileList.length === 0" description="暂无文件" :image-size="80" />
    </div>

    <!-- 底部操作?-->
    <template #footer>
      <div class="file-picker__footer">
        <span class="file-picker__selected-info" v-if="multiple">
          已选择 {{ selectedItems.length }} ?
        </span>
        <el-button @click="handleCancel">取消</el-button>
        <el-button type="primary" :disabled="selectedItems.length === 0" @click="handleConfirm">
          确定
        </el-button>
      </div>
    </template>
  </BaseDialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { HomeFilled, Folder, Document } from '@element-plus/icons-vue'
import BaseDialog from '@/components/BaseDialog/index.vue'
import { getFileList, FileItem } from '@/api/modules/business/file'

// ─── Props & Emits ───
const props = withDefaults(
  defineProps<{
    /** 弹窗是否可见 */
    visible: boolean
    /** 弹窗标题 */
    title?: string
    /** 选择类型：file 选择文件，directory 选择目录 */
    selectType?: 'file' | 'directory'
    /** 是否允许多?*/
    multiple?: boolean
    /** 已选路径（v-model?*/
    modelValue?: string[]
    /** 初始路径 */
    initialPath?: string
  }>(),
  {
    title: '选择文件',
    selectType: 'file',
    multiple: false,
    modelValue: () => [],
    initialPath: '',
  }
)

const emit = defineEmits<{
  'update:visible': [val: boolean]
  'update:modelValue': [val: string[]]
  confirm: [val: string[]]
  closed: []
}>()

// ─── 响应式数?───
const loading = ref(false)
const fileList = ref<FileItem[]>([])
const currentPath = ref('')
const selectedItems = ref<FileItem[]>([])

// ─── 计算属?───

/** 拼接完整路径 */
const buildFullPath = (fileName: string): string => {
   return fileName
}

// ─── 方法 ───

/** 判断某项是否被选中 */
const isSelected = (item: FileItem): boolean => {
  return selectedItems.value.some((s) => s.fileName === item.fileName)
}

/** 判断某项是否不可选（根据 selectType 过滤?*/
const isDisabled = (item: FileItem): boolean => {
  if (item.fileName === '..') return false
  if (props.selectType === 'file') {
    return item.fileType === 'directory'
  }
  // selectType === 'directory'：文件不可?
  return item.fileType === 'file'
}

/** 格式化文件大?*/
const formatFileSize = (size: number): string => {
  if (size === 0) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(size) / Math.log(1024))
  return `${(size / Math.pow(1024, i)).toFixed(i > 0 ? 1 : 0)} ${units[i]}`
}

/** 加载文件列表 */
const loadFileList = async (path?: string) => {
  loading.value = true
  try {
    const res: any = await getFileList(path)
    const data = res.data ?? res
    fileList.value = Array.isArray(data) ? data : []
  } catch {
    fileList.value = []
  } finally {
    loading.value = false
  }
}

/** 面包屑点击导?*/
const handleBreadcrumbClick = (path: string) => {
  currentPath.value = path
  selectedItems.value = []
  loadFileList(path || undefined)
}

/** 单击文件?*/
const handleItemClick = (item: FileItem) => {
  // 上级目录
  if (item.fileName === '..') {
    handleGoUp()
    return
  }

  // 目录 ?进入
  if (item.fileType === 'director') {
    if (props.selectType === 'directory') {
      if (props.multiple) {
        toggleSelection(item)
      } else {
        selectedItems.value = [item]
      }
    } else {
      currentPath.value = buildFullPath(item.fileName)
      selectedItems.value = []
      loadFileList(currentPath.value)
    }
    return
  }

  // 文件 ?根据 selectType ?multiple 处理
  if (isDisabled(item)) return
  if (props.multiple) {
    toggleSelection(item)
  } else {
    selectedItems.value = [item]
  }
}

/** 双击文件项（快速确认） */
const handleItemDblClick = (item: FileItem) => {
  if (item.fileType === 'directory') {
    if (props.selectType === 'directory') {
      // 目录选择模式：双击进入目录
      currentPath.value = buildFullPath(item.fileName)
      selectedItems.value = []
      loadFileList(currentPath.value)
    } else {
      handleItemClick(item)
    }
    return
  }
  if (isDisabled(item)) return
  if (!isSelected(item)) {
    selectedItems.value = [item]
  }
  handleConfirm()
}

/** 切换选中状态（多选模式） */
const toggleSelection = (item: FileItem) => {
  const idx = selectedItems.value.findIndex((s) => s.fileName === item.fileName)
  if (idx >= 0) {
    selectedItems.value.splice(idx, 1)
  } else {
    selectedItems.value.push(item)
  }
}

/** 复选框变化 */
const handleCheckChange = (item: FileItem, val: boolean) => {
  if (val) {
    if (!isSelected(item)) {
      selectedItems.value.push(item)
    }
  } else {
    const idx = selectedItems.value.findIndex((s) => s.fileName === item.fileName)
    if (idx >= 0) {
      selectedItems.value.splice(idx, 1)
    }
  }
}

/** 返回上级目录 */
const handleGoUp = () => {
  if (!currentPath.value) return
  const parts = currentPath.value.split(/[\\/]/).filter(Boolean)
  parts.pop()
  currentPath.value = parts.join('/')
  selectedItems.value = []
  loadFileList(currentPath.value || undefined)
}

/** 取消 */
const handleCancel = () => {
  emit('update:visible', false)
}

/** 确认选择 */
const handleConfirm = () => {
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请至少选择一个')
    return
  }
  const paths = selectedItems.value.map((item) => buildFullPath(item.fileName))
  emit('update:modelValue', paths)
  emit('confirm', paths)
  emit('update:visible', false)
}

// ─── Watch ───
watch(
  () => props.visible,
  (val) => {
    if (val) {
      currentPath.value = props.initialPath || ''
      selectedItems.value = []
      loadFileList(currentPath.value || undefined)
    }
  }
)

// ─── Expose ───
defineExpose({
  /** 刷新文件列表 */
  refresh: () => loadFileList(currentPath.value || undefined),
})
</script>

<style lang="scss" scoped>
.file-picker {
  &__breadcrumb {
    padding: $spacing-sm $spacing-md;
    border-bottom: 1px solid $color-border-lighter;
    margin-bottom: $spacing-sm;
  }

  &__breadcrumb-link {
    cursor: pointer;
    display: inline-flex;
    align-items: center;
    gap: $spacing-xs;

    &:hover {
      color: $color-primary;
    }
  }

  &__list {
    min-height: 120px;
    max-height: 400px;
    overflow-y: auto;
    @include custom-scrollbar;
  }

  &__item {
    display: flex;
    align-items: center;
    gap: $spacing-sm;
    padding: $spacing-sm $spacing-md;
    cursor: pointer;
    border-radius: $border-radius-sm;
    transition: background-color 0.2s;

    &:hover {
      background-color: $color-bg-hover;
    }

    &--selected {
      background-color: rgba($color-primary, 0.08);

      .file-picker__name {
        color: $color-primary;
      }
    }

    &--disabled {
      cursor: not-allowed;
      opacity: 0.5;
    }
  }

  &__checkbox {
    flex-shrink: 0;
  }

  &__icon {
    flex-shrink: 0;
    font-size: 18px;

    &--dir {
      color: $color-warning;
    }

    &--file {
      color: $color-info;
    }
  }

  &__name {
    flex: 1;
    @include text-ellipsis;
    font-size: $font-size-base;
    color: $color-text-primary;
  }

  &__size {
    flex-shrink: 0;
    font-size: $font-size-xs;
    color: $color-text-secondary;
  }

  &__footer {
    @include flex-between;
    width: 100%;
  }

  &__selected-info {
    font-size: $font-size-sm;
    color: $color-text-secondary;
  }
}
</style>
