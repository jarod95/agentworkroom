<template>
  <BaseDialog
    :visible="visible"
    :title="isEdit ? '修改员工' : '新增员工'"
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
          placeholder="请输入员工名称"
          clearable
        />
      </el-form-item>

      <el-form-item label="职务" prop="position">
        <el-input
          v-model="formData.position"
          placeholder="请输入员工职务"
          clearable
        />
      </el-form-item>

      <el-form-item label="简介" prop="descript">
        <el-input
          v-model="formData.descript"
          type="textarea"
          :rows="3"
          maxlength="200"
          show-word-limit
          placeholder="请输入员工简介"
        />
      </el-form-item>

      <el-form-item label="职责" prop="prompt">
        <MdEditor
          v-model="formData.prompt"
          :style="{ height: '300px' }"
          :preview="true"
        />
      </el-form-item>

      <el-divider content-position="left">模型参数</el-divider>
      <el-form-item label="模型" prop="llmModelId">
        <el-select
          v-model="formData.llmModelId"
          placeholder="请选择模型"
          clearable
          filterable
          style="width: 100%"
        >
          <el-option
            v-for="item in llmModelOptions.filter(el=>!el.embeddingSupported)"
            :key="item.id"
            :label="item.modelId"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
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
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import { addEmployee, updateEmployee } from '@/api/modules/business/employee'
import type { EmployeeRecord, EmployeeDTO } from '@/api/modules/business/employee'
import { getLlmModelList } from '@/api/modules/business/llm'
import type { LlmModelRecord } from '@/api/modules/business/llm'
import BaseDialog from '@/components/BaseDialog/index.vue'

const props = defineProps<{
  visible: boolean
  data?: EmployeeRecord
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
const formData = reactive<EmployeeDTO>({
  name: '',
  position: '',
  descript: '',
  llmModelId: null,
  prompt: '',
  defaultTemperature: 0.7,
  defaultTopP: 0.9,
})

const formRules = {
  name: [
    { required: true, message: '请输入员工名称', trigger: 'blur' },
    { min: 1, max: 50, message: '长度在 1 到 50 个字符', trigger: 'blur' },
  ],
  position: [
    { required: true, message: '请输入员工职务', trigger: 'blur' },
    { min: 1, max: 50, message: '长度在 1 到 50 个字符', trigger: 'blur' },
  ],
  descript: [
    { required: true, message: '请输入简介', trigger: 'blur' },
    { max: 200, message: '长度不能超过 200 个字符', trigger: 'blur' },
  ],
  llmModelId: [
    { required: true, message: '请选择模型', trigger: 'change' },
  ],
  defaultTemperature: [
    { required: true, message: '请设置温度', trigger: 'change' },
  ],
  defaultTopP: [
    { required: true, message: '请设置 Top-P', trigger: 'change' },
  ],
  prompt: [
    { required: true, message: '请输入职责（提示词）', trigger: 'blur' },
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
          position: props.data.position,
          descript: props.data.descript,
          llmModelId: props.data.llmModelId,
          prompt: props.data.prompt,
          defaultTemperature: props.data.defaultTemperature,
          defaultTopP: props.data.defaultTopP,
        })
      } else {
        Object.assign(formData, {
          id: undefined,
          name: '',
          position: '',
          descript: '',
          llmModelId: null,
          prompt: '',
          defaultTemperature: 0.7,
          defaultTopP: 0.9,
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
      await updateEmployee(formData)
      ElMessage.success('修改成功')
    } else {
      await addEmployee(formData)
      ElMessage.success('新增成功')
    }
    emit('update:visible', false)
    emit('success')
  } finally {
    submitLoading.value = false
  }
}
</script>
