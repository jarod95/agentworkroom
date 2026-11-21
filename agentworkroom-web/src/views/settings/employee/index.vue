<template>
  <div class="employee-settings">
    <div class="employee-settings__header">
      <h3 class="employee-settings__title">
        <el-icon><User /></el-icon>
        <span>员工管理</span>
      </h3>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        <span>新增员工</span>
      </el-button>
    </div>

    <el-table
      v-loading="loading"
      :data="employeeList"
      border
      stripe
      class="employee-settings__table"
    >
      <el-table-column prop="name" label="名称" min-width="100" />
      <el-table-column prop="position" label="职务" min-width="80" />
      <el-table-column prop="descript" label="简介" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.descript || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="llmModelId" label="模型" width="160" align="center">
        <template #default="{ row }">
          <el-tag size="small">{{ getModelName(row.llmModelId) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">修改</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
      <template #empty>
        <el-empty description="暂无员工，点击「新增员工」添加" :image-size="80" />
      </template>
    </el-table>

    <!-- 新增/修改弹窗 -->
    <EmployeeForm
      :visible="dialogVisible"
      :data="dialogData"
      @update:visible="handleDialogClose"
      @success="fetchEmployeeList"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Plus } from '@element-plus/icons-vue'
import { getEmployeeList, deleteEmployee } from '@/api/modules/business/employee'
import type { EmployeeRecord } from '@/api/modules/business/employee'
import { getLlmModelList } from '@/api/modules/business/llm'
import type { LlmModelRecord } from '@/api/modules/business/llm'
import EmployeeForm from './components/EmployeeForm.vue'

// ─── 列表 ───
const loading = ref(false)
const employeeList = ref<EmployeeRecord[]>([])

const fetchEmployeeList = async () => {
  loading.value = true
  try {
    const res: any = await getEmployeeList()
    employeeList.value = res.data ?? res ?? []
  } finally {
    loading.value = false
  }
}

// ─── 模型名称映射 ───
const llmModelMap = ref<Map<number, string>>(new Map())

const fetchLlmModelMap = async () => {
  try {
    const res: any = await getLlmModelList()
    const list: LlmModelRecord[] = res.data ?? res ?? []
    const map = new Map<number, string>()
    list.forEach((item) => {
      map.set(item.id, item.modelId)
    })
    llmModelMap.value = map
  } catch {
    llmModelMap.value = new Map()
  }
}

const getModelName = (llmModelId: number): string => {
  return llmModelMap.value.get(llmModelId) ?? `模型#${llmModelId}`
}

// ─── 弹窗 ───
const dialogVisible = ref(false)
const dialogData = ref<EmployeeRecord | undefined>(undefined)

const handleAdd = () => {
  dialogData.value = undefined
  dialogVisible.value = true
}

const handleEdit = (row: EmployeeRecord) => {
  dialogData.value = row
  dialogVisible.value = true
}

const handleDialogClose = () => {
  dialogVisible.value = false
  dialogData.value = undefined
}

// ─── 删除 ───
const handleDelete = (row: EmployeeRecord) => {
  ElMessageBox.confirm(`确定删除员工「${row.name}」吗？`, '提示', {
    type: 'warning',
  }).then(async () => {
    await deleteEmployee(row.id)
    ElMessage.success('删除成功')
    fetchEmployeeList()
  }).catch(() => {})
}

// ─── 初始化 ───
onMounted(() => {
  fetchEmployeeList()
  fetchLlmModelMap()
})
</script>

<style lang="scss" scoped>
.employee-settings {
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
