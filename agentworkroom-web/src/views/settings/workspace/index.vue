<template>
  <div class="workspace-settings">
    <div class="workspace-settings__header">
      <h3 class="workspace-settings__title">
        <el-icon><Folder /></el-icon>
        <span>工作空间管理</span>
      </h3>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        <span>新增工作空间</span>
      </el-button>
    </div>

    <el-table
      v-loading="loading"
      :data="workspaceList"
      border
      stripe
      class="workspace-settings__table"
    >
      <el-table-column prop="name" label="名称" min-width="100" />
      <el-table-column prop="location" label="目录" min-width="160" show-overflow-tooltip />
      <el-table-column prop="descript" label="介绍" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.descript || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="MCP" min-width="120" show-overflow-tooltip>
        <template #default="{ row }">
          {{ getNames(row.mcps) }}
        </template>
      </el-table-column>
      <el-table-column label="技能" min-width="120" show-overflow-tooltip>
        <template #default="{ row }">
          {{ getNames(row.skills) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">修改</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
      <template #empty>
        <el-empty description="暂无工作空间，点击「新增工作空间」添加" :image-size="80" />
      </template>
    </el-table>

    <!-- 新增/修改弹窗 -->
    <WorkspaceForm
      :visible="dialogVisible"
      :data="dialogData"
      @update:visible="handleDialogClose"
      @success="fetchWorkspaceList"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Folder, Plus } from '@element-plus/icons-vue'
import { getWorkspaceList, deleteWorkspace } from '@/api/modules/business/workspace'
import type { WorkspaceRecord } from '@/api/modules/business/workspace'
import WorkspaceForm from './components/WorkspaceForm.vue'

// ─── 列表 ───
const loading = ref(false)
const workspaceList = ref<WorkspaceRecord[]>([])

const fetchWorkspaceList = async () => {
  loading.value = true
  try {
    const res: any = await getWorkspaceList()
    workspaceList.value = res.data ?? res ?? []
  } finally {
    loading.value = false
  }
}

const getNames = (list?: { name: string }[]): string => {
  if (!list || list.length === 0) return '-'
  return list.map((item) => item.name).join('、')
}

// ─── 弹窗 ───
const dialogVisible = ref(false)
const dialogData = ref<WorkspaceRecord | undefined>(undefined)

const handleAdd = () => {
  dialogData.value = undefined
  dialogVisible.value = true
}

const handleEdit = (row: WorkspaceRecord) => {
  dialogData.value = row
  dialogVisible.value = true
}

const handleDialogClose = () => {
  dialogVisible.value = false
  dialogData.value = undefined
}

// ─── 删除 ───
const handleDelete = (row: WorkspaceRecord) => {
  ElMessageBox.confirm(`确定删除工作空间「${row.name}」吗？`, '提示', {
    type: 'warning',
  }).then(async () => {
    await deleteWorkspace(row.id)
    ElMessage.success('删除成功')
    fetchWorkspaceList()
  }).catch(() => {})
}

// ─── 初始化 ───
onMounted(() => {
  fetchWorkspaceList()
})
</script>

<style lang="scss" scoped>
.workspace-settings {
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
}
</style>
