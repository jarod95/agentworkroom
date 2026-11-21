<template>
  <div class="skill-settings">
    <div class="skill-settings__header">
      <h3 class="skill-settings__title">
        <el-icon><MagicStick /></el-icon>
        <span>技能管理</span>
      </h3>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        <span>新增技能</span>
      </el-button>
    </div>

    <el-table
      v-loading="loading"
      :data="skillList"
      border
      stripe
      class="skill-settings__table"
    >
      <el-table-column prop="name" label="名称" min-width="100" />
      <el-table-column prop="type" label="类型" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.type === 'file' ? 'success' : 'warning'" size="small">
            {{ row.type === 'file' ? '文件系统' : 'GIT仓库' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="location" label="地址" min-width="200" show-overflow-tooltip />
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
        <el-empty description="暂无技能，点击「新增技能」添加" :image-size="80" />
      </template>
    </el-table>

    <!-- 新增/修改弹窗 -->
    <SkillForm
      :visible="dialogVisible"
      :data="dialogData"
      @update:visible="handleDialogClose"
      @success="fetchSkillList"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { MagicStick, Plus } from '@element-plus/icons-vue'
import { getSkillList, deleteSkill } from '@/api/modules/business/skill'
import type { SkillRecord } from '@/api/modules/business/skill'
import SkillForm from './components/SkillForm.vue'

// ─── 列表 ───
const loading = ref(false)
const skillList = ref<SkillRecord[]>([])

const fetchSkillList = async () => {
  loading.value = true
  try {
    const res: any = await getSkillList()
    skillList.value = res.data ?? res ?? []
  } finally {
    loading.value = false
  }
}

// ─── 弹窗 ───
const dialogVisible = ref(false)
const dialogData = ref<SkillRecord | undefined>(undefined)

const handleAdd = () => {
  dialogData.value = undefined
  dialogVisible.value = true
}

const handleEdit = (row: SkillRecord) => {
  dialogData.value = row
  dialogVisible.value = true
}

const handleDialogClose = () => {
  dialogVisible.value = false
  dialogData.value = undefined
}

// ─── 删除 ───
const handleDelete = (row: SkillRecord) => {
  ElMessageBox.confirm(`确定删除技能「${row.name}」吗？`, '提示', {
    type: 'warning',
  }).then(async () => {
    await deleteSkill(row.id)
    ElMessage.success('删除成功')
    fetchSkillList()
  }).catch(() => {})
}

// ─── 初始化 ───
onMounted(() => {
  fetchSkillList()
})
</script>

<style lang="scss" scoped>
.skill-settings {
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
