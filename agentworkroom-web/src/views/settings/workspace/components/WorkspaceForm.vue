<template>
  <BaseDialog
    :visible="visible"
    :title="isEdit ? '修改工作空间' : '新增工作空间'"
    width="700px"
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

      <el-form-item label="MCP" prop="mcps">
        <el-select
          v-model="formData.mcps"
          multiple
          placeholder="请选择MCP"
          clearable
          style="width: 100%"
		  value-key="id"
        >
          <el-option
            v-for="m in mcpOptions"
            :key="m.id"
            :label="m.name"
            :value="m"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="技能" prop="skills">
        <el-select
          v-model="formData.skills"
          multiple
          placeholder="请选择技能"
          clearable
          style="width: 100%"
		  value-key="id"
        >
          <el-option
            v-for="s in skillOptions"
            :key="s.id"
            :label="s.name"
            :value="s"
          />
        </el-select>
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
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage, type FormInstance } from 'element-plus'
import { addWorkspace, updateWorkspace } from '@/api/modules/business/workspace'
import type { WorkspaceRecord, WorkspaceDTO } from '@/api/modules/business/workspace'
import { getMcpList } from '@/api/modules/business/mcp'
import type { McpRecord } from '@/api/modules/business/mcp'
import { getSkillList } from '@/api/modules/business/skill'
import type { SkillRecord } from '@/api/modules/business/skill'
import BaseDialog from '@/components/BaseDialog/index.vue'
import FilePicker from '@/components/FilePicker/index.vue'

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

// ─── 选项数据 ───
const mcpOptions = ref<McpRecord[]>([])
const skillOptions = ref<SkillRecord[]>([])

const fetchOptions = async () => {
  try {
    const [mcpRes, skRes] = await Promise.all([
      getMcpList(),
      getSkillList(),
    ])
    mcpOptions.value = (mcpRes as any).data ?? (mcpRes as any) ?? []
    skillOptions.value = (skRes as any).data ?? (skRes as any) ?? []
  } catch {
    // 选项加载失败不阻塞表单
  }
}

// ─── 表单数据 ───
const formData = reactive<WorkspaceDTO>({
  name: '',
  location: '',
  descript: '',
  mcps: [],
  skills: [],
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
          mcps: props.data.mcps ?? [],
          skills: props.data.skills ?? [],
        })
      } else {
        Object.assign(formData, {
          id: undefined,
          name: '',
          location: '',
          descript: '',
          mcps: [],
          skills: [],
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

onMounted(() => {
  fetchOptions()
})
</script>
