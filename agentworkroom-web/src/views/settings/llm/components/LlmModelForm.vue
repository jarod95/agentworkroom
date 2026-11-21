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
      <el-form-item label="模型ID" prop="modelId">
        <el-input
          v-model="formData.modelId"
          placeholder="如 gpt-4o, qwen-max, claude-3.5-sonnet"
          clearable
        />
      </el-form-item>
      <!-- el-form-item label="上下文窗口" prop="contextWindow">
        <el-input-number
          v-model="formData.contextWindow"
          :min="0"
          :max="10000000"
          :step="1000"
          placeholder="如 128000"
          style="width: 200px"
        />
      </el-form-item>
      <el-form-item label="最大输出Token" prop="maxOutputTokens">
        <el-input-number
          v-model="formData.maxOutputTokens"
          :min="0"
          :max="1000000"
          :step="100"
          placeholder="如 4096"
          style="width: 200px"
        />
      </el-form-item -->

      <el-divider content-position="left">生成参数</el-divider>

      <el-form-item label="温度" prop="defaultTemperature">
        <el-slider
          v-model="formData.defaultTemperature"
          :min="0"
          :max="2"
          :step="0.1"
          show-input
          style="width: 300px"
        />
      </el-form-item>
      <el-form-item label="Top-P" prop="defaultTopP">
        <el-slider
          v-model="formData.defaultTopP"
          :min="0"
          :max="1"
          :step="0.05"
          show-input
          style="width: 300px"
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
import { addLlmModel, updateLlmModel } from '@/api/modules/business/llm'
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
  defaultTemperature: 0.7,
  defaultTopP: 0.9,
})

const formRules = {
  modelId: [
    { required: true, message: '请输入模型ID', trigger: 'blur' },
    { min: 1, max: 100, message: '长度在 1 到 100 个字符', trigger: 'blur' },
  ],
}

// 弹窗打开时填充数据
watch(
  () => props.visible,
  (val) => {
    if (val) {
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
          defaultTemperature: props.data.defaultTemperature,
          defaultTopP: props.data.defaultTopP,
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
          defaultTemperature: 0.7,
          defaultTopP: 0.9,
        })
      }
    }
  }
)

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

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
