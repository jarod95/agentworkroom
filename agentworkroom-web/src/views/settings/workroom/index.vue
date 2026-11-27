<template>
  <div class="workroom-settings">
    <div class="workroom-settings__header">
      <h3 class="workroom-settings__title">
        <el-icon><OfficeBuilding /></el-icon>
        <span>工作室管理</span>
      </h3>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        <span>新增工作室</span>
      </el-button>
    </div>

    <el-table
      v-loading="loading"
      :data="workroomList"
      border
      stripe
      class="workroom-settings__table"
    >
      <el-table-column prop="name" label="名称" min-width="120" />
      <el-table-column label="工作空间" min-width="120">
        <template #default="{ row }">
          <el-tag size="small">{{ getWorkspaceName(row.workspaceId) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="enablePlan" label="启用计划模式" min-width="120">
          <template #default="{ row }">
            <el-tag :type="row.enablePlan ? 'success' : 'info'" size="small">
              {{ row.enablePlan ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
      <el-table-column prop="permissionRule" label="权限规则" min-width="120">
          <template #default="{ row }">
            <el-tag :type="row.permissionRule === 'ALLOW' ? 'success' : (row.permissionRule === 'DENY'?'danger':'info')" size="small">
              {{ permissionRuleName[row.permissionRule] }}
            </el-tag>
          </template>
        </el-table-column>
      <el-table-column label="负责人" min-width="120">
        <template #default="{ row }">
          {{ getEmployeeName(row.managerId) }}
        </template>
      </el-table-column>
      <el-table-column prop="filePath" label="文件目录" min-width="160" show-overflow-tooltip />
      <el-table-column prop="descript" label="介绍" min-width="160" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.descript || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="员工" min-width="140" show-overflow-tooltip>
        <template #default="{ row }">
          {{ getNames(row.employes) }}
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
        <el-empty description="暂无工作室，点击「新增工作室」添加" :image-size="80" />
      </template>
    </el-table>

    <!-- 新增/修改弹窗 -->
    <WorkroomForm
      :visible="dialogVisible"
      :data="dialogData"
      @update:visible="handleDialogClose"
      @success="fetchWorkroomList"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { OfficeBuilding, Plus } from '@element-plus/icons-vue'
import { getWorkroomList, deleteWorkroom } from '@/api/modules/business/workroom'
import type { WorkroomRecord } from '@/api/modules/business/workroom'
import { getWorkspaceList } from '@/api/modules/business/workspace'
import type { WorkspaceRecord } from '@/api/modules/business/workspace'
import { getEmployeeList } from '@/api/modules/business/employee'
import type { EmployeeRecord } from '@/api/modules/business/employee'
import WorkroomForm from './components/WorkroomForm.vue'

// ─── 列表 ───
const loading = ref(false)
const workroomList = ref<WorkroomRecord[]>([])
const permissionRuleName = ref<any>({
  "default":"默认",
  "accept_edits":"允许编辑",
  "explore":"浏览模式",
  "bypass":"绕过校验",
  "dont_ask":"禁止询问"
})


const fetchWorkroomList = async () => {
  loading.value = true
  try {
    const res: any = await getWorkroomList()
    workroomList.value = res.data ?? res ?? []
  } finally {
    loading.value = false
  }
}

// ─── 工作区名称映射 ───
const workspaceList = ref<WorkspaceRecord[]>([])
const workspaceNameMap = computed<Record<number, string>>(() => {
  const map: Record<number, string> = {}
  workspaceList.value.forEach((ws) => {
    map[ws.id] = ws.name
  })
  return map
})

const getWorkspaceName = (id: number): string => {
  return workspaceNameMap.value[id] || String(id)
}

// ─── 员工名称映射 ───
const employeeList = ref<EmployeeRecord[]>([])
const employeeNameMap = computed<Record<number, string>>(() => {
  const map: Record<number, string> = {}
  employeeList.value.forEach((emp) => {
    map[emp.id] = emp.name
  })
  return map
})

const getEmployeeName = (id: number): string => {
  return employeeNameMap.value[id] || String(id)
}

const getNames = (list?: { name: string }[]): string => {
  if (!list || list.length === 0) return '-'
  return list.map((item) => item.name).join('、')
}

const fetchWorkspaceList = async () => {
  try {
    const res: any = await getWorkspaceList()
    workspaceList.value = res.data ?? res ?? []
  } catch {
    workspaceList.value = []
  }
}

const fetchEmployeeList = async () => {
  try {
    const res: any = await getEmployeeList()
    employeeList.value = res.data ?? res ?? []
  } catch {
    employeeList.value = []
  }
}

// ─── 弹窗 ───
const dialogVisible = ref(false)
const dialogData = ref<WorkroomRecord | undefined>(undefined)

const handleAdd = () => {
  dialogData.value = undefined
  dialogVisible.value = true
}

const handleEdit = (row: WorkroomRecord) => {
  dialogData.value = row
  dialogVisible.value = true
}

const handleDialogClose = () => {
  dialogVisible.value = false
  dialogData.value = undefined
}

// ─── 删除 ───
const handleDelete = (row: WorkroomRecord) => {
  ElMessageBox.confirm(`确定删除工作室「${row.name}」吗？`, '提示', {
    type: 'warning',
  }).then(async () => {
    await deleteWorkroom(row.id)
    ElMessage.success('删除成功')
    fetchWorkroomList()
  }).catch(() => {})
}

// ─── 初始化 ───
onMounted(() => {
  fetchWorkroomList()
  fetchWorkspaceList()
  fetchEmployeeList()
})
</script>

<style lang="scss" scoped>
.workroom-settings {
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
