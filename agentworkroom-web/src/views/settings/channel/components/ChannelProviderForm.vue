<template>
  <BaseDialog
    :visible="visible"
    :title="isEdit ? '修改通信提供商' : '新增通信提供商'"
    width="640px"
    @update:visible="$emit('update:visible', $event)"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="140px"
    >
      <el-form-item label="服务器域名" prop="host">
        <el-input
          v-model="formData.host"
          placeholder="请输入服务器域名，如 example.com"
          clearable
        />
      </el-form-item>
      <el-form-item label="端口" prop="port">
        <el-input-number
          v-model="formData.port"
          :min="1"
          :max="65535"
          :step="1"
          placeholder="如 5222"
          style="width: 200px"
        />
      </el-form-item>
      <el-form-item label="用户名" prop="username">
        <el-input
          v-model="formData.username"
          placeholder="请输入用户名"
          clearable
        />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input
          v-model="formData.password"
          type="password"
          show-password
          placeholder="请输入密码"
          clearable
        />
      </el-form-item>
      <el-form-item label="工作项目" prop="workChatId">
        <el-select
          v-model="formData.workChatId"
          placeholder="请选择工作项目"
          clearable
          filterable
          style="width: 100%"
        >
          <el-option
            v-for="item in workChatOptions"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="是否启用" prop="enabled">
        <el-switch
          v-model="formData.enabled"
          :active-value="true"
          :inactive-value="false"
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
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { addChannelProvider, updateChannelProvider } from '@/api/modules/business/channel'
import type { ChannelProviderRecord, ChannelProviderDTO } from '@/api/modules/business/channel'
import { getWorkChatList } from '@/api/modules/business/work-chat'
import type { WorkChatRecord } from '@/api/modules/business/work-chat'
import BaseDialog from '@/components/BaseDialog/index.vue'

const props = defineProps<{
  visible: boolean
  data?: ChannelProviderRecord
  channelId: number
}>()

const emit = defineEmits<{
  'update:visible': [val: boolean]
  success: []
}>()

const isEdit = computed(() => !!props.data?.id)

const formRef = ref<FormInstance>()
const submitLoading = ref(false)
const workChatOptions = ref<WorkChatRecord[]>([])

const formData = reactive<ChannelProviderDTO>({
  channelId: props.channelId,
  host: '',
  port: undefined,
  username: '',
  password: '',
  workChatId: undefined,
  enabled: true,
})

const formRules: FormRules = {
  host: [{ required: true, message: '请输入服务器域名', trigger: 'blur' }],
  port: [{ required: true, message: '请输入端口', trigger: 'blur' }],
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  workChatId: [{ required: true, message: '请选择项目工作', trigger: 'change' }],
}

// 加载项目工作选项
const fetchWorkChatOptions = async () => {
  try {
    const res: any = await getWorkChatList()
    workChatOptions.value = res.data ?? res ?? []
  } catch {
    workChatOptions.value = []
  }
}

// 弹窗打开时填充数据
watch(
  () => props.visible,
  (val) => {
    if (val) {
      fetchWorkChatOptions()
      if (props.data) {
        Object.assign(formData, {
          id: props.data.id,
          channelId: props.data.channelId,
          host: props.data.host,
          port: props.data.port,
          username: props.data.username,
          password: props.data.password,
          workChatId: props.data.workChatId,
          enabled: props.data.enabled,
        })
      } else {
        Object.assign(formData, {
          id: undefined,
          channelId: props.channelId,
          host: '',
          port: undefined,
          username: '',
          password: '',
          workChatId: undefined,
          enabled: true,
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
      await updateChannelProvider(formData)
      ElMessage.success('修改成功')
    } else {
      await addChannelProvider(formData)
      ElMessage.success('新增成功')
    }
    emit('update:visible', false)
    emit('success')
  } finally {
    submitLoading.value = false
  }
}
</script>
