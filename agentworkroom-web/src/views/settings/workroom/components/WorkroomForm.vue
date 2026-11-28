<template>
  <BaseDialog
    :visible="visible"
    :title="isEdit ? '修改工作室' : '新增工作室'"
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
          placeholder="请输入工作室名称"
          clearable
        />
      </el-form-item>

      <el-form-item label="工作空间" prop="workspaceId">
        <el-select
          v-model="formData.workspaceId"
          placeholder="请选择工作空间"
          clearable
          style="width: 100%"
        >
          <el-option
            v-for="ws in workspaceOptions"
            :key="ws.id"
            :label="ws.name"
            :value="ws.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="启用计划模式" prop="enablePlan">
        <el-switch
          v-model="formData.enablePlan"
            inline-prompt
            active-text="是"
            inactive-text="否"
          />
      </el-form-item>

      <el-form-item label="权限规则" prop="permissionRule">
        <el-select v-model="formData.permissionRule">
          <el-option value="default" label="默认：所有操作都需要显式许可规则。"></el-option>
          <el-option value="accept_edits" label="允许编辑：工作目录内的文件修改操作自动放行。"></el-option>
          <el-option value="explore" label="浏览模式：只读模式，所有修改类工具请求均拒绝。"></el-option>
          <el-option value="bypass" label="绕过校验：无需规则校验，允许执行全部操作。"></el-option>
          <el-option value="dont_ask" label="禁止询问：原本需要弹窗确认（ASK）的判定降级为拒绝（DENY），适用于无人值守运行场景。"></el-option>
        </el-select>
      </el-form-item>

      <el-form-item label="负责人" prop="managerId">
        <el-select
          v-model="formData.managerId"
          placeholder="请选择负责人"
          clearable
          style="width: 100%"
        >
          <el-option
            v-for="emp in employeeOptions"
            :key="emp.id"
            :label="emp.name"
            :value="emp.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="文件目录" prop="filePath">
        <div style="display: flex; gap: 8px; width: 100%">
          <el-input
            v-model="formData.filePath"
            placeholder="请输入文件目录"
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
          placeholder="请输入工作室介绍"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="员工" prop="employes">
        <el-select
          v-model="formData.employes"
          multiple
          placeholder="请选择员工"
          clearable
          style="width: 100%"
		  value-key="id"
        >
          <el-option
            v-for="emp in employeeOptions"
            :key="emp.id"
            :label="emp.name"
            :value="emp"
          />
        </el-select>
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
  </BaseDialog>

  <FilePicker
    v-model:visible="filePickerVisible"
    title="选择文件目录"
    select-type="directory"
    :multiple="false"
    :initial-path="formData.filePath"
    @confirm="handleFilePickerConfirm"
  />
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage, type FormInstance } from 'element-plus'
import { addWorkroom, updateWorkroom } from '@/api/modules/business/workroom'
import type {
  WorkroomRecord,
  WorkroomDTO,
  WorkroomEmployeeRef,
  WorkroomMcpRef,
  WorkroomSkillRef,
  PermissionRule,
} from '@/api/modules/business/workroom'
import { getWorkspaceList } from '@/api/modules/business/workspace'
import type { WorkspaceRecord } from '@/api/modules/business/workspace'
import { getEmployeeList } from '@/api/modules/business/employee'
import type { EmployeeRecord } from '@/api/modules/business/employee'
import { getMcpList } from '@/api/modules/business/mcp'
import type { McpRecord } from '@/api/modules/business/mcp'
import { getSkillList } from '@/api/modules/business/skill'
import type { SkillRecord } from '@/api/modules/business/skill'
import BaseDialog from '@/components/BaseDialog/index.vue'
import FilePicker from '@/components/FilePicker/index.vue'

const props = defineProps<{
  visible: boolean
  data?: WorkroomRecord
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
    formData.filePath = paths[0]
  }
}

// ─── 选项数据 ───
const workspaceOptions = ref<WorkspaceRecord[]>([])
const employeeOptions = ref<EmployeeRecord[]>([])
const mcpOptions = ref<McpRecord[]>([])
const skillOptions = ref<SkillRecord[]>([])

const fetchOptions = async () => {
  try {
    const [wsRes, empRes, mcpRes, skRes] = await Promise.all([
      getWorkspaceList(),
      getEmployeeList(),
      getMcpList(),
      getSkillList(),
    ])
    workspaceOptions.value = (wsRes as any).data ?? (wsRes as any) ?? []
    employeeOptions.value = (empRes as any).data ?? (empRes as any) ?? []
    mcpOptions.value = (mcpRes as any).data ?? (mcpRes as any) ?? []
    skillOptions.value = (skRes as any).data ?? (skRes as any) ?? []
  } catch {
    // 选项加载失败不阻塞表单
  }
}

// ─── 表单数据 ───
const formData = reactive<WorkroomDTO>({
  name: '',
  workspaceId: undefined,
  enablePlan: true,
  permissionRule: 'default',
  managerId: undefined,
  filePath: '',
  descript: '',
  employes: [],
  mcps: [],
  skills: [],
})

const formRules = {
  name: [
    { required: true, message: '请输入工作室名称', trigger: 'blur' },
    { min: 1, max: 100, message: '长度在 1 到 100 个字符', trigger: 'blur' },
  ],
  workspaceId: [
    { required: true, message: '请选择工作区', trigger: 'change' },
  ],
  permissionRule: [
    { required: true, message: '请选择权限规则', trigger: 'change' },
  ],
  managerId: [
    { required: true, message: '请选择负责人', trigger: 'change' },
  ],
  filePath: [
    { required: true, message: '请输入文件目录', trigger: 'blur' },
    { min: 1, max: 100, message: '长度在 1 到 100 个字符', trigger: 'blur' },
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
          workspaceId: props.data.workspaceId,
          enablePlan: props.data.enablePlan,
          permissionRule: props.data.permissionRule,
          managerId: props.data.managerId,
          filePath: props.data.filePath,
          descript: props.data.descript ?? '',
          employes: props.data.employes ?? [],
          mcps: props.data.mcps ?? [],
          skills: props.data.skills ?? [],
        })
      } else {
        Object.assign(formData, {
          id: undefined,
          name: '',
          workspaceId: undefined,
          enablePlan: true,
          permissionRule: 'default',
          managerId: undefined,
          filePath: '',
          descript: '',
          employes: [],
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
      await updateWorkroom(formData)
      ElMessage.success('修改成功')
    } else {
      await addWorkroom(formData)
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
