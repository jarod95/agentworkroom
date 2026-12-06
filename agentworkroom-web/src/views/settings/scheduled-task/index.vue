<template>
  <div class="scheduled-task-settings">
    <div class="scheduled-task-settings__header">
      <h3 class="scheduled-task-settings__title">
        <el-icon><Timer /></el-icon>
        <span>定时任务</span>
      </h3>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        <span>新增定时任务</span>
      </el-button>
    </div>

    <el-table
      v-loading="loading"
      :data="taskList"
      border
      stripe
      class="scheduled-task-settings__table"
    >
      <el-table-column prop="name" label="名称" min-width="120" show-overflow-tooltip />
      <el-table-column label="项目" min-width="120">
        <template #default="{ row }">
          <el-tag size="small">{{ getWorkroomName(row.workroomId) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="时间设定" min-width="160">
        <template #default="{ row }">
          <el-tag size="small" type="warning">{{ timeTypeName[row.timeType] }}</el-tag>
          <span class="scheduled-task-settings__time-config">{{ row.timeConfig }}</span>
        </template>
      </el-table-column>
      <el-table-column label="启用" min-width="90" align="center">
        <template #default="{ row }">
          <el-switch
            :model-value="row.enabled"
            inline-prompt
            active-text="是"
            inactive-text="否"
            @change="(val: any) => handleToggle(row, val)"
          />
        </template>
      </el-table-column>
      <el-table-column prop="taskContent" label="任务内容" min-width="180" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.taskContent || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="lastExecAt" label="上次执行" min-width="170">
        <template #default="{ row }">
          {{ row.lastExecAt || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right" align="center">
        <template #default="{ row }">
          <el-button link type="info" @click="handleHistory(row)">历史</el-button>
          <el-button link type="success" @click="handleRunNow(row)">立即执行</el-button>
          <el-button link type="primary" @click="handleEdit(row)">修改</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
      <template #empty>
        <el-empty description="暂无定时任务，点击「新增定时任务」添加" :image-size="80" />
      </template>
    </el-table>

    <!-- 新增/修改弹窗 -->
    <ScheduledTaskForm
      :visible="dialogVisible"
      :data="dialogData"
      @update:visible="handleDialogClose"
      @success="fetchTaskList"
    />

    <!-- 执行历史弹窗 -->
    <ScheduledTaskHistoryDialog
      :visible="historyDialogVisible"
      :task-id="historyTaskId"
      @update:visible="historyDialogVisible = false"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Timer, Plus } from '@element-plus/icons-vue'
import {
  getScheduledTaskList,
  deleteScheduledTask,
  toggleScheduledTask,
  runScheduledTaskNow,
} from '@/api/modules/business/scheduled-task'
import type { ScheduledTaskRecord } from '@/api/modules/business/scheduled-task'
import { getWorkroomList } from '@/api/modules/business/workroom'
import type { WorkroomRecord } from '@/api/modules/business/workroom'
import ScheduledTaskForm from './components/ScheduledTaskForm.vue'
import ScheduledTaskHistoryDialog from './components/ScheduledTaskHistoryDialog.vue'

// ─── 列表 ───
const loading = ref(false)
const taskList = ref<ScheduledTaskRecord[]>([])

const timeTypeName = ref<Record<string, string>>({
  CRON: 'Cron',
  INTERVAL: '固定间隔',
  ONE_TIME: '一次性',
})

const fetchTaskList = async () => {
  loading.value = true
  try {
    const res: any = await getScheduledTaskList()
    taskList.value = res.data ?? res ?? []
  } finally {
    loading.value = false
  }
}

// ─── 工作室名称映射 ───
const workroomList = ref<WorkroomRecord[]>([])
const workroomNameMap = computed<Record<number, string>>(() => {
  const map: Record<number, string> = {}
  workroomList.value.forEach((wr) => {
    map[wr.id] = wr.name
  })
  return map
})

const getWorkroomName = (id: number): string => {
  return workroomNameMap.value[id] || String(id)
}

const fetchWorkroomList = async () => {
  try {
    const res: any = await getWorkroomList()
    workroomList.value = res.data ?? res ?? []
  } catch {
    workroomList.value = []
  }
}

// ─── 弹窗 ───
const dialogVisible = ref(false)
const dialogData = ref<ScheduledTaskRecord | undefined>(undefined)

const handleAdd = () => {
  dialogData.value = undefined
  dialogVisible.value = true
}

const handleEdit = (row: ScheduledTaskRecord) => {
  dialogData.value = row
  dialogVisible.value = true
}

const handleDialogClose = () => {
  dialogVisible.value = false
  dialogData.value = undefined
}

// ─── 启用/停用 ───
const handleToggle = async (row: ScheduledTaskRecord, enabled: boolean) => {
  try {
    await toggleScheduledTask(row.id, enabled)
    ElMessage.success(enabled ? '已启用' : '已停用')
    fetchTaskList()
  } catch {
    // 错误提示由请求拦截器处理
  }
}

// ─── 立即执行 ───
const handleRunNow = async (row: ScheduledTaskRecord) => {
  await ElMessageBox.confirm(`确定立即执行定时任务「${row.name}」吗？`, '提示', {
    type: 'info',
  }).then(async () => {
    await runScheduledTaskNow(row.id)
    ElMessage.success('已触发执行，可在执行历史中查看')
  }).catch(() => {})
}

// ─── 执行历史 ───
const historyDialogVisible = ref(false)
const historyTaskId = ref<number | undefined>(undefined)

const handleHistory = (row: ScheduledTaskRecord) => {
  historyTaskId.value = row.id
  historyDialogVisible.value = true
}

// ─── 删除 ───
const handleDelete = (row: ScheduledTaskRecord) => {
  ElMessageBox.confirm(`确定删除定时任务「${row.name}」吗？删除后不可恢复。`, '提示', {
    type: 'warning',
  }).then(async () => {
    await deleteScheduledTask(row.id)
    ElMessage.success('删除成功')
    fetchTaskList()
  }).catch(() => {})
}

// ─── 初始化 ───
onMounted(() => {
  fetchTaskList()
  fetchWorkroomList()
})
</script>

<style lang="scss" scoped>
.scheduled-task-settings {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: $color-bg-container;
  border-radius: $border-radius-lg;
  box-shadow: $shadow-sm;
  padding: $spacing-lg;

  &__header {
    @include flex-between;
    margin-bottom: $spacing-md;
  }

  &__title {
    display: flex;
    align-items: center;
    gap: $spacing-sm;
    font-size: $font-size-md;
    font-weight: 600;
    color: $color-text-primary;
  }

  &__table {
    width: 100%;
  }

  &__time-config {
    margin-left: $spacing-sm;
    font-size: $font-size-xs;
    color: $color-text-secondary;
  }
}
</style>
