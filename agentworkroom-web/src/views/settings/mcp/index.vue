<template>
  <div class="mcp-settings">
    <div class="mcp-settings__header">
      <h3 class="mcp-settings__title">
        <el-icon><Connection /></el-icon>
        <span>MCP 管理</span>
      </h3>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        <span>新增MCP</span>
      </el-button>
    </div>

    <el-table
      v-loading="loading"
      :data="mcpList"
      border
      stripe
      class="mcp-settings__table"
    >
      <el-table-column prop="name" label="名称" min-width="120" />
      <el-table-column prop="transport" label="传输协议" width="110" align="center">
        <template #default="{ row }">
          <el-tag
            :type="transportTagType(row.transport)"
            size="small"
          >
            {{ transportLabel(row.transport) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="地址/命令" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          <span v-if="row.transport === 'stdio'">
            {{ row.command }}<template v-if="row.args"> {{ row.args }}</template>
          </span>
          <span v-else>{{ row.url || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="toolsEnabled" label="Tools" width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="row.toolsEnabled ? 'success' : 'info'" size="small">
            {{ row.toolsEnabled ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="timeout" label="超时(s)" width="90" align="center">
        <template #default="{ row }">
          {{ row.timeout ?? '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="initializationTimeout" label="连接超时(s)" width="120" align="center">
        <template #default="{ row }">
          {{ row.initializationTimeout ?? '-' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">修改</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
      <template #empty>
        <el-empty description="暂无MCP，点击「新增MCP」添加" :image-size="80" />
      </template>
    </el-table>

    <!-- 新增/修改弹窗 -->
    <McpForm
      :visible="dialogVisible"
      :data="dialogData"
      @update:visible="handleDialogClose"
      @success="fetchMcpList"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Connection, Plus } from '@element-plus/icons-vue'
import { getMcpList, deleteMcp } from '@/api/modules/business/mcp'
import type { McpRecord, McpTransport } from '@/api/modules/business/mcp'
import McpForm from './components/McpForm.vue'

// ─── 列表 ───
const loading = ref(false)
const mcpList = ref<McpRecord[]>([])

const fetchMcpList = async () => {
  loading.value = true
  try {
    const res: any = await getMcpList()
    mcpList.value = res.data ?? res ?? []
  } finally {
    loading.value = false
  }
}

// ─── 传输协议展示 ───
const transportLabel = (t: McpTransport): string => {
  const map: Record<McpTransport, string> = {
    stdio: 'stdio',
    sse: 'SSE',
    http: 'HTTP',
  }
  return map[t] ?? t
}

const transportTagType = (t: McpTransport): string => {
  const map: Record<McpTransport, string> = {
    stdio: 'warning',
    sse: 'success',
    http: 'primary',
  }
  return map[t] ?? 'info'
}

// ─── 弹窗 ───
const dialogVisible = ref(false)
const dialogData = ref<McpRecord | undefined>(undefined)

const handleAdd = () => {
  dialogData.value = undefined
  dialogVisible.value = true
}

const handleEdit = (row: McpRecord) => {
  dialogData.value = row
  dialogVisible.value = true
}

const handleDialogClose = () => {
  dialogVisible.value = false
  dialogData.value = undefined
}

// ─── 删除 ───
const handleDelete = (row: McpRecord) => {
  ElMessageBox.confirm(`确定删除MCP「${row.name}」吗？`, '提示', {
    type: 'warning',
  }).then(async () => {
    await deleteMcp(row.id)
    ElMessage.success('删除成功')
    fetchMcpList()
  }).catch(() => {})
}

// ─── 初始化 ───
onMounted(() => {
  fetchMcpList()
})
</script>

<style lang="scss" scoped>
.mcp-settings {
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
