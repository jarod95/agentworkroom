<template>
  <BaseDialog
    :visible="visible"
    :title="isEdit ? '修改定时任务' : '新增定时任务'"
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
          placeholder="请输入名称"
          clearable
        />
      </el-form-item>

      <el-form-item label="项目" prop="workroomId">
        <el-select
          v-model="formData.workroomId"
          placeholder="请选择项目"
          clearable
          style="width: 100%"
        >
          <el-option
            v-for="wr in workroomOptions"
            :key="wr.id"
            :label="wr.name"
            :value="wr.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="任务内容" prop="taskContent">
        <el-input
          v-model="formData.taskContent"
          type="textarea"
          :rows="4"
          placeholder="请输入任务内容（将作为用户消息发送给工作室智能体执行）"
        />
      </el-form-item>

      <el-form-item label="时间类型" prop="timeType">
        <el-radio-group v-model="formData.timeType" @change="handleTimeTypeChange">
          <el-radio-button value="CRON">Cron 表达式</el-radio-button>
          <el-radio-button value="INTERVAL">固定间隔</el-radio-button>
          <el-radio-button value="ONE_TIME">一次性</el-radio-button>
        </el-radio-group>
      </el-form-item>

      <!-- Cron 表达式 -->
      <el-form-item v-if="formData.timeType === 'CRON'" label="Cron 表达式" prop="timeConfig">
        <el-input
          v-model="formData.timeConfig"
          placeholder="如：0 0 9 * * ? （每天9点）"
          clearable
        />
        <div class="scheduled-task-form__hint">
          <el-link
            v-for="preset in cronPresets"
            :key="preset.value"
            type="primary"
            :underline="false"
            class="scheduled-task-form__preset"
            @click="formData.timeConfig = preset.value"
          >
            {{ preset.label }}
          </el-link>
        </div>
      </el-form-item>

      <!-- 固定间隔 -->
      <el-form-item v-else-if="formData.timeType === 'INTERVAL'" label="间隔（秒）" prop="timeConfig">
        <el-input-number
          v-model="intervalSeconds"
          :min="1"
          :step="60"
          style="width: 100%"
          @change="handleIntervalChange"
        />
        <div class="scheduled-task-form__hint">
          <el-link
            v-for="preset in intervalPresets"
            :key="preset.value"
            type="primary"
            :underline="false"
            class="scheduled-task-form__preset"
            @click="handleIntervalChange(preset.value)"
          >
            {{ preset.label }}
          </el-link>
        </div>
      </el-form-item>

      <!-- 一次性 -->
      <el-form-item v-else label="执行时间" prop="timeConfig">
        <el-date-picker
          v-model="oneTimeValue"
          type="datetime"
          placeholder="请选择执行时间"
          value-format="YYYY-MM-DD HH:mm:ss"
          style="width: 100%"
          @change="handleOneTimeChange"
        />
      </el-form-item>

      <el-form-item label="启用" prop="enabled">
        <el-switch
          v-model="formData.enabled"
          inline-prompt
          active-text="是"
          inactive-text="否"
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
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage, type FormInstance } from 'element-plus'
import { addScheduledTask, updateScheduledTask } from '@/api/modules/business/scheduled-task'
import type { ScheduledTaskRecord, ScheduledTaskDTO } from '@/api/modules/business/scheduled-task'
import { getWorkroomList } from '@/api/modules/business/workroom'
import type { WorkroomRecord } from '@/api/modules/business/workroom'
import BaseDialog from '@/components/BaseDialog/index.vue'

const props = defineProps<{
  visible: boolean
  data?: ScheduledTaskRecord
}>()

const emit = defineEmits<{
  'update:visible': [val: boolean]
  success: []
}>()

const isEdit = computed(() => !!props.data?.id)

const formRef = ref<FormInstance>()
const submitLoading = ref(false)

// ─── 选项数据 ───
const workroomOptions = ref<WorkroomRecord[]>([])

const fetchOptions = async () => {
  try {
    const res: any = await getWorkroomList()
    workroomOptions.value = res.data ?? res ?? []
  } catch {
    // 选项加载失败不阻塞表单
  }
}

// ─── 表单数据 ───
const formData = reactive<ScheduledTaskDTO>({
  name: '',
  workroomId: undefined as any,
  taskContent: '',
  timeType: 'CRON',
  timeConfig: '',
  enabled: true,
})

/** 固定间隔秒数（独立绑定，提交时同步到 timeConfig） */
const intervalSeconds = ref<number>(3600)
/** 一次性执行时间（独立绑定，提交时同步到 timeConfig） */
const oneTimeValue = ref<string>('')

const cronPresets = [
  { label: '每分钟', value: '0 * * * * ?' },
  { label: '每小时', value: '0 0 * * * ?' },
  { label: '每天9点', value: '0 0 9 * * ?' },
  { label: '每周一9点', value: '0 0 9 ? * MON' },
  { label: '每月1日9点', value: '0 0 9 1 * ?' },
]

const intervalPresets = [
  { label: '5分钟', value: 300 },
  { label: '1小时', value: 3600 },
  { label: '12小时', value: 43200 },
  { label: '24小时', value: 86400 },
]

const handleTimeTypeChange = () => {
  formData.timeConfig = ''
  intervalSeconds.value = 3600
  oneTimeValue.value = ''
}

const handleIntervalChange = (val?: number) => {
  if (val) {
    intervalSeconds.value = val
  }
  formData.timeConfig = String(intervalSeconds.value)
}

const handleOneTimeChange = (val?: string) => {
  if (val) {
    oneTimeValue.value = val
  }
  formData.timeConfig = oneTimeValue.value
}

const formRules = {
  name: [
    { required: true, message: '请输入任务名称', trigger: 'blur' },
    { min: 1, max: 100, message: '长度在 1 到 100 个字符', trigger: 'blur' },
  ],
  workroomId: [
    { required: true, message: '请选择工作室', trigger: 'change' },
  ],
  taskContent: [
    { required: true, message: '请输入任务内容', trigger: 'blur' },
  ],
  timeType: [
    { required: true, message: '请选择时间类型', trigger: 'change' },
  ],
  timeConfig: [
    { required: true, message: '请设定执行时间', trigger: 'blur' },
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
          workroomId: props.data.workroomId,
          taskContent: props.data.taskContent,
          timeType: props.data.timeType,
          timeConfig: props.data.timeConfig,
          enabled: props.data.enabled,
        })
        if (props.data.timeType === 'INTERVAL') {
          intervalSeconds.value = Number(props.data.timeConfig) || 3600
        } else if (props.data.timeType === 'ONE_TIME') {
          oneTimeValue.value = props.data.timeConfig
        }
      } else {
        Object.assign(formData, {
          id: undefined,
          name: '',
          workroomId: undefined,
          taskContent: '',
          timeType: 'CRON',
          timeConfig: '',
          enabled: true,
        })
        intervalSeconds.value = 3600
        oneTimeValue.value = ''
      }
      formRef.value?.clearValidate()
    }
  }
)

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  // 同步间隔/一次性时间到 timeConfig
  if (formData.timeType === 'INTERVAL') {
    formData.timeConfig = String(intervalSeconds.value)
  } else if (formData.timeType === 'ONE_TIME') {
    formData.timeConfig = oneTimeValue.value
  }

  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateScheduledTask(formData)
      ElMessage.success('修改成功')
    } else {
      await addScheduledTask(formData)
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

<style lang="scss" scoped>
.scheduled-task-form {
  &__hint {
    width: 100%;
    margin-top: $spacing-xs;
    line-height: 1.8;
  }

  &__preset {
    margin-right: $spacing-md;
    font-size: $font-size-xs;
  }
}
</style>
