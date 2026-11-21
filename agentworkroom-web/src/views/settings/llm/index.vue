<template>
  <div class="llm-settings">
    <!-- 左侧：供应商列表 -->
    <div class="llm-settings__providers">
      <div class="llm-settings__providers-header">
        <span class="llm-settings__providers-title">模型供应商</span>
      </div>
      <div class="llm-settings__providers-list" v-loading="providerLoading">
        <div
          v-for="item in providerList"
          :key="item.id"
          class="llm-settings__provider-item"
          :class="{ 'llm-settings__provider-item--active': activeProviderId === item.id }"
          @click="handleSelectProvider(item)"
        >
          <div class="llm-settings__provider-name">{{ item.name }}</div>
          <div class="llm-settings__provider-provider">{{ item.provider }}</div>
        </div>
        <el-empty v-if="!providerLoading && providerList.length === 0" description="暂无供应商" :image-size="60" />
      </div>
    </div>

    <!-- 右侧：供应商详情 + 模型列表 -->
    <div class="llm-settings__detail" v-if="activeProvider">
      <!-- 上部：供应商属性 -->
      <div class="llm-settings__info">
        <div class="llm-settings__info-header">
          <h3 class="llm-settings__info-title">
            <el-icon><Cpu /></el-icon>
            <span>{{ activeProvider.name }}</span>
          </h3>
          <el-button type="primary" :loading="saveLoading" @click="handleSave">
            <el-icon><Check /></el-icon>
            <span>保存</span>
          </el-button>
        </div>

        <el-form :model="llmForm" label-width="140px" class="llm-settings__info-form">
          <el-form-item label="Base URL">
            <el-input
              v-model="llmForm.baseUrl"
              placeholder="请输入 API Base URL，如 https://api.openai.com/v1"
              clearable
            />
          </el-form-item>
          <el-form-item label="API Key">
            <el-input
              v-model="llmForm.apiKey"
              type="password"
              show-password
              placeholder="请输入 API Key"
              clearable
            />
          </el-form-item>
          <el-form-item label="超时时间（秒）">
            <el-input-number
              v-model="llmForm.timeoutSeconds"
              :min="1"
              :max="600"
              :step="10"
              placeholder="默认 60 秒"
            />
          </el-form-item>
        </el-form>
      </div>

      <!-- 下部：模型列表 -->
      <div class="llm-settings__models">
        <div class="llm-settings__models-header">
          <h3 class="llm-settings__models-title">
            <el-icon><List /></el-icon>
            <span>模型列表</span>
          </h3>
          <el-button type="primary" @click="handleAddModel">
            <el-icon><Plus /></el-icon>
            <span>新增模型</span>
          </el-button>
        </div>

        <el-table
          v-loading="modelLoading"
          :data="modelList"
          border
          stripe
          class="llm-settings__models-table"
        >
          <el-table-column prop="modelId" label="模型ID" min-width="160" />
          <el-table-column prop="defaultTemperature" label="温度" width="80" align="center">
            <template #default="{ row }">
              {{ formatNumber(row.defaultTemperature) }}
            </template>
          </el-table-column>
          <el-table-column prop="defaultTopP" label="Top-P" width="80" align="center">
            <template #default="{ row }">
              {{ formatNumber(row.defaultTopP) }}
            </template>
          </el-table-column>
          <!-- el-table-column prop="contextWindow" label="上下文窗口" width="120" align="center">
            <template #default="{ row }">
              {{ formatNumber(row.contextWindow) }}
            </template>
          </el-table-column>
          <el-table-column prop="maxOutputTokens" label="最大输出" width="110" align="center">
            <template #default="{ row }">
              {{ formatNumber(row.maxOutputTokens) }}
            </template>
          </el-table-column -->
          <el-table-column label="能力" min-width="200">
            <template #default="{ row }">
              <div class="llm-settings__tags">
                <el-tag v-if="row.visionSupported" size="small" type="success">视觉</el-tag>
                <el-tag v-if="row.thinkingSupported" size="small" type="warning">思考</el-tag>
                <el-tag v-if="row.streamSupported" size="small">流式</el-tag>
                <el-tag v-if="row.functionCallingSupported" size="small" type="info">函数调用</el-tag>
                <el-tag v-if="row.embeddingSupported" size="small" type="danger">嵌入</el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="140" fixed="right" align="center">
            <template #default="{ row }">
              <el-button link type="primary" @click="handleEditModel(row)">修改</el-button>
              <el-button link type="danger" @click="handleDeleteModel(row)">删除</el-button>
            </template>
          </el-table-column>
          <template #empty>
            <el-empty description="暂无模型，点击「新增模型」添加" :image-size="80" />
          </template>
        </el-table>
      </div>
    </div>

    <!-- 右侧空状态 -->
    <div v-else class="llm-settings__empty">
      <el-empty description="请从左侧选择一个模型供应商" :image-size="120" />
    </div>

    <!-- 模型新增/修改弹窗 -->
    <LlmModelForm
      :visible="modelDialogVisible"
      :data="modelDialogData"
      :llm-id="activeProviderId"
      @update:visible="handleDialogClose"
      @success="fetchModelList"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Cpu, Check, List, Plus } from '@element-plus/icons-vue'
import {
  getLlmList,
  updateLlm,
  getLlmModelListByLlmId,
  deleteLlmModel,
} from '@/api/modules/business/llm'
import type { LlmRecord, LlmModelRecord } from '@/api/modules/business/llm'
import LlmModelForm from './components/LlmModelForm.vue'

// ─── 供应商列表 ───
const providerLoading = ref(false)
const providerList = ref<LlmRecord[]>([])
const activeProviderId = ref<number>(0)

const activeProvider = computed(() => {
  return providerList.value.find((p) => p.id === activeProviderId.value) ?? null
})

const fetchProviderList = async () => {
  providerLoading.value = true
  try {
    const res: any = await getLlmList()
    const list: LlmRecord[] = res.data ?? res ?? []
    providerList.value = list
    // 默认选中第一个
    if (list.length > 0) {
      handleSelectProvider(list[0])
    }
  } finally {
    providerLoading.value = false
  }
}

const handleSelectProvider = (item: LlmRecord) => {
  activeProviderId.value = item.id
  llmForm.baseUrl = item.baseUrl ?? ''
  llmForm.apiKey = item.apiKey ?? ''
  llmForm.timeoutSeconds = item.timeoutSeconds ?? 60
  fetchModelList()
}

// ─── 供应商属性 ───
const saveLoading = ref(false)
const llmForm = reactive({
  baseUrl: '',
  apiKey: '',
  timeoutSeconds: 60,
})

const handleSave = async () => {
  if (!activeProviderId.value) return
  saveLoading.value = true
  try {
    await updateLlm({
      id: activeProviderId.value,
      baseUrl: llmForm.baseUrl,
      apiKey: llmForm.apiKey,
      timeoutSeconds: llmForm.timeoutSeconds,
    })
    ElMessage.success('保存成功')
    // 更新本地列表
    const provider = providerList.value.find((p) => p.id === activeProviderId.value)
    if (provider) {
      provider.baseUrl = llmForm.baseUrl
      provider.apiKey = llmForm.apiKey
      provider.timeoutSeconds = llmForm.timeoutSeconds
    }
  } finally {
    saveLoading.value = false
  }
}

// ─── 模型列表 ───
const modelLoading = ref(false)
const modelList = ref<LlmModelRecord[]>([])

const fetchModelList = async () => {
  if (!activeProviderId.value) return
  modelLoading.value = true
  try {
    const res: any = await getLlmModelListByLlmId(activeProviderId.value)
    modelList.value = res.data ?? res ?? []
  } finally {
    modelLoading.value = false
  }
}

// ─── 工具方法 ───
const formatNumber = (val: number | null | undefined): string => {
  if (val == null) return '-'
  return val.toLocaleString()
}

// ─── 模型弹窗 ───
const modelDialogVisible = ref(false)
const modelDialogData = ref<LlmModelRecord | undefined>(undefined)

const handleAddModel = () => {
  modelDialogData.value = undefined
  modelDialogVisible.value = true
}

const handleEditModel = (row: any) => {
  modelDialogData.value = row as LlmModelRecord
  modelDialogVisible.value = true
}

const handleDialogClose = () => {
  modelDialogVisible.value = false
  modelDialogData.value = undefined
}

const handleDeleteModel = (row: any) => {
  const model = row as LlmModelRecord
  ElMessageBox.confirm(`确定删除模型「${model.modelId}」吗？`, '提示', {
    type: 'warning',
  }).then(async () => {
    await deleteLlmModel(model.id)
    ElMessage.success('删除成功')
    fetchModelList()
  }).catch(() => {})
}

// ─── 初始化 ───
onMounted(() => {
  fetchProviderList()
})
</script>

<style lang="scss" scoped>
.llm-settings {
  display: flex;
  height: 100%;
  gap: $spacing-lg;

  // ─── 左侧供应商列表 ───
  &__providers {
    width: 220px;
    flex-shrink: 0;
    background: $color-bg-container;
    border-radius: $border-radius-lg;
    box-shadow: $shadow-sm;
    display: flex;
    flex-direction: column;
    overflow: hidden;

    &-header {
      padding: $spacing-md;
      border-bottom: 1px solid $color-border-lighter;
    }

    &-title {
      font-size: $font-size-sm;
      font-weight: 600;
      color: $color-text-secondary;
      text-transform: uppercase;
      letter-spacing: 1px;
    }

    &-list {
      flex: 1;
      overflow-y: auto;
      padding: $spacing-sm;
    }
  }

  &__provider-item {
    padding: $spacing-sm $spacing-md;
    margin-bottom: $spacing-xs;
    border-radius: $border-radius-md;
    cursor: pointer;
    transition: all 0.2s;

    &:hover {
      background: $color-bg-hover;
    }

    &--active {
      background: rgba($color-primary, 0.1);
      border-left: 3px solid $color-primary;
    }
  }

  &__provider-name {
    font-size: $font-size-base;
    font-weight: 500;
    color: $color-text-primary;
    margin-bottom: 2px;
  }

  &__provider-provider {
    font-size: $font-size-xs;
    color: $color-text-secondary;
  }

  // ─── 右侧详情 ───
  &__detail {
    flex: 1;
    overflow-y: auto;
    display: flex;
    flex-direction: column;
    gap: $spacing-lg;
  }

  &__empty {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  &__info {
    background: $color-bg-container;
    border-radius: $border-radius-lg;
    box-shadow: $shadow-sm;
    padding: $spacing-lg;

    &-header {
      @include flex-between;
      margin-bottom: $spacing-lg;
    }

    &-title {
      display: flex;
      align-items: center;
      gap: $spacing-sm;
      font-size: $font-size-md;
      font-weight: 600;
      color: $color-text-primary;
    }

    &-form {
      max-width: 600px;
    }
  }

  &__models {
    background: $color-bg-container;
    border-radius: $border-radius-lg;
    box-shadow: $shadow-sm;
    padding: $spacing-lg;

    &-header {
      @include flex-between;
      margin-bottom: $spacing-md;
    }

    &-title {
      display: flex;
      align-items: center;
      gap: $spacing-sm;
      font-size: $font-size-md;
      font-weight: 600;
      color: $color-text-primary;
    }

    &-table {
      width: 100%;
    }
  }

  &__tags {
    display: flex;
    flex-wrap: wrap;
    gap: $spacing-xs;
  }
}
</style>
