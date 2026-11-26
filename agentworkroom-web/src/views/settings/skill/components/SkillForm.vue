<template>
  <BaseDialog
    :visible="visible"
    :title="isEdit ? '修改技能' : '新增技能'"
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
          placeholder="请输入技能名称"
          clearable
        />
      </el-form-item>

      <el-form-item label="类型" prop="type">
        <el-radio-group v-model="formData.type" @change="formData.location=''">
          <el-radio value="file">文件系统</el-radio>
          <el-radio value="git">GIT仓库</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="地址" prop="location">
        <div class="skill-form__location">
          <el-input
            v-model="formData.location"
            :placeholder="formData.type === 'file' ? '请输入本机目录地址' : '请输入 GIT 仓库地址'"
            clearable
            class="skill-form__location-input"
            :readonly="formData.type === 'file'"
          />
          <el-button v-if="formData.type === 'file'" type="primary" @click="filePickerVisible = true">
            选择
          </el-button>
        </div>
      </el-form-item>

      <el-form-item label="介绍" prop="descript">
        <el-input
          v-model="formData.descript"
          type="textarea"
          :rows="3"
          placeholder="请输入技能介绍"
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
import { FolderOpened } from '@element-plus/icons-vue'
import { addSkill, updateSkill } from '@/api/modules/business/skill'
import type { SkillRecord, SkillDTO } from '@/api/modules/business/skill'
import BaseDialog from '@/components/BaseDialog/index.vue'

const props = defineProps<{
  visible: boolean
  data?: SkillRecord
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

const formData = reactive<SkillDTO>({
  name: '',
  type: 'file',
  location: '',
  descript: '',
})

const formRules = {
  name: [
    { required: true, message: '请输入技能名称', trigger: 'blur' },
    { min: 1, max: 100, message: '长度在 1 到 100 个字符', trigger: 'blur' },
  ],
  type: [
    { required: true, message: '请选择类型', trigger: 'change' },
  ],
  location: [
    { required: true, message: '请输入地址', trigger: 'blur' },
    { min: 1, max: 200, message: '长度在 1 到 200 个字符', trigger: 'blur' },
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
          type: props.data.type,
          location: props.data.location,
          descript: props.data.descript ?? '',
        })
      } else {
        Object.assign(formData, {
          id: undefined,
          name: '',
          type: 'file',
          location: '',
          descript: '',
        })
      }
    }
  }
)

// 选择目录
const handleSelectDirectory = async () => {
  try {
    // 使用 File System Access API 选择目录
    const dirHandle = await (window as any).showDirectoryPicker({
      mode: 'read',
    })
    // 使用目录名称作为路径标识
    formData.location = dirHandle.name
  } catch (err: any) {
    // 用户取消选择时不提示
    if (err?.name !== 'AbortError') {
      ElMessage.warning('无法选择目录，请手动输入路径')
    }
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateSkill(formData)
      ElMessage.success('修改成功')
    } else {
      await addSkill(formData)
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
.skill-form {
  &__location {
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
