<template>
  <BaseDialog
    :visible="visible"
    :title="isEdit ? '修改模型' : '新增模型'"
    width="640px"
    @update:visible="$emit('update:visible', $event)"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="140px"
    >
      <el-form-item label="模型" prop="modelId">
        <el-select
          v-if="!discoverLoading"
          v-model="formData.modelId"
          :options="discoveredModels.map((m) => ({ label: m.modelId, value: m.modelId }))"
          placeholder="请选择模型"
          clearable
        />
        <el-skeleton v-else :animated="true" :rows="0" style="width: 100%; height: 25px;" />
      </el-form-item>
      <el-form-item label="上下文窗口" prop="contextWindow">
        <el-input-number
          v-model="formData.contextWindow"
          :min="8192"
          :max="1048576"
          :step="8192"
          placeholder="如 8192"
          style="width: 200px"
        />
      </el-form-item>

    </el-form>

    <template #footer>
      <el-button @click="$emit('update:visible', false)">取消</el-button>
      <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
        确定
      </el-button>
    </template>
  </BaseDialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage, type FormInstance } from 'element-plus'
import { addLlmModel, updateLlmModel, getLlmModelDiscoverByLlmId } from '@/api/modules/business/llm'
import type { LlmModelRecord, LlmModelDTO } from '@/api/modules/business/llm'
import BaseDialog from '@/components/BaseDialog/index.vue'

const props = defineProps<{
  visible: boolean
  data?: LlmModelRecord
  llmId: number
}>()

const emit = defineEmits<{
  'update:visible': [val: boolean]
  success: []
}>()

const isEdit = computed(() => !!props.data?.id)

const formRef = ref<FormInstance>()
const submitLoading = ref(false)
const discoverLoading = ref(false)
const discoveredModels = ref<LlmModelRecord[]>([])

const formData = reactive<LlmModelDTO>({
  llmId: props.llmId,
  modelId: '',
  contextWindow: undefined,
  maxOutputTokens: undefined,
  visionSupported: false,
  audioInputSupported: false,
  videoInputSupported: false,
  thinkingSupported: false,
  embeddingSupported: false,
  streamSupported: false,
  functionCallingSupported: false,
})

const formRules = {
  modelId: [{ required: true, message: '请选择模型', trigger: 'change' }],
}

// 根据 llmId 查询 discover 接口返回的模型列表
const fetchDiscoveredModels = async (llmId: number) => {
  discoverLoading.value = true
  try {
    const res: any = await getLlmModelDiscoverByLlmId(llmId)
    const list: LlmModelRecord[] = res?.data ?? res ?? []
    discoveredModels.value = Array.isArray(list) ? list : []
  } catch (e) {
    console.error('模型发现查询失败', e)
  } finally {
    discoverLoading.value = false
  }
}

// 弹窗打开时填充数据
watch(
  () => props.visible,
  (val) => {
    if (val) {
      fetchDiscoveredModels(props.llmId)
      if (props.data) {
        Object.assign(formData, {
          id: props.data.id,
          llmId: props.data.llmId,
          modelId: props.data.modelId,
          contextWindow: props.data.contextWindow,
          maxOutputTokens: props.data.maxOutputTokens,
          visionSupported: props.data.visionSupported,
          audioInputSupported: props.data.audioInputSupported,
          videoInputSupported: props.data.videoInputSupported,
          thinkingSupported: props.data.thinkingSupported,
          embeddingSupported: props.data.embeddingSupported,
          streamSupported: props.data.streamSupported,
          functionCallingSupported: props.data.functionCallingSupported,
        })
      } else {
        Object.assign(formData, {
          id: undefined,
          llmId: props.llmId,
          modelId: '',
          contextWindow: undefined,
          maxOutputTokens: undefined,
          visionSupported: false,
          audioInputSupported: false,
          videoInputSupported: false,
          thinkingSupported: false,
          embeddingSupported: false,
          streamSupported: false,
          functionCallingSupported: false,
        })
      }
    }
  }
)

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  // 将所选对象的非null属性赋给要保存的对象
  const selectedModel = discoveredModels.value.find((m) => m.modelId === formData.modelId)
  if (selectedModel) {
    const contextWindow = formData.contextWindow
    for (const key of Object.keys(selectedModel)) {
      const value = (selectedModel as Record<string, unknown>)[key]
      if (value !== null && value !== undefined) {
        ;(formData as Record<string, unknown>)[key] = value
      }
    }
    if (contextWindow) {
      formData.contextWindow = contextWindow
    }
  }

  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateLlmModel(formData)
      ElMessage.success('修改成功')
    } else {
      await addLlmModel(formData)
      ElMessage.success('新增成功')
    }
    emit('update:visible', false)
    emit('success')
  } finally {
    submitLoading.value = false
  }
}
</script>
