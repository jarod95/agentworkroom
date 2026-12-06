<template>
  <div class="knowledge-settings">
    <div class="knowledge-settings__header">
      <h3 class="knowledge-settings__title">
        <el-icon><Reading /></el-icon>
        <span>知识库管理</span>
      </h3>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        <span>新增知识库</span>
      </el-button>
    </div>

    <el-table
      v-loading="loading"
      :data="knowledgeList"
      border
      stripe
      class="knowledge-settings__table"
    >
      <el-table-column prop="name" label="名称" min-width="120" />
      <el-table-column prop="filePath" label="文件目录" min-width="240" show-overflow-tooltip />
      <el-table-column prop="descript" label="介绍" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.descript || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">修改</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
      <template #empty>
        <el-empty description="暂无知识库，点击「新增知识库」添加" :image-size="80" />
      </template>
    </el-table>

    <!-- 新增/修改弹窗 -->
    <KnowledgeForm
      :visible="dialogVisible"
      :data="dialogData"
      @update:visible="handleDialogClose"
      @success="fetchKnowledgeList"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Reading, Plus } from '@element-plus/icons-vue'
import { getKnowledgeList, deleteKnowledge } from '@/api/modules/business/knowledge'
import type { KnowledgeRecord } from '@/api/modules/business/knowledge'
import KnowledgeForm from './components/KnowledgeForm.vue'

// ─── 列表 ───
const loading = ref(false)
const knowledgeList = ref<KnowledgeRecord[]>([])

const fetchKnowledgeList = async () => {
  loading.value = true
  try {
    const res: any = await getKnowledgeList()
    knowledgeList.value = res.data ?? res ?? []
  } finally {
    loading.value = false
  }
}

// ─── 弹窗 ───
const dialogVisible = ref(false)
const dialogData = ref<KnowledgeRecord | undefined>(undefined)

const handleAdd = () => {
  dialogData.value = undefined
  dialogVisible.value = true
}

const handleEdit = (row: KnowledgeRecord) => {
  dialogData.value = row
  dialogVisible.value = true
}

const handleDialogClose = () => {
  dialogVisible.value = false
  dialogData.value = undefined
}

// ─── 删除 ───
const handleDelete = (row: KnowledgeRecord) => {
  ElMessageBox.confirm(`确定删除知识库「${row.name}」吗？`, '提示', {
    type: 'warning',
  }).then(async () => {
    await deleteKnowledge(row.id)
    ElMessage.success('删除成功')
    fetchKnowledgeList()
  }).catch(() => {})
}

// ─── 初始化 ───
onMounted(() => {
  fetchKnowledgeList()
})
</script>

<style lang="scss" scoped>
.knowledge-settings {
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