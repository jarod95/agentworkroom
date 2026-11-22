<template>
  <BaseDialog
    :visible="visible"
    :title="isEdit ? '修改知识库' : '新增知识库'"
    width="800px"
    @update:visible="$emit('update:visible', $event)"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
    >
      <el-form-item label="名称" prop="name">
        <el-input
          v-model="formData.name"
          placeholder="请输入知识库名称"
          clearable
        />
      </el-form-item>

      <el-form-item label="向量模型" prop="llmModelId">
        <el-select
          v-model="formData.llmModelId"
          placeholder="请选择向量模型"
          clearable
          filterable
          style="width: 100%"
        >
          <el-option
            v-for="item in llmModelOptions.filter(el=>el.embeddingSupported)"
            :key="item.id"
            :label="item.modelId"
            :value="item.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="内容" prop="content">
        <MdEditor
          v-model="formData.content"
          :style="{ height: '300px' }"
          :preview="false"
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
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import { addKnowledge, updateKnowledge } from '@/api/modules/business/knowledge'
import type { KnowledgeRecord, KnowledgeDTO } from '@/api/modules/business/knowledge'
import { getLlmModelList } from '@/api/modules/business/llm'
import type { LlmModelRecord } from '@/api/modules/business/llm'
import BaseDialog from '@/components/BaseDialog/index.vue'

const props = defineProps<{
  visible: boolean
  data?: KnowledgeRecord
}>()

const emit = defineEmits<{
  'update:visible': [val: boolean]
  success: []
}>()

const isEdit = computed(() => !!props.data?.id)

const formRef = ref<FormInstance>()
const submitLoading = ref(false)

// ─── 模型选项 ───
const llmModelOptions = ref<LlmModelRecord[]>([])

const fetchLlmModelOptions = async () => {
  try {
    const res: any = await getLlmModelList()
    llmModelOptions.value = res.data ?? res ?? []
  } catch {
    llmModelOptions.value = []
  }
}

// ─── 表单数据 ───
const formData = reactive<KnowledgeDTO>({
  name: '',
  content: '',
  llmModelId: null,
})

const formRules = {
  name: [
    { required: true, message: '请输入知识库名称', trigger: 'blur' },
    { min: 1, max: 100, message: '长度在 1 到 100 个字符', trigger: 'blur' },
  ],
  llmModelId: [
    { required: true, message: '请选择向量模型', trigger: 'change' },
  ],
  content: [
    { required: true, message: '请输入知识库内容', trigger: 'blur' },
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
          name: props.data.name,
          content: props.data.content,
          llmModelId: props.data.llmModelId,
        })
      } else {
        Object.assign(formData, {
          id: undefined,
          name: '',
          content: '',
          llmModelId: null,
        })
      }
      // 加载模型选项
      fetchLlmModelOptions()
    }
  }
)

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateKnowledge(formData)
      ElMessage.success('修改成功')
    } else {
      await addKnowledge(formData)
      ElMessage.success('新增成功')
    }
    emit('update:visible', false)
    emit('success')
  } finally {
    submitLoading.value = false
  }
}
</script>
