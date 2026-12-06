<template>
  <BaseDialog
    :visible="visible"
    :title="isEdit ? '修改知识库' : '新增知识库'"
    width="640px"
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

      <el-form-item label="文件目录" prop="filePath">
        <div class="knowledge-form__file-path">
          <el-input
            v-model="formData.filePath"
            placeholder="请选择文件目录"
            clearable
            class="knowledge-form__file-path-input"
            readonly
          />
          <el-button type="primary" @click="filePickerVisible = true">
            选择
          </el-button>
        </div>
      </el-form-item>

      <el-form-item label="介绍" prop="descript">
        <el-input
          v-model="formData.descript"
          type="textarea"
          :rows="3"
          placeholder="请输入知识库介绍"
          maxlength="300"
          show-word-limit
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="$emit('update:visible', false)">取消</el-button>
      <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
        确定
      </el-button>
    </template>

    <FilePicker
      v-model:visible="filePickerVisible"
      title="选择文件目录"
      select-type="directory"
      :multiple="false"
      :initial-path="formData.filePath"
      @confirm="handleFilePickerConfirm"
    />
  </BaseDialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage, type FormInstance } from 'element-plus'
import { addKnowledge, updateKnowledge } from '@/api/modules/business/knowledge'
import type { KnowledgeRecord, KnowledgeDTO } from '@/api/modules/business/knowledge'
import BaseDialog from '@/components/BaseDialog/index.vue'
import FilePicker from '@/components/FilePicker/index.vue'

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
const filePickerVisible = ref(false)

const formData = reactive<KnowledgeDTO>({
  name: '',
  filePath: '',
  descript: '',
})

const formRules = {
  name: [
    { required: true, message: '请输入知识库名称', trigger: 'blur' },
    { min: 1, max: 100, message: '长度在 1 到 100 个字符', trigger: 'blur' },
  ],
  filePath: [
    { required: true, message: '请选择文件目录', trigger: 'change' },
  ],
}

/** 文件目录选择确认 */
const handleFilePickerConfirm = (paths: string[]) => {
  if (paths.length > 0) {
    formData.filePath = paths[0]
  }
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
          filePath: props.data.filePath,
          descript: props.data.descript ?? '',
        })
      } else {
        Object.assign(formData, {
          id: undefined,
          name: '',
          filePath: '',
          descript: '',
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

<style lang="scss" scoped>
.knowledge-form {
  &__file-path {
    display: flex;
    align-items: center;
    gap: $spacing-sm;
    width: 100%;

    &-input {
      flex: 1;
    }
  }
}
</style>