<template>
  <BaseDialog
    :visible="visible"
    :title="isEdit ? '修改工作空间' : '新增工作空间'"
    width="600px"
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
          placeholder="请输入工作空间名称"
          clearable
        />
      </el-form-item>

      <el-form-item label="目录" prop="location">
        <div style="display: flex; gap: 8px; width: 100%">
          <el-input
            v-model="formData.location"
            placeholder="请输入工作空间本机目录"
            clearable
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
          placeholder="请输入工作空间介绍"
          maxlength="200"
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
      :initial-path="formData.location"
      @confirm="handleFilePickerConfirm"
    />
  </BaseDialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage, type FormInstance } from 'element-plus'
import { addWorkspace, updateWorkspace } from '@/api/modules/business/workspace'
import type { WorkspaceRecord, WorkspaceDTO } from '@/api/modules/business/workspace'
import BaseDialog from '@/components/BaseDialog/index.vue'

const props = defineProps<{
  visible: boolean
  data?: WorkspaceRecord
}>()

const emit = defineEmits<{
  'update:visible': [val: boolean]
  success: []
}>()

const isEdit = computed(() => !!props.data?.id)

const formRef = ref<FormInstance>()
const submitLoading = ref(false)
const filePickerVisible = ref(false)

const handleFilePickerConfirm = (paths: string[]) => {
  if (paths.length > 0) {
    formData.location = paths[0]
  }
}

// ─── 表单数据 ───
const formData = reactive<WorkspaceDTO>({
  name: '',
  location: '',
  descript: '',
})

const formRules = {
  name: [
    { required: true, message: '请输入工作空间名称', trigger: 'blur' },
    { min: 1, max: 100, message: '长度在 1 到 100 个字符', trigger: 'blur' },
  ],
  location: [
    { required: true, message: '请输入工作空间地址', trigger: 'blur' },
    { min: 1, max: 200, message: '长度在 1 到 200 个字符', trigger: 'blur' },
  ],
  descript: [
    { max: 200, message: '长度不能超过 200 个字符', trigger: 'blur' },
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
          location: props.data.location,
          descript: props.data.descript ?? '',
        })
      } else {
        Object.assign(formData, {
          id: undefined,
          name: '',
          location: '',
          descript: '',
        })
      }
      formRef.value?.clearValidate()
    }
  }
)

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateWorkspace(formData)
      ElMessage.success('修改成功')
    } else {
      await addWorkspace(formData)
      ElMessage.success('新增成功')
    }
    emit('update:visible', false)
    emit('success')
  } finally {
    submitLoading.value = false
  }
}
</script>
