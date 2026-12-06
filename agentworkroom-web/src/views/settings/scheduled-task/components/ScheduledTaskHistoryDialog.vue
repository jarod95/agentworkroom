<template>
  <BaseDialog
    :visible="visible"
    title="执行历史"
    width="900px"
    @update:visible="$emit('update:visible', $event)"
  >
    <template #header>
      <div class="scheduled-task-history__header">
        <span>执行历史</span>
        <el-button
          type="danger"
          size="small"
          :disabled="historyList.length === 0"
          @click="handleClear"
        >
          清除历史
        </el-button>
      </div>
    </template>
    <el-table
      v-loading="loading"
      :data="historyList"
      border
      stripe
      max-height="600"
    >
      <el-table-column prop="status" label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">
            {{ statusName(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="startedAt" label="开始时间" min-width="150" />
      <el-table-column prop="finishedAt" label="结束时间" min-width="150">
        <template #default="{ row }">
          {{ row.finishedAt || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="errorMsg" label="错误信息" min-width="260" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.errorMsg || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right" align="center">
        <template #default="{ row }">
          <el-button
            v-if="row.workChatId"
            link
            type="primary"
            @click="handleOpenChat(row)"
          >
            进入对话
          </el-button>
          <span v-else class="scheduled-task-history__empty">-</span>
        </template>
      </el-table-column>
      <template #empty>
        <el-empty description="暂无执行历史" :image-size="80" />
      </template>
    </el-table>
  </BaseDialog>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getScheduledTaskHistory,
  clearScheduledTaskHistory,
} from '@/api/modules/business/scheduled-task'
import type { ScheduledTaskHistoryRecord } from '@/api/modules/business/scheduled-task'
import BaseDialog from '@/components/BaseDialog/index.vue'

const props = defineProps<{
  visible: boolean
  taskId?: number
}>()

const emit = defineEmits<{
  'update:visible': [val: boolean]
}>()

const router = useRouter()

const loading = ref(false)
const historyList = ref<ScheduledTaskHistoryRecord[]>([])

const statusName = (status: string): string => {
  const map: Record<string, string> = {
    RUNNING: '执行中',
    SUCCESS: '成功',
    FAILED: '失败',
  }
  return map[status] || status
}

const statusType = (status: string): 'primary' | 'success' | 'danger' | 'info' => {
  const map: Record<string, 'primary' | 'success' | 'danger' | 'info'> = {
    RUNNING: 'primary',
    SUCCESS: 'success',
    FAILED: 'danger',
  }
  return map[status] || 'info'
}

const fetchHistory = async () => {
  if (!props.taskId) return
  loading.value = true
  try {
    const res: any = await getScheduledTaskHistory(props.taskId)
    historyList.value = res.data ?? res ?? []
  } finally {
    loading.value = false
  }
}

/** 清除当前定时任务的执行历史 */
const handleClear = () => {
  if (!props.taskId) return
  ElMessageBox.confirm('确定清除该定时任务的所有执行历史吗？清除后不可恢复。', '提示', {
    type: 'warning',
  })
    .then(async () => {
      await clearScheduledTaskHistory(props.taskId!)
      ElMessage.success('已清除执行历史')
      historyList.value = []
    })
    .catch(() => {})
}

/** 点击进入对话模式继续（复用工作聊天页面） */
const handleOpenChat = (row: ScheduledTaskHistoryRecord) => {
  emit('update:visible', false)
  router.push(`/work-chat/${row.workChatId}`)
}

watch(
  () => props.visible,
  (val) => {
    if (val) {
      fetchHistory()
    } else {
      historyList.value = []
    }
  }
)
</script>

<style lang="scss" scoped>
.scheduled-task-history {
  &__header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    width: 100%;
  }

  &__empty {
    color: $color-text-placeholder;
  }
}
</style>
