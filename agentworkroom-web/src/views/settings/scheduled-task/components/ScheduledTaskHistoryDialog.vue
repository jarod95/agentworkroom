<template>
  <BaseDialog
    :visible="visible"
    title="执行历史"
    width="900px"
    @update:visible="$emit('update:visible', $event)"
  >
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
import { getScheduledTaskHistory } from '@/api/modules/business/scheduled-task'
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
  &__empty {
    color: $color-text-placeholder;
  }
}
</style>
